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
<%@ include file="../../00-op-bind-errors.jsp" %>
<script type="text/javascript">
    $(document).ready(function() {
        // File upload handler
        $('#certFile').on('change', function() {
            var file = this.files[0];
            if (file) {
                var reader = new FileReader();
                reader.onload = function(e) {
                    $('#certContent').val(e.target.result);
                };
                reader.readAsText(file);
            }
        });

        // Extract hashes from certificate
        $('#extractBtn').click(function() {
            var cert = $('#certContent').val();
            if (!cert || cert.trim().length === 0) {
                alert('Please paste or upload a certificate first.');
                return;
            }

            $('#extractBtn').prop('disabled', true).val('Extracting...');
            $('#extractStatus').html('<span style="color: blue;">Processing...</span>');

            var token = $("input[name='_csrf']").val();

            $.ajax({
                url: '${ctxPath}/manager/operations/v1.6/security/extractHashData',
                type: 'POST',
                contentType: 'application/json',
                data: JSON.stringify({ certificate: cert }),
                headers: {
                    'X-CSRF-TOKEN': token
                },
                success: function(data) {
                    // Populate form fields
                    $('#hashAlgorithm').val('SHA_256');
                    $('#issuerNameHash').val(data.issuerNameHash);
                    $('#issuerKeyHash').val(data.issuerKeyHash);
                    $('#serialNumber').val(data.serialNumber);
                    
                    $('#extractStatus').html('<span style="color: green;">&#x2713; Extracted successfully!</span>');
                    
                    // Scroll to hash data section
                    $('html, body').animate({
                        scrollTop: $('#hashAlgorithm').offset().top - 150
                    }, 500);
                },
                error: function(xhr) {
                    var errorMsg = xhr.responseText || 'Extraction failed';
                    $('#extractStatus').html('<span style="color: red;">&#x2717; ' + errorMsg + '</span>');
                },
                complete: function() {
                    $('#extractBtn').prop('disabled', false).val('Extract Hash Data');
                }
            });
        });

        // Validate hex input
        function validateHexInput(input) {
            var value = $(input).val();
            var hexPattern = /^[0-9a-fA-F]*$/;
            if (!hexPattern.test(value)) {
                $(input).css('border', '2px solid red');
                $(input).next('.validation-msg').remove();
                $(input).after('<span class="validation-msg" style="color: red; font-size: 11px;">Only hex characters (0-9, A-F)</span>');
            } else {
                $(input).css('border', '1px solid #ccc');
                $(input).next('.validation-msg').remove();
            }
        }

        $('#issuerNameHash, #issuerKeyHash, #serialNumber').on('input', function() {
            validateHexInput(this);
        });
    });
</script>
<div class="content">
<%
    // Set current page for menu highlighting
    request.setAttribute("currentPage", "DeleteCertificate");
%>
<%@ include file="00-left-menu.jsp" %>
<div class="op16-content">
    <section><span>Delete Certificate (OCPP 1.6 Security Whitepaper - Use Case N12)</span></section>

    <form:form action="${ctxPath}/manager/operations/${opVersion}/security/DeleteCertificate" 
               modelAttribute="params" 
               method="post">
        
        <section><span>Charge Points with OCPP ${opVersion}</span></section>
        <%@ include file="../../00-cp-multiple.jsp" %>
        
        <!-- Certificate Auto-Extract Section -->
        <section><span>Auto-Extract from Certificate (Optional)</span></section>
        <table class="userInput">
            <tr>
                <td>Upload File or Paste PEM:</td>
                <td>
                    <input type="file" id="certFile" accept=".pem,.crt,.cer" style="margin-bottom: 8px;" />
                    <textarea id="certContent" rows="6" cols="80" 
                              placeholder="Or paste certificate here: -----BEGIN CERTIFICATE----- ..."></textarea>
                </td>
            </tr>
            <tr>
                <td></td>
                <td>
                    <input type="button" id="extractBtn" value="Extract Hash Data" 
                           style="padding: 8px 20px; cursor: pointer;" />
                    <span id="extractStatus" style="margin-left: 15px; font-size: 13px;"></span>
                </td>
            </tr>
        </table>

        <!-- Certificate Identification Section -->
        <section><span>Certificate Identification (Hash Data)</span></section>
        <table class="userInput">
            <tr>
                <td>Hash Algorithm:</td>
                <td>
                    <form:select path="hashAlgorithm" id="hashAlgorithm">
                        <form:option value="" label="-- Select --" />
                        <c:forEach items="${hashAlgorithms}" var="algo">
                            <form:option value="${algo}" label="${algo.value()}" />
                        </c:forEach>
                    </form:select>
                </td>
            </tr>
            <tr>
                <td>Issuer Name Hash:</td>
                <td>
                    <form:input path="issuerNameHash" id="issuerNameHash" maxlength="128" size="70" />
                </td>
            </tr>
            <tr>
                <td>Issuer Key Hash:</td>
                <td>
                    <form:input path="issuerKeyHash" id="issuerKeyHash" maxlength="128" size="70" />
                </td>
            </tr>
            <tr>
                <td>Serial Number:</td>
                <td>
                    <form:input path="serialNumber" id="serialNumber" maxlength="40" size="50" />
                </td>
            </tr>
            <tr>
                <td></td>
                <td><div class="submit-button"><input type="submit" value="Delete Certificate"></div></td>
            </tr>
        </table>
    </form:form>
</div></div>

<style>
input[type="text"], textarea {
    font-family: 'Courier New', monospace;
    font-size: 12px;
}
textarea {
    width: 100%;
    box-sizing: border-box;
}
</style>

<%@ include file="../../00-footer.jsp" %>
