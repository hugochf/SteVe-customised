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

import de.rwth.idsg.steve.SteveException;
import de.rwth.idsg.steve.repository.DiagnosticsScheduleRepository;
import de.rwth.idsg.steve.repository.dto.DiagnosticsScheduleOverview;
import de.rwth.idsg.steve.web.dto.ocpp.DiagnosticsScheduleForm;
import jooq.steve.db.tables.records.DiagnosticsScheduleRecord;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.jooq.DSLContext;
import org.jooq.exception.DataAccessException;
import org.springframework.stereotype.Repository;

import java.util.List;

import static jooq.steve.db.tables.ChargeBox.CHARGE_BOX;
import static jooq.steve.db.tables.DiagnosticsSchedule.DIAGNOSTICS_SCHEDULE;

/**
 * @see DiagnosticsScheduleRepository
 */
@Slf4j
@Repository
@RequiredArgsConstructor
public class DiagnosticsScheduleRepositoryImpl implements DiagnosticsScheduleRepository {

    private final DSLContext ctx;

    @Override
    public List<DiagnosticsScheduleOverview> getOverview() {
        return ctx.select(
                      DIAGNOSTICS_SCHEDULE.DIAGNOSTICS_SCHEDULE_PK,
                      DIAGNOSTICS_SCHEDULE.CHARGE_BOX_ID,
                      DIAGNOSTICS_SCHEDULE.LOCATION,
                      DIAGNOSTICS_SCHEDULE.INTERVAL_IN_SECONDS,
                      DIAGNOSTICS_SCHEDULE.ACTIVE_FROM,
                      DIAGNOSTICS_SCHEDULE.ACTIVE_UNTIL,
                      DIAGNOSTICS_SCHEDULE.ENABLED,
                      DIAGNOSTICS_SCHEDULE.NEXT_FIRE_AT,
                      DIAGNOSTICS_SCHEDULE.LAST_FIRED_AT,
                      DIAGNOSTICS_SCHEDULE.LAST_TASK_ID,
                      DIAGNOSTICS_SCHEDULE.LAST_STATUS,
                      DIAGNOSTICS_SCHEDULE.LAST_ERROR,
                      DIAGNOSTICS_SCHEDULE.CONSECUTIVE_FAILURES,
                      DIAGNOSTICS_SCHEDULE.LAST_UPLOAD_STATUS,
                      CHARGE_BOX.DIAGNOSTICS_STATUS,
                      CHARGE_BOX.DIAGNOSTICS_TIMESTAMP)
                  .from(DIAGNOSTICS_SCHEDULE)
                  .join(CHARGE_BOX)
                  .on(CHARGE_BOX.CHARGE_BOX_ID.eq(DIAGNOSTICS_SCHEDULE.CHARGE_BOX_ID))
                  .orderBy(DIAGNOSTICS_SCHEDULE.CHARGE_BOX_ID)
                  .fetch()
                  .map(r -> DiagnosticsScheduleOverview.builder()
                                                       .diagnosticsSchedulePk(r.value1())
                                                       .chargeBoxId(r.value2())
                                                       .location(r.value3())
                                                       .intervalInSeconds(r.value4())
                                                       .activeFrom(r.value5())
                                                       .activeUntil(r.value6())
                                                       .enabled(r.value7())
                                                       .nextFireAt(r.value8())
                                                       .lastFiredAt(r.value9())
                                                       .lastTaskId(r.value10())
                                                       .lastStatus(r.value11())
                                                       .lastError(r.value12())
                                                       .consecutiveFailures(r.value13())
                                                       .lastUploadStatus(r.value14())
                                                       .chargeBoxDiagnosticsStatus(r.value15())
                                                       .chargeBoxDiagnosticsTimestamp(r.value16())
                                                       .build());
    }

    @Override
    public DiagnosticsScheduleRecord getByChargeBoxId(String chargeBoxId) {
        return ctx.selectFrom(DIAGNOSTICS_SCHEDULE)
                  .where(DIAGNOSTICS_SCHEDULE.CHARGE_BOX_ID.eq(chargeBoxId))
                  .fetchOne();
    }

