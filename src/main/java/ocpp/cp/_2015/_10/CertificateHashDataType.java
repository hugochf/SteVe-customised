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

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlSchemaType;
import jakarta.xml.bind.annotation.XmlType;

/**
 * Certificate hash data for identification
 * Based on OCPP 1.6 Security Whitepaper Edition 3, Section 6.1
 * 
 * The hash values must follow the OCSP specification (RFC 6960):
 * - issuerNameHash: SHA hash of the DER encoding of the issuer's DN
 * - issuerKeyHash: SHA hash of the DER encoding of the issuer's public key
 * - serialNumber: Certificate serial number in hex format
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "CertificateHashDataType", propOrder = {
    "hashAlgorithm",
    "issuerNameHash",
    "issuerKeyHash",
    "serialNumber"
})
public class CertificateHashDataType {

    @XmlElement(required = true)
    @XmlSchemaType(name = "string")
    protected HashAlgorithmEnumType hashAlgorithm;

    @XmlElement(required = true)
    protected String issuerNameHash;  // CiString128 - hex-encoded hash

    @XmlElement(required = true)
    protected String issuerKeyHash;   // CiString128 - hex-encoded hash

    @XmlElement(required = true)
    protected String serialNumber;    // CiString40 - hex-encoded serial

    /**
     * Gets the value of the hashAlgorithm property.
     */
    public HashAlgorithmEnumType getHashAlgorithm() {
        return hashAlgorithm;
    }

    /**
     * Sets the value of the hashAlgorithm property.
     */
    public void setHashAlgorithm(HashAlgorithmEnumType value) {
        this.hashAlgorithm = value;
    }

    public CertificateHashDataType withHashAlgorithm(HashAlgorithmEnumType value) {
        setHashAlgorithm(value);
        return this;
    }

    /**
     * Gets the value of the issuerNameHash property.
     */
    public String getIssuerNameHash() {
        return issuerNameHash;
    }

    /**
     * Sets the value of the issuerNameHash property.
     */
    public void setIssuerNameHash(String value) {
        this.issuerNameHash = value;
    }

    public CertificateHashDataType withIssuerNameHash(String value) {
        setIssuerNameHash(value);
        return this;
    }

    /**
     * Gets the value of the issuerKeyHash property.
     */
    public String getIssuerKeyHash() {
        return issuerKeyHash;
    }

    /**
     * Sets the value of the issuerKeyHash property.
     */
    public void setIssuerKeyHash(String value) {
        this.issuerKeyHash = value;
    }

    public CertificateHashDataType withIssuerKeyHash(String value) {
        setIssuerKeyHash(value);
        return this;
    }

    /**
     * Gets the value of the serialNumber property.
     */
    public String getSerialNumber() {
        return serialNumber;
    }

    /**
     * Sets the value of the serialNumber property.
     */
    public void setSerialNumber(String value) {
        this.serialNumber = value;
    }

    public CertificateHashDataType withSerialNumber(String value) {
        setSerialNumber(value);
        return this;
    }
}


