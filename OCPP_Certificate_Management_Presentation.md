# OCPP 1.6 Certificate Management
## Install & Delete Certificate Functions

---

## Slide 1: Title Slide
**OCPP 1.6 Security Certificate Management**

Install & Delete Certificate Functions

- SteVe OCPP Central System
- OCPP 1.6 Security Whitepaper Edition 3
- Use Cases: InstallCertificate & DeleteCertificate

---

## Slide 2: Overview
**What You'll Learn**

1. **Certificate Install Function**
   - How it works
   - Certificate types
   - When to use it

2. **Certificate Delete Function**
   - How it works
   - Hash data extraction
   - When to use it

3. **Charger Setup & Configuration**
   - How to configure charger
   - Certificate file management
   - Changing certificates

---

## Slide 3: Why Certificate Management?
**Security in OCPP 1.6**

**Problem:**
- Chargers need to verify Central System identity
- Central System needs to verify Charger identity
- Secure communication requires trusted certificates

**Solution:**
- **InstallCertificate**: Add trusted certificates to charger
- **DeleteCertificate**: Remove untrusted/expired certificates
- Dynamic certificate management without physical access

**Benefits:**
- Enhanced security
- Remote certificate updates
- Compliance with security standards

---

## Slide 3.5: TLS vs. Root CA – Not the Same Thing
**TLS is not related to Root CA (they are different concepts)**

**TLS (Transport Layer Security)**
- **What it is:** The protocol that provides encrypted, secure communication
- **Where it’s used:** HTTPS (`https://...`) and WSS (`wss://...`)
- **What it does:** Encrypts data in transit, ensures integrity
- **Does not depend on:** Any specific Root CA or certificate file

**Root CA (Root Certificate Authority)**
- **What it is:** A certificate used as a trust anchor to verify other certificates
- **Where it’s used:** In the charger’s trust store (or “CA certificate” you install)
- **What it does:** Lets the charger verify that the Central System’s certificate is legitimate
- **Does not define:** How encryption works; TLS does that

**How they work together (but stay separate):**
| Concept    | Role |
|-----------|------|
| **TLS**    | Provides the secure channel (encryption). Same regardless of which CA you use. |
| **Root CA** | Used only for **identity verification**: “Do I trust this server’s certificate?” |

**Summary:**
- **TLS** = the protocol for secure transport (not “the Root CA”).
- **Root CA** = what you install on the charger so it can **trust** the server’s certificate during the TLS handshake.
- Installing or changing the Root CA does **not** change how TLS works; it only changes which server certificates the charger will accept.

---

## Slide 3.6: TLS/SSL – Which Cert Files Are Involved?
**Certificate files used in a TLS/SSL connection**

**On the server (e.g. SteVe Central System):**

| File / concept | Purpose |
|----------------|--------|
| **Server certificate** | Identifies the server (e.g. `ocpp-iil.ddns.net`). Presented to the client during the TLS handshake. |
| **Server private key** | Used by the server to prove it owns the server certificate. **Never sent** over the network; must stay secret. |
| **Intermediate CA certificate(s)** | Chain from server cert to Root CA. Often bundled with the server cert in a “fullchain” file. |
| **Keystore (e.g. .p12)** | Single file that contains: server certificate + private key + (optionally) CA chain. What the server actually loads (e.g. Jetty/SteVe). |

**Typical server file names (SteVe / Let’s Encrypt):**
- `fullchain.pem` — server cert + intermediate CA(s)
- `privkey.pem` — server private key
- `steve-keystore.p12` — PKCS12 keystore built from the above (used by SteVe)

---

**On the client (e.g. charger):**

| File / concept | Purpose |
|----------------|--------|
| **CA certificate (Root or Intermediate)** | Trust anchor. Used **only** to verify that the server’s certificate is signed by a trusted CA. |
| **Trust store** | Where the charger keeps one or more CA certificates. The “CA cert” you install (e.g. via InstallCertificate) goes here. |