    @Override
    public List<DiagnosticsScheduleRecord> getDue(DateTime now) {
        return ctx.selectFrom(DIAGNOSTICS_SCHEDULE)
                  .where(DIAGNOSTICS_SCHEDULE.ENABLED.isTrue())
                  .and(DIAGNOSTICS_SCHEDULE.NEXT_FIRE_AT.isNotNull())
                  .and(DIAGNOSTICS_SCHEDULE.NEXT_FIRE_AT.le(now))
                  .fetch();
    }

    @Override
    public List<DiagnosticsScheduleRecord> getAwaitingUpload() {
        return ctx.selectFrom(DIAGNOSTICS_SCHEDULE)
                  .where(DIAGNOSTICS_SCHEDULE.AWAITING_UPLOAD_SINCE.isNotNull())
                  .fetch();
    }

    @Override
    public ChargeBoxDiagnosticsStatus getChargeBoxDiagnosticsStatus(String chargeBoxId) {
        var r = ctx.select(CHARGE_BOX.DIAGNOSTICS_STATUS, CHARGE_BOX.DIAGNOSTICS_TIMESTAMP)
                   .from(CHARGE_BOX)
                   .where(CHARGE_BOX.CHARGE_BOX_ID.eq(chargeBoxId))
                   .fetchOne();
        return r == null ? null : new ChargeBoxDiagnosticsStatus(r.value1(), r.value2());
    }

    @Override
    public void upsert(String chargeBoxId, DiagnosticsScheduleForm form, DateTime nextFireAt, DateTime now) {
        try {
            ctx.insertInto(DIAGNOSTICS_SCHEDULE)
               .set(DIAGNOSTICS_SCHEDULE.CHARGE_BOX_ID, chargeBoxId)
               .set(DIAGNOSTICS_SCHEDULE.LOCATION, form.getLocation())
               .set(DIAGNOSTICS_SCHEDULE.RETRIES, form.getRetries())
               .set(DIAGNOSTICS_SCHEDULE.RETRY_INTERVAL, form.getRetryInterval())
               .set(DIAGNOSTICS_SCHEDULE.INTERVAL_IN_SECONDS, form.getIntervalInSeconds())
               .set(DIAGNOSTICS_SCHEDULE.ACTIVE_FROM, form.getActiveFrom())
               .set(DIAGNOSTICS_SCHEDULE.ACTIVE_UNTIL, form.getActiveUntil())
               .set(DIAGNOSTICS_SCHEDULE.ENABLED, true)
               .set(DIAGNOSTICS_SCHEDULE.NEXT_FIRE_AT, nextFireAt)
               .set(DIAGNOSTICS_SCHEDULE.CONSECUTIVE_FAILURES, 0)
               .set(DIAGNOSTICS_SCHEDULE.AWAITING_UPLOAD_SINCE, (DateTime) null)
               .set(DIAGNOSTICS_SCHEDULE.CREATED_AT, now)
               .set(DIAGNOSTICS_SCHEDULE.UPDATED_AT, now)
               .onDuplicateKeyUpdate()
               .set(DIAGNOSTICS_SCHEDULE.LOCATION, form.getLocation())
               .set(DIAGNOSTICS_SCHEDULE.RETRIES, form.getRetries())
               .set(DIAGNOSTICS_SCHEDULE.RETRY_INTERVAL, form.getRetryInterval())
               .set(DIAGNOSTICS_SCHEDULE.INTERVAL_IN_SECONDS, form.getIntervalInSeconds())
               .set(DIAGNOSTICS_SCHEDULE.ACTIVE_FROM, form.getActiveFrom())
               .set(DIAGNOSTICS_SCHEDULE.ACTIVE_UNTIL, form.getActiveUntil())
               .set(DIAGNOSTICS_SCHEDULE.ENABLED, true)
               .set(DIAGNOSTICS_SCHEDULE.NEXT_FIRE_AT, nextFireAt)
               .set(DIAGNOSTICS_SCHEDULE.CONSECUTIVE_FAILURES, 0)
               .set(DIAGNOSTICS_SCHEDULE.AWAITING_UPLOAD_SINCE, (DateTime) null)
               .set(DIAGNOSTICS_SCHEDULE.LAST_STATUS, (String) null)
               .set(DIAGNOSTICS_SCHEDULE.LAST_ERROR, (String) null)
               .set(DIAGNOSTICS_SCHEDULE.UPDATED_AT, now)
               .execute();
        } catch (DataAccessException e) {
            throw new SteveException("Failed to save the diagnostics schedule for chargeBoxId '%s'".formatted(chargeBoxId), e);
        }
    }

