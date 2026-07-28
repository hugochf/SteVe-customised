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
package de.rwth.idsg.steve.service;

import com.google.common.util.concurrent.Striped;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.net.ftp.FTP;
import org.apache.commons.net.ftp.FTPClient;
import org.apache.commons.net.ftp.FTPReply;
import org.apache.commons.net.ftp.FTPSClient;
import org.joda.time.DateTime;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.OutputStream;
import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.locks.Lock;

/**
 * Appends scheduled DataTransfer replies to a file on an FTP/FTPS server.
 *
 * <p>This is the one place in SteVe that acts as an FTP client. Every other "FTP" in the product is a
 * URL handed to a charge point, which uploads from its own network; here the reply arrives at SteVe,
 * so SteVe has to write it out.
 *
 * <p>One file per charge box per day, so concurrent schedules for different chargers never contend
 * and the destination stays browsable.
 */
@Slf4j
@Service
public class FtpArchiveWriter {

    private static final int CONNECT_TIMEOUT_MS = 15_000;
    private static final int DATA_TIMEOUT_MS = 15_000;

    /** Serialises appends per charge box, so a scheduled run and a manual test cannot interleave. */
    private final Striped<Lock> locks = Striped.lock(16);

    /**
     * Appends one line. Throws on any failure so the caller can spool and retry - a lost reply cannot
     * be recovered, since unlike a diagnostics file the charge point will not re-send it.
     */
    public void append(String ftpUrl, String chargeBoxId, String line) throws IOException {
        Target t = Target.parse(ftpUrl);
        String remoteName = "datatransfer-%s-%s.txt".formatted(chargeBoxId, DateTime.now().toString("yyyyMMdd"));

        Lock lock = locks.get(chargeBoxId);
        lock.lock();
        try {
            doAppend(t, remoteName, line);
        } finally {
            lock.unlock();
        }
    }

    private void doAppend(Target t, String remoteName, String line) throws IOException {
        FTPClient client = t.secure ? new FTPSClient() : new FTPClient();
        client.setConnectTimeout(CONNECT_TIMEOUT_MS);
        client.setDefaultTimeout(CONNECT_TIMEOUT_MS);

        try {
            client.connect(t.host, t.port);
            if (!FTPReply.isPositiveCompletion(client.getReplyCode())) {
                throw new IOException("FTP server refused connection: " + client.getReplyString());
            }
            client.setDataTimeout(java.time.Duration.ofMillis(DATA_TIMEOUT_MS));

            if (!client.login(t.user, t.password)) {
                throw new IOException("FTP login failed for user '" + t.user + "': " + client.getReplyString());
            }

            client.enterLocalPassiveMode();
            client.setFileType(FTP.BINARY_FILE_TYPE);
            client.setControlEncoding(StandardCharsets.UTF_8.name());

            if (t.directory != null && !t.directory.isEmpty() && !"/".equals(t.directory)
                && !client.changeWorkingDirectory(t.directory)) {
                throw new IOException("Cannot change to FTP directory '" + t.directory + "': " + client.getReplyString());
            }

            // APPE creates the file when absent, so no separate existence check is needed
            try (OutputStream os = client.appendFileStream(remoteName)) {
                if (os == null) {
                    throw new IOException("FTP server rejected append to '" + remoteName + "': " + client.getReplyString());
                }
                os.write((line + "\r\n").getBytes(StandardCharsets.UTF_8));
            }
            if (!client.completePendingCommand()) {
                throw new IOException("FTP append did not complete for '" + remoteName + "': " + client.getReplyString());
            }
        } finally {
            quietLogoutAndDisconnect(client);
        }
    }

    private static void quietLogoutAndDisconnect(FTPClient client) {
        try {
            if (client.isConnected()) {
                client.logout();
            }
        } catch (IOException e) {
            log.debug("Ignoring FTP logout failure", e);
        }
        try {
            if (client.isConnected()) {
                client.disconnect();
            }
        } catch (IOException e) {
            log.debug("Ignoring FTP disconnect failure", e);
        }
    }

    /**
     * ftp://user:pass@host:21/some/dir/ split into its parts. Credentials are percent-decoded, so a
     * password containing e.g. '@' can be entered as %40.
     */
    private record Target(boolean secure, String host, int port, String user, String password, String directory) {

        static Target parse(String ftpUrl) throws IOException {
            URI uri;
            try {
                uri = new URI(ftpUrl.trim());
            } catch (Exception e) {
                throw new IOException("Malformed FTP archive URL: " + ftpUrl, e);
            }

            String scheme = uri.getScheme() == null ? "" : uri.getScheme().toLowerCase();
            boolean secure = "ftps".equals(scheme);
            if (!secure && !"ftp".equals(scheme)) {
                throw new IOException("FTP archive URL must use ftp:// or ftps://, got: " + scheme);
            }
            if (uri.getHost() == null) {
                throw new IOException("FTP archive URL has no host: " + ftpUrl);
            }

            String user = "anonymous";
            String password = "steve@localhost";
            String userInfo = uri.getUserInfo();
            if (userInfo != null && !userInfo.isEmpty()) {
                int idx = userInfo.indexOf(':');
                if (idx >= 0) {
                    user = decode(userInfo.substring(0, idx));
                    password = decode(userInfo.substring(idx + 1));
                } else {
                    user = decode(userInfo);
                    password = "";
                }
            }

            int port = uri.getPort() > 0 ? uri.getPort() : 21;
            String dir = uri.getPath() == null ? "" : uri.getPath();
            return new Target(secure, uri.getHost(), port, user, password, dir);
        }

        private static String decode(String s) {
            return URLDecoder.decode(s, StandardCharsets.UTF_8);
        }
    }
}
