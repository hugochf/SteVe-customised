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
package de.rwth.idsg.steve.web.controller;

import de.rwth.idsg.steve.service.CertificateService;
import de.rwth.idsg.steve.web.dto.ocpp.InstallCertificateParams;
import de.rwth.idsg.steve.web.dto.ocpp.DeleteCertificateParams;
import de.rwth.idsg.steve.service.dto.CertificateHashData;
import ocpp.cp._2015._10.CertificateUseEnumType;
import ocpp.cp._2015._10.HashAlgorithmEnumType;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Controller for OCPP 1.6 Security Whitepaper operations
 * 
 * @author SteVe Security Implementation
 * @since 20.11.2025
 */
@Slf4j
@Controller
@RequestMapping(value = "/manager/operations/v1.6/security")
public class Ocpp16SecurityController extends Ocpp16Controller {

    @Autowired
    private CertificateService certificateService;

    private static final String INSTALL_CERTIFICATE_PATH = "/InstallCertificate";
    private static final String DELETE_CERTIFICATE_PATH = "/DeleteCertificate";
    private static final String EXTRACT_HASH_PATH = "/extractHashData";
    private static final String CERTIFICATE_LIST_PATH = "/certificates";

    // -------------------------------------------------------------------------
    // GET: Show certificate list
    // -------------------------------------------------------------------------

    @RequestMapping(value = CERTIFICATE_LIST_PATH, method = RequestMethod.GET)
    public String getCertificateList(Model model) {
        log.info("💚 GET certificate list called");
        model.addAttribute("latestCertificate", certificateService.getLatestCertificate());
        return "op16/security/CertificateList";
    }

    // -------------------------------------------------------------------------
    // GET: Show InstallCertificate form
    // -------------------------------------------------------------------------

    @RequestMapping(value = INSTALL_CERTIFICATE_PATH, method = RequestMethod.GET)
    public String getInstallCertificate(Model model) {
        log.info("💚 GET InstallCertificate called - Controller IS working!");
        setCommonAttributes(model);
        model.addAttribute("params", new InstallCertificateParams());
        model.addAttribute("certificateTypes", CertificateUseEnumType.values());
        log.info("💚 Returning view: op16/security/InstallCertificate");
        return "op16/security/InstallCertificate";
    }

    // -------------------------------------------------------------------------
    // POST: Execute InstallCertificate operation
    // -------------------------------------------------------------------------

    @RequestMapping(value = INSTALL_CERTIFICATE_PATH, method = RequestMethod.POST)
    public String postInstallCertificate(
            @Valid @ModelAttribute("params") InstallCertificateParams params,
            BindingResult result,
            @RequestParam(value = "certFile", required = false) MultipartFile certFile,
            Model model,
            RedirectAttributes redirectAttributes) {

        log.info("💚 POST InstallCertificate called");

        // Handle file upload if provided (takes priority over textarea)
        if (certFile != null && !certFile.isEmpty()) {
            try {
                log.info("💚 Reading certificate from uploaded file: {}", certFile.getOriginalFilename());
                String certificateContent = new String(certFile.getBytes(), StandardCharsets.UTF_8);
                params.setCertificate(certificateContent);
                log.info("💚 File uploaded successfully, length: {}", certificateContent.length());
            } catch (IOException e) {
                log.error("❌ Failed to read certificate file", e);
                result.rejectValue("certificate", "error.certificate.upload",
                        "Failed to read certificate file: " + e.getMessage());
            }
        }

        log.info("💚 Certificate length: {}", params.getCertificate() != null ? params.getCertificate().length() : 0);

        // Validate certificate format
        if (!result.hasErrors() && !certificateService.validateCertificateFormat(params.getCertificate())) {
            result.rejectValue("certificate", "error.certificate.format",
                    "Invalid certificate format. Must be valid PEM format with " +
                            "-----BEGIN CERTIFICATE----- and -----END CERTIFICATE----- markers, " +
                            "and not exceed 5500 characters.");
        }

        if (result.hasErrors()) {
            setCommonAttributes(model);
            model.addAttribute("certificateTypes", CertificateUseEnumType.values());
            return "op16/security/InstallCertificate";
        }

        // Record in database first (for single charge point)
        // Note: For multiple charge points, we only track the first one's certificate
        // ID in params
        // This is a limitation that could be improved in the future
        if (!params.getChargePointSelectList().isEmpty()) {
            String firstChargeBoxId = params.getChargePointSelectList().get(0).getChargeBoxId();
            int certId = certificateService.recordCertificateInstallation(
                    firstChargeBoxId,
                    params.getCertificateType().value(),
                    params.getCertificate(),
                    "PENDING",
                    null // taskId not available yet
            );

            // Store certificate ID in params so the task can update status
            params.setCertificateId(certId);
            log.info("💚 Created certificate record ID: {} for chargeBoxId: {}", certId, firstChargeBoxId);
        }

        // Execute the OCPP InstallCertificate operation
        int taskId = chargePointServiceClient.installCertificate(params);

        // Record in database for remaining charge points (if any)
        if (params.getChargePointSelectList().size() > 1) {
            for (int i = 1; i < params.getChargePointSelectList().size(); i++) {
                String chargeBoxId = params.getChargePointSelectList().get(i).getChargeBoxId();
                certificateService.recordCertificateInstallation(
                        chargeBoxId,
                        params.getCertificateType().value(),
                        params.getCertificate(),
                        "PENDING",
                        taskId);
            }
        }

        redirectAttributes.addFlashAttribute("successMessage",
                "Certificate installation initiated. Task ID: " + taskId
                        + ". Status will update automatically when charger responds.");
        return "redirect:/manager/operations/v1.6/security/certificates";
    }