    @Override
    public void setEnabled(int diagnosticsSchedulePk, boolean enabled) {
        try {
            var now = DateTime.now();
            if (enabled) {
                // resuming starts a fresh cycle and clears the failure streak that paused it
                ctx.update(DIAGNOSTICS_SCHEDULE)
                   .set(DIAGNOSTICS_SCHEDULE.ENABLED, true)
                   .set(DIAGNOSTICS_SCHEDULE.NEXT_FIRE_AT, now)
                   .set(DIAGNOSTICS_SCHEDULE.CONSECUTIVE_FAILURES, 0)
                   .set(DIAGNOSTICS_SCHEDULE.AWAITING_UPLOAD_SINCE, (DateTime) null)
                   .set(DIAGNOSTICS_SCHEDULE.UPDATED_AT, now)
                   .where(DIAGNOSTICS_SCHEDULE.DIAGNOSTICS_SCHEDULE_PK.eq(diagnosticsSchedulePk))
                   .execute();
            } else {
                // pausing leaves next_fire_at alone; getDue() filters on enabled anyway
                ctx.update(DIAGNOSTICS_SCHEDULE)
                   .set(DIAGNOSTICS_SCHEDULE.ENABLED, false)
                   .set(DIAGNOSTICS_SCHEDULE.AWAITING_UPLOAD_SINCE, (DateTime) null)
                   .set(DIAGNOSTICS_SCHEDULE.UPDATED_AT, now)
                   .where(DIAGNOSTICS_SCHEDULE.DIAGNOSTICS_SCHEDULE_PK.eq(diagnosticsSchedulePk))
                   .execute();
            }
        } catch (DataAccessException e) {
            throw new SteveException("Failed to update the diagnostics schedule with pk '%d'".formatted(diagnosticsSchedulePk), e);
        }
    }

    @Override
    public void delete(int diagnosticsSchedulePk) {
        try {
            ctx.deleteFrom(DIAGNOSTICS_SCHEDULE)
               .where(DIAGNOSTICS_SCHEDULE.DIAGNOSTICS_SCHEDULE_PK.eq(diagnosticsSchedulePk))
               .execute();
        } catch (DataAccessException e) {
            throw new SteveException("Failed to delete the diagnostics schedule with pk '%d'".formatted(diagnosticsSchedulePk), e);
        }
    }

    @Override
    public boolean claim(int diagnosticsSchedulePk, DateTime expectedNextFireAt, DateTime newNextFireAt, DateTime now) {
        int affected = ctx.update(DIAGNOSTICS_SCHEDULE)
                          .set(DIAGNOSTICS_SCHEDULE.NEXT_FIRE_AT, newNextFireAt)
                          .set(DIAGNOSTICS_SCHEDULE.LAST_FIRED_AT, now)
                          .set(DIAGNOSTICS_SCHEDULE.UPDATED_AT, now)
                          .where(DIAGNOSTICS_SCHEDULE.DIAGNOSTICS_SCHEDULE_PK.eq(diagnosticsSchedulePk))
                          .and(DIAGNOSTICS_SCHEDULE.NEXT_FIRE_AT.eq(expectedNextFireAt))
                          .execute();
        return affected == 1;
    }

    @Override
    public void startDispatch(int diagnosticsSchedulePk, DateTime now) {
        ctx.update(DIAGNOSTICS_SCHEDULE)
           .set(DIAGNOSTICS_SCHEDULE.LAST_TASK_ID, (Integer) null)
           .set(DIAGNOSTICS_SCHEDULE.LAST_STATUS, "SENT")
           .set(DIAGNOSTICS_SCHEDULE.LAST_ERROR, (String) null)
           .set(DIAGNOSTICS_SCHEDULE.AWAITING_UPLOAD_SINCE, now)
           .set(DIAGNOSTICS_SCHEDULE.UPDATED_AT, now)
           .where(DIAGNOSTICS_SCHEDULE.DIAGNOSTICS_SCHEDULE_PK.eq(diagnosticsSchedulePk))
           .execute();
    }