**Typical client-side file (for your setup):**
- `ca-root-cert-for-charger.pem` — CA (e.g. Let’s Encrypt intermediate) the charger uses to verify the Central System’s certificate.

---

**Summary:**
- **Server:** needs **server cert + private key** (and optionally chain); often in one **keystore**.
- **Client (charger):** needs **CA certificate(s)** in its trust store to verify the server.
- **TLS/SSL** uses: server cert (and chain) on the server, private key on the server, and CA cert(s) on the client. No “TLS cert” as a separate file — TLS is the protocol; these are the cert files it uses.

---

## Slide 3.7: SSL/TLS Handshake – Root CA Check: Before or After?
**The Root CA check happens during SSL/TLS, before the secure connection is finished.**

**Order of events:**

```
1. Client starts TLS/SSL connection (ClientHello)
        ↓
2. Server responds and sends its certificate (ServerHello + Certificate)
        ↓
3. Client performs Root CA check
        • Client uses its trust store (Root CA / Intermediate CA)
        • Verifies: “Is this server cert signed by a CA I trust?”
        • If NO  → connection is rejected (handshake fails)
        • If YES → continue
        ↓
4. Rest of TLS handshake (key exchange, etc.)
        ↓
5. Secure connection established — only then does application data (e.g. OCPP) flow
```

**Answer:**
- **SSL/TLS handshake starts first.**
- **Root CA check is a step inside the handshake** (after server sends cert, before handshake completes).
- **Root CA check comes before** the secure channel is ready and before any application data is sent.

**Summary:**  
Root CA check is **not** after SSL/TLS; it is **part of** SSL/TLS. It happens **during** the handshake and **before** the connection is considered secure.

---

## Slide 4: Certificate Install Function - Overview
**InstallCertificate Operation**

**Purpose:**
Add a certificate to the charger's certificate store

**Certificate Types:**
1. **CentralSystemRootCertificate**
   - For authenticating Central System
   - Charger verifies CS identity using this

2. **ManufacturerRootCertificate**
   - For manufacturer authentication
   - Used for firmware updates, etc.

**Flow:**
```
Central System → InstallCertificate Request → Charger
                (Certificate + Type)
                
Charger → InstallCertificate Response → Central System
          (Accepted/Failed/Rejected)
```

---

## Slide 4.5: CentralSystemRootCertificate vs ManufacturerRootCertificate
**Differences between the two certificate types (OCPP 1.6 Security Whitepaper)**

| Aspect | **CentralSystemRootCertificate** | **ManufacturerRootCertificate** |
|--------|-----------------------------------|----------------------------------|
| **Who issues it** | Central System’s CA (or the CA that signs your CS server cert) | Charger **manufacturer’s** CA |
| **Who uses it on the charger** | Charger (client) uses it to **verify the Central System** | Charger uses it to **verify the manufacturer** (e.g. firmware server) |
| **What it is used for** | **OCPP / CS connection:** TLS when charger connects to SteVe (HTTPS/WSS). Charger trusts the CS server cert if it is signed by this CA. | **Manufacturer services:** e.g. firmware updates, manufacturer backends. Charger trusts servers signed by the manufacturer’s CA. |
| **Who installs it via SteVe** | You (CS operator) — typically your CS CA or intermediate (e.g. Let’s Encrypt) so chargers trust **your** Central System. | You or the manufacturer — the **manufacturer’s root** so chargers trust the manufacturer’s servers. |
| **Typical file you install** | Your Central System’s CA cert (e.g. `ca-root-cert-for-charger.pem` / Let’s Encrypt intermediate) | Manufacturer’s root or intermediate certificate (provided by the charger vendor) |
| **If missing** | Charger cannot verify Central System → TLS/OCPP connection to **your** CS may fail. | Charger cannot verify manufacturer servers → e.g. **firmware updates** from manufacturer may fail. |

