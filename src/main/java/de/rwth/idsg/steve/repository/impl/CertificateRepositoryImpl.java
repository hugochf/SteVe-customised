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
package de.rwth.idsg.steve.repository.impl;

import de.rwth.idsg.steve.repository.CertificateRepository;
import de.rwth.idsg.steve.repository.dto.InstalledCertificate;
import lombok.extern.slf4j.Slf4j;
import org.jooq.DSLContext;
import org.jooq.impl.DSL;
import org.springframework.stereotype.Repository;

import java.util.List;

import static org.jooq.impl.DSL.field;
import static org.jooq.impl.DSL.table;

/**
 * Repository implementation for certificate management
 * Based on OCPP 1.6 Security Whitepaper Edition 3
 * 
 * Note: Using DSL.table() and DSL.field() because jOOQ code generation 
 * hasn't run yet for the new certificate tables
 * 
 * @author SteVe Security Implementation
 * @since 20.11.2025
 */
@Slf4j
@Repository
public class CertificateRepositoryImpl implements CertificateRepository {

    private final DSLContext ctx;

    public CertificateRepositoryImpl(DSLContext ctx) {
        this.ctx = ctx;
    }

    @Override
    public int insertCertificateRecord(InsertParams params) {
        log.info("Inserting certificate record for chargeBoxId: {}, type: {}", 
                 params.getChargeBoxId(), params.getCertificateType());

        ctx.insertInto(table("installed_certificate"))
                .columns(
                        field("charge_box_id"),
                        field("certificate_type"),
                        field("certificate_data"),
                        field("installation_status"),
                        field("ocpp_task_id"),
                        field("notes")
                )
                .values(
                        params.getChargeBoxId(),
                        params.getCertificateType(),
                        params.getCertificateData(),
                        params.getInstallationStatus(),
                        params.getOcppTaskId(),
                        params.getNotes()
                )
                .execute();

        // Get the last inserted ID
        Integer id = ctx.select(DSL.field("LAST_INSERT_ID()", Integer.class))
                .fetchOne(0, Integer.class);
        
        log.info("Inserted certificate with ID: {}", id);
        return id;
    }

    @Override
    public List<InstalledCertificate> getCertificateHistory(String chargeBoxId) {
        return ctx.select(
                        field("ic.certificate_id"),
                        field("ic.charge_box_id"),
                        field("cb.description"),
                        field("ic.certificate_type"),
                        field("ic.certificate_data"),
                        field("ic.installed_timestamp"),
                        field("ic.installation_status"),
                        field("ic.ocpp_task_id"),
                        field("ic.notes")
                )
                .from(table("installed_certificate").as("ic"))
                .join(table("charge_box").as("cb"))
                .on(field("ic.charge_box_id").eq(field("cb.charge_box_id")))
                .where(field("ic.charge_box_id").eq(chargeBoxId))
                .orderBy(field("ic.installed_timestamp").desc())
                .fetch(record -> InstalledCertificate.builder()
                        .certificateId(record.get(field("ic.certificate_id"), Integer.class))
                        .chargeBoxId(record.get(field("ic.charge_box_id"), String.class))
                        .chargeBoxDescription(record.get(field("cb.description"), String.class))
                        .certificateType(record.get(field("ic.certificate_type"), String.class))
                        .certificateData(record.get(field("ic.certificate_data"), String.class))
                        .installedTimestamp(new org.joda.time.DateTime(
                                record.get(field("ic.installed_timestamp"), java.sql.Timestamp.class)))
                        .installationStatus(record.get(field("ic.installation_status"), String.class))
                        .ocppTaskId(record.get(field("ic.ocpp_task_id"), Integer.class))
                        .notes(record.get(field("ic.notes"), String.class))
                        .build()
                );
    }

