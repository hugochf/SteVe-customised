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
import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlSchemaType;
import jakarta.xml.bind.annotation.XmlType;

/**
 * Response to DeleteCertificate request
 * Based on OCPP 1.6 Security Whitepaper Edition 3, Section 5.6
 * 
 * Charge Point → Central System
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "DeleteCertificateResponse", propOrder = {
    "status"
})
public class DeleteCertificateResponse implements ResponseType {

    @XmlElement(required = true)
    @XmlSchemaType(name = "string")
    protected DeleteCertificateStatusEnumType status;

    /**
     * Gets the value of the status property.
     * 
     * @return Status indicating whether deletion succeeded
     *         - Accepted: Certificate was successfully deleted
     *         - Failed: Deletion failed
     *         - NotFound: Certificate not found in store
     */
    public DeleteCertificateStatusEnumType getStatus() {
        return status;
    }

    /**
     * Sets the value of the status property.
     * 
     * @param value Status of the deletion operation
     */
    public void setStatus(DeleteCertificateStatusEnumType value) {
        this.status = value;
    }

    public DeleteCertificateResponse withStatus(DeleteCertificateStatusEnumType value) {
        setStatus(value);
        return this;
    }
}


