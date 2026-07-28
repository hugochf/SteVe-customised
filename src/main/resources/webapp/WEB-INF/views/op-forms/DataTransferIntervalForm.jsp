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

<form:form action="${ctxPath}/manager/operations/${opVersion}/DataTransferInterval" modelAttribute="params">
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
                    <option value="30,MINUTES">30 minutes</option>
                    <option value="45,MINUTES">45 minutes</option>
                    <option value="1,HOURS" selected>1 hour</option>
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
        <tr><td>Vendor ID (String):</td><td><form:input path="vendorId" /></td></tr>
        <tr><td>Message ID (String):</td><td><form:input path="messageId" placeholder="optional" /></td></tr>
        <tr><td>Data (Text):</td><td><form:textarea path="data" placeholder="optional" /></td></tr>
        <tr>
            <td></td>
            <td><span class="tinyDesc">Sent to the charge point exactly as typed. No parsing or re-encoding is applied.</span></td>
        </tr>
    </table>
    <br>

    <section><span>Reply Archive</span></section>
    <table class="userInput">
        <tr><td>FTP URL:</td><td><form:input path="ftpUrl" placeholder="ftp://user:password@host:21/log/" size="52"/></td></tr>
        <tr>
            <td></td>
            <td><span class="tinyDesc">Every reply is appended to <i>datatransfer-&lt;chargeBoxId&gt;-&lt;yyyyMMdd&gt;.txt</i> in this directory, one line per reply.
                If the server is unreachable the reply is spooled locally and retried, so nothing is lost.
                Credentials are stored in the database &mdash; prefer ftps:// and a write-only account.</span></td>
        </tr>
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
                    <th>Payload</th>
                    <th>Status</th>
                    <th>Next Run</th>
                    <th>Last Reply</th>
                    <th>Archive</th>
                    <th></th>
                </tr>
            </thead>
            <tbody>
            <c:forEach items="${schedules}" var="s">
                <tr>
                    <td>${s.chargeBoxId}</td>
                    <td>
                        ${s.intervalText}
                        <c:if test="${not empty s.activeFrom or not empty s.activeUntil}">
                            <br><span class="tinyDesc">
                            <c:if test="${not empty s.activeFrom}">from <fmt:formatDate value="${s.activeFrom.toDate()}" pattern="yyyy-MM-dd HH:mm"/> </c:if>
                            <c:if test="${not empty s.activeUntil}">until <fmt:formatDate value="${s.activeUntil.toDate()}" pattern="yyyy-MM-dd HH:mm"/></c:if>
                            </span>
                        </c:if>
                    </td>
                    <td>
                        <span class="tinyDesc">${s.vendorId}<c:if test="${not empty s.messageId}"> / ${s.messageId}</c:if></span>
                        <br>${s.data}
                    </td>
                    <td>
                        <c:choose>
                            <c:when test="${s.enabled}"><b>Active</b></c:when>
                            <c:otherwise>Paused</c:otherwise>
                        </c:choose>
                        <c:if test="${not empty s.lastStatus}">
                            <br><span class="tinyDesc">
                            <c:choose>
                                <c:when test="${not empty s.lastTaskId}">
                                    <a href="${ctxPath}/manager/operations/tasks/${s.lastTaskId}">${s.lastStatus}</a>
                                </c:when>
                                <c:otherwise>${s.lastStatus}</c:otherwise>
                            </c:choose>
                            </span>
                        </c:if>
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
                        <c:if test="${not empty s.lastReplyAt}">
                            <fmt:formatDate value="${s.lastReplyAt.toDate()}" pattern="yyyy-MM-dd HH:mm:ss"/>
                            <br><span class="tinyDesc">${s.lastReplyExcerpt}</span>
                        </c:if>
                    </td>
                    <td>
                        ${s.lastArchiveStatus}
                        <c:if test="${not empty s.lastArchiveError}">
                            <br><span class="tinyDesc">${s.lastArchiveError}</span>
                        </c:if>
                        <br><span class="tinyDesc">${s.ftpUrlMasked}</span>
                    </td>
                    <td style="white-space:nowrap">
                        <form:form action="${ctxPath}/manager/operations/${opVersion}/DataTransferInterval/${s.dataTransferSchedulePk}/test" method="post" cssStyle="display:inline">
                            <input type="submit" value="Test Now">
                        </form:form>
                        <form:form action="${ctxPath}/manager/operations/${opVersion}/DataTransferInterval/${s.dataTransferSchedulePk}/toggle" method="post" cssStyle="display:inline">
                            <input type="hidden" name="enabled" value="${s.enabled ? 'false' : 'true'}">
                            <input type="submit" value="${s.enabled ? 'Pause' : 'Resume'}">
                        </form:form>
                        <form:form action="${ctxPath}/manager/operations/${opVersion}/DataTransferInterval/${s.dataTransferSchedulePk}/delete" method="post" cssStyle="display:inline">
                            <input type="submit" value="Cancel" onclick="return confirm('Cancel the data transfer interval for ${s.chargeBoxId}?')">
                        </form:form>
                    </td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </c:otherwise>
</c:choose>
