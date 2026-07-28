<%--

    SteVe - SteckdosenVerwaltung - https://github.com/steve-community/steve
    Copyright (C) 2013-2025 SteVe Community Team
    All Rights Reserved.

    This program is free software: you can redistribute it and/or modify
    it under the terms of the GNU General Public License as published by
    the Free Software Foundation, either version 3 of the License, or
    (at your option) any later version.

    This program is distributed in the hope that it will be useful,
    but WITHOUT ANY WARRANTY; without even the implied warranty of
    MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
    GNU General Public License for more details.

    You should have received a copy of the GNU General Public License
    along with this program.  If not, see <https://www.gnu.org/licenses/>.

--%>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.fmt" prefix="fmt" %>

<form:form action="${ctxPath}/manager/operations/${opVersion}/GetDiagnosticsInterval" modelAttribute="params">
    <section><span>Charge Points with OCPP ${opVersion}</span></section>
    <table class="userInput">
        <tr>
            <td style="vertical-align:top">
                <input type="button" value="Select All" onClick="selectAll(document.getElementById('chargeBoxIdList'))"><input type="button" value="Select None" onClick="selectNone(document.getElementById('chargeBoxIdList'))">
            </td>
            <td>
                <form:select path="chargeBoxIdList" size="5" multiple="true">
                    <c:forEach items="${cpList}" var="cp">
                        <form:option value="${cp.chargeBoxId}" label="${cp.chargeBoxId}"/>
                    </c:forEach>
                </form:select>
            </td>
        </tr>
    </table>
    <br>

    <section><span>Interval</span></section>
    <table class="userInput">
        <tr>
            <td>Repeat every:</td>
            <td>
                <select id="intervalPreset" onchange="applyIntervalPreset()">
                    <option value="5,MINUTES">5 minutes</option>
                    <option value="10,MINUTES">10 minutes</option>
                    <option value="20,MINUTES">20 minutes</option>
                    <option value="30,MINUTES" selected>30 minutes</option>
                    <option value="45,MINUTES">45 minutes</option>
                    <option value="1,HOURS">1 hour</option>
                    <option value="2,HOURS">2 hours</option>
                    <option value="6,HOURS">6 hours</option>
                    <option value="12,HOURS">12 hours</option>
                    <option value="1,DAYS">1 day</option>
                    <option value="7,DAYS">7 days</option>
                    <option value="custom">Custom...</option>
                </select>
            </td>
        </tr>
        <tr id="customIntervalRow" style="display:none">
            <td>Custom interval:</td>
            <td>
                <form:input path="intervalValue" size="6"/>
                <form:select path="intervalUnit">
                    <c:forEach items="${intervalUnits}" var="u">
                        <form:option value="${u.value}" label="${u.text}"/>
                    </c:forEach>
                </form:select>
                <span class="tinyDesc">minimum 5 minutes</span>
            </td>
        </tr>
    </table>
    <br>

    <section><span>Parameters</span></section>
    <table class="userInput">
        <tr><td>Location (directory URI):</td><td><form:input path="location" /></td></tr>
        <tr><td>Retries (integer):</td><td><form:input path="retries" placeholder="optional" /></td></tr>
        <tr><td>Retry Interval (integer):</td><td><form:input path="retryInterval" placeholder="optional" /></td></tr>
    </table>
    <br>

    <section><span>Active Period (optional)</span></section>
    <table class="userInput">
        <tr>
            <td>Active From:</td>
            <td><form:input path="activeFrom" placeholder="optional - leave empty to start now" cssClass="dateTimePicker"/></td>
        </tr>
        <tr>
            <td>Active Until:</td>
            <td><form:input path="activeUntil" placeholder="optional - leave empty to run forever" cssClass="dateTimePicker"/></td>
        </tr>
        <tr>
            <td></td>
            <td><span class="tinyDesc">Bounds when the recurring job runs. These are not the OCPP log-data range fields on the one-shot Get Diagnostics page.</span></td>
        </tr>
        <tr><td></td><td><div class="submit-button"><input type="submit" value="Save Schedule"></div></td></tr>
    </table>
</form:form>

<script type="text/javascript">
    function applyIntervalPreset() {
        var sel = document.getElementById('intervalPreset');
        var row = document.getElementById('customIntervalRow');
        var v = sel.options[sel.selectedIndex].value;
        if (v === 'custom') {
            row.style.display = '';
            return;
        }
        row.style.display = 'none';
        var parts = v.split(',');
        document.getElementById('intervalValue').value = parts[0];
        document.getElementById('intervalUnit').value = parts[1];
    }
    // seed the hidden fields from the default preset on first load
    applyIntervalPreset();
