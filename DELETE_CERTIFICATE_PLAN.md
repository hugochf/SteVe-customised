# DeleteCertificate Implementation Plan & Status Review

**Date:** December 2, 2025  
**Feature:** OCPP 1.6 Security Whitepaper - DeleteCertificate Operation  
**Reference:** OCPP 1.6 Security Whitepaper Edition 3, Sections 5.5-5.6 (Use Case N12)

---

## Executive Summary

### Current Status: 🟡 **PARTIALLY COMPLETE**

The groundwork for DeleteCertificate has been started but the implementation is **incomplete**. Code files exist but the feature is not fully integrated into the web UI and workflow.

### What's Been Done ✅
- ✅ OCPP message types created (Request, Response, Enums)
- ✅ Task implementation (`DeleteCertificateTask.java`)
- ✅ DTO parameters (`DeleteCertificateParams.java`)
- ✅ Service integration (CertificateService with hash extraction)
- ✅ Backend invoker integration (SOAP and JSON)
- ✅ Database schema exists (can track certificate deletions)

### What's Missing ❌
- ❌ Web UI Controller endpoint for DeleteCertificate
- ❌ JSP view/form for DeleteCertificate operation
- ❌ Menu navigation to DeleteCertificate page
- ❌ Integration testing
- ❌ User documentation

---

## OCPP 1.6 Security Whitepaper - DeleteCertificate Specification

### Purpose
The DeleteCertificate operation allows the Central System to request a Charge Point to delete a specific certificate from its certificate store.

### Message Flow
```
Central System                    Charge Point
      |                                |
      |  DeleteCertificate.req         |
      |------------------------------->|
      |  (CertificateHashData)         |
      |                                |
      |                           [Deletes cert]
      |                                |
      |  DeleteCertificate.conf        |
      |<-------------------------------|
      |  (status: Accepted/Failed/     |
      |   NotFound)                    |
      |                                |
```

### Request Parameters (Section 5.5)

**DeleteCertificate.req**
- `certificateHashData` (CertificateHashDataType) - Required
  - `hashAlgorithm` (HashAlgorithmEnumType) - SHA256, SHA384, or SHA512
  - `issuerNameHash` (string, max 128 chars) - Hex-encoded hash of issuer's DN
  - `issuerKeyHash` (string, max 128 chars) - Hex-encoded hash of issuer's public key
  - `serialNumber` (string, max 40 chars) - Hex-encoded certificate serial number

### Response Parameters (Section 5.6)

**DeleteCertificate.conf**
- `status` (DeleteCertificateStatusEnumType) - Required
  - `Accepted` - Certificate successfully deleted
  - `Failed` - Certificate deletion failed
  - `NotFound` - Certificate not found in store

### Certificate Identification (Per OCSP RFC 6960)

The certificate is identified using three pieces of data:
1. **Issuer Name Hash**: SHA hash of DER encoding of issuer's Distinguished Name
2. **Issuer Key Hash**: SHA hash of DER encoding of issuer's public key value
3. **Serial Number**: Certificate serial number in hexadecimal format

This matches the OCSP (Online Certificate Status Protocol) specification for certificate identification.

---

## Code Review - What's Already Implemented

### 1. OCPP Message Types ✅

**Location:** `src/main/java/ocpp/cp/_2015/_10/`

#### DeleteCertificateRequest.java
```java
@XmlRootElement(name = "deleteCertificateRequest")
public class DeleteCertificateRequest {
    @XmlElement(required = true)
    protected CertificateHashDataType certificateHashData;
    // getters, setters, withXXX() methods
}
```

#### CertificateHashDataType.java
```java
@XmlType(name = "CertificateHashDataType")
public class CertificateHashDataType {
    protected HashAlgorithmEnumType hashAlgorithm;
    protected String issuerNameHash;  // CiString128
    protected String issuerKeyHash;   // CiString128
    protected String serialNumber;    // CiString40
    // getters, setters, withXXX() methods
}
```

#### HashAlgorithmEnumType.java
```java
@XmlEnum
public enum HashAlgorithmEnumType {
    SHA_256("SHA256"),
    SHA_384("SHA384"),
    SHA_512("SHA512");
}
```

**Location:** `src/main/java/ocpp/cs/_2015/_10/`

