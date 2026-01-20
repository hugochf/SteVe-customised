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
import de.rwth.idsg.steve.web.dto.ocpp.DeleteCertificateParams;
import lombok.extern.slf4j.Slf4j;

import jakarta.xml.ws.AsyncHandler;

/**
 * Task for DeleteCertificate operation
 * Based on OCPP 1.6 Security Whitepaper Edition 3, Section 5.5
 * 
 * @author SteVe Community
 * @since 1.0.0
 */
@Slf4j
public class DeleteCertificateTask extends Ocpp16AndAboveTask<DeleteCertificateParams, String> {

    private final CertificateService certificateService;

    public DeleteCertificateTask(DeleteCertificateParams params, CertificateService certificateService) {
        super(params);
        this.certificateService = certificateService;
    }

    @Override
    public OcppCallback<String> defaultCallback() {
        return new DeleteCertificateCallback();
    }

    private class DeleteCertificateCallback implements OcppCallback<String> {

        @Override
        public void success(String chargeBoxId, String statusValue) {
            log.info("Certificate deletion {} for chargeBoxId {}", statusValue, chargeBoxId);

            // Store result for task result page
            addNewResponse(chargeBoxId, statusValue);

            if (params.getCertificateId() != null && certificateService != null) {
                try {
                    String dbStatus;
                    if ("Accepted".equalsIgnoreCase(statusValue)) {
                        dbStatus = "DELETED";
                    } else if ("NotFound".equalsIgnoreCase(statusValue)) {
                        dbStatus = "NOT_FOUND";
                    } else {
                        dbStatus = "DELETE_" + statusValue.toUpperCase();
                    }

                    certificateService.updateCertificateStatus(params.getCertificateId(), dbStatus);
                    log.info("Updated certificate {} deletion status to {}", params.getCertificateId(), dbStatus);
                } catch (Exception e) {
                    log.error("Failed to update certificate status in database", e);
                }
            }
        }

        @Override
        public void success(String chargeBoxId, de.rwth.idsg.steve.ocpp.ws.data.OcppJsonError error) {
            log.warn("Certificate deletion returned JSON error for chargeBoxId {}: {}", chargeBoxId, error);

            // Store error result for task result page
            addNewResponse(chargeBoxId, error.toString());

            if (params.getCertificateId() != null && certificateService != null) {
                try {
                    certificateService.updateCertificateStatus(params.getCertificateId(), "DELETE_ERROR");
                } catch (Exception e) {
                    log.error("Failed to update certificate status in database", e);
                }
            }
        }

        @Override
        public void failed(String chargeBoxId, Exception e) {
            log.error("Certificate deletion failed for chargeBoxId {}: {}", chargeBoxId, e.getMessage());

            // Store error for task result page
            addNewError(chargeBoxId, e.getMessage());

            if (params.getCertificateId() != null && certificateService != null) {
                try {
                    certificateService.updateCertificateStatus(params.getCertificateId(), "DELETE_FAILED");
                } catch (Exception ex) {
                    log.error("Failed to update certificate status in database", ex);
                }
            }
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T extends de.rwth.idsg.ocpp.jaxb.RequestType> T getOcpp16Request() {
        log.info("Creating DeleteCertificate request with:");
        log.info("  - Hash Algorithm: {}", params.getHashAlgorithm());
        log.info("  - Issuer Name Hash: {}", params.getIssuerNameHash());
        log.info("  - Issuer Key Hash: {}", params.getIssuerKeyHash());
        log.info("  - Serial Number: {}", params.getSerialNumber());

        ocpp.cp._2015._10.CertificateHashDataType hashData = new ocpp.cp._2015._10.CertificateHashDataType()
                .withHashAlgorithm(params.getHashAlgorithm())
                .withIssuerNameHash(params.getIssuerNameHash())
                .withIssuerKeyHash(params.getIssuerKeyHash())
                .withSerialNumber(params.getSerialNumber());

        ocpp.cp._2015._10.DeleteCertificateRequest request = new ocpp.cp._2015._10.DeleteCertificateRequest()
                .withCertificateHashData(hashData);

        log.info("DeleteCertificate request created successfully");
        return (T) request;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T extends de.rwth.idsg.ocpp.jaxb.ResponseType> AsyncHandler<T> getOcpp16Handler(String chargeBoxId) {
        return (AsyncHandler<T>) (AsyncHandler<ocpp.cp._2015._10.DeleteCertificateResponse>) res -> {
            try {
                ocpp.cp._2015._10.DeleteCertificateResponse response = res.get();
                String statusValue = response.getStatus().value();

                log.info("Received DeleteCertificate response from {}: {}", chargeBoxId, statusValue);

                switch (response.getStatus()) {
                    case ocpp.cp._2015._10.DeleteCertificateStatusEnumType.ACCEPTED:
                        success(chargeBoxId, statusValue);
                        break;
                    case NOT_FOUND:
                        success(chargeBoxId, statusValue);
                        break;
                    case FAILED:
                        failed(chargeBoxId,
                                new Exception("DeleteCertificate was rejected with status: " + statusValue));
                        break;
                }

            } catch (Exception e) {
                failed(chargeBoxId, e);
            }
        };
    }
}