    @Override
    public List<InstalledCertificate> getAllCertificates() {
        return ctx.select(
                        field("ic.certificate_id"),
                        field("ic.charge_box_id"),
                        field("cb.description"),
                        field("ic.certificate_type"),
                        field("ic.certificate_data"),
                        field("ic.installed_timestamp"),
                        field("ic.installation_status"),
                        field("ic.ocpp_task_id"),
                        field("ic.notes")
                )
                .from(table("installed_certificate").as("ic"))
                .join(table("charge_box").as("cb"))
                .on(field("ic.charge_box_id").eq(field("cb.charge_box_id")))
                .orderBy(field("ic.installed_timestamp").desc())
                .fetch(record -> InstalledCertificate.builder()
                        .certificateId(record.get(field("ic.certificate_id"), Integer.class))
                        .chargeBoxId(record.get(field("ic.charge_box_id"), String.class))
                        .chargeBoxDescription(record.get(field("cb.description"), String.class))
                        .certificateType(record.get(field("ic.certificate_type"), String.class))
                        .certificateData(record.get(field("ic.certificate_data"), String.class))
                        .installedTimestamp(new org.joda.time.DateTime(
                                record.get(field("ic.installed_timestamp"), java.sql.Timestamp.class)))
                        .installationStatus(record.get(field("ic.installation_status"), String.class))
                        .ocppTaskId(record.get(field("ic.ocpp_task_id"), Integer.class))
                        .notes(record.get(field("ic.notes"), String.class))
                        .build()
                );
    }

    @Override
    public InstalledCertificate getLatestCertificate() {
        return ctx.select(
                        field("ic.certificate_id"),
                        field("ic.charge_box_id"),
                        field("cb.description"),
                        field("ic.certificate_type"),
                        field("ic.certificate_data"),
                        field("ic.installed_timestamp"),
                        field("ic.installation_status"),
                        field("ic.ocpp_task_id"),
                        field("ic.notes")
                )
                .from(table("installed_certificate").as("ic"))
                .join(table("charge_box").as("cb"))
                .on(field("ic.charge_box_id").eq(field("cb.charge_box_id")))
                .orderBy(field("ic.installed_timestamp").desc())
                .limit(1)
                .fetchOne(record -> InstalledCertificate.builder()
                        .certificateId(record.get(field("ic.certificate_id"), Integer.class))
                        .chargeBoxId(record.get(field("ic.charge_box_id"), String.class))
                        .chargeBoxDescription(record.get(field("cb.description"), String.class))
                        .certificateType(record.get(field("ic.certificate_type"), String.class))
                        .certificateData(record.get(field("ic.certificate_data"), String.class))
                        .installedTimestamp(new org.joda.time.DateTime(
                                record.get(field("ic.installed_timestamp"), java.sql.Timestamp.class)))
                        .installationStatus(record.get(field("ic.installation_status"), String.class))
                        .ocppTaskId(record.get(field("ic.ocpp_task_id"), Integer.class))
                        .notes(record.get(field("ic.notes"), String.class))
                        .build()
                );
    }

    @Override
    public InstalledCertificate getCertificateById(int certificateId) {
        return ctx.select(
                        field("ic.certificate_id"),
                        field("ic.charge_box_id"),
                        field("cb.description"),
                        field("ic.certificate_type"),
                        field("ic.certificate_data"),
                        field("ic.installed_timestamp"),
                        field("ic.installation_status"),
                        field("ic.ocpp_task_id"),
                        field("ic.notes")
                )
                .from(table("installed_certificate").as("ic"))
                .join(table("charge_box").as("cb"))
                .on(field("ic.charge_box_id").eq(field("cb.charge_box_id")))
                .where(field("ic.certificate_id").eq(certificateId))
                .fetchOne(record -> InstalledCertificate.builder()
                        .certificateId(record.get(field("ic.certificate_id"), Integer.class))
                        .chargeBoxId(record.get(field("ic.charge_box_id"), String.class))
                        .chargeBoxDescription(record.get(field("cb.description"), String.class))
                        .certificateType(record.get(field("ic.certificate_type"), String.class))
                        .certificateData(record.get(field("ic.certificate_data"), String.class))
                        .installedTimestamp(new org.joda.time.DateTime(
                                record.get(field("ic.installed_timestamp"), java.sql.Timestamp.class)))
                        .installationStatus(record.get(field("ic.installation_status"), String.class))
                        .ocppTaskId(record.get(field("ic.ocpp_task_id"), Integer.class))
                        .notes(record.get(field("ic.notes"), String.class))
                        .build()
                );
    }

    @Override
    public void updateCertificateStatus(int certificateId, String status) {
        log.info("Updating certificate {} status to: {}", certificateId, status);
        ctx.update(table("installed_certificate"))
                .set(field("installation_status"), status)
                .where(field("certificate_id").eq(certificateId))
                .execute();
    }

    @Override
    public void deleteCertificate(int certificateId) {
        log.info("Deleting certificate record with ID: {}", certificateId);
        ctx.deleteFrom(table("installed_certificate"))
                .where(field("certificate_id").eq(certificateId))
                .execute();
    }
}

