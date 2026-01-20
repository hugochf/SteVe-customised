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

import jakarta.xml.bind.annotation.XmlEnum;
import jakarta.xml.bind.annotation.XmlEnumValue;
import jakarta.xml.bind.annotation.XmlType;

/**
 * Status returned in response to DeleteCertificate.req
 * Based on OCPP 1.6 Security Whitepaper Edition 3, Section 5.6
 */
@XmlType(name = "DeleteCertificateStatusEnumType")
@XmlEnum
public enum DeleteCertificateStatusEnumType {

    @XmlEnumValue("Accepted")
    ACCEPTED("Accepted"),
    
    @XmlEnumValue("Failed")
    FAILED("Failed"),
    
    @XmlEnumValue("NotFound")
    NOT_FOUND("NotFound");

    private final String value;

    DeleteCertificateStatusEnumType(String v) {
        value = v;
    }

    public String value() {
        return value;
    }

    public static DeleteCertificateStatusEnumType fromValue(String v) {
        for (DeleteCertificateStatusEnumType c : DeleteCertificateStatusEnumType.values()) {
            if (c.value.equals(v)) {
                return c;
            }
        }
        throw new IllegalArgumentException(v);
    }
}


