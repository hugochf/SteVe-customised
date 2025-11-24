# Quick Start: Install Certificate Feature

## 🚀 Accessing the Feature

### Step 1: Open SteVe Web Interface
```
URL: https://54.199.167.120:8443/steve
```

### Step 2: Login
```
Username: admin
Password: 1234
```

### Step 3: Navigate to Install Certificate
**Path:** Operations → OCPP 1.6 → Install Certificate

**Direct URL:**
```
https://54.199.167.120:8443/steve/manager/operations/v1.6/security/InstallCertificate
```

---

## 📝 How to Use

### Method 1: Upload Certificate File

1. Select one or more charge points (OCPP 1.6)
2. Click **"Choose File"** under "Upload Certificate File"
3. Select a `.pem`, `.crt`, or `.cer` file
4. The certificate content will auto-populate
5. Select **Certificate Type**:
   - `CentralSystemRootCertificate` (for CS authentication)
   - `ManufacturerRootCertificate` (for manufacturer authentication)
6. Click **"Install Certificate"**

### Method 2: Paste Certificate

1. Select one or more charge points (OCPP 1.6)
2. Paste your PEM-encoded certificate in the text area
   ```
   -----BEGIN CERTIFICATE-----
   MIIDXTCCAkWgAwIBAgIJAKL0UG...
   -----END CERTIFICATE-----
   ```
3. Verify the green checkmark appears (valid format)
4. Select **Certificate Type**
5. Click **"Install Certificate"**

---

## ✅ Validation

The form validates:
- ✅ PEM format (BEGIN/END CERTIFICATE markers)
- ✅ Maximum 5,500 characters
- ✅ Character count displayed in real-time
- ✅ Visual feedback (green ✅ / red ❌)

---

## 📊 Viewing Results

After clicking "Install Certificate":

1. You'll be redirected to the **Task Results** page
2. Status will show:
   - ✅ **Accepted**: Certificate installed successfully
   - ❌ **Rejected**: Invalid certificate
   - ❌ **Failed**: Installation failed

3. Check database for records:
   ```bash
   mysql -u steve -p'changeme' stevedb -e "SELECT * FROM installed_certificate;"
   ```

---

## 🧪 Testing with Sample Certificate

### Generate Test Certificate
```bash
# Generate a self-signed certificate for testing
openssl req -new -x509 -days 365 -nodes \
    -out /tmp/test-cert.pem \
    -keyout /tmp/test-key.pem \
    -subj "/C=US/ST=CA/L=SF/O=Test/CN=testcs.example.com"

# View the certificate (copy the content)
cat /tmp/test-cert.pem
```

### Upload to SteVe
1. Copy the content from `-----BEGIN CERTIFICATE-----` to `-----END CERTIFICATE-----`
2. Paste in the Install Certificate form
3. Select a test charge point
4. Select `CentralSystemRootCertificate`
5. Submit

---

## 🔍 Troubleshooting

### "Operation not supported" error
**Cause:** Charge point is not OCPP 1.6  
**Solution:** Select only OCPP 1.6 compatible charge points

### Certificate validation error
**Cause:** Invalid PEM format  
**Solution:** Ensure certificate has proper BEGIN/END markers

### "Certificate too long" error
**Cause:** Exceeds 5,500 characters  
**Solution:** Use a shorter certificate chain or single certificate

### Cannot access page
**Cause:** Not logged in or insufficient permissions  
**Solution:** Login as admin user

---

## 📱 Screenshots Available

Check the prototype for UI reference:
```
/opt/steve/prototype/views/InstallCertificate.html
```

---

## 🛠️ Server Management

### Check Server Status
```bash
pm2 status
```

### View Logs
```bash
# Live logs
pm2 logs steve

# Application log file
tail -f /home/ubuntu/logs/steve.log
```

### Restart Server
```bash
pm2 restart steve
```

### Stop Server
```bash
pm2 stop steve
```

---

## 📚 Additional Documentation

- **Full Implementation Details:** `/opt/steve/IMPLEMENTATION_COMPLETE.md`
- **Implementation Plan:** `/opt/steve/OCPP16_SECURITY_IMPLEMENTATION_PLAN.md`
- **UI Guide:** `/opt/steve/UI_GUIDE.md`
- **OCPP Spec:** `/opt/steve/OCPP 1.6 security whitepaper edition 3.pdf`

---

## 🎯 Next Steps

1. ✅ Server is running
2. ✅ Feature is accessible
3. ⏭️ Test with real OCPP 1.6 charge points
4. ⏭️ Monitor certificate installation results
5. ⏭️ Plan additional security features (Phase 2)

---

**Need Help?** Check logs or review the implementation documentation.

