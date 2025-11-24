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
package ocpp.cp._2015._10;

import de.rwth.idsg.ocpp.jaxb.RequestType;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlSchemaType;
import jakarta.xml.bind.annotation.XmlType;

/**
 * InstallCertificate.req message as defined in OCPP 1.6 Security Whitepaper Edition 3
 * Section 5.11: Installing Certificate on Charge Point
 * 
 * @author SteVe Security Implementation
 * @since 20.11.2025
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "InstallCertificateRequest", propOrder = {
    "certificateType",
    "certificate"
})
@Getter
@Setter
@ToString
public class InstallCertificateRequest implements RequestType {

    @XmlElement(required = true)
    @XmlSchemaType(name = "string")
    private CertificateUseEnumType certificateType;

    @XmlElement(required = true)
    private String certificate;

    /**
     * Default constructor
     */
    public InstallCertificateRequest() {
    }

    /**
     * Fluent setter for certificateType
     */
    public InstallCertificateRequest withCertificateType(CertificateUseEnumType value) {
        this.certificateType = value;
        return this;
    }

    /**
     * Fluent setter for certificate
     */
    public InstallCertificateRequest withCertificate(String value) {
        this.certificate = value;
        return this;
    }

    public boolean validate() {
        return this.certificateType != null 
            && this.certificate != null 
            && !this.certificate.trim().isEmpty()
            && this.certificate.length() <= 5500;  // Max 5500 chars per spec
    }
}

