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

import de.rwth.idsg.steve.repository.dto.DiagnosticsScheduleOverview;
import de.rwth.idsg.steve.web.dto.ocpp.DiagnosticsScheduleForm;
import jooq.steve.db.tables.records.DiagnosticsScheduleRecord;
import org.joda.time.DateTime;

import java.util.List;

/**
 * Persistence for recurring ("interval") Get Diagnostics schedules.
 */
public interface DiagnosticsScheduleRepository {

    List<DiagnosticsScheduleOverview> getOverview();

    DiagnosticsScheduleRecord getByChargeBoxId(String chargeBoxId);

    /** Enabled schedules whose next_fire_at has come due. */
    List<DiagnosticsScheduleRecord> getDue(DateTime now);

    /** Schedules that have fired and are still waiting for the charger's upload verdict. */
    List<DiagnosticsScheduleRecord> getAwaitingUpload();

    /**
     * The charger-reported diagnostics upload state, as maintained by DiagnosticsStatusNotification.
     * Returns null if the charge box is unknown.
     */
    ChargeBoxDiagnosticsStatus getChargeBoxDiagnosticsStatus(String chargeBoxId);

    /** @param status one of OCPP's DiagnosticsStatus values: Idle, Uploading, Uploaded, UploadFailed. */
    record ChargeBoxDiagnosticsStatus(String status, DateTime timestamp) {
    }

    /**
     * Creates the schedule, or replaces it if the charge box already has one (charge_box_id is
     * unique). Returns the number of affected charge boxes.
     */
    void upsert(String chargeBoxId, DiagnosticsScheduleForm form, DateTime nextFireAt, DateTime now);

    void setEnabled(int diagnosticsSchedulePk, boolean enabled);

    void delete(int diagnosticsSchedulePk);

    /**
     * Atomically claims a due schedule by moving next_fire_at forward, but only if it still holds
     * the value we selected. Guards against two instances (or two ticks) firing the same row.
     *
     * @return true if this caller won the claim and should dispatch
     */
    boolean claim(int diagnosticsSchedulePk, DateTime expectedNextFireAt, DateTime newNextFireAt, DateTime now);

    /**
     * Marks a run as in-flight. Called before the request goes out, so the async response callback
     * can never be overtaken by this write.
     */
    void startDispatch(int diagnosticsSchedulePk, DateTime now);

    /** Records only the task id, so a callback that has already landed is not overwritten. */
    void setLastTaskId(int diagnosticsSchedulePk, Integer taskId);

    /** Records only the outcome. Leaves last_task_id alone. */
    void recordOutcome(int diagnosticsSchedulePk, String status, String error);

    /** Records the upload verdict and resets or advances the failure counter. */
    void recordUploadOutcome(int diagnosticsSchedulePk, String uploadStatus, boolean success);

    /** Disables a schedule and records why (window elapsed, too many failures, ...). */
    void disableWithReason(int diagnosticsSchedulePk, String status);

    void setNextFireAt(int diagnosticsSchedulePk, DateTime nextFireAt);
}
