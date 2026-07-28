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
import de.rwth.idsg.steve.ocpp.task.DataTransferTask;
import de.rwth.idsg.steve.ocpp.ws.data.OcppJsonError;
import de.rwth.idsg.steve.repository.DataTransferScheduleRepository;
import de.rwth.idsg.steve.repository.dto.ChargePointSelect;
import de.rwth.idsg.steve.repository.dto.DataTransferScheduleOverview;
import de.rwth.idsg.steve.web.dto.ocpp.DataTransferParams;
import de.rwth.idsg.steve.web.dto.ocpp.DataTransferScheduleForm;
import jakarta.annotation.PostConstruct;
import jooq.steve.db.tables.records.DataTransferScheduleRecord;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

/**
 * Drives recurring ("interval") DataTransfer and archives every reply.
 *
 * <p>Structurally the same as {@link DiagnosticsScheduleService} - one polling ticker, an optimistic
 * claim on {@code next_fire_at}, and an active window - but with one important difference: the charge
 * point answers DataTransfer <em>in the response</em> rather than uploading a file. SteVe therefore
 * holds the only copy of that reply and must write it to the FTP archive itself.
 *
 * <p>Because a lost reply is unrecoverable, a failed FTP write falls back to a local spool that is
 * retried on later ticks.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DataTransferScheduleService {

    private static final Duration TICK_PERIOD = Duration.ofSeconds(30);

    /** Consecutive archive failures after which the schedule pauses itself. */
    private static final int MAX_CONSECUTIVE_FAILURES = 5;

    private static final Duration MAX_BACKOFF = Duration.ofHours(1);

    /** Bounded so a large backlog cannot monopolise a tick. */
    private static final int MAX_SPOOL_FLUSH_PER_TICK = 50;

    private static final int EXCERPT_MAX_CHARS = 480;

    static final String STATUS_DISPATCH_FAILED = "DISPATCH_FAILED";
    static final String STATUS_CP_UNAVAILABLE = "CHARGE_POINT_NOT_AVAILABLE";
    static final String STATUS_WINDOW_ENDED = "WINDOW_ENDED";
    static final String STATUS_AUTO_PAUSED = "AUTO_PAUSED_ARCHIVE_FAILED";
    static final String ARCHIVE_OK = "OK";
    static final String ARCHIVE_SPOOLED = "SPOOLED";

    private static final Path SPOOL_DIR = Paths.get(
        System.getProperty("steve.datatransfer.spool.dir", "/home/ubuntu/steve-spool"));

    private final DataTransferScheduleRepository repository;
    private final ChargePointHelperService chargePointHelperService;
    private final ChargePointServiceClient chargePointServiceClient;
    private final DelegatingTaskScheduler asyncTaskScheduler;
    private final FtpArchiveWriter ftpArchiveWriter;

    @PostConstruct
    public void init() {
        asyncTaskScheduler.scheduleAtFixedRate(this::tick, Instant.now().plus(TICK_PERIOD), TICK_PERIOD);
        log.info("Data transfer schedule ticker started, period {}s", TICK_PERIOD.toSeconds());
    }

    /**
     * Must never throw: an escaping exception would silently kill the repeating task for the lifetime
     * of the JVM.
     */
    void tick() {
        try {
            flushSpool();
        } catch (Exception e) {
            log.error("Failed to flush the data transfer archive spool", e);
        }
        try {
            fireDue();
        } catch (Exception e) {
            log.error("Failed to dispatch due data transfer schedules", e);
        }
    }

    // -------------------------------------------------------------------------
    // Dispatch
    // -------------------------------------------------------------------------

    private void fireDue() {
        DateTime now = DateTime.now();
        for (DataTransferScheduleRecord r : repository.getDue(now)) {
            try {
                fireOne(r, now);
            } catch (Exception e) {
                log.error("Failed to process data transfer schedule for chargeBoxId '{}'", r.getChargeBoxId(), e);
            }
        }
    }

    private void fireOne(DataTransferScheduleRecord r, DateTime now) {
        int pk = r.getDataTransferSchedulePk();

        if (r.getActiveFrom() != null && r.getActiveFrom().isAfter(now)) {
            repository.setNextFireAt(pk, r.getActiveFrom());
            return;
        }

        if (r.getActiveUntil() != null && r.getActiveUntil().isBefore(now)) {
            repository.disableWithReason(pk, STATUS_WINDOW_ENDED);
            log.info("Data transfer schedule for chargeBoxId '{}' reached its active-until, disabling", r.getChargeBoxId());
            return;
        }

        // Claim before doing any work. The next boundary is computed forward from now, so a long
        // outage produces one catch-up run rather than a backlog of every missed interval.
        DateTime nextFireAt = now.plusSeconds(backoffSeconds(r));
        if (!repository.claim(pk, r.getNextFireAt(), nextFireAt, now)) {
            log.debug("Data transfer schedule {} was claimed by someone else, skipping", pk);
            return;
        }

        ChargePointSelect cp = resolve(r.getChargeBoxId());
        if (cp == null) {
            repository.recordOutcome(pk, STATUS_CP_UNAVAILABLE,
                "Charge point is not registered/accepted, or has never connected");
            return;
        }

        DataTransferParams params = new DataTransferParams();
        params.setChargePointSelectList(List.of(cp));
        params.setVendorId(r.getVendorId());
        params.setMessageId(r.getMessageId());
        params.setData(r.getData());

        // Mark in-flight BEFORE sending: the callback is asynchronous and a fast charger can reply
        // before dataTransfer() even returns.
        repository.startDispatch(pk, now);
        try {
            int taskId = chargePointServiceClient.dataTransfer(params, new ScheduleCallback(pk, r.getChargeBoxId(), r.getFtpUrl()));
            repository.setLastTaskId(pk, taskId);
        } catch (Exception e) {
            log.error("Failed to dispatch DataTransfer for chargeBoxId '{}'", r.getChargeBoxId(), e);
            repository.recordOutcome(pk, STATUS_DISPATCH_FAILED, e.getMessage());
        }
    }

    /**
     * Resolved at fire time because a charger's transport and endpoint address change when it
     * reconnects. OCPP 1.2 is omitted on purpose - DataTransfer only exists from 1.5 upwards.
     */
    private ChargePointSelect resolve(String chargeBoxId) {
        for (OcppVersion version : new OcppVersion[]{OcppVersion.V_16, OcppVersion.V_15}) {
            List<ChargePointSelect> found = chargePointHelperService.getChargePointsWithIds(version, List.of(chargeBoxId));
            if (found != null && !found.isEmpty()) {
                return found.get(0);
            }
        }
        return null;
    }

    private int backoffSeconds(DataTransferScheduleRecord r) {
        int base = r.getIntervalInSeconds();
        int failures = r.getConsecutiveFailures() == null ? 0 : r.getConsecutiveFailures();
        if (failures <= 0) {
            return base;
        }
        long scaled = (long) base << Math.min(failures, 16);
        return (int) Math.min(scaled, Math.min(MAX_BACKOFF.toSeconds(), (long) base * 4));
    }

    // -------------------------------------------------------------------------
    // Archiving
    // -------------------------------------------------------------------------

    /**
     * Pipe-delimited so the vendor payload - which may use arbitrary quoting - needs no escaping.
     */
    static String formatLine(DateTime at, String chargeBoxId, String status, String data) {
        return "%s | %s | %s | %s".formatted(at.toString(), chargeBoxId, status, data == null ? "" : data);
    }

    private void archive(int pk, String chargeBoxId, String ftpUrl, String status, String data) {
        DateTime at = DateTime.now();
        String line = formatLine(at, chargeBoxId, status, data);
        String excerpt = line.length() > EXCERPT_MAX_CHARS ? line.substring(0, EXCERPT_MAX_CHARS) : line;

        try {
            ftpArchiveWriter.append(ftpUrl, chargeBoxId, line);
            repository.recordReply(pk, at, status, excerpt, ARCHIVE_OK, null, true);
        } catch (Exception e) {
            log.error("Failed to archive the DataTransfer reply for chargeBoxId '{}', spooling locally", chargeBoxId, e);
            String spoolError;
            try {
                spool(ftpUrl, chargeBoxId, line);
                spoolError = e.getMessage();
            } catch (Exception spoolFailure) {
                // Both destinations failed; the reply is only in the log now.
                log.error("Failed to spool the DataTransfer reply for chargeBoxId '{}'. Reply was: {}",
                    chargeBoxId, line, spoolFailure);
                spoolError = e.getMessage() + " (and spooling failed: " + spoolFailure.getMessage() + ")";
            }
            repository.recordReply(pk, at, status, excerpt, ARCHIVE_SPOOLED, spoolError, false);
            maybeAutoPause(pk, chargeBoxId);
        }
    }

    private void maybeAutoPause(int pk, String chargeBoxId) {
        DataTransferScheduleRecord fresh = repository.getByChargeBoxId(chargeBoxId);
        if (fresh == null) {
            return;
        }
        int failures = fresh.getConsecutiveFailures() == null ? 0 : fresh.getConsecutiveFailures();
        if (failures >= MAX_CONSECUTIVE_FAILURES) {
            repository.disableWithReason(pk, STATUS_AUTO_PAUSED);
            log.warn("Data transfer schedule for chargeBoxId '{}' auto-paused after {} consecutive archive failures."
                + " Check that the FTP archive URL is reachable. Spooled replies are retained and will be"
                + " flushed once it recovers.", chargeBoxId, failures);
        }
    }

    /** File name is time-ordered so the flush replays replies in the order they arrived. */
    private void spool(String ftpUrl, String chargeBoxId, String line) throws IOException {
        Files.createDirectories(SPOOL_DIR);
        String name = "%d-%s.spool".formatted(System.nanoTime(), sanitise(chargeBoxId));
        String body = String.join("\n", ftpUrl, chargeBoxId, line);
        Files.writeString(SPOOL_DIR.resolve(name), body, StandardCharsets.UTF_8);
    }

    private static String sanitise(String s) {
        return s.replaceAll("[^A-Za-z0-9_.-]", "_");
    }

    /**
     * Retries spooled replies oldest-first, stopping at the first failure so ordering is preserved
     * and a still-broken server is not hammered.
     */
    private void flushSpool() throws IOException {
        if (!Files.isDirectory(SPOOL_DIR)) {
            return;
        }
        List<Path> pending = new ArrayList<>();
        try (Stream<Path> s = Files.list(SPOOL_DIR)) {
            s.filter(p -> p.getFileName().toString().endsWith(".spool"))
             .sorted()
             .limit(MAX_SPOOL_FLUSH_PER_TICK)
             .forEach(pending::add);
        }
        if (pending.isEmpty()) {
            return;
        }

        int flushed = 0;
        for (Path p : pending) {
            String[] parts = Files.readString(p, StandardCharsets.UTF_8).split("\n", 3);
            if (parts.length < 3) {
                log.warn("Discarding malformed spool file {}", p);
                Files.deleteIfExists(p);
                continue;
            }
            String chargeBoxId = parts[1];

            // Resolve the destination from the schedule as it stands NOW, not the URL that was
            // current when the write failed. The most likely cause of a failure is a wrong URL, so
            // correcting it must also rescue whatever was spooled in the meantime.
            String url = parts[0];
            DataTransferScheduleRecord current = repository.getByChargeBoxId(chargeBoxId);
            if (current != null && current.getFtpUrl() != null) {
                url = current.getFtpUrl();
            }

            try {
                ftpArchiveWriter.append(url, chargeBoxId, parts[2]);
                Files.deleteIfExists(p);
                flushed++;
            } catch (Exception e) {
                log.warn("Spool flush stopped at {}, will retry next tick: {}", p.getFileName(), e.getMessage());
                break;
            }
        }
        if (flushed > 0) {
            log.info("Flushed {} spooled DataTransfer repl{} to the FTP archive", flushed, flushed == 1 ? "y" : "ies");
        }
    }

    /** Writes the reply of one scheduled run to the archive. */
    @RequiredArgsConstructor
    private class ScheduleCallback implements OcppCallback<DataTransferTask.ResponseWrapper> {

        private final int dataTransferSchedulePk;
        private final String chargeBoxId;
        private final String ftpUrl;

        @Override
        public void success(String chargeBoxId, DataTransferTask.ResponseWrapper response) {
            repository.recordOutcome(dataTransferSchedulePk, response.getStatus(), null);
            archive(dataTransferSchedulePk, this.chargeBoxId, ftpUrl, response.getStatus(), response.getData());
        }

        @Override
        public void success(String chargeBoxId, OcppJsonError error) {
            repository.recordOutcome(dataTransferSchedulePk, STATUS_DISPATCH_FAILED, String.valueOf(error));
        }

        @Override
        public void failed(String chargeBoxId, Exception e) {
            repository.recordOutcome(dataTransferSchedulePk, STATUS_DISPATCH_FAILED, e.getMessage());
        }
    }

    // -------------------------------------------------------------------------
    // API for the controller
    // -------------------------------------------------------------------------

    public List<DataTransferScheduleOverview> getOverview() {
        return repository.getOverview();
    }

    public void save(DataTransferScheduleForm form) {
        DateTime now = DateTime.now();
        DateTime firstFire = (form.getActiveFrom() != null && form.getActiveFrom().isAfter(now))
            ? form.getActiveFrom()
            : now;

        for (String chargeBoxId : form.getChargeBoxIdList()) {
            repository.upsert(chargeBoxId, form, firstFire, now);
        }
    }

    public void setEnabled(int dataTransferSchedulePk, boolean enabled) {
        repository.setEnabled(dataTransferSchedulePk, enabled);
    }

    public void delete(int dataTransferSchedulePk) {
        repository.delete(dataTransferSchedulePk);
    }

    /** Fires one immediate run, so an archive URL can be validated end-to-end. */
    public void testNow(int dataTransferSchedulePk) {
        repository.setNextFireAt(dataTransferSchedulePk, DateTime.now().minusSeconds(1));
    }
}
