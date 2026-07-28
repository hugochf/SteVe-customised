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
package de.rwth.idsg.steve.repository.dto;

import lombok.Builder;
import lombok.Getter;
import org.joda.time.DateTime;

/**
 * One row of the "interval Get Diagnostics" overview table, joined against charge_box so the UI can
 * show the charger-reported upload status alongside the schedule's own state.
 */
@Getter
@Builder
public class DiagnosticsScheduleOverview {

    private final int diagnosticsSchedulePk;
    private final String chargeBoxId;
    private final String location;
    private final int intervalInSeconds;
    private final DateTime activeFrom;
    private final DateTime activeUntil;
    private final boolean enabled;
    private final DateTime nextFireAt;
    private final DateTime lastFiredAt;
    private final Integer lastTaskId;
    private final String lastStatus;
    private final String lastError;
    private final int consecutiveFailures;
    private final String lastUploadStatus;

    /** From charge_box, maintained by DiagnosticsStatusNotification. */
    private final String chargeBoxDiagnosticsStatus;
    private final DateTime chargeBoxDiagnosticsTimestamp;

    /**
     * Human readable interval, e.g. "30 minutes" or "2 hours". Kept out of the JSP to avoid
     * arithmetic in the view.
     */
    public String getIntervalText() {
        int s = intervalInSeconds;
        if (s % 86_400 == 0) {
            return plural(s / 86_400, "day");
        }
        if (s % 3_600 == 0) {
            return plural(s / 3_600, "hour");
        }
        return plural(s / 60, "minute");
    }

    private static String plural(int value, String unit) {
        return value + " " + unit + (value == 1 ? "" : "s");
    }
}
