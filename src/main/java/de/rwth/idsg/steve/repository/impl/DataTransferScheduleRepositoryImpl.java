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
import de.rwth.idsg.steve.repository.DataTransferScheduleRepository;
import de.rwth.idsg.steve.repository.dto.DataTransferScheduleOverview;
import de.rwth.idsg.steve.web.dto.ocpp.DataTransferScheduleForm;
import jooq.steve.db.tables.records.DataTransferScheduleRecord;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.jooq.DSLContext;
import org.jooq.exception.DataAccessException;
import org.springframework.stereotype.Repository;

import java.util.List;

import static jooq.steve.db.tables.DataTransferSchedule.DATA_TRANSFER_SCHEDULE;

/**
 * @see DataTransferScheduleRepository
 */
@Slf4j
@Repository
@RequiredArgsConstructor
public class DataTransferScheduleRepositoryImpl implements DataTransferScheduleRepository {

    private final DSLContext ctx;

    @Override
    public List<DataTransferScheduleOverview> getOverview() {
        return ctx.selectFrom(DATA_TRANSFER_SCHEDULE)
                  .orderBy(DATA_TRANSFER_SCHEDULE.CHARGE_BOX_ID)
                  .fetch()
                  .map(DataTransferScheduleRepositoryImpl::toOverview);
    }

    private static DataTransferScheduleOverview toOverview(DataTransferScheduleRecord r) {
        return DataTransferScheduleOverview.builder()
                                           .dataTransferSchedulePk(r.getDataTransferSchedulePk())
                                           .chargeBoxId(r.getChargeBoxId())
                                           .vendorId(r.getVendorId())
                                           .messageId(r.getMessageId())
                                           .data(r.getData())
                                           .ftpUrl(r.getFtpUrl())
                                           .intervalInSeconds(r.getIntervalInSeconds())
                                           .activeFrom(r.getActiveFrom())
                                           .activeUntil(r.getActiveUntil())
                                           .enabled(Boolean.TRUE.equals(r.getEnabled()))
                                           .nextFireAt(r.getNextFireAt())
                                           .lastFiredAt(r.getLastFiredAt())
                                           .lastTaskId(r.getLastTaskId())
                                           .lastStatus(r.getLastStatus())
                                           .lastError(r.getLastError())
                                           .lastReplyAt(r.getLastReplyAt())
                                           .lastReplyStatus(r.getLastReplyStatus())
                                           .lastReplyExcerpt(r.getLastReplyExcerpt())
                                           .lastArchiveStatus(r.getLastArchiveStatus())
                                           .lastArchiveError(r.getLastArchiveError())
                                           .consecutiveFailures(r.getConsecutiveFailures() == null ? 0 : r.getConsecutiveFailures())
                                           .build();
    }

    @Override
    public DataTransferScheduleRecord getByChargeBoxId(String chargeBoxId) {
        return ctx.selectFrom(DATA_TRANSFER_SCHEDULE)
                  .where(DATA_TRANSFER_SCHEDULE.CHARGE_BOX_ID.eq(chargeBoxId))
                  .fetchOne();
    }

    @Override
    public List<DataTransferScheduleRecord> getDue(DateTime now) {
        return ctx.selectFrom(DATA_TRANSFER_SCHEDULE)
                  .where(DATA_TRANSFER_SCHEDULE.ENABLED.isTrue())
                  .and(DATA_TRANSFER_SCHEDULE.NEXT_FIRE_AT.isNotNull())
                  .and(DATA_TRANSFER_SCHEDULE.NEXT_FIRE_AT.le(now))
                  .fetch();
    }