**Summary:**
- **CentralSystemRootCertificate** = “Trust the **Central System**.” Needed for the charger to connect securely to **your** OCPP backend (SteVe).
- **ManufacturerRootCertificate** = “Trust the **manufacturer**.” Used to **verify the maker’s server** — e.g. when the charger connects to the manufacturer’s server (firmware, support, diagnostics), it checks that server’s certificate against this CA. So yes: **ManufacturerRootCertificate is the cert used to verify the maker’s (manufacturer’s) server.**

**Important:** ManufacturerRootCertificate is **not** used to verify the **device (charger) itself**. It is used so the **charger** can verify the **manufacturer’s server** when the charger connects to it. Verifying the charger/device identity would involve other mechanisms (e.g. charge point certificates, client auth), not this certificate type.

**Charger can have both server addresses and both Root CA files:**
- **Central System server address** (e.g. `wss://ocpp-iil.ddns.net/steve/websocket/...`) + **CentralSystemRootCertificate** (CA cert) → charger uses this to connect to and verify your OCPP backend.
- **Manufacturer server address** (e.g. maker’s firmware/support URL) + **ManufacturerRootCertificate** (CA cert) → charger uses this to connect to and verify the maker’s server.
So the charger can hold **both** kinds of server addresses and **both** kinds of Root CA files at the same time.

**In practice (SteVe):**
- For connection to **ocpp-iil.ddns.net** you install the **Central System** CA (e.g. Let’s Encrypt intermediate) as **CentralSystemRootCertificate**.
- **ManufacturerRootCertificate** is used only when the charger must trust a manufacturer-specific CA (e.g. for firmware); that certificate is usually provided by the charger vendor.

**Sources verified (CentralSystemRootCertificate vs ManufacturerRootCertificate):**
- **Codebase:** `CertificateUseEnumType.java` (OCPP 1.6 Security Whitepaper Ed. 3): CentralSystemRootCertificate = “Root certificate for the **Central System CA**”; ManufacturerRootCertificate = “Root certificate for the **manufacturer CA**”.
- **OCPP 2.0.1 / Profile 2:** CentralSystemRootCertificate is used when the CSMS sends its root certificate so the charge point can establish a secure connection to the CSMS (charge point verifies CSMS server).
- **Authoritative spec:** Full definitions are in **OCPP 1.6 Security Whitepaper Edition 3**, Sections 5.11–5.12 (InstallCertificate). The whitepaper PDF was not in-repo; the interpretation above matches the enum labels and standard PKI use (root/CA cert = verify the other party’s server).
- **Summary:** CentralSystemRootCertificate = root for the Central System CA (charger verifies CS/CSMS server). ManufacturerRootCertificate = root for the manufacturer CA (charger verifies manufacturer’s server). Neither verifies the charger/device itself.

**Is there a “ManufacturerRootCertificate” CA cert file?**
- **ManufacturerRootCertificate** is the **type** of certificate in OCPP (what you select in the Install Certificate form), not one single global file.
- The **actual CA cert file** (if it exists) is issued by the **charger manufacturer** and is different per vendor (e.g. “ACME EV Root CA.pem” from manufacturer A, “Beta Chargers CA.crt” from manufacturer B).
- You get that file from the manufacturer (download, support, or documentation). If the manufacturer does not use PKI or does not provide a root/intermediate cert, there is no ManufacturerRootCertificate file to install.

---

## Slide 5: Certificate Install Function - How It Works (1)
**Step-by-Step Process**

**Step 1: Access Web Interface**
- Login to SteVe: `https://ocpp-iil.ddns.net/steve/manager`
- Navigate: **Operations** → **OCPP 1.6** → **Install Certificate**

**Step 2: Select Charger(s)**
- Choose one or multiple chargers from the list
- Select OCPP 1.6 compatible chargers only

**Step 3: Choose Certificate Type**
- CentralSystemRootCertificate (for CS authentication)
- ManufacturerRootCertificate (for manufacturer)

