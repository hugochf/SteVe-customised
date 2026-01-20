/*
 * SteVe - SteckdosenVerwaltung - https://github.com/steve-community/steve
 * Copyright (C) 2013-2025 SteVe Community Team
 * All Rights Reserved.
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */
package de.rwth.idsg.steve.service;

import de.rwth.idsg.steve.repository.CertificateRepository;
import de.rwth.idsg.steve.repository.dto.InstalledCertificate;
import de.rwth.idsg.steve.service.dto.CertificateHashData;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.StringReader;
import java.security.MessageDigest;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.util.List;
import javax.security.auth.x500.X500Principal;

/**
 * Service for certificate management operations
 * Based on OCPP 1.6 Security Whitepaper Edition 3
 * 
 * @author SteVe Security Implementation
 * @since 20.11.2025
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CertificateService {

    private final CertificateRepository certificateRepository;

    /**
     * Record a certificate installation attempt in the database
     * 
     * @param chargeBoxId     The charge point ID
     * @param certificateType The type of certificate (CentralSystemRootCertificate,
     *                        ManufacturerRootCertificate)
     * @param certificateData The PEM-encoded certificate data
     * @param status          The installation status (Accepted, Rejected, Failed)
     * @param taskId          The OCPP task ID for tracking
     * @return The certificate ID
     */
    public int recordCertificateInstallation(
            String chargeBoxId,
            String certificateType,
            String certificateData,
            String status,
            Integer taskId) {

        log.info("Recording certificate installation for {}: type={}, status={}",
                chargeBoxId, certificateType, status);

        CertificateRepository.InsertParams params = CertificateRepository.InsertParams.builder()
                .chargeBoxId(chargeBoxId)
                .certificateType(certificateType)
                .certificateData(certificateData)
                .installationStatus(status)
                .ocppTaskId(taskId)
                .build();

        return certificateRepository.insertCertificateRecord(params);
    }

    /**
     * Get certificate installation history for a charge point
     * 
     * @param chargeBoxId The charge point ID
     * @return List of certificate records
     */
    public List<InstalledCertificate> getCertificateHistory(String chargeBoxId) {
        log.debug("Fetching certificate history for charge point: {}", chargeBoxId);
        return certificateRepository.getCertificateHistory(chargeBoxId);
    }

    /**
     * Get all certificate records
     * 
     * @return List of all certificate records
     */
    public List<InstalledCertificate> getAllCertificates() {
        log.debug("Fetching all certificate records");
        return certificateRepository.getAllCertificates();
    }

    /**
     * Get the latest certificate installation record
     * 
     * @return The most recent certificate record
     */
    public InstalledCertificate getLatestCertificate() {
        log.debug("Fetching latest certificate record");
        return certificateRepository.getLatestCertificate();
    }

    /**
     * Get a specific certificate by ID
     * 
     * @param certificateId The certificate ID
     * @return The certificate record
     */
    public InstalledCertificate getCertificateById(int certificateId) {
        log.debug("Fetching certificate with ID: {}", certificateId);
        return certificateRepository.getCertificateById(certificateId);
    }

    /**
     * Update certificate installation status
     * 
     * @param certificateId The certificate ID
     * @param status        The new status (ACCEPTED, REJECTED, FAILED)
     */
    public void updateCertificateStatus(int certificateId, String status) {
        log.info("Updating certificate {} status to: {}", certificateId, status);
        certificateRepository.updateCertificateStatus(certificateId, status);
    }

    /**
     * Delete a certificate record
     * 
     * @param certificateId The certificate ID
     */
    public void deleteCertificate(int certificateId) {
        log.info("Deleting certificate with ID: {}", certificateId);
        certificateRepository.deleteCertificate(certificateId);
    }

    /**
     * Validate certificate format (basic PEM validation)
     * 
     * @param certificate The certificate string to validate
     * @return true if valid PEM format
     */
    public boolean validateCertificateFormat(String certificate) {
        if (certificate == null || certificate.trim().isEmpty()) {
            return false;
        }

        String trimmed = certificate.trim();

        // Check PEM format markers
        boolean hasBegin = trimmed.contains("-----BEGIN CERTIFICATE-----");
        boolean hasEnd = trimmed.contains("-----END CERTIFICATE-----");

        // Check length limit (OCPP 1.6 spec: max 5500 characters)
        boolean withinLengthLimit = trimmed.length() <= 5500;

        return hasBegin && hasEnd && withinLengthLimit;
    }

    /**
     * Extract certificate hash data for DeleteCertificate operation
     * Based on OCPP 1.6 Security Whitepaper Edition 3, Section 5.5
     * Uses OCSP RFC 6960 format for certificate identification
     * 
     * @param certificatePem PEM-encoded certificate
     * @return CertificateHashData containing hashes and serial number
     * @throws Exception if certificate parsing or hashing fails
     */
    public CertificateHashData extractCertificateHashData(String certificatePem) throws Exception {
        log.info("Extracting hash data from certificate");

        // Remove PEM headers/footers and decode base64
        String certContent = certificatePem
                .replace("-----BEGIN CERTIFICATE-----", "")
                .replace("-----END CERTIFICATE-----", "")
                .replaceAll("\\s", "");

        byte[] certBytes = java.util.Base64.getDecoder().decode(certContent);

        // Parse certificate
        CertificateFactory cf = CertificateFactory.getInstance("X.509");
        X509Certificate cert = (X509Certificate) cf.generateCertificate(
                new ByteArrayInputStream(certBytes));

        // Get issuer Distinguished Name (DN)
        X500Principal issuerDN = cert.getIssuerX500Principal();
        byte[] issuerDNEncoded = issuerDN.getEncoded(); // DER encoding

        // Get issuer public key
        byte[] issuerKeyEncoded = cert.getPublicKey().getEncoded(); // DER encoding

        // Calculate SHA-256 hashes (most common, OCPP recommended)
        MessageDigest sha256 = MessageDigest.getInstance("SHA-256");

        byte[] issuerNameHashBytes = sha256.digest(issuerDNEncoded);
        sha256.reset();
        byte[] issuerKeyHashBytes = sha256.digest(issuerKeyEncoded);

        // Convert to hex strings
        String issuerNameHash = bytesToHex(issuerNameHashBytes);
        String issuerKeyHash = bytesToHex(issuerKeyHashBytes);

        // Get serial number as hex
        String serialNumber = cert.getSerialNumber().toString(16).toUpperCase();

        log.info("Extracted hash data: algorithm=SHA256, serial={}", serialNumber);

        return CertificateHashData.builder()
                .hashAlgorithm("SHA256")
                .issuerNameHash(issuerNameHash)
                .issuerKeyHash(issuerKeyHash)
                .serialNumber(serialNumber)
                .build();
    }

    /**
     * Convert byte array to hex string
     * 
     * @param bytes byte array
     * @return hex string
     */
    private String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02X", b));
        }
        return sb.toString();
    }
}
