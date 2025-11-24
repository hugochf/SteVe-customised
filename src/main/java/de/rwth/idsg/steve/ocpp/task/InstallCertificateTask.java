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
package de.rwth.idsg.steve.ocpp.task;

import de.rwth.idsg.steve.ocpp.Ocpp16AndAboveTask;
import de.rwth.idsg.steve.ocpp.OcppCallback;
import de.rwth.idsg.steve.service.CertificateService;
import de.rwth.idsg.steve.web.dto.ocpp.InstallCertificateParams;
import lombok.extern.slf4j.Slf4j;

import jakarta.xml.ws.AsyncHandler;

/**
 * Task for InstallCertificate operation
 * Based on OCPP 1.6 Security Whitepaper Edition 3, Section 5.11
 * 
 * @author SteVe Security Implementation
 * @since 20.11.2025
 */
@Slf4j
public class InstallCertificateTask extends Ocpp16AndAboveTask<InstallCertificateParams, String> {

    private final CertificateService certificateService;

    public InstallCertificateTask(InstallCertificateParams params, CertificateService certificateService) {
        super(params);
        this.certificateService = certificateService;
    }

    @Override
    public OcppCallback<String> defaultCallback() {
        return new InstallCertificateCallback();
    }

    /**
     * Custom callback that updates the certificate status in the database
     */
    private class InstallCertificateCallback implements OcppCallback<String> {
        @Override
        public void success(String chargeBoxId, String statusValue) {
            log.info("Certificate installation {} for chargeBoxId {}", statusValue, chargeBoxId);
            
            if (params.getCertificateId() != null && certificateService != null) {
                try {
                    certificateService.updateCertificateStatus(params.getCertificateId(), statusValue.toUpperCase());
                    log.info("Updated certificate {} status to {}", params.getCertificateId(), statusValue);
                } catch (Exception e) {
                    log.error("Failed to update certificate status in database", e);
                }
            }
        }

        @Override
        public void success(String chargeBoxId, de.rwth.idsg.steve.ocpp.ws.data.OcppJsonError error) {
            log.warn("Certificate installation returned JSON error for chargeBoxId {}: {}", chargeBoxId, error);
            
            if (params.getCertificateId() != null && certificateService != null) {
                try {
                    certificateService.updateCertificateStatus(params.getCertificateId(), "ERROR");
                    log.info("Updated certificate {} status to ERROR", params.getCertificateId());
                } catch (Exception e) {
                    log.error("Failed to update certificate status in database", e);
                }
            }
        }

        @Override
        public void failed(String chargeBoxId, Exception e) {
            log.error("Certificate installation failed for chargeBoxId {}: {}", chargeBoxId, e.getMessage());
            
            if (params.getCertificateId() != null && certificateService != null) {
                try {
                    certificateService.updateCertificateStatus(params.getCertificateId(), "FAILED");
                    log.info("Updated certificate {} status to FAILED", params.getCertificateId());
                } catch (Exception ex) {
                    log.error("Failed to update certificate status in database", ex);
                }
            }
        }
    }

    @Override
    public ocpp.cp._2015._10.InstallCertificateRequest getOcpp16Request() {
        return new ocpp.cp._2015._10.InstallCertificateRequest()
                .withCertificateType(params.getCertificateType())
                .withCertificate(params.getCertificate());
    }

    @Override
    public AsyncHandler<ocpp.cp._2015._10.InstallCertificateResponse> getOcpp16Handler(String chargeBoxId) {
        return res -> {
            try {
                ocpp.cp._2015._10.InstallCertificateResponse response = res.get();
                String statusValue = response.getStatus().value();
                
                log.info("Received InstallCertificate response from {}: {}", chargeBoxId, statusValue);
                
                switch (response.getStatus()) {
                    case ACCEPTED:
                        success(chargeBoxId, statusValue);
                        break;
                    case REJECTED:
                        // For REJECTED, we still call success() but the status is "Rejected"
                        // This is not a failure of the OCPP operation itself
                        success(chargeBoxId, statusValue);
                        break;
                    case FAILED:
                        failed(chargeBoxId, new Exception("Certificate installation failed: " + statusValue));
                        break;
                    default:
                        failed(chargeBoxId, new Exception("Unknown status: " + statusValue));
                }
            } catch (Exception e) {
                failed(chargeBoxId, e);
            }
        };
    }
}