**Step 4: Provide Certificate**
- Upload certificate file (.pem, .crt, .cer)
- OR paste certificate content directly

**⚠️ Important:**
- If certificate already exists in charger, it cannot be replaced directly
- Must use DeleteCertificate first, then InstallCertificate

---

## Slide 6: Certificate Install Function - How It Works (2)
**Certificate Format Requirements**

**Valid PEM Format:**
```
-----BEGIN CERTIFICATE-----
MIIFZjCCA06gAwIBAgIQC4aWVX9KHWQaZDDj8QkXUTANBgkqhkiG9w0BAQsFADAQ
MQ4wDAYDVQQDEwVTVEVWRTAeFw0yNTEyMDIwNjE4NDFaFw0yNjEyMTIwNjE4NDFa
... (certificate content) ...
-----END CERTIFICATE-----
```

**Requirements:**
- Must include `-----BEGIN CERTIFICATE-----`
- Must include `-----END CERTIFICATE-----`
- Maximum 5,500 characters (OCPP 1.6 limit)
- Valid X.509 PEM format

**Validation:**
- Real-time format checking
- Character counter (max 5,500)
- Invalid format warnings

---

## Slide 7: Certificate Install Function - Workflow
**Complete Installation Flow**

```
1. User uploads/pastes certificate
   ↓
2. SteVe validates certificate format
   ↓
3. SteVe sends InstallCertificate.req to charger
   (via SOAP or WebSocket/JSON)
   ↓
4. Charger receives request
   ↓
5. Charger validates certificate
   ↓
6. Charger installs certificate to store
   (⚠️ If certificate exists, charger may reject)
   ↓
7. Charger sends response: Accepted/Failed/Rejected
   ↓
8. SteVe updates database with status
   ↓
9. User sees result in task status page
```

**⚠️ Note:** If certificate already exists, must delete first using DeleteCertificate

---

## Slide 7.5: Important Limitation - Certificate Replacement
**⚠️ Cannot Replace Certificates Directly!**

**Key Limitation:**
- **InstallCertificate CANNOT replace existing certificates**
- If a certificate is already installed, you must:
  1. **Delete old certificate first** (using DeleteCertificate)
  2. **Then install new certificate** (using InstallCertificate)

**Why This Matters:**
- Trying to install a certificate that already exists may fail
- Charger may reject duplicate certificate
- Update process requires two-step operation

**Correct Update Workflow:**
```
Existing Certificate in Charger
        ↓
[Step 1] DeleteCertificate → Accepted
        ↓
[Step 2] InstallCertificate → Accepted
        ↓
New Certificate Installed Successfully
```

**When This Applies:**
- Updating expired certificates
- Replacing compromised certificates
- Switching certificate authorities
- Changing certificate encryption strength

---

## Slide 8: Certificate Delete Function - Overview
**DeleteCertificate Operation**

**Purpose:**
Remove a specific certificate from charger's certificate store

**When to Use:**
- Certificate has expired
- Certificate is compromised
- Certificate is no longer needed
- Updating to new certificate

**Identification Method:**
Uses **Certificate Hash Data** to identify the exact certificate:
- Hash Algorithm (SHA-256/384/512)
- Issuer Name Hash
- Issuer Key Hash  
- Serial Number

**Flow:**
```
Central System → DeleteCertificate Request → Charger
                (CertificateHashData)
                
Charger → DeleteCertificate Response → Central System
          (Accepted/NotFound/Failed)
```

---

## Slide 9: Certificate Delete Function - Hash Data
**Certificate Identification**

**CertificateHashData Structure:**
- **Hash Algorithm**: SHA-256 (recommended), SHA-384, or SHA-512
- **Issuer Name Hash**: SHA hash of certificate issuer's name
- **Issuer Key Hash**: SHA hash of certificate issuer's public key
- **Serial Number**: Certificate serial number (hex format)

**Why Hash Data?**
- Uniquely identifies certificate
- No need to send full certificate (privacy)
- Efficient identification method
- Standard OCPP 1.6 approach

