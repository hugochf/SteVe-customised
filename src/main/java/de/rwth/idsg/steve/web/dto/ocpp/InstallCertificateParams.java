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
package de.rwth.idsg.steve.web.dto.ocpp;

import lombok.Getter;
import lombok.Setter;
import ocpp.cp._2015._10.CertificateUseEnumType;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Parameters for InstallCertificate operation
 * Based on OCPP 1.6 Security Whitepaper Edition 3, Section 5.11
 * 
 * @author SteVe Security Implementation
 * @since 20.11.2025
 */
@Getter
@Setter
public class InstallCertificateParams extends MultipleChargePointSelect {

    @NotNull(message = "Certificate Type is required")
    private CertificateUseEnumType certificateType;

    @NotBlank(message = "Certificate is required")
    @Size(max = 5500, message = "Certificate cannot exceed 5500 characters (OCPP 1.6 limit)")
    private String certificate;

    /**
     * Database ID of the certificate record (set after insertion)
     * Used for updating status when response is received
     */
    private Integer certificateId;
}