    @Override
    public void setLastTaskId(int diagnosticsSchedulePk, Integer taskId) {
        ctx.update(DIAGNOSTICS_SCHEDULE)
           .set(DIAGNOSTICS_SCHEDULE.LAST_TASK_ID, taskId)
           .set(DIAGNOSTICS_SCHEDULE.UPDATED_AT, DateTime.now())
           .where(DIAGNOSTICS_SCHEDULE.DIAGNOSTICS_SCHEDULE_PK.eq(diagnosticsSchedulePk))
           .execute();
    }

    @Override
    public void recordOutcome(int diagnosticsSchedulePk, String status, String error) {
        var now = DateTime.now();
        var q = ctx.update(DIAGNOSTICS_SCHEDULE)
                   .set(DIAGNOSTICS_SCHEDULE.LAST_STATUS, status)
                   .set(DIAGNOSTICS_SCHEDULE.LAST_ERROR, error)
                   .set(DIAGNOSTICS_SCHEDULE.UPDATED_AT, now);
        if (error != null) {
            // the request never reached the charger, so no upload verdict is coming
            q = q.set(DIAGNOSTICS_SCHEDULE.AWAITING_UPLOAD_SINCE, (DateTime) null);
        }
        q.where(DIAGNOSTICS_SCHEDULE.DIAGNOSTICS_SCHEDULE_PK.eq(diagnosticsSchedulePk)).execute();
    }

    @Override
    public void recordUploadOutcome(int diagnosticsSchedulePk, String uploadStatus, boolean success) {
        var now = DateTime.now();
        ctx.update(DIAGNOSTICS_SCHEDULE)
           .set(DIAGNOSTICS_SCHEDULE.LAST_UPLOAD_STATUS, uploadStatus)
           .set(DIAGNOSTICS_SCHEDULE.AWAITING_UPLOAD_SINCE, (DateTime) null)
           .set(DIAGNOSTICS_SCHEDULE.CONSECUTIVE_FAILURES,
                success ? org.jooq.impl.DSL.val(0)
                        : DIAGNOSTICS_SCHEDULE.CONSECUTIVE_FAILURES.plus(1))
           .set(DIAGNOSTICS_SCHEDULE.UPDATED_AT, now)
           .where(DIAGNOSTICS_SCHEDULE.DIAGNOSTICS_SCHEDULE_PK.eq(diagnosticsSchedulePk))
           .execute();
    }

    @Override
    public void disableWithReason(int diagnosticsSchedulePk, String status) {
        var now = DateTime.now();
        ctx.update(DIAGNOSTICS_SCHEDULE)
           .set(DIAGNOSTICS_SCHEDULE.ENABLED, false)
           .set(DIAGNOSTICS_SCHEDULE.LAST_STATUS, status)
           .set(DIAGNOSTICS_SCHEDULE.AWAITING_UPLOAD_SINCE, (DateTime) null)
           .set(DIAGNOSTICS_SCHEDULE.UPDATED_AT, now)
           .where(DIAGNOSTICS_SCHEDULE.DIAGNOSTICS_SCHEDULE_PK.eq(diagnosticsSchedulePk))
           .execute();
    }

    @Override
    public void setNextFireAt(int diagnosticsSchedulePk, DateTime nextFireAt) {
        ctx.update(DIAGNOSTICS_SCHEDULE)
           .set(DIAGNOSTICS_SCHEDULE.NEXT_FIRE_AT, nextFireAt)
           .set(DIAGNOSTICS_SCHEDULE.UPDATED_AT, DateTime.now())
           .where(DIAGNOSTICS_SCHEDULE.DIAGNOSTICS_SCHEDULE_PK.eq(diagnosticsSchedulePk))
           .execute();
    }
}