**Example:**
```
Hash Algorithm: SHA-256
Issuer Name Hash: AF1CBF4F81304EBF53F1F5061D871C7EF05C590E7F35AED9DEEE94D80580F191
Issuer Key Hash: E69E1D75D8109E91A01EFE5DBB5637EA5E91E74A24DF7C3363EB068B34939345
Serial Number: 419397FB0EBA949C354E8CB46AD604C220651D6A
```

---

## Slide 10: Certificate Delete Function - How It Works (1)
**Auto-Extract Feature**

**Step 1: Provide Certificate**
- Upload certificate file OR paste certificate content
- Same as InstallCertificate interface

**Step 2: Extract Hash Data (Automatic)**
- Click **"Extract Hash Data"** button
- SteVe automatically extracts:
  - Hash Algorithm (default: SHA-256)
  - Issuer Name Hash
  - Issuer Key Hash
  - Serial Number

**Step 3: Review Extracted Data**
- Verify the hash values are correct
- Fields auto-populated in the form

**Step 4: Manual Entry (Alternative)**
- Enter hash data manually if needed
- Useful if you already have hash data

---

## Slide 11: Certificate Delete Function - How It Works (2)
**Complete Deletion Process**

**Step 1: Access Web Interface**
- Navigate: **Operations** → **OCPP 1.6** → **Delete Certificate**

**Step 2: Select Charger(s)**
- Choose charger(s) to delete certificate from

**Step 3: Provide Certificate Hash Data**
- Option A: Upload/paste certificate → Click "Extract"
- Option B: Manually enter hash data

**Step 4: Submit Delete Request**
- SteVe sends DeleteCertificate.req to charger
- Charger searches for matching certificate
- Charger deletes if found

**Step 5: Review Results**
- **Accepted**: Certificate deleted successfully (✅ Ready for new install)
- **NotFound**: Certificate not in charger's store (may already be deleted)
- **Failed**: Deletion operation failed (check charger logs)

**💡 Tip: After successful deletion, immediately use InstallCertificate to install new certificate**

---

## Slide 12: Certificate Delete Function - Workflow
**Complete Deletion Flow**

```
1. User provides certificate (file or paste)
   ↓
2. User clicks "Extract Hash Data"
   ↓
3. SteVe extracts hash values automatically
   ↓
4. User selects charger(s)
   ↓
5. User clicks "Delete Certificate"
   ↓
6. SteVe sends DeleteCertificate.req to charger
   (CertificateHashData)
   ↓
7. Charger searches certificate store
   ↓
8. Charger deletes certificate if found
   ↓
9. Charger sends response: Accepted/NotFound/Failed
   ↓
10. SteVe updates database
   ↓
11. User sees result in task status page
```

---

## Slide 13: Setting Up Charger - Prerequisites
**Charger Configuration Requirements**

**1. OCPP Version**
- Must support **OCPP 1.6** or higher
- OCPP 1.5 and below do NOT support these operations

**2. Connection Type**
- SOAP/XML connection OR
- WebSocket/JSON connection
- Must be connected to SteVe Central System

**3. Certificate Store**
- Charger must have certificate storage capability
- Must support InstallCertificate operation
- Must support DeleteCertificate operation

**4. Network Configuration**
- Charger must be able to reach Central System
- HTTPS/WSS ports must be open
- Proper firewall rules configured

---

## Slide 14: Setting Up Charger - Initial Configuration
**Step 1: Connect Charger to SteVe**

**WebSocket Connection (Recommended):**
```
WSS URL: wss://ocpp-iil.ddns.net/steve/websocket/CentralSystemService
```

**SOAP Connection (Alternative):**
```
SOAP URL: https://ocpp-iil.ddns.net/steve/services/CentralSystemService
```

**Step 2: Register Charger**
- Charger sends BootNotification
- SteVe automatically registers (if auto-register enabled)
- OR manually add charger in SteVe UI

