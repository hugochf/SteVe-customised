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
package de.rwth.idsg.steve.repository;

import de.rwth.idsg.steve.repository.dto.DataTransferScheduleOverview;
import de.rwth.idsg.steve.web.dto.ocpp.DataTransferScheduleForm;
import jooq.steve.db.tables.records.DataTransferScheduleRecord;
import org.joda.time.DateTime;

import java.util.List;

/**
 * Persistence for recurring ("interval") DataTransfer schedules.
 */
public interface DataTransferScheduleRepository {

    List<DataTransferScheduleOverview> getOverview();

    DataTransferScheduleRecord getByChargeBoxId(String chargeBoxId);

    /** Enabled schedules whose next_fire_at has come due. */
    List<DataTransferScheduleRecord> getDue(DateTime now);

    /** Creates the schedule, or replaces it if the charge box already has one. */
    void upsert(String chargeBoxId, DataTransferScheduleForm form, DateTime nextFireAt, DateTime now);

    void setEnabled(int dataTransferSchedulePk, boolean enabled);

    void delete(int dataTransferSchedulePk);

    /**
     * Atomically claims a due schedule by moving next_fire_at forward, but only if it still holds the
     * value we selected. Guards against the same row being fired twice.
     */
    boolean claim(int dataTransferSchedulePk, DateTime expectedNextFireAt, DateTime newNextFireAt, DateTime now);

    /** Marks a run as in-flight, before the request goes out. */
    void startDispatch(int dataTransferSchedulePk, DateTime now);

    /** Records only the task id, so an already-landed callback outcome is not overwritten. */
    void setLastTaskId(int dataTransferSchedulePk, Integer taskId);

    /** Records the OCPP-level outcome. Leaves last_task_id alone. */
    void recordOutcome(int dataTransferSchedulePk, String status, String error);

    /** Records the charge point's reply plus the outcome of archiving it. */
    void recordReply(int dataTransferSchedulePk, DateTime replyAt, String replyStatus, String excerpt,
                     String archiveStatus, String archiveError, boolean archived);

    void disableWithReason(int dataTransferSchedulePk, String status);

    void setNextFireAt(int dataTransferSchedulePk, DateTime nextFireAt);
}
