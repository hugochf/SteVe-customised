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

import jakarta.xml.bind.annotation.XmlRegistry;

/**
 * ObjectFactory for OCPP 1.6 Security Extension - Charge Point messages
 * Used by JAXB/TypeStore to map action names to request/response types
 * 
 * @author SteVe Security Implementation
 * @since December 2025
 */
@XmlRegistry
public class ObjectFactory {

    /**
     * Create a new ObjectFactory that can be used to create new instances of schema derived classes
     */
    public ObjectFactory() {
    }

    /**
     * Create an instance of {@link InstallCertificateRequest}
     */
    public InstallCertificateRequest createInstallCertificateRequest() {
        return new InstallCertificateRequest();
    }

    /**
     * Create an instance of {@link InstallCertificateResponse}
     */
    public InstallCertificateResponse createInstallCertificateResponse() {
        return new InstallCertificateResponse();
    }

    /**
     * Create an instance of {@link DeleteCertificateRequest}
     */
    public DeleteCertificateRequest createDeleteCertificateRequest() {
        return new DeleteCertificateRequest();
    }

    /**
     * Create an instance of {@link DeleteCertificateResponse}
     */
    public DeleteCertificateResponse createDeleteCertificateResponse() {
        return new DeleteCertificateResponse();
    }

    /**
     * Create an instance of {@link CertificateHashDataType}
     */
    public CertificateHashDataType createCertificateHashDataType() {
        return new CertificateHashDataType();
    }
}