</script>

<section><span>Configured Schedules</span></section>
<c:choose>
    <c:when test="${empty schedules}">
        <div class="tinyDesc">No interval is configured for any charge point yet.</div>
    </c:when>
    <c:otherwise>
        <table class="res">
            <thead>
                <tr>
                    <th>Charge Point</th>
                    <th>Interval</th>
                    <th>Active Period</th>
                    <th>Status</th>
                    <th>Next Run</th>
                    <th>Last Run</th>
                    <th>Last Result</th>
                    <th>Upload</th>
                    <th></th>
                </tr>
            </thead>
            <tbody>
            <c:forEach items="${schedules}" var="s">
                <tr>
                    <td>${s.chargeBoxId}</td>
                    <td>${s.intervalText}</td>
                    <td>
                        <c:if test="${empty s.activeFrom and empty s.activeUntil}"><span class="tinyDesc">always</span></c:if>
                        <c:if test="${not empty s.activeFrom}">from <fmt:formatDate value="${s.activeFrom.toDate()}" pattern="yyyy-MM-dd HH:mm"/><br></c:if>
                        <c:if test="${not empty s.activeUntil}">until <fmt:formatDate value="${s.activeUntil.toDate()}" pattern="yyyy-MM-dd HH:mm"/></c:if>
                    </td>
                    <td>
                        <c:choose>
                            <c:when test="${s.enabled}"><b>Active</b></c:when>
                            <c:otherwise>Paused</c:otherwise>
                        </c:choose>
                        <c:if test="${s.consecutiveFailures > 0}">
                            <br><span class="tinyDesc">${s.consecutiveFailures} consecutive failures</span>
                        </c:if>
                    </td>
                    <td>
                        <c:if test="${s.enabled and not empty s.nextFireAt}">
                            <fmt:formatDate value="${s.nextFireAt.toDate()}" pattern="yyyy-MM-dd HH:mm"/>
                        </c:if>
                    </td>
                    <td>
                        <c:if test="${not empty s.lastFiredAt}">
                            <fmt:formatDate value="${s.lastFiredAt.toDate()}" pattern="yyyy-MM-dd HH:mm"/>
                        </c:if>
                    </td>
                    <td>
                        <c:choose>
                            <c:when test="${not empty s.lastTaskId}">
                                <a href="${ctxPath}/manager/operations/tasks/${s.lastTaskId}">${s.lastStatus}</a>
                            </c:when>
                            <c:otherwise>${s.lastStatus}</c:otherwise>
                        </c:choose>
                        <c:if test="${not empty s.lastError}">
                            <br><span class="tinyDesc">${s.lastError}</span>
                        </c:if>
                    </td>
                    <td>
                        ${s.chargeBoxDiagnosticsStatus}
                        <c:if test="${not empty s.chargeBoxDiagnosticsTimestamp}">
                            <br><span class="tinyDesc"><fmt:formatDate value="${s.chargeBoxDiagnosticsTimestamp.toDate()}" pattern="yyyy-MM-dd HH:mm"/></span>
                        </c:if>
                    </td>
                    <td style="white-space:nowrap">
                        <form:form action="${ctxPath}/manager/operations/${opVersion}/GetDiagnosticsInterval/${s.diagnosticsSchedulePk}/test" method="post" cssStyle="display:inline">
                            <input type="submit" value="Test Now">
                        </form:form>
                        <form:form action="${ctxPath}/manager/operations/${opVersion}/GetDiagnosticsInterval/${s.diagnosticsSchedulePk}/toggle" method="post" cssStyle="display:inline">
                            <input type="hidden" name="enabled" value="${s.enabled ? 'false' : 'true'}">
                            <input type="submit" value="${s.enabled ? 'Pause' : 'Resume'}">
                        </form:form>
                        <form:form action="${ctxPath}/manager/operations/${opVersion}/GetDiagnosticsInterval/${s.diagnosticsSchedulePk}/delete" method="post" cssStyle="display:inline">
                            <input type="submit" value="Cancel" onclick="return confirm('Cancel the diagnostics interval for ${s.chargeBoxId}?')">
                        </form:form>
                    </td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </c:otherwise>
</c:choose>