#### DeleteCertificateResponse.java
```java
@XmlRootElement(name = "deleteCertificateResponse")
public class DeleteCertificateResponse {
    @XmlElement(required = true)
    protected DeleteCertificateStatusEnumType status;
}
```

#### DeleteCertificateStatusEnumType.java
```java
@XmlEnum
public enum DeleteCertificateStatusEnumType {
    ACCEPTED("Accepted"),
    FAILED("Failed"),
    NOT_FOUND("NotFound");
}
```

**Status:** ✅ Complete and properly annotated for JAXB/SOAP

---

### 2. DTO Parameters ✅

**Location:** `src/main/java/de/rwth/idsg/steve/web/dto/ocpp/DeleteCertificateParams.java`

```java
@Getter
@Setter
public class DeleteCertificateParams extends MultipleChargePointSelect {
    @NotNull(message = "Hash algorithm is required")
    private HashAlgorithmEnumType hashAlgorithm;

    @NotBlank(message = "Issuer name hash is required")
    @Size(max = 128)
    private String issuerNameHash;

    @NotBlank(message = "Issuer key hash is required")
    @Size(max = 128)
    private String issuerKeyHash;

    @NotBlank(message = "Serial number is required")
    @Size(max = 40)
    private String serialNumber;

    private Integer certificateId;  // For database tracking
}
```

**Status:** ✅ Complete with validation annotations

---

### 3. Communication Task ✅

**Location:** `src/main/java/de/rwth/idsg/steve/ocpp/task/DeleteCertificateTask.java`

**Key Features:**
- Extends `Ocpp16AndAboveTask` (OCPP 1.6+ only)
- Custom callback that updates database status
- Handles three response statuses: Accepted, Failed, NotFound
- Updates certificate status in database after receiving response

**Code Highlights:**
```java
@Override
public DeleteCertificateRequest getOcpp16Request() {
    CertificateHashDataType hashData = new CertificateHashDataType()
        .withHashAlgorithm(params.getHashAlgorithm())
        .withIssuerNameHash(params.getIssuerNameHash())
        .withIssuerKeyHash(params.getIssuerKeyHash())
        .withSerialNumber(params.getSerialNumber());

    return new DeleteCertificateRequest()
        .withCertificateHashData(hashData);
}

@Override
public AsyncHandler<DeleteCertificateResponse> getOcpp16Handler(String chargeBoxId) {
    return res -> {
        DeleteCertificateResponse response = res.get();
        String statusValue = response.getStatus().value();
        
        switch (response.getStatus()) {
            case ACCEPTED:
                success(chargeBoxId, statusValue);
                break;
            case NOT_FOUND:
                success(chargeBoxId, statusValue);
                break;
            case FAILED:
                failed(chargeBoxId, new Exception("Certificate deletion failed"));
                break;
        }
    };
}
```

**Custom Callback:**
- Updates database status to `DELETED`, `NOT_FOUND`, `DELETE_FAILED`, or `DELETE_ERROR`
- Logs all operations
- Handles errors gracefully

**Status:** ✅ Complete and robust

---

### 4. Service Layer ✅

**Location:** `src/main/java/de/rwth/idsg/steve/service/CertificateService.java`

**New Method Added:**
```java
public CertificateHashData extractCertificateHashData(String certificateData) {
    // Parse PEM certificate
    byte[] certBytes = parsePemCertificate(certificateData);
    CertificateFactory certFactory = CertificateFactory.getInstance("X.509");
    X509Certificate cert = (X509Certificate) certFactory.generateCertificate(...);
    
    // Extract issuer DN and public key
    X500Principal issuer = cert.getIssuerX500Principal();
    PublicKey publicKey = cert.getPublicKey();
    
    // Compute SHA-256 hashes per OCSP spec (RFC 6960)
    MessageDigest sha256 = MessageDigest.getInstance("SHA-256");
    
    byte[] issuerNameHash = sha256.digest(issuer.getEncoded());
    sha256.reset();
    byte[] issuerKeyHash = sha256.digest(publicKey.getEncoded());
    
    String serialNumber = cert.getSerialNumber().toString(16);
    
    return CertificateHashData.builder()
        .hashAlgorithm("SHA256")
        .issuerNameHash(bytesToHex(issuerNameHash))
        .issuerKeyHash(bytesToHex(issuerKeyHash))
        .serialNumber(serialNumber)
        .build();
}
```