**Step 3: Verify Connection**
- Check charger status in SteVe
- Should show "Available" or "Charging"
- Connection status should be green

---

## Slide 15: Setting Up Charger - Install CA Certificate
**Installing Central System CA Certificate**

**Purpose:**
Charger needs Central System CA certificate to verify CS identity

**Step 1: Download CA Certificate**
```bash
scp ubuntu@ocpp-iil.ddns.net:/opt/steve/ca-root-cert-for-charger.pem ./
```

**Step 2: Install Certificate on Charger**
- Access charger's web interface or management tool
- Navigate to Certificate Management
- Upload `ca-root-cert-for-charger.pem`
- Or use InstallCertificate operation from SteVe

**Step 3: Configure Charger to Trust CA**
- Set CA certificate as trusted root
- Configure for Central System authentication
- Save configuration

**Step 4: Verify Installation**
- Charger should now trust Central System
- HTTPS/WSS connections should work
- No SSL/TLS certificate errors

---

## Slide 16: Changing Certificate File - Overview
**When to Change Certificates**

**Common Scenarios:**
1. **Certificate Expiration**
   - Certificates expire (usually 1-3 years)
   - Need to install new certificate before old one expires

2. **Certificate Update**
   - Upgrading to stronger encryption
   - Switching certificate authority

3. **Security Incident**
   - Certificate compromised
   - Need to revoke and replace

4. **Infrastructure Change**
   - Moving to new domain/IP
   - Changing hosting provider

**⚠️ Critical Requirement:**
- **Cannot replace installed certificate directly**
- **Must use two-step process:**
  1. **DeleteCertificate** (remove old)
  2. **InstallCertificate** (install new)

---

## Slide 17:  Changing Certificate File- Process
**Updating Certificate on Charger**

**⚠️ IMPORTANT: Cannot Replace Directly!**
- **InstallCertificate cannot replace existing certificates**
- **Must delete old certificate first, then install new one**

**Step 1: Obtain New Certificate**
- Generate new certificate (self-signed or from CA)
- Or use Let's Encrypt for automatic renewal
- Ensure certificate includes correct domain/IP

**Step 2: Delete Old Certificate (Required!)**
- Use **DeleteCertificate** operation to remove old certificate
- Extract hash data from old certificate first
- Ensure deletion is successful (status: Accepted)

**Step 3: Install New Certificate**
- Use **InstallCertificate** operation to install new certificate
- Select charger(s) to update
- Choose certificate type
- Upload/paste new certificate
- Verify installation succeeded (status: Accepted)

**Step 4: Update SteVe Server Certificate (if needed)**
- Replace certificate in `/opt/steve/certs/`
- Convert to PKCS12 keystore format
- Update keystore file
- Restart SteVe: `pm2 restart steve`

**Workflow:**
```
Old Certificate → DeleteCertificate → Accepted
                         ↓
                 New Certificate → InstallCertificate → Accepted
```

---

## Slide 18: Changing Certificate File - Let's Encrypt Example
**Using Let's Encrypt Certificates**

**Advantages:**
- Free and trusted by all browsers
- Automatic renewal every 90 days
- No manual intervention needed

**Current Setup:**
- Domain: `ocpp-iil.ddns.net`
- Certificate: Let's Encrypt E7 (Intermediate CA)
- Expires: March 12, 2026
- Auto-renewal: Configured

**Renewal Process (Automatic):**
```
1. Certbot checks expiration (daily)
   ↓
2. If < 30 days to expiration, renews certificate
   ↓
3. Updates certificate files
   ↓
4. Runs renewal hook script
   ↓
5. Converts to PKCS12 keystore
   ↓
6. Restarts SteVe
   ↓
7. Chargers automatically use new certificate
```

---

## Slide 19: Certificate File Locations
**Where Certificates Are Stored**

