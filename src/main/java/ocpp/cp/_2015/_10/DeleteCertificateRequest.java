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
import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;

/**
 * Request to delete a certificate from the Charge Point
 * Based on OCPP 1.6 Security Whitepaper Edition 3, Section 5.5
 * 
 * Central System → Charge Point
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "DeleteCertificateRequest", propOrder = {
    "certificateHashData"
})
public class DeleteCertificateRequest implements RequestType {

    @XmlElement(required = true)
    protected CertificateHashDataType certificateHashData;

    /**
     * Gets the value of the certificateHashData property.
     * 
     * @return Certificate identification using hash data
     */
    public CertificateHashDataType getCertificateHashData() {
        return certificateHashData;
    }

    /**
     * Sets the value of the certificateHashData property.
     * 
     * @param value Certificate identification using hash data
     */
    public void setCertificateHashData(CertificateHashDataType value) {
        this.certificateHashData = value;
    }

    public DeleteCertificateRequest withCertificateHashData(CertificateHashDataType value) {
        setCertificateHashData(value);
        return this;
    }
}


