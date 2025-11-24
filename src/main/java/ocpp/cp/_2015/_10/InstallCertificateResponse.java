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

import de.rwth.idsg.ocpp.jaxb.ResponseType;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlSchemaType;
import jakarta.xml.bind.annotation.XmlType;

/**
 * InstallCertificate.conf message as defined in OCPP 1.6 Security Whitepaper Edition 3
 * Section 5.12: Installing Certificate on Charge Point
 * 
 * @author SteVe Security Implementation
 * @since 20.11.2025
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "InstallCertificateResponse", propOrder = {
    "status"
})
@Getter
@Setter
@ToString
public class InstallCertificateResponse implements ResponseType {

    @XmlElement(required = true)
    @XmlSchemaType(name = "string")
    private InstallCertificateStatusEnumType status;

    /**
     * Default constructor
     */
    public InstallCertificateResponse() {
    }

    /**
     * Fluent setter for status
     */
    public InstallCertificateResponse withStatus(InstallCertificateStatusEnumType value) {
        this.status = value;
        return this;
    }

    public boolean validate() {
        return this.status != null;
    }
}