    // -------------------------------------------------------------------------
    // GET: Show DeleteCertificate form
    // -------------------------------------------------------------------------

    @RequestMapping(value = DELETE_CERTIFICATE_PATH, method = RequestMethod.GET)
    public String getDeleteCertificate(Model model) {
        log.info("GET DeleteCertificate called");
        setCommonAttributes(model);
        model.addAttribute("params", new DeleteCertificateParams());
        model.addAttribute("hashAlgorithms", HashAlgorithmEnumType.values());
        return "op16/security/DeleteCertificate";
    }

    // -------------------------------------------------------------------------
    // POST: Execute DeleteCertificate operation
    // -------------------------------------------------------------------------

    @RequestMapping(value = DELETE_CERTIFICATE_PATH, method = RequestMethod.POST)
    public String postDeleteCertificate(
            @Valid @ModelAttribute("params") DeleteCertificateParams params,
            BindingResult result, Model model, RedirectAttributes redirectAttributes) {

        log.info("========================================");
        log.info("POST DeleteCertificate called from web UI");
        log.info("Charge Points: {}", params.getChargePointSelectList().size());
        log.info("Hash Algorithm: {}", params.getHashAlgorithm());
        log.info("Issuer Name Hash: {}", params.getIssuerNameHash());
        log.info("Issuer Key Hash: {}", params.getIssuerKeyHash());
        log.info("Serial Number: {}", params.getSerialNumber());
        log.info("========================================");

        if (result.hasErrors()) {
            log.error("Validation errors: {}", result.getAllErrors());
            setCommonAttributes(model);
            model.addAttribute("hashAlgorithms", HashAlgorithmEnumType.values());
            return "op16/security/DeleteCertificate";
        }

        int taskId = chargePointServiceClient.deleteCertificate(params);

        log.info("DeleteCertificate command submitted successfully. Task ID: {}", taskId);
        log.info("User will be redirected to: /manager/operations/tasks/{}", taskId);

        redirectAttributes.addFlashAttribute("successMessage",
                "Certificate deletion initiated. Task ID: " + taskId);

        return "redirect:/manager/operations/tasks/" + taskId;
    }

    // -------------------------------------------------------------------------
    // POST: AJAX endpoint to extract hash data from certificate
    // -------------------------------------------------------------------------

    @RequestMapping(value = EXTRACT_HASH_PATH, method = RequestMethod.POST)
    @ResponseBody
    public ResponseEntity<?> extractHashData(@RequestBody String certificate) {
        try {
            log.info("Extract hash data called");

            // Handle JSON wrapping if present
            String certContent = certificate;
            if (certificate.startsWith("{") && certificate.contains("certificate")) {
                // Parse JSON to get certificate field
                int start = certificate.indexOf("\"certificate\"");
                if (start != -1) {
                    start = certificate.indexOf(":", start) + 1;
                    int end = certificate.lastIndexOf("}");
                    certContent = certificate.substring(start, end).trim();
                    // Remove quotes
                    if (certContent.startsWith("\"")) {
                        certContent = certContent.substring(1, certContent.length() - 1);
                    }
                    // Unescape newlines
                    certContent = certContent.replace("\\n", "\n");
                }
            }

            CertificateHashData hashData = certificateService.extractCertificateHashData(certContent);
            return ResponseEntity.ok(hashData);
        } catch (Exception e) {
            log.error("Failed to extract hash data", e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Failed to extract hash data: " + e.getMessage());
        }
    }
}
