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
 * InstallCertificateStatusEnumType as defined in OCPP 1.6 Security Whitepaper Edition 3
 * 
 * @author SteVe Security Implementation
 * @since 20.11.2025
 */
@XmlType(name = "InstallCertificateStatusEnumType")
@XmlEnum
public enum InstallCertificateStatusEnumType {

    /**
     * Installation of certificate successful
     */
    @XmlEnumValue("Accepted")
    ACCEPTED("Accepted"),

    /**
     * Certificate installation failed
     */
    @XmlEnumValue("Failed")
    FAILED("Failed"),

    /**
     * The certificate is invalid and/or incorrect (e.g. not in PEM format)
     */
    @XmlEnumValue("Rejected")
    REJECTED("Rejected");

    private final String value;

    InstallCertificateStatusEnumType(String v) {
        value = v;
    }

    public String value() {
        return value;
    }

    public static InstallCertificateStatusEnumType fromValue(String v) {
        for (InstallCertificateStatusEnumType c : InstallCertificateStatusEnumType.values()) {
            if (c.value.equals(v)) {
                return c;
            }
        }
        throw new IllegalArgumentException(v);
    }
}