    @Override
    public void upsert(String chargeBoxId, DataTransferScheduleForm form, DateTime nextFireAt, DateTime now) {
        try {
            ctx.insertInto(DATA_TRANSFER_SCHEDULE)
               .set(DATA_TRANSFER_SCHEDULE.CHARGE_BOX_ID, chargeBoxId)
               .set(DATA_TRANSFER_SCHEDULE.VENDOR_ID, form.getVendorId())
               .set(DATA_TRANSFER_SCHEDULE.MESSAGE_ID, form.getMessageId())
               .set(DATA_TRANSFER_SCHEDULE.DATA, form.getData())
               .set(DATA_TRANSFER_SCHEDULE.FTP_URL, form.getFtpUrl())
               .set(DATA_TRANSFER_SCHEDULE.INTERVAL_IN_SECONDS, form.getIntervalInSeconds())
               .set(DATA_TRANSFER_SCHEDULE.ACTIVE_FROM, form.getActiveFrom())
               .set(DATA_TRANSFER_SCHEDULE.ACTIVE_UNTIL, form.getActiveUntil())
               .set(DATA_TRANSFER_SCHEDULE.ENABLED, true)
               .set(DATA_TRANSFER_SCHEDULE.NEXT_FIRE_AT, nextFireAt)
               .set(DATA_TRANSFER_SCHEDULE.CONSECUTIVE_FAILURES, 0)
               .set(DATA_TRANSFER_SCHEDULE.CREATED_AT, now)
               .set(DATA_TRANSFER_SCHEDULE.UPDATED_AT, now)
               .onDuplicateKeyUpdate()
               .set(DATA_TRANSFER_SCHEDULE.VENDOR_ID, form.getVendorId())
               .set(DATA_TRANSFER_SCHEDULE.MESSAGE_ID, form.getMessageId())
               .set(DATA_TRANSFER_SCHEDULE.DATA, form.getData())
               .set(DATA_TRANSFER_SCHEDULE.FTP_URL, form.getFtpUrl())
               .set(DATA_TRANSFER_SCHEDULE.INTERVAL_IN_SECONDS, form.getIntervalInSeconds())
               .set(DATA_TRANSFER_SCHEDULE.ACTIVE_FROM, form.getActiveFrom())
               .set(DATA_TRANSFER_SCHEDULE.ACTIVE_UNTIL, form.getActiveUntil())
               .set(DATA_TRANSFER_SCHEDULE.ENABLED, true)
               .set(DATA_TRANSFER_SCHEDULE.NEXT_FIRE_AT, nextFireAt)
               .set(DATA_TRANSFER_SCHEDULE.CONSECUTIVE_FAILURES, 0)
               .set(DATA_TRANSFER_SCHEDULE.LAST_STATUS, (String) null)
               .set(DATA_TRANSFER_SCHEDULE.LAST_ERROR, (String) null)
               .set(DATA_TRANSFER_SCHEDULE.UPDATED_AT, now)
               .execute();
        } catch (DataAccessException e) {
            throw new SteveException("Failed to save the data transfer schedule for chargeBoxId '%s'".formatted(chargeBoxId), e);
        }
    }

    @Override
    public void setEnabled(int dataTransferSchedulePk, boolean enabled) {
        try {
            var now = DateTime.now();
            if (enabled) {
                ctx.update(DATA_TRANSFER_SCHEDULE)
                   .set(DATA_TRANSFER_SCHEDULE.ENABLED, true)
                   .set(DATA_TRANSFER_SCHEDULE.NEXT_FIRE_AT, now)
                   .set(DATA_TRANSFER_SCHEDULE.CONSECUTIVE_FAILURES, 0)
                   .set(DATA_TRANSFER_SCHEDULE.UPDATED_AT, now)
                   .where(DATA_TRANSFER_SCHEDULE.DATA_TRANSFER_SCHEDULE_PK.eq(dataTransferSchedulePk))
                   .execute();
            } else {
                ctx.update(DATA_TRANSFER_SCHEDULE)
                   .set(DATA_TRANSFER_SCHEDULE.ENABLED, false)
                   .set(DATA_TRANSFER_SCHEDULE.UPDATED_AT, now)
                   .where(DATA_TRANSFER_SCHEDULE.DATA_TRANSFER_SCHEDULE_PK.eq(dataTransferSchedulePk))
                   .execute();
            }
        } catch (DataAccessException e) {
            throw new SteveException("Failed to update the data transfer schedule with pk '%d'".formatted(dataTransferSchedulePk), e);
        }
    }

    @Override
    public void delete(int dataTransferSchedulePk) {
        try {
            ctx.deleteFrom(DATA_TRANSFER_SCHEDULE)
               .where(DATA_TRANSFER_SCHEDULE.DATA_TRANSFER_SCHEDULE_PK.eq(dataTransferSchedulePk))
               .execute();
        } catch (DataAccessException e) {
            throw new SteveException("Failed to delete the data transfer schedule with pk '%d'".formatted(dataTransferSchedulePk), e);
        }
    }

    @Override
    public boolean claim(int dataTransferSchedulePk, DateTime expectedNextFireAt, DateTime newNextFireAt, DateTime now) {
        int affected = ctx.update(DATA_TRANSFER_SCHEDULE)
                          .set(DATA_TRANSFER_SCHEDULE.NEXT_FIRE_AT, newNextFireAt)
                          .set(DATA_TRANSFER_SCHEDULE.LAST_FIRED_AT, now)
                          .set(DATA_TRANSFER_SCHEDULE.UPDATED_AT, now)
                          .where(DATA_TRANSFER_SCHEDULE.DATA_TRANSFER_SCHEDULE_PK.eq(dataTransferSchedulePk))
                          .and(DATA_TRANSFER_SCHEDULE.NEXT_FIRE_AT.eq(expectedNextFireAt))
                          .execute();
        return affected == 1;
    }

