# OCPP 1.6 Security Whitepaper Implementation Plan
## InstallCertificate & Related Features for SteVe 3.8.0

**Document Version:** 1.0  
**Date:** November 20, 2025  
**Target:** SteVe 3.8.0 running on AWS  
**Reference:** OCPP 1.6 Security Whitepaper Edition 3 (2022-02-17)

---

## Executive Summary

This document provides a comprehensive implementation plan for adding OCPP 1.6 Security Whitepaper features to the SteVe Central System server, specifically focusing on sections 5.11 and 5.12 (InstallCertificate functionality) and related certificate management features.

**Current Status:** ⚠️ SteVe does NOT currently support the OCPP 1.6 Security Whitepaper (GitHub Issue #100)

**Feasibility:** ✅ **YES - Implementation is possible** but requires significant development effort

---

## Table of Contents

1. [Architecture Overview](#architecture-overview)
2. [Current SteVe Architecture Analysis](#current-steve-architecture-analysis)
3. [Required Components](#required-components)
4. [Implementation Phases](#implementation-phases)
5. [Detailed Implementation Steps](#detailed-implementation-steps)
6. [Code Examples](#code-examples)
7. [Database Schema Changes](#database-schema-changes)
8. [Testing Strategy](#testing-strategy)
9. [Estimated Effort](#estimated-effort)

---

## Architecture Overview

### How SteVe Currently Handles OCPP Operations

```
┌─────────────┐         ┌──────────────┐         ┌─────────────────┐
│   Web UI    │────────▶│  Controller  │────────▶│  Service Client │
│  (JSP)      │         │  (Spring)    │         │                 │
└─────────────┘         └──────────────┘         └─────────────────┘
                                                           │
                                                           ▼
                        ┌──────────────────────────────────────────┐
                        │        ChargePointServiceInvoker         │
                        │  (SOAP Invoker / JSON Invoker)          │
                        └──────────────────────────────────────────┘
                                           │
                                           ▼
                        ┌──────────────────────────────────────────┐
                        │         CommunicationTask                │
                        │  - getOcpp12Request()                    │
                        │  - getOcpp15Request()                    │
                        │  - getOcpp16Request()                    │
                        │  - handlers for responses                │
                        └──────────────────────────────────────────┘
                                           │
                                           ▼
                        ┌──────────────────────────────────────────┐
                        │      OCPP JAXB Types (ocpp-jaxb lib)     │
                        │  - ocpp.cp._2015._10.*Request            │
                        │  - ocpp.cp._2015._10.*Response           │
                        └──────────────────────────────────────────┘
                                           │
                                           ▼
                        ┌──────────────────────────────────────────┐
                        │         WebSocket / SOAP Transport       │
                        │         to Charge Point                  │
                        └──────────────────────────────────────────┘
```

### Key Findings from Code Analysis

1. **OCPP Type Library**: Uses `ocpp-jaxb-0.0.9.jar`
   - Contains OCPP 1.2, 1.5, 1.6 types
   - Contains OCPP 2.0.1 types (including certificate management)
   - **MISSING**: Certificate management types for OCPP 1.6 package

2. **Task Pattern**: All operations follow a consistent pattern
   - Extend `CommunicationTask<Params, Response>`
   - Implement version-specific request methods
   - Implement version-specific response handlers

3. **Transport Layer**: Dual support
   - **SOAP** via `ChargePointServiceSoapInvoker`
   - **JSON/WebSocket** via `ChargePointServiceJsonInvoker`

4. **Web Interface**: Spring MVC + JSP
   - Controller handles GET (form) and POST (submit)
   - Parameters validated with Jakarta Validation
   - Results displayed in tasks view

---

## Current SteVe Architecture Analysis

### Existing Task Implementation Example: UpdateFirmware

**File:** `/opt/steve/src/main/java/de/rwth/idsg/steve/ocpp/task/UpdateFirmwareTask.java`

```java
public class UpdateFirmwareTask extends CommunicationTask<UpdateFirmwareParams, String> {
    
    @Override
    public ocpp.cp._2015._10.UpdateFirmwareRequest getOcpp16Request() {
        return new ocpp.cp._2015._10.UpdateFirmwareRequest()
                .withLocation(params.getLocation())
                .withRetrieveDate(params.getRetrieve())
                .withRetries(params.getRetries())
                .withRetryInterval(params.getRetryInterval());
    }
    
    @Override
    public AsyncHandler<ocpp.cp._2015._10.UpdateFirmwareResponse> getOcpp16Handler(String chargeBoxId) {
        return res -> {
            try {
                success(chargeBoxId, "OK");
            } catch (Exception e) {
                failed(chargeBoxId, e);
            }
        };
    }
}
```

### Current OCPP 1.6 Operations Supported

**Since OCPP 1.2:**
- Reset
- ClearCache
- GetDiagnostics
- UpdateFirmware
- UnlockConnector
- ChangeAvailability
- ChangeConfiguration
- RemoteStartTransaction
- RemoteStopTransaction

**Since OCPP 1.5:**
- DataTransfer
- GetConfiguration
- GetLocalListVersion
- SendLocalList
- ReserveNow
- CancelReservation

**Since OCPP 1.6:**
- ClearChargingProfile
- SetChargingProfile
- GetCompositeSchedule
- TriggerMessage

---

## Required Components

### 1. OCPP Message Types (JAXB Classes)

**Challenge:** The `ocpp-jaxb` library has certificate types in OCPP 2.0.1 package (`ocpp._2020._03.*`) but NOT in OCPP 1.6 package (`ocpp.cp._2015._10.*` and `ocpp.cs._2015._10.*`)

**Solution Options:**

**Option A: Extend ocpp-jaxb Library** (Recommended)
- Fork or contribute to https://github.com/steve-community/ocpp-jaxb
- Add certificate management types to OCPP 1.6 packages
- Generate from OCPP 1.6 Security Whitepaper XSD schemas

**Option B: Create Custom Types** (Quicker but less maintainable)
- Create custom Java classes matching the whitepaper spec
- Manually implement JAXB/Jackson annotations

#### Required Message Types for InstallCertificate (5.11 & 5.12)

**Central System → Charge Point (Request):**
```java
package ocpp.cp._2015._10;

public class InstallCertificateRequest extends RequestType {
    private CertificateUseEnumType certificateType;
    private String certificate; // PEM encoded X.509, max 5500 chars
    
    // getters, setters, JAXB annotations
}
```

**Charge Point → Central System (Response):**
```java
package ocpp.cs._2015._10;

public class InstallCertificateResponse extends ResponseType {
    private CertificateStatusEnumType status;
    
    // getters, setters, JAXB annotations
}
```

**Supporting Enums:**
```java
public enum CertificateUseEnumType {
    CentralSystemRootCertificate,
    ManufacturerRootCertificate
}

public enum CertificateStatusEnumType {
    Accepted,
    Rejected,
    Failed
}
```

### 2. Additional Security Whitepaper Messages

To provide complete certificate management, these additional messages should also be implemented:

| Use Case | Message Pair | Section | Description |
|----------|--------------|---------|-------------|
| M05 | InstallCertificate | 5.11, 5.12 | Install CA certificate |
| A02/A03 | SignCertificate | 5.17, 5.18 | Request certificate signing |
| A02/A03 | CertificateSigned | 5.2, 5.3 | Send signed certificate |
| N11 | GetInstalledCertificateIds | 5.9, 5.10 | List installed certificates |
| N12 | DeleteCertificate | 5.5, 5.6 | Remove certificate |
| N13 | ExtendedTriggerMessage | 5.7, 5.8 | Trigger operations |
| Various | SecurityEventNotification | 5.14, 5.15 | Security logging |

---

## Implementation Phases

### Phase 1: Foundation (Estimated: 2-3 weeks)

**Objectives:**
- Set up development environment
- Extend OCPP type definitions
- Implement basic InstallCertificate functionality

**Deliverables:**
1. Extended ocpp-jaxb with security whitepaper types
2. Basic InstallCertificateTask
3. Database schema for certificate metadata
4. Unit tests

### Phase 2: Core Certificate Management (Estimated: 3-4 weeks)

**Objectives:**
- Implement full certificate lifecycle
- Add remaining certificate operations
- Build web UI

**Deliverables:**
1. All certificate management tasks
2. Web UI for certificate operations
3. Certificate validation logic
4. Integration tests

### Phase 3: Security Event Handling (Estimated: 2 weeks)

**Objectives:**
- Implement security event logging
- Add monitoring capabilities

**Deliverables:**
1. SecurityEventNotification handler
2. Security log storage
3. Security event viewer UI

### Phase 4: Testing & Documentation (Estimated: 2 weeks)

**Objectives:**
- Comprehensive testing
- Documentation

**Deliverables:**
1. Full test suite
2. User documentation
3. API documentation
4. Deployment guide

---

## Detailed Implementation Steps

### Step 1: Extend OCPP JAXB Library

#### 1.1 Fork/Clone ocpp-jaxb Repository

```bash
git clone https://github.com/steve-community/ocpp-jaxb.git
cd ocpp-jaxb
```

#### 1.2 Create XSD Schemas

Create new XSD file or extend existing OCPP 1.6 schema with security whitepaper types:

**File:** `src/main/resources/wsdl/ocpp16-security.xsd`

```xml
<?xml version="1.0" encoding="UTF-8"?>
<xs:schema xmlns:xs="http://www.w3.org/2001/XMLSchema"
           xmlns:tns="urn://Ocpp/Cp/2015/10/"
           targetNamespace="urn://Ocpp/Cp/2015/10/"
           elementFormDefault="qualified">

    <!-- InstallCertificate Types -->
    <xs:element name="installCertificateRequest">
        <xs:complexType>
            <xs:sequence>
                <xs:element name="certificateType" type="tns:CertificateUseEnumType"/>
                <xs:element name="certificate" type="tns:CertificateType"/>
            </xs:sequence>
        </xs:complexType>
    </xs:element>

    <xs:element name="installCertificateResponse">
        <xs:complexType>
            <xs:sequence>
                <xs:element name="status" type="tns:InstallCertificateStatusEnumType"/>
            </xs:sequence>
        </xs:complexType>
    </xs:element>

    <!-- Enum Types -->
    <xs:simpleType name="CertificateUseEnumType">
        <xs:restriction base="xs:string">
            <xs:enumeration value="CentralSystemRootCertificate"/>
            <xs:enumeration value="ManufacturerRootCertificate"/>
        </xs:restriction>
    </xs:simpleType>

    <xs:simpleType name="InstallCertificateStatusEnumType">
        <xs:restriction base="xs:string">
            <xs:enumeration value="Accepted"/>
            <xs:enumeration value="Rejected"/>
            <xs:enumeration value="Failed"/>
        </xs:restriction>
    </xs:simpleType>

    <xs:simpleType name="CertificateType">
        <xs:restriction base="xs:string">
            <xs:maxLength value="5500"/>
        </xs:restriction>
    </xs:simpleType>

</xs:schema>
```

#### 1.3 Configure JAXB Generation in pom.xml

```xml
<plugin>
    <groupId>org.codehaus.mojo</groupId>
    <artifactId>jaxb2-maven-plugin</artifactId>
    <executions>
        <execution>
            <id>ocpp16-security</id>
            <goals>
                <goal>xjc</goal>
            </goals>
            <configuration>
                <sources>
                    <source>src/main/resources/wsdl/ocpp16-security.xsd</source>
                </sources>
                <packageName>ocpp.cp._2015._10</packageName>
            </configuration>
        </execution>
    </executions>
</plugin>
```

#### 1.4 Generate and Build

```bash
mvn clean install
```

#### 1.5 Update SteVe's pom.xml

```xml
<dependency>
    <groupId>com.github.steve-community</groupId>
    <artifactId>ocpp-jaxb</artifactId>
    <version>0.0.10-SNAPSHOT</version> <!-- New version with security types -->
</dependency>
```

---

### Step 2: Create Database Schema

#### 2.1 Add Certificate Storage Tables

**File:** `src/main/resources/db/migration/V1_0_9__add_certificate_tables.sql`

```sql
-- Certificate storage for charge points
CREATE TABLE certificate (
    certificate_id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    charge_box_id VARCHAR(255) NOT NULL,
    certificate_type VARCHAR(50) NOT NULL, -- CentralSystemRootCertificate, ManufacturerRootCertificate, ChargePointCertificate
    certificate_data TEXT NOT NULL, -- PEM encoded certificate
    issuer_name_hash VARCHAR(128),
    issuer_key_hash VARCHAR(128),
    serial_number VARCHAR(40),
    valid_from TIMESTAMP NULL,
    valid_to TIMESTAMP NULL,
    installed_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    status VARCHAR(20) DEFAULT 'Active', -- Active, Expired, Revoked
    FOREIGN KEY (charge_box_id) REFERENCES charge_box(charge_box_id) ON DELETE CASCADE,
    INDEX idx_charge_box (charge_box_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE=utf8_unicode_ci;

-- Security event log
CREATE TABLE security_event (
    event_id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    charge_box_id VARCHAR(255) NOT NULL,
    event_type VARCHAR(50) NOT NULL,
    event_timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    tech_info TEXT,
    FOREIGN KEY (charge_box_id) REFERENCES charge_box(charge_box_id) ON DELETE CASCADE,
    INDEX idx_charge_box (charge_box_id),
    INDEX idx_type (event_type),
    INDEX idx_timestamp (event_timestamp)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE=utf8_unicode_ci;

-- Certificate signing requests tracking
CREATE TABLE certificate_signing_request (
    csr_id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    charge_box_id VARCHAR(255) NOT NULL,
    csr_data TEXT NOT NULL, -- PEM encoded CSR
    requested_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    status VARCHAR(20) DEFAULT 'Pending', -- Pending, Signed, Rejected
    signed_certificate_id INT NULL,
    FOREIGN KEY (charge_box_id) REFERENCES charge_box(charge_box_id) ON DELETE CASCADE,
    FOREIGN KEY (signed_certificate_id) REFERENCES certificate(certificate_id) ON DELETE SET NULL,
    INDEX idx_charge_box (charge_box_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COLLATE=utf8_unicode_ci;
```

---

### Step 3: Implement DTO (Data Transfer Objects)

**File:** `src/main/java/de/rwth/idsg/steve/web/dto/ocpp/InstallCertificateParams.java`

```java
package de.rwth.idsg.steve.web.dto.ocpp;

import lombok.Getter;
import lombok.Setter;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Setter
@Getter
public class InstallCertificateParams extends MultipleChargePointSelect {

    @NotNull(message = "Certificate Type is required")
    private CertificateUseEnumType certificateType;

    @NotBlank(message = "Certificate is required")
    @Size(max = 5500, message = "Certificate must not exceed 5500 characters")
    private String certificate;

    public enum CertificateUseEnumType {
        CentralSystemRootCertificate,
        ManufacturerRootCertificate
    }
}
```

---

### Step 4: Implement Communication Task

**File:** `src/main/java/de/rwth/idsg/steve/ocpp/task/InstallCertificateTask.java`

```java
package de.rwth.idsg.steve.ocpp.task;

import de.rwth.idsg.steve.ocpp.CommunicationTask;
import de.rwth.idsg.steve.ocpp.OcppCallback;
import de.rwth.idsg.steve.web.dto.ocpp.InstallCertificateParams;
import jakarta.xml.ws.AsyncHandler;
import lombok.extern.slf4j.Slf4j;
import ocpp.cp._2015._10.InstallCertificateRequest;
import ocpp.cp._2015._10.InstallCertificateResponse;

@Slf4j
public class InstallCertificateTask extends CommunicationTask<InstallCertificateParams, String> {

    public InstallCertificateTask(InstallCertificateParams params) {
        super(params);
    }

    @Override
    public OcppCallback<String> defaultCallback() {
        return new StringOcppCallback();
    }

    @Override
    public InstallCertificateRequest getOcpp12Request() {
        throw new UnsupportedOperationException("InstallCertificate is not supported in OCPP 1.2");
    }

    @Override
    public InstallCertificateRequest getOcpp15Request() {
        throw new UnsupportedOperationException("InstallCertificate is not supported in OCPP 1.5");
    }

    @Override
    public InstallCertificateRequest getOcpp16Request() {
        return new InstallCertificateRequest()
                .withCertificateType(
                    ocpp.cp._2015._10.CertificateUseEnumType.fromValue(
                        params.getCertificateType().name()
                    )
                )
                .withCertificate(params.getCertificate());
    }

    @Override
    public AsyncHandler<InstallCertificateResponse> getOcpp12Handler(String chargeBoxId) {
        return res -> {
            try {
                failed(chargeBoxId, new UnsupportedOperationException("Not supported in OCPP 1.2"));
            } catch (Exception e) {
                log.error("Exception occurred", e);
            }
        };
    }

    @Override
    public AsyncHandler<InstallCertificateResponse> getOcpp15Handler(String chargeBoxId) {
        return res -> {
            try {
                failed(chargeBoxId, new UnsupportedOperationException("Not supported in OCPP 1.5"));
            } catch (Exception e) {
                log.error("Exception occurred", e);
            }
        };
    }

    @Override
    public AsyncHandler<InstallCertificateResponse> getOcpp16Handler(String chargeBoxId) {
        return res -> {
            try {
                InstallCertificateResponse response = res.get().getResponse();
                String status = response.getStatus().value();
                
                log.info("ChargeBox '{}' - InstallCertificate status: {}", chargeBoxId, status);
                success(chargeBoxId, status);
                
            } catch (Exception e) {
                log.error("Exception occurred for chargeBoxId '{}'", chargeBoxId, e);
                failed(chargeBoxId, e);
            }
        };
    }
}
```

---

### Step 5: Update Service Invokers

#### 5.1 Update Interface

**File:** `src/main/java/de/rwth/idsg/steve/ocpp/ChargePointServiceInvoker.java`

```java
public interface ChargePointServiceInvoker {
    // ... existing methods ...
    
    // -------------------------------------------------------------------------
    // OCPP 1.6 Security Whitepaper
    // -------------------------------------------------------------------------
    
    void installCertificate(ChargePointSelect cp, InstallCertificateTask task);
}
```

#### 5.2 Update SOAP Invoker

**File:** `src/main/java/de/rwth/idsg/steve/ocpp/soap/ChargePointServiceSoapInvoker.java`

```java
@Override
public void installCertificate(ChargePointSelect cp, InstallCertificateTask task) {
    switch (cp.getOcppProtocol().getVersion()) {
        case V_12 -> task.failed(cp.getChargeBoxId(), EXCEPTION_V12);
        case V_15 -> task.failed(cp.getChargeBoxId(), EXCEPTION_V15);
        case V_16 -> createV16(cp).installCertificateAsync(
            task.getOcpp16Request(), 
            cp.getChargeBoxId(), 
            task.getOcpp16Handler(cp.getChargeBoxId())
        );
    }
}
```

#### 5.3 Update JSON Invoker

The JSON invoker will automatically handle the new message type through the TypeStore if properly registered.

**File:** `src/main/java/de/rwth/idsg/steve/ocpp/ws/ocpp16/Ocpp16TypeStore.java`

Ensure the new types are in the correct package and will be discovered by Jackson.

---

### Step 6: Create Service Layer

**File:** `src/main/java/de/rwth/idsg/steve/service/CertificateService.java`

```java
package de.rwth.idsg.steve.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.cert.X509Certificate;
import java.security.cert.CertificateFactory;
import java.io.ByteArrayInputStream;

@Slf4j
@Service
@RequiredArgsConstructor
public class CertificateService {
    
    private final CertificateRepository certificateRepository;
    
    /**
     * Validate PEM certificate format and extract metadata
     */
    public CertificateMetadata validateAndParseCertificate(String pemCertificate) 
            throws CertificateException {
        try {
            CertificateFactory cf = CertificateFactory.getInstance("X.509");
            ByteArrayInputStream bis = new ByteArrayInputStream(
                pemCertificate.getBytes(StandardCharsets.UTF_8)
            );
            X509Certificate cert = (X509Certificate) cf.generateCertificate(bis);
            
            return CertificateMetadata.builder()
                .issuerNameHash(calculateHash(cert.getIssuerX500Principal()))
                .issuerKeyHash(calculateHash(cert.getPublicKey().getEncoded()))
                .serialNumber(cert.getSerialNumber().toString(16))
                .validFrom(cert.getNotBefore())
                .validTo(cert.getNotAfter())
                .build();
                
        } catch (Exception e) {
            log.error("Failed to parse certificate", e);
            throw new CertificateException("Invalid certificate format", e);
        }
    }
    
    /**
     * Store certificate in database
     */
    @Transactional
    public void storeCertificate(String chargeBoxId, String certificateType, 
                                 String pemCertificate, CertificateMetadata metadata) {
        certificateRepository.insert(chargeBoxId, certificateType, pemCertificate, metadata);
        log.info("Stored {} certificate for chargeBox '{}'", certificateType, chargeBoxId);
    }
    
    private String calculateHash(byte[] data) {
        // Implement SHA-256 hash
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(data);
            return bytesToHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }
    
    private String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }
}
```

---

### Step 7: Create Web Controller

**File:** `src/main/java/de/rwth/idsg/steve/web/controller/Ocpp16SecurityController.java`

```java
package de.rwth.idsg.steve.web.controller;

import de.rwth.idsg.steve.ocpp.OcppVersion;
import de.rwth.idsg.steve.web.dto.ocpp.InstallCertificateParams;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import jakarta.validation.Valid;

@Controller
@RequestMapping(value = "/manager/operations/v1.6/security")
public class Ocpp16SecurityController extends Ocpp16Controller {

    private static final String INSTALL_CERT_PATH = "/InstallCertificate";
    
    // -------------------------------------------------------------------------
    // GET Methods
    // -------------------------------------------------------------------------
    
    @RequestMapping(value = INSTALL_CERT_PATH, method = RequestMethod.GET)
    public String getInstallCertificate(Model model) {
        setCommonAttributes(model);
        model.addAttribute(PARAMS, new InstallCertificateParams());
        return "op16/security/InstallCertificate";
    }
    
    // -------------------------------------------------------------------------
    // POST Methods
    // -------------------------------------------------------------------------
    
    @RequestMapping(value = INSTALL_CERT_PATH, method = RequestMethod.POST)
    public String postInstallCertificate(
            @Valid @ModelAttribute(PARAMS) InstallCertificateParams params,
            BindingResult result, 
            Model model) {
        
        if (result.hasErrors()) {
            setCommonAttributes(model);
            return "op16/security/InstallCertificate";
        }
        
        return REDIRECT_TASKS_PATH + chargePointServiceClient.installCertificate(params);
    }
}
```

---

### Step 8: Create JSP View (Enhanced with File Upload)

**File:** `src/main/resources/webapp/WEB-INF/views/op16/security/InstallCertificate.jsp`

```jsp
<%@ include file="../../00-header.jsp" %>
<%@ include file="../../00-op-bind-errors.jsp" %>
<script type="text/javascript">
    $(document).ready(function() {
        // Character counter
        $('#certificate').on('input', function() {
            updateCharCount();
            validateCertFormat();
        });
    });
    
    function loadCertificateFile(input) {
        const file = input.files[0];
        if (!file) return;
        
        // Check file size (5500 chars ~ 5.5KB)
        if (file.size > 6000) {
            alert('Certificate file is too large. Maximum size is approximately 5500 characters.');
            input.value = '';
            return;
        }
        
        const reader = new FileReader();
        reader.onload = function(e) {
            const content = e.target.result;
            $('#certificate').val(content);
            updateCharCount();
            validateCertFormat();
        };
        reader.onerror = function(e) {
            alert('Error reading file: ' + e.target.error);
        };
        reader.readAsText(file);
    }
    
    function updateCharCount() {
        const length = $('#certificate').val().length;
        const counter = $('#charCount');
        counter.text(length + ' / 5,500 characters');
        
        if (length > 5500) {
            counter.css('color', 'red').css('font-weight', 'bold');
        } else if (length > 5000) {
            counter.css('color', 'orange').css('font-weight', 'bold');
        } else {
            counter.css('color', 'green').css('font-weight', 'normal');
        }
    }
    
    function validateCertFormat() {
        const cert = $('#certificate').val().trim();
        const status = $('#certStatus');
        
        if (cert.length === 0) {
            status.html('');
            return;
        }
        
        if (cert.includes('-----BEGIN CERTIFICATE-----') && 
            cert.includes('-----END CERTIFICATE-----')) {
            status.html('✅ Valid PEM format detected');
            status.css('color', 'green');
        } else {
            status.html('⚠️ Invalid PEM format. Must include BEGIN and END markers.');
            status.css('color', 'orange');
        }
    }
</script>
<div class="content">
    <div class="left-menu">
        <ul>
            <!-- Standard OCPP 1.6 operations -->
            <li><a href="${ctxPath}/manager/operations/${opVersion}/ChangeAvailability">Change Availability</a></li>
            <li><a href="${ctxPath}/manager/operations/${opVersion}/ChangeConfiguration">Change Configuration</a></li>
            <li><a href="${ctxPath}/manager/operations/${opVersion}/ClearCache">Clear Cache</a></li>
            <li><a href="${ctxPath}/manager/operations/${opVersion}/GetDiagnostics">Get Diagnostics</a></li>
            <li><a href="${ctxPath}/manager/operations/${opVersion}/RemoteStartTransaction">Remote Start Transaction</a></li>
            <li><a href="${ctxPath}/manager/operations/${opVersion}/RemoteStopTransaction">Remote Stop Transaction</a></li>
            <li><a href="${ctxPath}/manager/operations/${opVersion}/Reset">Reset</a></li>
            <li><a href="${ctxPath}/manager/operations/${opVersion}/UnlockConnector">Unlock Connector</a></li>
            <li><a href="${ctxPath}/manager/operations/${opVersion}/UpdateFirmware">Update Firmware</a></li>
            <hr>
            <li><a href="${ctxPath}/manager/operations/${opVersion}/ReserveNow">Reserve Now</a></li>
            <li><a href="${ctxPath}/manager/operations/${opVersion}/CancelReservation">Cancel Reservation</a></li>
            <li><a href="${ctxPath}/manager/operations/${opVersion}/DataTransfer">Data Transfer</a></li>
            <li><a href="${ctxPath}/manager/operations/${opVersion}/GetConfiguration">Get Configuration</a></li>
            <li><a href="${ctxPath}/manager/operations/${opVersion}/GetLocalListVersion">Get Local List Version</a></li>
            <li><a href="${ctxPath}/manager/operations/${opVersion}/SendLocalList">Send Local List</a></li>
            <hr>
            <li><a href="${ctxPath}/manager/operations/${opVersion}/TriggerMessage">Trigger Message</a></li>
            <li><a href="${ctxPath}/manager/operations/${opVersion}/GetCompositeSchedule">Get Composite Schedule</a></li>
            <li><a href="${ctxPath}/manager/operations/${opVersion}/ClearChargingProfile">Clear Charging Profile</a></li>
            <li><a href="${ctxPath}/manager/operations/${opVersion}/SetChargingProfile">Set Charging Profile</a></li>
            <hr>
            <!-- Security Whitepaper operations -->
            <li><a class="highlight" href="${ctxPath}/manager/operations/${opVersion}/security/InstallCertificate">🔒 Install Certificate</a></li>
            <li><a href="${ctxPath}/manager/operations/${opVersion}/security/GetInstalledCertificateIds">Get Installed Certificates</a></li>
            <li><a href="${ctxPath}/manager/operations/${opVersion}/security/DeleteCertificate">Delete Certificate</a></li>
        </ul>
    </div>
    <div class="op16-content">
        <section><span>Install Certificate (OCPP 1.6 Security Whitepaper - Use Case M05)</span></section>
        <form:form action="${ctxPath}/manager/operations/${opVersion}/security/InstallCertificate" 
                   modelAttribute="params" enctype="multipart/form-data">
            
            <section><span>Charge Points with OCPP ${opVersion}</span></section>
            <%@ include file="../../00-cp-multiple.jsp" %>
            
            <section><span>Certificate Configuration</span></section>
            <table class="userInput">
                <tr>
                    <td>Certificate Type:</td>
                    <td>
                        <form:select path="certificateType">
                            <form:option value="CentralSystemRootCertificate" label="Central System Root Certificate"/>
                            <form:option value="ManufacturerRootCertificate" label="Manufacturer Root Certificate"/>
                        </form:select>
                        <br/>
                        <span class="help-text">Select the type of root certificate to install</span>
                    </td>
                </tr>
                <tr>
                    <td>Upload Certificate File:</td>
                    <td>
                        <input type="file" id="certFile" name="certFile" 
                               accept=".pem,.crt,.cer,.cert" 
                               onchange="loadCertificateFile(this)"/>
                        <br/>
                        <span class="help-text">Supported formats: .pem, .crt, .cer (PEM encoded X.509)</span>
                    </td>
                </tr>
                <tr>
                    <td colspan="2" style="text-align: center; padding: 10px 0;">
                        <strong>- OR -</strong>
                    </td>
                </tr>
                <tr>
                    <td>Paste Certificate (PEM):</td>
                    <td>
                        <form:textarea path="certificate" id="certificate" 
                                      rows="15" cols="60" maxlength="5500"
                                      placeholder="-----BEGIN CERTIFICATE-----&#10;...&#10;-----END CERTIFICATE-----"/>
                        <br/>
                        <span id="charCount" class="help-text">0 / 5,500 characters</span>
                        <span id="certStatus" style="margin-left: 10px;"></span>
                    </td>
                </tr>
                <tr>
                    <td></td>
                    <td>
                        <div class="info-box" style="background: #f0f8ff; border-left: 4px solid #2196F3; padding: 10px; margin: 10px 0;">
                            <strong>ℹ️ Certificate Requirements:</strong>
                            <ul style="margin: 5px 0; padding-left: 20px;">
                                <li>Must be PEM encoded X.509 certificate</li>
                                <li>Maximum 5,500 characters</li>
                                <li>Root CA certificates only (not end-entity certificates)</li>
                                <li>Must include BEGIN and END certificate markers</li>
                            </ul>
                        </div>
                    </td>
                </tr>
                <tr>
                    <td></td>
                    <td>
                        <div class="submit-button">
                            <input type="submit" value="Install Certificate"/>
                        </div>
                    </td>
                </tr>
            </table>
        </form:form>
    </div>
</div>
<%@ include file="../../00-footer.jsp" %>
```

---

### Step 9: Update Service Client

**File:** `src/main/java/de/rwth/idsg/steve/service/ChargePointServiceClient.java`

```java
public int installCertificate(InstallCertificateParams params) {
    InstallCertificateTask task = new InstallCertificateTask(params);
    
    BackgroundService.with(executorService)
        .forEach(params.getChargePointSelectList())
        .execute(cp -> {
            if (cp.getOcppProtocol().getTransport() == OcppTransport.JSON) {
                jsonInvoker.runPipeline(cp, task);
            } else {
                soapInvoker.installCertificate(cp, task);
            }
        });
    
    return addTask(task);
}
```

---

## Database Schema Changes

### Migration Files

Create Flyway migration files in sequence:

1. **V1_0_9__add_certificate_tables.sql** - Certificate storage tables
2. **V1_1_0__add_security_event_tables.sql** - Security event logging
3. **V1_1_1__add_csr_tracking.sql** - Certificate Signing Request tracking

### Repository Layer

**File:** `src/main/java/de/rwth/idsg/steve/repository/CertificateRepository.java`

```java
package de.rwth.idsg.steve.repository;

import de.rwth.idsg.steve.repository.dto.Certificate;
import java.util.List;

public interface CertificateRepository {
    
    List<Certificate> getInstalledCertificates(String chargeBoxId);
    
    void insertCertificate(Certificate certificate);
    
    void deleteCertificate(int certificateId);
    
    Certificate getCertificateById(int certificateId);
    
    List<Certificate> getExpiringSoonCertificates(int daysThreshold);
}
```

---

## Testing Strategy

### Unit Tests

**File:** `src/test/java/de/rwth/idsg/steve/ocpp/task/InstallCertificateTaskTest.java`

```java
@ExtendWith(MockitoExtension.class)
class InstallCertificateTaskTest {

    @Test
    void testOcpp16Request() {
        InstallCertificateParams params = new InstallCertificateParams();
        params.setCertificateType(CertificateUseEnumType.CentralSystemRootCertificate);
        params.setCertificate("-----BEGIN CERTIFICATE-----\n...\n-----END CERTIFICATE-----");
        
        InstallCertificateTask task = new InstallCertificateTask(params);
        InstallCertificateRequest request = task.getOcpp16Request();
        
        assertNotNull(request);
        assertEquals("CentralSystemRootCertificate", request.getCertificateType().value());
        assertTrue(request.getCertificate().startsWith("-----BEGIN CERTIFICATE-----"));
    }
    
    @Test
    void testOcpp15NotSupported() {
        InstallCertificateParams params = new InstallCertificateParams();
        InstallCertificateTask task = new InstallCertificateTask(params);
        
        assertThrows(UnsupportedOperationException.class, () -> {
            task.getOcpp15Request();
        });
    }
}
```

### Integration Tests

1. Test WebSocket message serialization/deserialization
2. Test SOAP message handling
3. Test database operations
4. Test end-to-end flow with mock charge point

### Manual Testing

1. Set up test charge point simulator
2. Test InstallCertificate operation
3. Verify certificate storage in database
4. Test error scenarios (invalid certificate, etc.)

---

## Estimated Effort

### Development Timeline

| Phase | Tasks | Estimated Time | Dependencies |
|-------|-------|----------------|--------------|
| **Phase 1: Foundation** | | | |
| 1.1 | Extend ocpp-jaxb library | 3-5 days | XSD schema knowledge |
| 1.2 | Database schema design | 2 days | - |
| 1.3 | Basic InstallCertificate task | 3 days | ocpp-jaxb extended |
| 1.4 | Unit tests | 2 days | Task implementation |
| **Phase 2: Core Implementation** | | | |
| 2.1 | Remaining certificate tasks | 5-7 days | Phase 1 complete |
| 2.2 | Service layer | 3 days | Database schema |
| 2.3 | Repository layer | 2 days | Database schema |
| 2.4 | Web controllers | 3 days | Service layer |
| 2.5 | JSP views with file upload | 4 days | Controllers |
| **Phase 3: Security Events** | | | |
| 3.1 | SecurityEventNotification | 3 days | Phase 2 complete |
| 3.2 | Event storage & viewer | 2 days | Event notification |
| **Phase 4: Testing & Polish** | | | |
| 4.1 | Integration tests | 3 days | Phase 3 complete |
| 4.2 | Documentation | 3 days | - |
| 4.3 | Bug fixes & refinement | 3 days | Testing |

**Total Estimated Time: 8-10 weeks** (for a single developer)

### Skill Requirements

- **Java Development**: Advanced (Spring, JAXB, Jackson)
- **OCPP Protocol**: Intermediate knowledge
- **X.509 Certificates**: Good understanding of PKI
- **Database**: SQL, Flyway migrations
- **Web Development**: Spring MVC, JSP
- **Testing**: JUnit, Mockito

---

## Code Examples

### Complete Minimal Implementation

Here's what a minimal working implementation would look like:

#### 1. The Task (Core Logic)

```java
public class InstallCertificateTask extends CommunicationTask<InstallCertificateParams, String> {
    
    public InstallCertificateTask(InstallCertificateParams params) {
        super(params);
    }

    @Override
    public OcppCallback<String> defaultCallback() {
        return new StringOcppCallback();
    }

    @Override
    public InstallCertificateRequest getOcpp16Request() {
        return new InstallCertificateRequest()
                .withCertificateType(
                    ocpp.cp._2015._10.CertificateUseEnumType.fromValue(
                        params.getCertificateType().name()
                    )
                )
                .withCertificate(params.getCertificate());
    }

    @Override
    public AsyncHandler<InstallCertificateResponse> getOcpp16Handler(String chargeBoxId) {
        return res -> {
            try {
                InstallCertificateResponse response = res.get().getResponse();
                success(chargeBoxId, response.getStatus().value());
            } catch (Exception e) {
                failed(chargeBoxId, e);
            }
        };
    }
    
    // Throw UnsupportedOperationException for OCPP 1.2/1.5
}
```

#### 2. The Controller (Web Interface)

```java
@Controller
@RequestMapping("/manager/operations/v1.6/security")
public class Ocpp16SecurityController extends Ocpp16Controller {
    
    @RequestMapping(value = "/InstallCertificate", method = RequestMethod.POST)
    public String postInstallCertificate(
            @Valid @ModelAttribute("params") InstallCertificateParams params,
            BindingResult result, Model model) {
        
        if (result.hasErrors()) {
            setCommonAttributes(model);
            return "op16/security/InstallCertificate";
        }
        
        int taskId = chargePointServiceClient.installCertificate(params);
        return "redirect:/manager/operations/tasks/" + taskId;
    }
}
```

#### 3. The Service Method

```java
public class ChargePointServiceClient {
    
    public int installCertificate(InstallCertificateParams params) {
        InstallCertificateTask task = new InstallCertificateTask(params);
        
        BackgroundService.with(executorService)
            .forEach(params.getChargePointSelectList())
            .execute(cp -> {
                if (cp.getOcppProtocol().getTransport() == OcppTransport.JSON) {
                    jsonInvoker.runPipeline(cp, task);
                } else {
                    soapInvoker.installCertificate(cp, task);
                }
            });
        
        return addTask(task);
    }
}
```

---

## Risks & Challenges

### Technical Challenges

1. **OCPP JAXB Library Extension**
   - **Risk**: Breaking existing functionality
   - **Mitigation**: Extensive testing, version bumping

2. **Certificate Validation**
   - **Risk**: Complex X.509 certificate parsing
   - **Mitigation**: Use proven libraries (Bouncy Castle)

3. **Backward Compatibility**
   - **Risk**: Breaking OCPP 1.2/1.5 functionality
   - **Mitigation**: Proper version checks, throw appropriate exceptions

### Operational Challenges

1. **Database Migration**
   - **Risk**: Data loss during production migration
   - **Mitigation**: Backup before migration, test on staging

2. **Certificate Management Complexity**
   - **Risk**: Users may not understand PKI concepts
   - **Mitigation**: Comprehensive documentation, validation helpers

---

## Success Criteria

### Functional Requirements

✅ InstallCertificate operation works for OCPP 1.6-J charge points  
✅ Certificates are stored and retrievable from database  
✅ Web UI allows certificate upload and management  
✅ Both JSON/WebSocket and SOAP transports supported  
✅ Proper error handling and validation  

### Non-Functional Requirements

✅ No regression in existing OCPP 1.2/1.5/1.6 operations  
✅ Unit test coverage > 80%  
✅ Integration tests pass  
✅ Documentation complete  
✅ Performance: No significant degradation  

---

## Next Steps

### Immediate Actions

1. **Decision Point**: Fork ocpp-jaxb or create custom types?
   - **Recommendation**: Fork and extend ocpp-jaxb (more maintainable)

2. **Development Environment Setup**
   - Clone ocpp-jaxb repository
   - Set up local SteVe development environment
   - Create feature branch

3. **Prototype Development**
   - Start with Phase 1: InstallCertificate only
   - Get basic functionality working
   - Validate approach before full implementation

### Long-term Considerations

1. **Community Contribution**
   - Consider contributing back to steve-community/steve
   - Coordinate with maintainers (GitHub issue #100)

2. **OCPP 2.0.1 Migration Path**
   - This implementation aligns with OCPP 2.0.1
   - Easier migration path in the future

3. **Production Deployment**
   - Staged rollout recommended
   - Test thoroughly in non-production environment
   - Have rollback plan

---

## Conclusion

**Feasibility: ✅ YES** - Implementing InstallCertificate and related OCPP 1.6 Security Whitepaper features in SteVe is feasible and follows established patterns.

**Complexity: ⚠️ MODERATE TO HIGH** - Requires good understanding of:
- OCPP protocol and message flow
- Java/Spring development
- Certificate management and PKI
- SteVe's architecture

**Effort: 8-10 weeks for full implementation** (single developer)

**Quick Win: 2-3 weeks for InstallCertificate only** (Phase 1)

**Recommendation**: 
- Start with Phase 1 (InstallCertificate only) as proof of concept
- Validate approach and get feedback
- Expand to full security whitepaper implementation
- Consider contributing to official SteVe repository

---

## References

- [OCPP 1.6 Security Whitepaper Edition 3](https://openchargealliance.org/protocols/ocpp-16/)
- [SteVe GitHub Repository](https://github.com/steve-community/steve)
- [OCPP-JAXB Library](https://github.com/steve-community/ocpp-jaxb)
- [GitHub Issue #100 - OCPP 1.6 Security Support](https://github.com/steve-community/steve/issues/100)

---

**Document Author**: AI Assistant  
**Review Status**: Draft  
**Last Updated**: November 20, 2025

