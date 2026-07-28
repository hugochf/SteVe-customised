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
package de.rwth.idsg.steve.service;

import de.rwth.idsg.steve.config.DelegatingTaskScheduler;
import de.rwth.idsg.steve.ocpp.OcppCallback;
import de.rwth.idsg.steve.ocpp.OcppVersion;
import de.rwth.idsg.steve.ocpp.ws.data.OcppJsonError;
import de.rwth.idsg.steve.repository.DiagnosticsScheduleRepository;
import de.rwth.idsg.steve.repository.TaskStore;
import de.rwth.idsg.steve.repository.dto.ChargePointSelect;
import de.rwth.idsg.steve.repository.dto.DiagnosticsScheduleOverview;
import de.rwth.idsg.steve.web.dto.ocpp.DiagnosticsScheduleForm;
import de.rwth.idsg.steve.web.dto.ocpp.GetDiagnosticsParams;
import jakarta.annotation.PostConstruct;
import jooq.steve.db.tables.records.DiagnosticsScheduleRecord;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.joda.time.Seconds;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

/**
 * Drives recurring ("interval") Get Diagnostics.
 *
 * <p>OCPP's GetDiagnostics is strictly one-shot, so the repetition has to live here. Rather than
 * holding one {@code ScheduledFuture} per charge box, a single ticker polls the table: cancelling or
 * editing a schedule is then just a DB write picked up on the next tick, and a restart resumes with
 * no rehydration logic because {@code next_fire_at} is already persisted.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DiagnosticsScheduleService {

    private static final Duration TICK_PERIOD = Duration.ofSeconds(30);

    /**
     * How long to wait for a DiagnosticsStatusNotification before giving up on the upload verdict.
     * Some chargers never send one at all, so silence must not block the schedule forever.
     */
    private static final int UPLOAD_GRACE_SECONDS = 600;

    /** Consecutive upload failures after which the schedule pauses itself. */
    private static final int MAX_CONSECUTIVE_FAILURES = 5;

    private static final Duration MAX_BACKOFF = Duration.ofHours(1);

    // status values written to diagnostics_schedule.last_status
    static final String STATUS_SENT = "SENT";
    static final String STATUS_DISPATCH_FAILED = "DISPATCH_FAILED";
    static final String STATUS_CP_UNAVAILABLE = "CHARGE_POINT_NOT_AVAILABLE";
    static final String STATUS_WINDOW_ENDED = "WINDOW_ENDED";
    static final String STATUS_AUTO_PAUSED = "AUTO_PAUSED_UPLOAD_FAILED";
    static final String UPLOAD_STATUS_UNKNOWN = "UNKNOWN_NO_NOTIFICATION";

    /**
     * TaskStore is an in-memory map that is never purged automatically. A recurring schedule adds an
     * entry per run (288/day at a 5 minute interval), so without this it grows until restart.
     */
    private static final Duration TASK_CLEANUP_PERIOD = Duration.ofHours(24);

    private final DiagnosticsScheduleRepository repository;
    private final ChargePointHelperService chargePointHelperService;
    private final ChargePointServiceClient chargePointServiceClient;
    private final DelegatingTaskScheduler asyncTaskScheduler;
    private final TaskStore taskStore;

    @PostConstruct
    public void init() {
        asyncTaskScheduler.scheduleAtFixedRate(this::tick, Instant.now().plus(TICK_PERIOD), TICK_PERIOD);
        asyncTaskScheduler.scheduleAtFixedRate(this::purgeFinishedTasks,
            Instant.now().plus(TASK_CLEANUP_PERIOD), TASK_CLEANUP_PERIOD);
        log.info("Diagnostics schedule ticker started, period {}s", TICK_PERIOD.toSeconds());
    }

    private void purgeFinishedTasks() {
        try {
            int before = taskStore.getOverview().size();
            taskStore.clearFinished();
            int after = taskStore.getOverview().size();
            log.info("Purged {} finished task(s) from the in-memory task store, {} remaining",
                before - after, after);
        } catch (Exception e) {
            log.error("Failed to purge finished tasks", e);
        }
    }

    /**
     * Must never throw: an exception escaping here would silently kill the repeating task for the
     * lifetime of the JVM.
     */
    void tick() {
        try {
            reconcileUploads();
        } catch (Exception e) {
            log.error("Failed to reconcile diagnostics uploads", e);
        }
        try {
            fireDue();
        } catch (Exception e) {
            log.error("Failed to dispatch due diagnostics schedules", e);
        }
    }

    // -------------------------------------------------------------------------
    // Dispatch
    // -------------------------------------------------------------------------

    private void fireDue() {
        DateTime now = DateTime.now();
        for (DiagnosticsScheduleRecord r : repository.getDue(now)) {
            try {
                fireOne(r, now);
            } catch (Exception e) {
                log.error("Failed to process diagnostics schedule for chargeBoxId '{}'", r.getChargeBoxId(), e);
            }
        }
    }

    private void fireOne(DiagnosticsScheduleRecord r, DateTime now) {
        int pk = r.getDiagnosticsSchedulePk();

        // Not started yet: park until the window opens.
        if (r.getActiveFrom() != null && r.getActiveFrom().isAfter(now)) {
            repository.setNextFireAt(pk, r.getActiveFrom());
            return;
        }

        // Window elapsed: stop, but stay visible so the operator can see it completed.
        if (r.getActiveUntil() != null && r.getActiveUntil().isBefore(now)) {
            repository.disableWithReason(pk, STATUS_WINDOW_ENDED);
            log.info("Diagnostics schedule for chargeBoxId '{}' reached its active-until, disabling", r.getChargeBoxId());
            return;
        }

        // Claim the slot before doing any work. Computing the next boundary forward from *now*
        // (rather than from the stored value) means a long outage produces one catch-up run, not a
        // backlog of every interval that elapsed while we were down.
        DateTime nextFireAt = now.plusSeconds(backoffSeconds(r));
        if (!repository.claim(pk, r.getNextFireAt(), nextFireAt, now)) {
            log.debug("Diagnostics schedule {} was claimed by someone else, skipping", pk);
            return;
        }

        ChargePointSelect cp = resolve(r.getChargeBoxId());
        if (cp == null) {
            repository.recordOutcome(pk, STATUS_CP_UNAVAILABLE,
                "Charge point is not registered/accepted, or has never connected");
            return;
        }

        GetDiagnosticsParams params = new GetDiagnosticsParams();
        params.setChargePointSelectList(List.of(cp));
        params.setLocation(r.getLocation());
        params.setRetries(r.getRetries());
        params.setRetryInterval(r.getRetryInterval());
        // start/stop stay null on purpose: those bound the OCPP log-data range, not our schedule.

        // Mark in-flight BEFORE sending. The callback is asynchronous and a fast charger can reply
        // before getDiagnostics() even returns, so this must not run afterwards or it would
        // overwrite the outcome the callback just recorded.
        repository.startDispatch(pk, now);
        try {
            int taskId = chargePointServiceClient.getDiagnostics(params, new ScheduleCallback(pk));
            // touches last_task_id only, so an already-landed callback outcome survives
            repository.setLastTaskId(pk, taskId);
        } catch (Exception e) {
            log.error("Failed to dispatch GetDiagnostics for chargeBoxId '{}'", r.getChargeBoxId(), e);
            repository.recordOutcome(pk, STATUS_DISPATCH_FAILED, e.getMessage());
        }
    }

    /**
     * Resolved at fire time rather than stored, because a charger's transport and endpoint address
     * change when it reconnects.
     */
    private ChargePointSelect resolve(String chargeBoxId) {
        for (OcppVersion version : new OcppVersion[]{OcppVersion.V_16, OcppVersion.V_15, OcppVersion.V_12}) {
            List<ChargePointSelect> found = chargePointHelperService.getChargePointsWithIds(version, List.of(chargeBoxId));
            if (found != null && !found.isEmpty()) {
                return found.get(0);
            }
        }
        return null;
    }

    /** Exponential backoff while the endpoint keeps rejecting uploads, capped so it still retries. */
    private int backoffSeconds(DiagnosticsScheduleRecord r) {
        int base = r.getIntervalInSeconds();
        int failures = r.getConsecutiveFailures() == null ? 0 : r.getConsecutiveFailures();
        if (failures <= 0) {
            return base;
        }
        long scaled = (long) base << Math.min(failures, 16);
        return (int) Math.min(scaled, Math.min(MAX_BACKOFF.toSeconds(), (long) base * 4));
    }

    // -------------------------------------------------------------------------
    // Upload reconciliation
    // -------------------------------------------------------------------------

    /**
     * SteVe never touches the upload URI itself - the charger does, from its own network. The only
     * real signal that the location was unreachable is DiagnosticsStatusNotification, which SteVe
     * already persists onto charge_box. So we read it back here instead of hooking the inbound path.
     */
    private void reconcileUploads() {
        DateTime now = DateTime.now();

        for (DiagnosticsScheduleRecord r : repository.getAwaitingUpload()) {
            int pk = r.getDiagnosticsSchedulePk();
            var cb = repository.getChargeBoxDiagnosticsStatus(r.getChargeBoxId());
            DateTime firedAt = r.getLastFiredAt();

            boolean fresh = cb != null
                && cb.status() != null
                && cb.timestamp() != null
                && firedAt != null
                && !cb.timestamp().isBefore(firedAt);

            if (fresh) {
                String status = cb.status();
                if ("Uploading".equalsIgnoreCase(status)) {
                    continue; // still in flight
                }
                boolean success = "Uploaded".equalsIgnoreCase(status) || "Idle".equalsIgnoreCase(status);
                repository.recordUploadOutcome(pk, status, success);
                if (!success) {
                    maybeAutoPause(pk, r.getChargeBoxId(), r.getConsecutiveFailures());
                }
                continue;
            }

            // No verdict at all within the grace period. Not every charger sends the notification,
            // so treat prolonged silence as a soft failure rather than hanging forever.
            DateTime since = r.getAwaitingUploadSince();
            if (since != null && Seconds.secondsBetween(since, now).getSeconds() > UPLOAD_GRACE_SECONDS) {
                repository.recordUploadOutcome(pk, UPLOAD_STATUS_UNKNOWN, false);
                maybeAutoPause(pk, r.getChargeBoxId(), r.getConsecutiveFailures());
            }
        }
    }

    private void maybeAutoPause(int pk, String chargeBoxId, Integer previousFailures) {
        int failures = (previousFailures == null ? 0 : previousFailures) + 1;
        if (failures >= MAX_CONSECUTIVE_FAILURES) {
            repository.disableWithReason(pk, STATUS_AUTO_PAUSED);
            log.warn("Diagnostics schedule for chargeBoxId '{}' auto-paused after {} consecutive upload failures."
                + " Check that the upload location is reachable from the charger.", chargeBoxId, failures);
        }
    }

    /** Writes the OCPP-level outcome of one scheduled run back onto its schedule row. */
    @RequiredArgsConstructor
    private class ScheduleCallback implements OcppCallback<String> {

        private final int diagnosticsSchedulePk;

        @Override
        public void success(String chargeBoxId, String fileName) {
            // An empty fileName is legitimate: it means the charger had nothing to upload.
            repository.recordOutcome(diagnosticsSchedulePk,
                (fileName == null || fileName.isEmpty()) ? "ACCEPTED_NO_FILE" : "ACCEPTED_" + fileName, null);
        }

        @Override
        public void success(String chargeBoxId, OcppJsonError error) {
            repository.recordOutcome(diagnosticsSchedulePk, STATUS_DISPATCH_FAILED, error.toString());
        }

        @Override
        public void failed(String chargeBoxId, Exception e) {
            repository.recordOutcome(diagnosticsSchedulePk, STATUS_DISPATCH_FAILED, e.getMessage());
        }
    }

    // -------------------------------------------------------------------------
    // API for the controller
    // -------------------------------------------------------------------------

    public List<DiagnosticsScheduleOverview> getOverview() {
        return repository.getOverview();
    }

    /** Creates or replaces the schedule of every selected charge box. */
    public void save(DiagnosticsScheduleForm form) {
        DateTime now = DateTime.now();
        DateTime firstFire = (form.getActiveFrom() != null && form.getActiveFrom().isAfter(now))
            ? form.getActiveFrom()
            : now;

        for (String chargeBoxId : form.getChargeBoxIdList()) {
            repository.upsert(chargeBoxId, form, firstFire, now);
        }
    }

    public void setEnabled(int diagnosticsSchedulePk, boolean enabled) {
        repository.setEnabled(diagnosticsSchedulePk, enabled);
    }

    public void delete(int diagnosticsSchedulePk) {
        repository.delete(diagnosticsSchedulePk);
    }

    /**
     * Fires one immediate run. The only honest way to check an upload location, since it must be
     * reachable from the charger rather than from SteVe.
     */
    public void testNow(int diagnosticsSchedulePk) {
        repository.setNextFireAt(diagnosticsSchedulePk, DateTime.now().minusSeconds(1));
    }
}
