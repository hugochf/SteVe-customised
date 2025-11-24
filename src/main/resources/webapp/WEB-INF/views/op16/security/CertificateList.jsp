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
<%@ include file="../../00-header.jsp" %>
<script type="text/javascript">
    $(document).ready(function() {
        // Auto-refresh every 5 seconds
        setTimeout(function() {
            location.reload();
        }, 5000);
    });
</script>
<div class="content">
    <section><span>
        Latest Certificate Installation
        <a class="tooltip" href="#"><img src="${ctxPath}/static/images/info.png" style="vertical-align:middle">
            <span>View the most recent certificate installation and its status. Page refreshes every 5 seconds.</span>
        </a>
    </span></section>
    
    <c:if test="${not empty successMessage}">
        <div class="success">${successMessage}</div>
    </c:if>
    
    <br>
    
    <c:choose>
        <c:when test="${latestCertificate != null}">
            <table class="res">
                <thead>
                    <tr>
                        <th>ID</th>
                        <th>Charge Box ID</th>
                        <th>Certificate Type</th>
                        <th>Status</th>
                        <th>Cert Length</th>
                        <th>Timestamp</th>
                        <th>Task ID</th>
                    </tr>
                </thead>
                <tbody>
                    <tr>
                        <td>${latestCertificate.certificateId}</td>
                        <td><a href="${ctxPath}/manager/chargepoints/details/${latestCertificate.chargeBoxId}">${latestCertificate.chargeBoxId}</a></td>
                        <td>${latestCertificate.certificateType}</td>
                        <td>
                            <c:choose>
                                <c:when test="${latestCertificate.installationStatus == 'ACCEPTED'}">
                                    <span style="color: green; font-weight: bold; font-size: 16px;">&#x2713; ACCEPTED</span>
                                </c:when>
                                <c:when test="${latestCertificate.installationStatus == 'REJECTED'}">
                                    <span style="color: red; font-weight: bold; font-size: 16px;">&#x2717; REJECTED</span>
                                </c:when>
                                <c:when test="${latestCertificate.installationStatus == 'FAILED'}">
                                    <span style="color: red; font-weight: bold; font-size: 16px;">&#x2717; FAILED</span>
                                </c:when>
                                <c:when test="${latestCertificate.installationStatus == 'PENDING'}">
                                    <span style="color: orange; font-size: 16px;">&#x23F3; PENDING</span>
                                </c:when>
                                <c:when test="${latestCertificate.installationStatus == 'ERROR'}">
                                    <span style="color: red; font-weight: bold; font-size: 16px;">&#x2717; ERROR</span>
                                </c:when>
                                <c:otherwise>
                                    ${latestCertificate.installationStatus}
                                </c:otherwise>
                            </c:choose>
                        </td>
                        <td>${latestCertificate.certificateData.length()} bytes</td>
                        <td data-sort-value="${latestCertificate.installedTimestamp.millis}">${latestCertificate.installedTimestamp}</td>
                        <td>
                            <c:if test="${latestCertificate.ocppTaskId != null}">
                                <a href="${ctxPath}/manager/operations/tasks/${latestCertificate.ocppTaskId}">${latestCertificate.ocppTaskId}</a>
                            </c:if>
                        </td>
                    </tr>
                </tbody>
            </table>
            
            <div style="margin-top: 15px; padding: 10px; background: #f9f9f9; border: 1px solid #ddd; border-radius: 5px; text-align: center;">
                <span style="font-size: 12px; color: #666;">&#x1F504; Page auto-refreshes every 5 seconds to update status</span>
            </div>
        </c:when>
        <c:otherwise>
            <div class="info-message" style="padding: 20px; background: #fff3cd; border: 1px solid #ffc107; border-radius: 5px; text-align: center;">
                <p style="font-size: 16px; margin: 0;">No certificates installed yet.</p>
            </div>
        </c:otherwise>
    </c:choose>
    
    <br>
    <div class="info-message" style="padding: 10px; background: #f0f8ff; border: 1px solid #ccc; border-radius: 5px;">
        <strong>Status Meanings:</strong>
        <ul style="margin: 10px 0;">
            <li><span style="color: green;">&#x2713; ACCEPTED</span> - Certificate successfully installed on the charger</li>
            <li><span style="color: red;">&#x2717; REJECTED</span> - Certificate rejected by charger (invalid format or incorrect)</li>
            <li><span style="color: red;">&#x2717; FAILED</span> - Installation failed due to technical error</li>
            <li><span style="color: orange;">&#x23F3; PENDING</span> - Waiting for charger response</li>
        </ul>
        <a href="${ctxPath}/manager/operations/v1.6/security/InstallCertificate" style="display: inline-block; margin-top: 10px; padding: 8px 15px; background: #4CAF50; color: white; text-decoration: none; border-radius: 4px;">
            + Install New Certificate
        </a>
    </div>
</div>
<%@ include file="../../00-footer.jsp" %>