    @Override
    public void startDispatch(int dataTransferSchedulePk, DateTime now) {
        ctx.update(DATA_TRANSFER_SCHEDULE)
           .set(DATA_TRANSFER_SCHEDULE.LAST_TASK_ID, (Integer) null)
           .set(DATA_TRANSFER_SCHEDULE.LAST_STATUS, "SENT")
           .set(DATA_TRANSFER_SCHEDULE.LAST_ERROR, (String) null)
           .set(DATA_TRANSFER_SCHEDULE.UPDATED_AT, now)
           .where(DATA_TRANSFER_SCHEDULE.DATA_TRANSFER_SCHEDULE_PK.eq(dataTransferSchedulePk))
           .execute();
    }

    @Override
    public void setLastTaskId(int dataTransferSchedulePk, Integer taskId) {
        ctx.update(DATA_TRANSFER_SCHEDULE)
           .set(DATA_TRANSFER_SCHEDULE.LAST_TASK_ID, taskId)
           .set(DATA_TRANSFER_SCHEDULE.UPDATED_AT, DateTime.now())
           .where(DATA_TRANSFER_SCHEDULE.DATA_TRANSFER_SCHEDULE_PK.eq(dataTransferSchedulePk))
           .execute();
    }

    @Override
    public void recordOutcome(int dataTransferSchedulePk, String status, String error) {
        ctx.update(DATA_TRANSFER_SCHEDULE)
           .set(DATA_TRANSFER_SCHEDULE.LAST_STATUS, status)
           .set(DATA_TRANSFER_SCHEDULE.LAST_ERROR, error)
           .set(DATA_TRANSFER_SCHEDULE.UPDATED_AT, DateTime.now())
           .where(DATA_TRANSFER_SCHEDULE.DATA_TRANSFER_SCHEDULE_PK.eq(dataTransferSchedulePk))
           .execute();
    }

    @Override
    public void recordReply(int dataTransferSchedulePk, DateTime replyAt, String replyStatus, String excerpt,
                            String archiveStatus, String archiveError, boolean archived) {
        var now = DateTime.now();
        var q = ctx.update(DATA_TRANSFER_SCHEDULE)
                   .set(DATA_TRANSFER_SCHEDULE.LAST_REPLY_AT, replyAt)
                   .set(DATA_TRANSFER_SCHEDULE.LAST_REPLY_STATUS, replyStatus)
                   .set(DATA_TRANSFER_SCHEDULE.LAST_REPLY_EXCERPT, excerpt)
                   .set(DATA_TRANSFER_SCHEDULE.LAST_ARCHIVE_STATUS, archiveStatus)
                   .set(DATA_TRANSFER_SCHEDULE.LAST_ARCHIVE_ERROR, archiveError)
                   .set(DATA_TRANSFER_SCHEDULE.UPDATED_AT, now);
        q = archived
            ? q.set(DATA_TRANSFER_SCHEDULE.CONSECUTIVE_FAILURES, 0)
            : q.set(DATA_TRANSFER_SCHEDULE.CONSECUTIVE_FAILURES, DATA_TRANSFER_SCHEDULE.CONSECUTIVE_FAILURES.plus(1));
        q.where(DATA_TRANSFER_SCHEDULE.DATA_TRANSFER_SCHEDULE_PK.eq(dataTransferSchedulePk)).execute();
    }

    @Override
    public void disableWithReason(int dataTransferSchedulePk, String status) {
        var now = DateTime.now();
        ctx.update(DATA_TRANSFER_SCHEDULE)
           .set(DATA_TRANSFER_SCHEDULE.ENABLED, false)
           .set(DATA_TRANSFER_SCHEDULE.LAST_STATUS, status)
           .set(DATA_TRANSFER_SCHEDULE.UPDATED_AT, now)
           .where(DATA_TRANSFER_SCHEDULE.DATA_TRANSFER_SCHEDULE_PK.eq(dataTransferSchedulePk))
           .execute();
    }

    @Override
    public void setNextFireAt(int dataTransferSchedulePk, DateTime nextFireAt) {
        ctx.update(DATA_TRANSFER_SCHEDULE)
           .set(DATA_TRANSFER_SCHEDULE.NEXT_FIRE_AT, nextFireAt)
           .set(DATA_TRANSFER_SCHEDULE.UPDATED_AT, DateTime.now())
           .where(DATA_TRANSFER_SCHEDULE.DATA_TRANSFER_SCHEDULE_PK.eq(dataTransferSchedulePk))
           .execute();
    }
}
