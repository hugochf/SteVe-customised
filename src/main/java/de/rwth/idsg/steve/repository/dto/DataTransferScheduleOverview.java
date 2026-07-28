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
 * One row of the "interval Data Transfer" overview table.
 */
@Getter
@Builder
public class DataTransferScheduleOverview {

    private final int dataTransferSchedulePk;
    private final String chargeBoxId;
    private final String vendorId;
    private final String messageId;
    private final String data;
    private final String ftpUrl;
    private final int intervalInSeconds;
    private final DateTime activeFrom;
    private final DateTime activeUntil;
    private final boolean enabled;
    private final DateTime nextFireAt;
    private final DateTime lastFiredAt;
    private final Integer lastTaskId;
    private final String lastStatus;
    private final String lastError;
    private final DateTime lastReplyAt;
    private final String lastReplyStatus;
    private final String lastReplyExcerpt;
    private final String lastArchiveStatus;
    private final String lastArchiveError;
    private final int consecutiveFailures;

    /** Human readable interval, e.g. "30 minutes". Keeps arithmetic out of the JSP. */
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

    /**
     * The archive URL with any password blanked out, so credentials are not rendered into the page.
     */
    public String getFtpUrlMasked() {
        if (ftpUrl == null) {
            return null;
        }
        return ftpUrl.replaceAll("(://[^:/@]+):[^@/]*@", "$1:****@");
    }

    private static String plural(int value, String unit) {
        return value + " " + unit + (value == 1 ? "" : "s");
    }
}
