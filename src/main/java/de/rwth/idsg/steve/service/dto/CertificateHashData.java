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
package de.rwth.idsg.steve.service.dto;

import lombok.Builder;
import lombok.Data;

/**
 * Certificate hash data for identification and deletion
 * Contains the hashes and serial number needed to uniquely identify a certificate
 * 
 * @author SteVe Security Implementation
 * @since 02.12.2025
 */
@Data
@Builder
public class CertificateHashData {
    /**
     * Hash algorithm used (SHA256, SHA384, SHA512)
     */
    private String hashAlgorithm;
    
    /**
     * SHA hash of the issuer's Distinguished Name (DN)
     * Hex-encoded, max 128 characters
     */
    private String issuerNameHash;
    
    /**
     * SHA hash of the issuer's public key
     * Hex-encoded, max 128 characters
     */
    private String issuerKeyHash;
    
    /**
     * Certificate serial number
     * Hex-encoded, max 40 characters
     */
    private String serialNumber;
}


