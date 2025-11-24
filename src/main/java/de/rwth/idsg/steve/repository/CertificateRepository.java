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
package de.rwth.idsg.steve.repository;

import de.rwth.idsg.steve.repository.dto.InstalledCertificate;
import lombok.Builder;
import lombok.Getter;

import java.util.List;

/**
 * Repository interface for certificate management
 * Based on OCPP 1.6 Security Whitepaper Edition 3
 * 
 * @author SteVe Security Implementation
 * @since 20.11.2025
 */
public interface CertificateRepository {

    /**
     * Record a certificate installation attempt
     */
    int insertCertificateRecord(InsertParams params);

    /**
     * Get certificate history for a specific charge point
     */
    List<InstalledCertificate> getCertificateHistory(String chargeBoxId);

    /**
     * Get all certificate records
     */
    List<InstalledCertificate> getAllCertificates();

    /**
     * Get the latest certificate installation record
     */
    InstalledCertificate getLatestCertificate();

    /**
     * Get a specific certificate by ID
     */
    InstalledCertificate getCertificateById(int certificateId);

    /**
     * Update certificate installation status
     */
    void updateCertificateStatus(int certificateId, String status);

    /**
     * Delete a certificate record
     */
    void deleteCertificate(int certificateId);

    @Getter
    @Builder
    class InsertParams {
        private String chargeBoxId;
        private String certificateType;
        private String certificateData;
        private String installationStatus;
        private Integer ocppTaskId;
        private String notes;
    }
}