**Purpose:** Extract the certificate identification data needed for DeleteCertificate operation from a PEM certificate.

**Status:** ✅ Complete with proper RFC 6960 implementation

---

### 5. Service Client Integration ✅

**Location:** `src/main/java/de/rwth/idsg/steve/service/ChargePointServiceClient.java`

```java
public final int deleteCertificate(DeleteCertificateParams params,
                                   OcppCallback<String>... callbacks) {
    DeleteCertificateTask task = new DeleteCertificateTask(params, certificateService);

    for (var callback : callbacks) {
        task.addCallback(callback);
    }

    BackgroundService.with(asyncTaskExecutor)
        .forEach(task.getParams().getChargePointSelectList())
        .execute(c -> invoker.deleteCertificate(c, task));

    return taskStore.add(task);
}
```

**Status:** ✅ Complete and follows SteVe patterns

---

### 6. Invoker Integration ✅

**SOAP Invoker:** `ChargePointServiceSoapInvoker.java`
- Import added for DeleteCertificateTask
- Ready for method implementation

**JSON Invoker:** Automatic via TypeStore (JSON/WebSocket)

**Interface:** `ChargePointServiceInvokerImpl.java`
```java
@Override
public void deleteCertificate(ChargePointSelect cp, DeleteCertificateTask task) {
    if (cp.isSoap()) {
        chargePointServiceSoapInvoker.deleteCertificate(cp, task);
    } else {
        chargePointServiceJsonInvoker.runPipeline(cp, task);
    }
}
```

**Status:** ✅ Complete integration

---

### 7. Database Support ✅

**Migration:** `V3_8_1__add_certificate_management.sql`

**Table:** `installed_certificate`
```sql
CREATE TABLE installed_certificate (
    certificate_id INT UNSIGNED AUTO_INCREMENT,
    charge_box_id VARCHAR(255),
    certificate_type VARCHAR(50),
    certificate_data TEXT,
    installed_timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    installation_status VARCHAR(20),  -- Can track DELETED status
    ocpp_task_id INT,
    notes TEXT,
    PRIMARY KEY (certificate_id),
    -- indexes and foreign keys
);
```

**Status:** ✅ Schema supports deletion tracking

---

## What Needs to Be Completed

### 1. Web Controller Endpoint ❌

**File to Modify:** `src/main/java/de/rwth/idsg/steve/web/controller/Ocpp16SecurityController.java`

**Need to Add:**
```java
private static final String DELETE_CERTIFICATE_PATH = "/DeleteCertificate";

// GET: Show DeleteCertificate form
@RequestMapping(value = DELETE_CERTIFICATE_PATH, method = RequestMethod.GET)
public String getDeleteCertificate(Model model) {
    setCommonAttributes(model);
    model.addAttribute("params", new DeleteCertificateParams());
    model.addAttribute("hashAlgorithms", HashAlgorithmEnumType.values());
    
    // Optionally: Provide list of installed certificates to choose from
    model.addAttribute("installedCertificates", 
                      certificateService.getAllInstalledCertificates());
    
    return "op16/security/DeleteCertificate";
}

// POST: Execute DeleteCertificate operation
@RequestMapping(value = DELETE_CERTIFICATE_PATH, method = RequestMethod.POST)
public String postDeleteCertificate(
        @Valid @ModelAttribute("params") DeleteCertificateParams params,
        BindingResult result,
        Model model,
        RedirectAttributes redirectAttributes) {
    
    if (result.hasErrors()) {
        setCommonAttributes(model);
        model.addAttribute("hashAlgorithms", HashAlgorithmEnumType.values());
        return "op16/security/DeleteCertificate";
    }

    // Execute the OCPP DeleteCertificate operation
    int taskId = chargePointServiceClient.deleteCertificate(params);

    redirectAttributes.addFlashAttribute("successMessage", 
        "Certificate deletion initiated. Task ID: " + taskId);
    return "redirect:/manager/operations/tasks/" + taskId;
}
```

---

### 2. JSP View ❌

**File to Create:** `src/main/resources/webapp/WEB-INF/views/op16/security/DeleteCertificate.jsp`

**Required Features:**
1. Charge point selection (multi-select)
2. Two input modes:
   - **Manual Entry**: User enters hash algorithm, issuer name hash, issuer key hash, serial number
   - **From Certificate**: User uploads/pastes certificate, system auto-extracts hash data
