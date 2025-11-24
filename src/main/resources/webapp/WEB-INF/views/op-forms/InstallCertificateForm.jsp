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
<form:form action="${ctxPath}/manager/operations/${opVersion}/security/InstallCertificate" 
           modelAttribute="params" 
           method="post" 
           enctype="multipart/form-data">
    <section><span>Charge Points with OCPP ${opVersion}</span></section>
    <%@ include file="../00-cp-multiple.jsp" %>
    
    <section><span>Certificate Parameters</span></section>
    <table class="userInput">
        <tr>
            <td>Certificate Type:</td>
            <td>
                <form:select path="certificateType">
                    <form:option value="" label="-- Select Certificate Type --" />
                    <c:forEach items="${certificateTypes}" var="type">
                        <form:option value="${type}" label="${type.value()}" />
                    </c:forEach>
                </form:select>
            </td>
        </tr>
        <tr>
            <td>Upload Certificate File (optional):</td>
            <td>
                <input type="file" id="certFile" name="certFile" accept=".pem,.crt,.cer" />
                <br/><small>Supported formats: .pem, .crt, .cer</small>
            </td>
        </tr>
        <tr>
            <td colspan="2"><hr style="border: 1px solid #ddd;" /></td>
        </tr>
        <tr>
            <td>Or Paste Certificate (PEM format):</td>
            <td>
                <form:textarea path="certificate" id="certificate" rows="12" cols="80" 
                              placeholder="-----BEGIN CERTIFICATE-----&#10;MIIDXTCCAkWgAwIBAgIJAKL0UG...&#10;-----END CERTIFICATE-----" />
                <br/>
                <span id="charCount" style="font-size: 11px; color: gray;">0 / 5,500 characters</span>
                <span id="certStatus" style="font-size: 11px; margin-left: 20px;"></span>
            </td>
        </tr>
        <tr>
            <td></td>
            <td>
                <div class="info-message">
                    <strong>Note:</strong> Certificate must be in PEM format with 
                    <code>-----BEGIN CERTIFICATE-----</code> and 
                    <code>-----END CERTIFICATE-----</code> markers.
                    Maximum length: 5,500 characters (OCPP 1.6 specification).
                </div>
            </td>
        </tr>
        <tr>
            <td></td>
            <td><div class="submit-button"><input type="submit" value="Install Certificate"></div></td>
        </tr>
    </table>
</form:form>

<style>
.info-message {
    background-color: #e7f3ff;
    border-left: 4px solid #2196F3;
    padding: 10px;
    margin-top: 10px;
    font-size: 12px;
}
.info-message code {
    background-color: #f4f4f4;
    padding: 2px 4px;
    border-radius: 3px;
    font-family: 'Courier New', monospace;
}
</style>