**SteVe Central System:**
```
Certificate Files:
/opt/steve/certs/steve-keystore.p12     (PKCS12 keystore - in use)
/etc/letsencrypt/live/ocpp-iil.ddns.net/fullchain.pem  (Let's Encrypt cert)
/etc/letsencrypt/live/ocpp-iil.ddns.net/privkey.pem    (Private key)

CA Certificate for Chargers:
/opt/steve/ca-root-cert-for-charger.pem  (Download this for charger)
```

**Charger:**
- Location varies by manufacturer/model
- Usually in certificate store or trust store
- Can be managed via InstallCertificate/DeleteCertificate

**Download CA Certificate:**
```bash
# From your local machine
scp ubuntu@ocpp-iil.ddns.net:/opt/steve/ca-root-cert-for-charger.pem ./

# Then install on charger via web UI or InstallCertificate operation
```

---

## Slide 20: Best Practices
**Certificate Management Best Practices**

**1. Certificate Update Process**
- ⚠️ **Always delete old certificate first** using DeleteCertificate
- Then install new certificate using InstallCertificate
- Never try to replace certificates directly
- Test update process on one charger first

**2. Before Certificate Expiration**
- Monitor certificate expiration dates
- Plan certificate renewal 30 days in advance
- Extract hash data from old certificate before it expires
- Test new certificate before installing

