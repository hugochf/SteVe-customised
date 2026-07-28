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
 * Form backing the recurring ("interval") Get Diagnostics page.
 *
 * <p>Deliberately NOT reusing {@link GetDiagnosticsParams}: that class carries {@code @Past} on its
 * start/stop fields, because there they bound the OCPP log-data range. Here the window bounds when
 * the recurring job is active, which is by definition in the future.
 */
@Getter
@Setter
public class DiagnosticsScheduleForm {

    /**
     * Smallest interval we allow. GetDiagnostics makes the charge point bundle and upload a log
     * archive, often over a metered link, so a tighter loop is almost never what the operator wants.
     */
    public static final int MIN_INTERVAL_IN_SECONDS = 300;

    @NotEmpty(message = "Please select at least one charge point")
    private List<String> chargeBoxIdList;

    @NotBlank(message = "Location is required")
    @Pattern(regexp = "\\S+", message = "Location cannot contain any whitespace")
    private String location;

    @Min(value = 1, message = "Retries must be at least {value}")
    private Integer retries;

    @Min(value = 1, message = "Retry Interval must be at least {value}")
    private Integer retryInterval;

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