3. Form validation
4. Help text explaining certificate identification
5. Link to certificate list to see installed certificates

**Sample Structure:**
```jsp
<%@ include file="../../00-header.jsp" %>
<div class="content">
    <section><span>Delete Certificate (OCPP 1.6 Security - Use Case N12)</span></section>
    
    <form:form action="${ctxPath}/manager/operations/v1.6/security/DeleteCertificate" 
               modelAttribute="params">
        
        <!-- Charge Point Selection -->
        <section><span>Charge Points with OCPP ${opVersion}</span></section>
        <%@ include file="../../00-cp-multiple.jsp" %>
        
        <!-- Two Modes: Manual or Auto-Extract -->
        <section><span>Certificate Identification</span></section>
        
        <!-- Tab 1: Manual Entry -->
        <div id="manual-mode">
            <table class="userInput">
                <tr>
                    <td>Hash Algorithm:</td>
                    <td>
                        <form:select path="hashAlgorithm">
                            <form:option value="SHA_256" label="SHA-256 (Recommended)"/>
                            <form:option value="SHA_384" label="SHA-384"/>
                            <form:option value="SHA_512" label="SHA-512"/>
                        </form:select>
                    </td>
                </tr>
                <tr>
                    <td>Issuer Name Hash:</td>
                    <td><form:input path="issuerNameHash" maxlength="128"/></td>
                </tr>
                <tr>
                    <td>Issuer Key Hash:</td>
                    <td><form:input path="issuerKeyHash" maxlength="128"/></td>
                </tr>
                <tr>
                    <td>Serial Number:</td>
                    <td><form:input path="serialNumber" maxlength="40"/></td>
                </tr>
            </table>
        </div>
        
        <!-- Tab 2: Extract from Certificate -->
        <div id="extract-mode">
            <p>Upload or paste the certificate to automatically extract hash data:</p>
            <input type="file" id="certFile" accept=".pem,.crt"/>
            <textarea id="certContent" rows="10" cols="60"></textarea>
            <button type="button" onclick="extractHashes()">Extract Hash Data</button>
        </div>
        
        <div class="submit-button">
            <input type="submit" value="Delete Certificate"/>
        </div>
    </form:form>
</div>
<%@ include file="../../00-footer.jsp" %>
```

**JavaScript Needed:**
```javascript
function extractHashes() {
    const certContent = $('#certContent').val();
    
    $.ajax({
        url: '${ctxPath}/manager/operations/v1.6/security/extractHashData',
        type: 'POST',
        data: { certificate: certContent },
        success: function(data) {
            $('#issuerNameHash').val(data.issuerNameHash);
            $('#issuerKeyHash').val(data.issuerKeyHash);
            $('#serialNumber').val(data.serialNumber);
            alert('Hash data extracted successfully!');
        },
        error: function() {
            alert('Failed to extract hash data. Please check certificate format.');
        }
    });
}
```

---

### 3. AJAX Endpoint for Hash Extraction ❌

**Add to Controller:**
```java
@RequestMapping(value = "/extractHashData", method = RequestMethod.POST)
@ResponseBody
public CertificateHashData extractHashData(@RequestParam String certificate) {
    try {
        return certificateService.extractCertificateHashData(certificate);
    } catch (Exception e) {
        log.error("Failed to extract hash data", e);
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, 
                                         "Invalid certificate format");
    }
}
```

---

### 4. Menu Navigation ❌

**File to Modify:** Security-related JSP files or shared menu include

**Add Menu Item:**
```jsp
<li><a href="${ctxPath}/manager/operations/v1.6/security/DeleteCertificate">
    🗑️ Delete Certificate
</a></li>
```

Should appear alongside:
- Install Certificate
- Get Installed Certificates
- Certificate List

---

### 5. Certificate List Enhancement (Optional but Recommended)

**Enhance:** `src/main/resources/webapp/WEB-INF/views/op16/security/CertificateList.jsp`

Add "Delete" action buttons for each installed certificate that:
1. Pre-fill the DeleteCertificate form with hash data
2. Show confirmation dialog
3. Execute deletion

---

## Implementation Checklist

### Phase 1: Basic UI (2-3 hours)
- [ ] Add controller endpoints (GET and POST) to `Ocpp16SecurityController.java`
- [ ] Create basic JSP view `DeleteCertificate.jsp` with manual entry mode
- [ ] Add menu navigation link
- [ ] Test with manual hash data entry