**3. Security**
- Use strong certificate authorities (Let's Encrypt, commercial CAs)
- Keep private keys secure
- Don't share private keys
- Delete compromised certificates immediately

**4. Testing**
- Test delete + install process on one charger first
- Verify HTTPS/WSS connections work after update
- Check all chargers can connect
- Verify old certificate is removed

**5. Documentation**
- Keep track of which certificates are installed
- Document certificate locations and hash data
- Record certificate expiration dates
- Save hash data for certificates before deletion

**6. Backup**
- Backup certificate files before changes
- Keep backup of CA certificates
- Save hash data for installed certificates
- Document rollback procedure

---

## Slide 21: Troubleshooting - Common Issues
**Common Problems & Solutions**

**Issue 1: "Cannot Replace Existing Certificate"**
- **Cause**: InstallCertificate cannot replace certificates directly
- **Solution**: **Must delete old certificate first** using DeleteCertificate, then install new one

**Issue 2: "Invalid Certificate Format"**
- **Cause**: Certificate not in PEM format
- **Solution**: Ensure certificate has BEGIN/END markers

**Issue 3: "Certificate Too Long"**
- **Cause**: Certificate exceeds 5,500 characters
- **Solution**: Use certificate without chain, or compress

**Issue 4: "Charger Not Responding"**
- **Cause**: Charger doesn't support OCPP 1.6
- **Solution**: Verify OCPP version, update charger firmware

**Issue 5: "DeleteCertificate Returns NotFound"**
- **Cause**: Certificate not in charger's store
- **Solution**: Verify hash data, check if certificate was installed, may already be deleted

**Issue 6: "InstallCertificate Returns Failed"**
- **Cause**: Certificate may already exist (cannot replace)
- **Solution**: **Delete old certificate first**, then try InstallCertificate again

**Issue 7: "SSL/TLS Connection Errors"**
- **Cause**: CA certificate not installed on charger
- **Solution**: Install CA certificate via InstallCertificate or manual process

---

## Slide 22: Troubleshooting - Verification
**How to Verify Certificate Installation**

**1. Check SteVe Task Status**
- Navigate to task result page
- Look for "Accepted" status
- Check for any error messages

**2. Check Charger Logs**
- Access charger's management interface
- Review certificate store
- Verify certificate appears in list

**3. Test HTTPS/WSS Connection**
- Try connecting to Central System
- Check for SSL/TLS errors
- Verify secure connection established

**4. Verify Certificate Details**
- Use certificate viewer in charger UI
- Check expiration date
- Verify issuer matches expected CA

**5. Use OpenSSL (if available)**
```bash
openssl s_client -connect ocpp-iil.ddns.net:443 -showcerts
```

---

## Slide 23: Accessing the Features
**How to Access in SteVe**

**Web Interface URL:**
```
https://ocpp-iil.ddns.net/steve/manager
```

**Default Login:**
- Username: `admin`
- Password: `1234`

**Navigation Path:**
1. Log in to SteVe
2. Click **Operations** in top menu
3. Click **OCPP 1.6** in left menu
4. Under **Security Operations**:
   - Click **Install Certificate**
   - Click **Delete Certificate**

**Direct URLs:**
- Install: `/steve/manager/operations/v1.6/security/InstallCertificate`
- Delete: `/steve/manager/operations/v1.6/security/DeleteCertificate`

---

## Slide 24: Summary - Key Points
**Important Takeaways**

**InstallCertificate:**
- Adds certificates to charger's certificate store
- ⚠️ **Cannot replace existing certificates** - must delete first
- Supports two types: CentralSystemRootCertificate & ManufacturerRootCertificate
- Maximum 5,500 characters
- Must be valid PEM format

**DeleteCertificate:**
- Removes certificates from charger's store
- Uses hash data to identify certificate
- Auto-extract feature simplifies process
- Three response statuses: Accepted/NotFound/Failed

**Charger Setup:**
- Must support OCPP 1.6
- Install CA certificate first
- Connect via WSS or SOAP
- Verify connection status

**Certificate Management:**
- ⚠️ **Cannot replace certificates directly** - DeleteCertificate first, then InstallCertificate
- Monitor expiration dates
- Extract hash data before deletion
- Use Let's Encrypt for auto-renewal
- Test before full deployment
- Keep backups

---

## Slide 25: Questions & Support
**Get Help**

**Documentation:**
- OCPP 1.6 Security Whitepaper Edition 3
- SteVe GitHub: https://github.com/steve-community/steve
- Implementation docs in `/opt/steve/`

**Contact Information:**
- SteVe Community Forum
- GitHub Issues for bug reports
- Technical documentation in repository

**Quick Reference:**
- CA Certificate: `/opt/steve/ca-root-cert-for-charger.pem`
- Download: `scp ubuntu@ocpp-iil.ddns.net:/opt/steve/ca-root-cert-for-charger.pem ./`
- SteVe URL: `https://ocpp-iil.ddns.net/steve/manager`

**Thank You!**

---

## Appendix: Certificate Format Example
**Valid PEM Certificate**

```
-----BEGIN CERTIFICATE-----
MIIFZjCCA06gAwIBAgIQC4aWVX9KHWQaZDDj8QkXUTANBgkqhkiG9w0BAQsFADAQ
MQ4wDAYDVQQDEwVTVEVWRTAeFw0yNTEyMDIwNjE4NDFaFw0yNjEyMTIwNjE4NDFa
MBUxEzARBgNVBAMTCm9jcHAtaWlsLmRkbnMubmV0MIIBIjANBgkqhkiG9w0BAQEF
AAOCAQ8AMIIBCgKCAQEAy6jN4k8G8... (base64 encoded content) ...
-----END CERTIFICATE-----
```

**Requirements:**
- Line 1: `-----BEGIN CERTIFICATE-----`
- Lines 2-N: Base64 encoded certificate data
- Last line: `-----END CERTIFICATE-----`
- No extra spaces or characters

---

## Appendix: Command Reference
**Useful Commands**

**Download CA Certificate:**
```bash
scp ubuntu@ocpp-iil.ddns.net:/opt/steve/ca-root-cert-for-charger.pem ./
```

**Check Certificate Validity:**
```bash
openssl x509 -in ca-root-cert-for-charger.pem -noout -text -dates
```

**Verify SSL Connection:**
```bash
openssl s_client -connect ocpp-iil.ddns.net:443 -showcerts
```

**Check SteVe Status:**
```bash
pm2 status steve
pm2 logs steve
```

**Restart SteVe:**
```bash
pm2 restart steve
```
