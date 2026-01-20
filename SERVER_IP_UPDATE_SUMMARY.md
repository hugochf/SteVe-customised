# Server IP Address Update Summary

**Date:** December 2, 2025  
**Previous IP:** 54.199.167.120  
**New IP:** 57.180.58.162

---

## Changes Made

### 1. ✅ SSL Certificates Updated

**Certificate Configuration File:**
- Updated: `/opt/steve/certs/server-ext.cnf`
- Changed IP.1 from 54.199.167.120 to 57.180.58.162

**Certificates Regenerated:**
```bash
# Generated new CSR with new IP
openssl req -new -key server-key.pem -out server.csr \
  -subj "/C=US/ST=State/L=City/O=SteVe OCPP/OU=Charging/CN=57.180.58.162"

# Signed new certificate
openssl x509 -req -in server.csr -CA ca-root-cert.pem -CAkey ca-root-key.pem \
  -CAcreateserial -out server-cert.pem -days 365 -sha256 -extfile server-ext.cnf

# Created new keystore
openssl pkcs12 -export -out steve-keystore.p12 -inkey server-key.pem \
  -in server-cert.pem -certfile ca-root-cert.pem -name steve
```

**New Certificate Details:**
- **Subject:** CN=57.180.58.162
- **Issuer:** CN=SteVe Root CA
- **Valid From:** Dec 2, 2025
- **Valid Until:** Dec 2, 2026
- **Subject Alternative Names:**
  - DNS: localhost
  - IP: 57.180.58.162 (NEW)
  - IP: 172.31.45.131 (private IP)
  - IP: 127.0.0.1 (localhost)

**Certificate Files Updated:**
- ✅ `/opt/steve/certs/server-cert.pem` - New server certificate
- ✅ `/opt/steve/certs/steve-keystore.p12` - New Java keystore
- ✅ `/opt/steve/certs/server.csr` - New certificate signing request
- ⚠️ `/opt/steve/certs/ca-root-cert.pem` - Root CA unchanged (still valid)
- ⚠️ `/opt/steve/certs/ca-root-key.pem` - Root CA key unchanged

---

### 2. ✅ Documentation Updated

**Files Updated with New IP Address:**

#### Main Documentation
- ✅ `DELETE_CERTIFICATE_IMPLEMENTATION_COMPLETE.md`
- ✅ `RESTART_WORK_SUMMARY.md`
- ✅ `CERTIFICATE_EXPLANATION.md`
- ✅ `IMPLEMENTATION_COMPLETE.md`
- ✅ `QUICK_START_INSTALL_CERTIFICATE.md`
- ✅ `IMPLEMENTATION_STATUS.txt`

#### Prototype Documentation
- ✅ `prototype/QUICK-ACCESS.md`
- ✅ `prototype/INTEGRATION-COMPLETE.md`
- ✅ `prototype/INTEGRATION-OPTIONS.md`
- ✅ `prototype/EASIEST-SOLUTION.txt`
- ✅ `prototype/CORRECT-URL.txt`

**Total Files Updated:** 11 documentation files

---

### 3. ✅ Server Restarted

**PM2 Restart:**
```bash
pm2 restart steve
```

**Status:**
- Process ID: Updated
- Status: Online
- Uptime: Restarted successfully

---

## New Access URLs

### HTTPS (Secure - Recommended)
```
https://57.180.58.162:8443/steve
```

**Login Credentials:**
- Username: `admin`
- Password: `1234`

### HTTP (Insecure - For testing only)
```
http://57.180.58.162:8080/steve
```

---

## Feature URLs

### DeleteCertificate Operation
```
https://57.180.58.162:8443/steve/manager/operations/v1.6/security/DeleteCertificate
```

### InstallCertificate Operation
```
https://57.180.58.162:8443/steve/manager/operations/v1.6/security/InstallCertificate
```

### Certificate List
```
https://57.180.58.162:8443/steve/manager/operations/v1.6/security/certificates
```

---

## Certificate Validation

### Verify Certificate from Command Line

```bash
# Check certificate details
openssl x509 -in /opt/steve/certs/server-cert.pem -noout -text | grep -A3 "Subject Alternative"

# Test SSL connection
openssl s_client -connect 57.180.58.162:8443 -servername 57.180.58.162 < /dev/null

# Verify certificate with curl
curl -vk https://57.180.58.162:8443/steve 2>&1 | grep "subject\|issuer"
```

### Expected Output
```
Subject: CN=57.180.58.162
Issuer: CN=SteVe Root CA
Subject Alternative Names:
  - DNS:localhost
  - IP:57.180.58.162
  - IP:172.31.45.131
  - IP:127.0.0.1
```

---

## Browser Access

### First-Time Access Warning

When accessing `https://57.180.58.162:8443/steve` for the first time, browsers will show a security warning because the certificate is self-signed.

**To Proceed:**

#### Chrome/Edge
1. Click "Advanced"
2. Click "Proceed to 57.180.58.162 (unsafe)"

#### Firefox
1. Click "Advanced"
2. Click "Accept the Risk and Continue"

#### Safari
1. Click "Show Details"
2. Click "visit this website"

### Installing Root CA Certificate (Optional)

To avoid browser warnings, install the root CA certificate:

