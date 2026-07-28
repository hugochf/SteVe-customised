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
package de.rwth.idsg.steve.web.dto.ocpp;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;
import org.joda.time.DateTime;

import java.util.List;

/**
 * Form backing the recurring ("interval") Data Transfer page.
 *
 * <p>OCPP's DataTransfer is one-shot, so the repetition is driven server-side. Unlike
 * {@link DiagnosticsScheduleForm}, the charge point answers in the response rather than uploading a
 * file, so this form also carries the archive destination.
 */
@Getter
@Setter
public class DataTransferScheduleForm {

    /** @see DiagnosticsScheduleForm#MIN_INTERVAL_IN_SECONDS */
    public static final int MIN_INTERVAL_IN_SECONDS = 300;

    @NotEmpty(message = "Please select at least one charge point")
    private List<String> chargeBoxIdList;

    @NotBlank(message = "Vendor ID is required")
    private String vendorId;

    private String messageId;

    /**
     * Sent to the charge point verbatim. Deliberately unvalidated and untrimmed: this is a
     * vendor-specific payload and some vendors substitute characters for quotes to avoid
     * double-escaping inside the OCPP-J envelope, so it must survive byte-for-byte.
     */
    private String data;

    @NotBlank(message = "FTP archive URL is required")
    @Pattern(regexp = "^ftps?://\\S+$", message = "FTP archive URL must start with ftp:// or ftps:// and contain no whitespace")
    private String ftpUrl;

    @NotNull(message = "Interval is required")
    @Min(value = 1, message = "Interval must be at least {value}")
    private Integer intervalValue;

    @NotNull(message = "Interval unit is required")
    private IntervalUnit intervalUnit;

    /** Optional. Empty means "start immediately". */
    private DateTime activeFrom;

    /** Optional. Empty means "run forever". */
    private DateTime activeUntil;

    public int getIntervalInSeconds() {
        return intervalValue * intervalUnit.getSeconds();
    }

    @AssertTrue(message = "Interval must be at least 5 minutes")
    public boolean isIntervalSane() {
        if (intervalValue == null || intervalUnit == null) {
            return true; // let the @NotNull messages speak instead
        }
        return getIntervalInSeconds() >= MIN_INTERVAL_IN_SECONDS;
    }

    @AssertTrue(message = "Active Until must be after Active From")
    public boolean isWindowValid() {
        return !(activeFrom != null && activeUntil != null) || activeUntil.isAfter(activeFrom);
    }

    @AssertTrue(message = "Active Until must be in the future")
    public boolean isWindowNotAlreadyOver() {
        return activeUntil == null || activeUntil.isAfterNow();
    }
}
