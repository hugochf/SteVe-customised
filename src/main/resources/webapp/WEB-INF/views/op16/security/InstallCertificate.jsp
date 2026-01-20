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
                    $('#certificate').val(e.target.result);
                    updateCharCount();
                    validateCertificate();
                };
                reader.readAsText(file);
            }
        });

        // Character counter
        $('#certificate').on('input', function() {
            updateCharCount();
            validateCertificate();
        });

        function updateCharCount() {
            var length = $('#certificate').val().length;
            $('#charCount').text(length + ' / 5,500 characters');
            if (length > 5500) {
                $('#charCount').css('color', 'red');
            } else {
                $('#charCount').css('color', 'green');
            }
        }

        function validateCertificate() {
            var cert = $('#certificate').val();
            if (cert.includes('-----BEGIN CERTIFICATE-----') && 
                cert.includes('-----END CERTIFICATE-----')) {
                $('#certStatus').html('&#x2713; Valid PEM format').css('color', 'green');
            } else if (cert.length > 0) {
                $('#certStatus').html('&#x2717; Invalid format').css('color', 'red');
            } else {
                $('#certStatus').html('');
            }
        }

        updateCharCount();
    });
</script>
<div class="content">
<%
    // Set current page for menu highlighting
    request.setAttribute("currentPage", "InstallCertificate");
%>
<%@ include file="00-left-menu.jsp" %>
<div class="op16-content">
	<%@ include file="../../op-forms/InstallCertificateForm.jsp" %>
</div></div>
<%@ include file="../../00-footer.jsp" %>