**Download Root CA:**
```bash
scp ubuntu@57.180.58.162:/opt/steve/certs/ca-root-cert.pem ~/ca-root-cert.pem
```

**Windows:**
1. Double-click `ca-root-cert.pem`
2. Click "Install Certificate"
3. Select "Trusted Root Certification Authorities"
4. Click "Finish"

**macOS:**
1. Double-click `ca-root-cert.pem`
2. Add to "System" keychain
3. Double-click certificate in Keychain Access
4. Set "When using this certificate" to "Always Trust"

**Linux:**
```bash
sudo cp ca-root-cert.pem /usr/local/share/ca-certificates/steve-ca.crt
sudo update-ca-certificates
```

---

## OCPP Charge Point Configuration

### WebSocket Connections

**OCPP 1.6 JSON WebSocket URLs:**

**Secure (WSS):**
```
wss://57.180.58.162:8443/steve/websocket/CentralSystemService/{chargePointId}
```

**Insecure (WS):**
```
ws://57.180.58.162:8080/steve/websocket/CentralSystemService/{chargePointId}
```

### SOAP Connections

**OCPP 1.6 SOAP URL:**
```
https://57.180.58.162:8443/steve/services/CentralSystemServiceOCPP16
```

**OCPP 1.5 SOAP URL:**
```
https://57.180.58.162:8443/steve/services/CentralSystemServiceOCPP15
```

**OCPP 1.2 SOAP URL:**
```
https://57.180.58.162:8443/steve/services/CentralSystemServiceOCPP12
```

---

## Verification Checklist

### ✅ Completed
- [x] Certificate configuration updated
- [x] New certificates generated
- [x] Keystore recreated
- [x] All documentation updated
- [x] Server restarted

### ⏳ Pending (Requires Manual Testing)
- [ ] Access HTTPS web UI from browser
- [ ] Verify certificate in browser
- [ ] Test InstallCertificate operation
- [ ] Test DeleteCertificate operation
- [ ] Test OCPP charge point connection
- [ ] Verify WebSocket connections work

---

## Troubleshooting

### Issue: Browser Shows Old Certificate

**Cause:** Browser cache  
**Solution:**
1. Clear browser cache
2. Use incognito/private mode
3. Restart browser

### Issue: "Connection Refused"

**Cause:** Server not running or firewall  
**Solution:**
```bash
# Check server status
pm2 status steve
pm2 logs steve

# Check if ports are open
sudo netstat -tlnp | grep :8443
sudo netstat -tlnp | grep :8080
```

### Issue: "Certificate Name Mismatch"

**Cause:** Accessing via different hostname  
**Solution:** Always use `57.180.58.162` or `localhost`

### Issue: OCPP Charge Point Can't Connect

**Check:**
1. Firewall rules allow incoming connections
2. Security group allows ports 8080 and 8443
3. Charge point configured with new IP
4. WebSocket URL is correct

---

## AWS Security Group

### Required Inbound Rules

Make sure AWS Security Group allows:

```
Type            Protocol  Port Range  Source
Custom TCP      TCP       8080        0.0.0.0/0  (HTTP)
Custom TCP      TCP       8443        0.0.0.0/0  (HTTPS)
SSH             TCP       22          Your-IP/32
```

### Command to Check
```bash
# From AWS CLI
aws ec2 describe-security-groups --group-ids <your-sg-id>
```

---

## Important Notes

### ⚠️ Self-Signed Certificate

The certificate is **self-signed**, meaning:
- ✅ Traffic is encrypted
- ⚠️ Identity is not verified by a trusted CA
- 🔔 Browsers will show warnings
- 💡 OK for internal/testing use
- ❌ Not recommended for public production

### 🔐 Certificate Expiry

**Valid Until:** December 2, 2026 (1 year)

**Set Reminder:** Regenerate certificate before December 2026

### 📋 Root CA Certificate

**Location:** `/opt/steve/certs/ca-root-cert.pem`

The Root CA certificate was **not regenerated** because:
- It's still valid
- Changing it would invalidate all certificates
- The new server certificate is properly signed by the existing CA

---

## Quick Access Commands

### Check Server Status
```bash
pm2 status steve
pm2 logs steve --lines 50
```

### View Certificate
```bash
openssl x509 -in /opt/steve/certs/server-cert.pem -noout -text
```

### Test HTTPS Connection
```bash
curl -k https://57.180.58.162:8443/steve
curl -k https://localhost:8443/steve
```

### Restart Server
```bash
pm2 restart steve
```

### View Logs
```bash
tail -f /home/ubuntu/logs/steve.log
```

---

## Summary

✅ **Server IP address successfully updated from 54.199.167.120 to 57.180.58.162**

**What Changed:**
- SSL certificates regenerated with new IP
- Keystore recreated
- All documentation updated
- Server restarted

**What Stayed the Same:**
- Root CA certificate (still valid)
- Database (unchanged)
- Application code (unchanged)
- Configuration (except IP in certificates)

**Next Steps:**
1. Access web UI at: `https://57.180.58.162:8443/steve`
2. Test InstallCertificate feature
3. Test DeleteCertificate feature
4. Update OCPP charge points with new IP
5. Test charge point connections

---

**Update Date:** December 2, 2025  
**Updated By:** AI Assistant  
**Status:** ✅ Complete - Ready for testing  
**New Server URL:** https://57.180.58.162:8443/steve