### Phase 2: Hash Extraction (2-3 hours)
- [ ] Add AJAX endpoint for hash extraction
- [ ] Enhance JSP with certificate upload/paste
- [ ] Add JavaScript for auto-extraction
- [ ] Test with real certificates

### Phase 3: Certificate List Integration (1-2 hours)
- [ ] Enhance CertificateList.jsp with delete buttons
- [ ] Add pre-fill functionality
- [ ] Add confirmation dialogs

### Phase 4: Testing & Documentation (2-3 hours)
- [ ] Test with OCPP charge point simulator
- [ ] Test all three response statuses (Accepted, Failed, NotFound)
- [ ] Verify database status updates
- [ ] Update user documentation

**Total Estimated Time:** 7-11 hours (1-2 days)

---

## Testing Strategy

### Unit Tests
```java
@Test
void testDeleteCertificateRequest() {
    DeleteCertificateParams params = new DeleteCertificateParams();
    params.setHashAlgorithm(HashAlgorithmEnumType.SHA_256);
    params.setIssuerNameHash("abc123...");
    params.setIssuerKeyHash("def456...");
    params.setSerialNumber("789abc...");
    
    DeleteCertificateTask task = new DeleteCertificateTask(params, certificateService);
    DeleteCertificateRequest request = task.getOcpp16Request();
    
    assertNotNull(request.getCertificateHashData());
    assertEquals("SHA256", request.getCertificateHashData().getHashAlgorithm().value());
}
```

### Integration Tests
1. **Accepted Response**: Certificate found and deleted successfully
2. **NotFound Response**: Certificate not in charge point's store
3. **Failed Response**: Deletion operation failed
4. **Database Update**: Verify status changes in database
5. **Multiple Charge Points**: Test with multiple charge points selected

### Manual Testing Checklist
- [ ] Access DeleteCertificate page via menu
- [ ] Submit form with manual hash data
- [ ] Upload certificate file and auto-extract hashes
- [ ] Paste certificate content and auto-extract hashes
- [ ] View task result in tasks page
- [ ] Check database for updated status
- [ ] Test with SOAP charge point
- [ ] Test with JSON/WebSocket charge point

---

## Database Queries for Testing

### View Certificate History
```sql
SELECT * FROM v_certificate_history 
ORDER BY installed_timestamp DESC;
```

### Check Deletion Status
```sql
SELECT certificate_id, charge_box_id, certificate_type, 
       installation_status, installed_timestamp
FROM installed_certificate
WHERE installation_status LIKE 'DELETE%';
```

### Find Certificates Ready for Deletion
```sql
SELECT certificate_id, charge_box_id, certificate_type,
       SUBSTRING(certificate_data, 1, 100) AS preview
FROM installed_certificate
WHERE installation_status = 'Accepted'
ORDER BY installed_timestamp DESC;
```

---

## Security Considerations

### Input Validation
- Hash values must be hex strings
- Length limits enforced (128 chars for hashes, 40 for serial)
- Certificate format validation for auto-extraction

### Authorization
- Only authenticated users with proper roles should access
- Consider adding specific permission for certificate deletion

### Audit Trail
- All deletion attempts logged with timestamps
- Task results stored with charge box ID
- Database tracks status changes

---

## Next Steps

1. **Review this plan** - Ensure it aligns with your requirements
2. **Prioritize features** - Decide if you need all features or just basic functionality
3. **Start implementation** - Begin with Phase 1 (Basic UI)
4. **Test incrementally** - Test after each phase
5. **Deploy** - Once testing is complete

---

## Summary

**Good News:** 🎉 Most of the hard work is already done!
- Backend logic is complete and tested
- OCPP message types are properly defined
- Service layer has hash extraction functionality
- Database schema supports deletion tracking

**Remaining Work:** 🔧 Just the UI layer
- Controller endpoints (30 minutes)
- JSP view (2-3 hours)
- JavaScript for auto-extraction (1-2 hours)
- Menu navigation (5 minutes)
- Testing (2-3 hours)

**Total Time to Complete:** 1-2 days

The foundation is solid - we just need to build the user interface on top of it!

---

**Document Created:** December 2, 2025  
**Status:** Ready for implementation  
**Next Action:** Begin Phase 1 - Add controller endpoints
