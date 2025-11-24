# SteVe User Interface Guide
## Current UI & Proposed Certificate Management Interface

---

## Current SteVe UI Overview

### Design Philosophy
- **Clean & Functional**: Simple, straightforward interface focused on operations
- **No JavaScript Framework**: Traditional server-side rendered pages (JSP)
- **Responsive Tables**: jQuery-based sorting and filtering
- **Minimalist Design**: Light colors, clear typography, easy to navigate

### UI Technology Stack
```
Frontend:
├── JSP (JavaServer Pages) - Server-side rendering
├── Spring Form Tags - Form binding
├── jQuery 2.0.3 - Client-side interactions
├── jQuery UI - Date pickers, widgets
└── Custom CSS - Simple, clean styling

Backend:
├── Spring MVC - Request handling
├── Spring Validation - Form validation
└── Thymeleaf (optional) - Additional templating
```

---

## Current UI Layout

### Main Navigation Structure

```
┌────────────────────────────────────────────────────────────┐
│  [SteVe Logo]                    Admin    Logout           │
├────────────────────────────────────────────────────────────┤
│  Home | Data Management | Operations | Settings            │
└────────────────────────────────────────────────────────────┘
```

### Operations Page Layout (Current)

```
┌─────────────────┬──────────────────────────────────────────┐
│  Left Menu      │  Main Content Area                       │
│                 │                                          │
│  OCPP 1.2       │  ┌────────────────────────────────────┐ │
│  Operations:    │  │  Update Firmware                    │ │
│  • Change Avail │  └────────────────────────────────────┘ │
│  • Change Config│                                          │
│  • Clear Cache  │  ┌────────────────────────────────────┐ │
│  • Get Diag     │  │  Charge Points (OCPP v1.6)        │ │
│  • Remote Start │  │  ┌──────────────────────────────┐ │ │
│  • Remote Stop  │  │  │ [ ] CP001                     │ │ │
│  • Reset        │  │  │ [ ] CP002                     │ │ │
│  • Unlock       │  │  │ [ ] CP003                     │ │ │
│  • Update Firm ←│──│  │ [x] CP004                     │ │ │
│  ────────────   │  │  └──────────────────────────────┘ │ │
│  OCPP 1.5       │  └────────────────────────────────────┘ │
│  Operations:    │                                          │
│  • Reserve Now  │  ┌────────────────────────────────────┐ │
│  • Cancel Res   │  │  Parameters                        │ │
│  • Data Transfer│  │                                    │ │
│  • Get Config   │  │  Location: [________________]      │ │
│  • Get Local    │  │  Retries:  [____] optional        │ │
│  • Send Local   │  │  Retry Int:[____] optional        │ │
│  ────────────   │  │  Retrieve: [2025-11-20 10:00] 📅  │ │
│  OCPP 1.6       │  │                                    │ │
│  Operations:    │  │  [  Perform  ]                     │ │
│  • Trigger Msg  │  └────────────────────────────────────┘ │
│  • Get Comp Sch │                                          │
│  • Clear Chrg   │                                          │
│  • Set Charging │                                          │
└─────────────────┴──────────────────────────────────────────┘
```

---

## Current UI Color Scheme

```css
Background:    #e0e6e9  (Light blue-grey)
Content:       #ffffff  (White)
Text:          #000000  (Black)
Secondary:     #5c5c5c  (Dark grey)
Hover:         #ebf4f9  (Light blue)
Table Alt:     #fcfaf2  (Light cream)
Border:        #cccccc  (Light grey)
Link Hover:    #af6021  (Orange-brown)
```

---

## Example: Current Operations Interface

### Update Firmware Page (Existing)

**URL**: `/manager/operations/v1.6/UpdateFirmware`

**Left Menu:**
```
┌──────────────────────┐
│ OCPP 1.2 Operations  │
├──────────────────────┤
│ Change Availability  │
│ Change Configuration │
│ Clear Cache          │
│ Get Diagnostics      │
│ Remote Start Trans   │
│ Remote Stop Trans    │
│ Reset                │
│ Unlock Connector     │
│ ► Update Firmware    │ ← Currently selected (highlighted)
├──────────────────────┤
│ OCPP 1.5 Operations  │
├──────────────────────┤
│ Reserve Now          │
│ Cancel Reservation   │
│ Data Transfer        │
│ Get Configuration    │
│ Get Local List Ver   │
│ Send Local List      │
├──────────────────────┤
│ OCPP 1.6 Operations  │
├──────────────────────┤
│ Trigger Message      │
│ Get Composite Sched  │
│ Clear Charging Prof  │
│ Set Charging Profile │
└──────────────────────┘
```

**Main Form:**
```
╔══════════════════════════════════════════════════════════╗
║  Charge Points with OCPP v1.6                            ║
╠══════════════════════════════════════════════════════════╣
║  Available Charge Points:                                ║
║  ┌────────────────────────────────────────────────┐     ║
║  │  [ ] ChargePoint-001  (WebSocket, Connected)  │     ║
║  │  [ ] ChargePoint-002  (WebSocket, Connected)  │     ║
║  │  [x] ChargePoint-003  (SOAP, Connected)        │     ║
║  │  [ ] ChargePoint-004  (WebSocket, Offline)     │     ║
║  │  [x] ChargePoint-005  (SOAP, Connected)        │     ║
║  └────────────────────────────────────────────────┘     ║
║  (Multi-select: Hold Ctrl/Cmd to select multiple)       ║
╠══════════════════════════════════════════════════════════╣
║  Parameters                                              ║
╠══════════════════════════════════════════════════════════╣
║  Location (directory URI):  [_______________________]   ║
║                                                          ║
║  Retries (integer):         [________] optional         ║
║                                                          ║
║  Retry Interval (integer):  [________] optional         ║
║                                                          ║
║  Retrieve Date/Time:        [2025-11-20 15:30:00] 📅   ║
║                                                          ║
║                             [  Perform  ]                ║
╚══════════════════════════════════════════════════════════╝
```

**Validation Errors Display:**
```
╔══════════════════════════════════════════════════════════╗
║  ⚠️ Please fix the following errors:                     ║
║  • Location is required                                  ║
║  • Retrieve Date/Time must be in future                  ║
╚══════════════════════════════════════════════════════════╝
```

**After Submit - Task View:**
```
╔══════════════════════════════════════════════════════════╗
║  Task #1234 - UpdateFirmware                             ║
╠══════════════════════════════════════════════════════════╣
║  Status: Running...                                      ║
║  Started: 2025-11-20 15:30:00                           ║
║                                                          ║
║  Results:                                                ║
║  ┌────────────────────────────────────────────────┐     ║
║  │ ChargePoint  │  Status  │  Response             │     ║
║  ├──────────────┼──────────┼───────────────────────┤     ║
║  │ CP-003       │  ✓ OK    │  Accepted             │     ║
║  │ CP-005       │  ⏳ Pending │  Waiting...         │     ║
║  └────────────────────────────────────────────────┘     ║
╚══════════════════════════════════════════════════════════╝
```

---

## Proposed New UI: Certificate Management

### New Menu Structure

The certificate management features would be added as a new section:

```
┌──────────────────────┐
│ OCPP 1.2 Operations  │
├──────────────────────┤
│ Change Availability  │
│ Change Configuration │
│ Clear Cache          │
│ ... (existing)       │
├──────────────────────┤
│ OCPP 1.5 Operations  │
├──────────────────────┤
│ Reserve Now          │
│ ... (existing)       │
├──────────────────────┤
│ OCPP 1.6 Operations  │
├──────────────────────┤
│ Trigger Message      │
│ ... (existing)       │
├══════════════════════┤  ← New Section
│ 🔒 SECURITY (v1.6)   │
├──────────────────────┤
│ ► Install Certificate│ ← NEW
│ Get Installed Certs  │ ← NEW
│ Delete Certificate   │ ← NEW
│ Sign Certificate     │ ← NEW
│ Extended Trigger     │ ← NEW
│ View Security Events │ ← NEW
└──────────────────────┘
```

---

## New Page: Install Certificate

### URL Structure
```
/manager/operations/v1.6/security/InstallCertificate
```

### Full Page Mockup

```
┌────────────────────────────────────────────────────────────────────────┐
│  [SteVe Logo]   OCPP Central System          Admin    Logout           │
├────────────────────────────────────────────────────────────────────────┤
│  Home | Data Management | Operations | Settings                        │
└────────────────────────────────────────────────────────────────────────┘

┌─────────────────┬──────────────────────────────────────────────────────┐
│  Left Menu      │  Main Content Area                                   │
│                 │                                                      │
│  OCPP 1.2       │  ╔═══════════════════════════════════════════════╗ │
│  ────────────   │  ║  Install Certificate                          ║ │
│  OCPP 1.5       │  ║  (OCPP 1.6 Security Whitepaper - Use Case M05)║ │
│  ────────────   │  ╚═══════════════════════════════════════════════╝ │
│  OCPP 1.6       │                                                      │
│  ────────────   │  ┌──────────────────────────────────────────────┐  │
│  🔒 SECURITY    │  │  Charge Points with OCPP v1.6                │  │
│  ────────────   │  ├──────────────────────────────────────────────┤  │
│  ► Install Cert │  │  Select Charge Points:                       │  │
│  Get Installed  │  │  ┌──────────────────────────────────────┐   │  │
│  Delete Cert    │  │  │ [x] CP-SITE-001 (WebSocket, Online)  │   │  │
│  Sign Cert      │  │  │ [ ] CP-SITE-002 (WebSocket, Online)  │   │  │
│  Ext Trigger    │  │  │ [x] CP-SITE-003 (SOAP, Online)       │   │  │
│  Security Log   │  │  │ [ ] CP-SITE-004 (WebSocket, Offline) │   │  │
│                 │  │  │ [ ] CP-SITE-005 (SOAP, Online)       │   │  │
│                 │  │  └──────────────────────────────────────┘   │  │
│                 │  │  (Hold Ctrl/Cmd for multi-select)            │  │
│                 │  └──────────────────────────────────────────────┘  │
│                 │                                                      │
│                 │  ┌──────────────────────────────────────────────┐  │
│                 │  │  Certificate Configuration                   │  │
│                 │  ├──────────────────────────────────────────────┤  │
│                 │  │  Certificate Type:                           │  │
│                 │  │  ┌────────────────────────────────────────┐ │  │
│                 │  │  │ ⦿ Central System Root Certificate     │ │  │
│                 │  │  │ ○ Manufacturer Root Certificate       │ │  │
│                 │  │  └────────────────────────────────────────┘ │  │
│                 │  │                                              │  │
│                 │  │  Certificate (PEM Format):                   │  │
│                 │  │  ┌────────────────────────────────────────┐ │  │
│                 │  │  │ -----BEGIN CERTIFICATE-----           │ │  │
│                 │  │  │ MIIDrzCCApegAwIBAgIQCDvgVp...        │ │  │
│                 │  │  │ BQADVjBUMQswCQYDVQQGEwJHQjE...       │ │  │
│                 │  │  │ XzYWNlQWxsaWFuY2UxIjAgBgNVBAM...    │ │  │
│                 │  │  │ ... [paste certificate here]          │ │  │
│                 │  │  │ ... [max 5500 characters]             │ │  │
│                 │  │  │ -----END CERTIFICATE-----             │ │  │
│                 │  │  └────────────────────────────────────────┘ │  │
│                 │  │  (15 rows × 60 cols textarea)                │  │
│                 │  │                                              │  │
│                 │  │  ℹ️ Help:                                    │  │
│                 │  │  • Certificate must be in PEM format         │  │
│                 │  │  • Must be a valid X.509 certificate         │  │
│                 │  │  • Maximum 5500 characters                   │  │
│                 │  │  • For CA root certificates only             │  │
│                 │  │                                              │  │
│                 │  │  📁 [Upload from File] (optional helper)     │  │
│                 │  │                                              │  │
│                 │  │  [  Validate Certificate  ]  (Pre-check)     │  │
│                 │  │                                              │  │
│                 │  │  [  Install Certificate  ]  (Submit)         │  │
│                 │  └──────────────────────────────────────────────┘  │
│                 │                                                      │
└─────────────────┴──────────────────────────────────────────────────────┘
```

### Certificate Validation Preview (Optional Feature)

When user clicks "Validate Certificate":

```
┌──────────────────────────────────────────────┐
│  Certificate Validation Results              │
├──────────────────────────────────────────────┤
│  Status: ✅ Valid                            │
│                                              │
│  Certificate Details:                        │
│  • Subject: CN=SteVe Root CA, O=SteVe OCPP  │
│  • Issuer: CN=SteVe Root CA, O=SteVe OCPP   │
│  • Serial: 7ce1d1602ccdce9053465ddf...       │
│  • Valid From: 2025-11-13 01:28:28 UTC      │
│  • Valid Until: 2035-11-11 01:28:28 UTC     │
│  • Key Type: RSA 4096 bits                   │
│  • Signature: SHA256withRSA                  │
│  • Self-Signed: Yes                          │
│                                              │
│  Hashes (for reference):                     │
│  • Issuer Name Hash: 2edf...                 │
│  • Issuer Key Hash: c264...                  │
│                                              │
│  [  OK  ]                                    │
└──────────────────────────────────────────────┘
```

---

## New Page: Get Installed Certificates

### URL
```
/manager/operations/v1.6/security/GetInstalledCertificateIds
```

### Interface

```
╔═══════════════════════════════════════════════════════════╗
║  Get Installed Certificate IDs                            ║
║  (OCPP 1.6 Security Whitepaper - Use Case N11)          ║
╚═══════════════════════════════════════════════════════════╝

┌───────────────────────────────────────────────────────────┐
│  Charge Points with OCPP v1.6                             │
├───────────────────────────────────────────────────────────┤
│  Select ONE Charge Point:                                 │
│  ┌─────────────────────────────────────────────────┐     │
│  │ ( ) CP-SITE-001 (WebSocket, Online)             │     │
│  │ (•) CP-SITE-002 (WebSocket, Online)  ← Selected │     │
│  │ ( ) CP-SITE-003 (SOAP, Online)                  │     │
│  └─────────────────────────────────────────────────┘     │
└───────────────────────────────────────────────────────────┘

┌───────────────────────────────────────────────────────────┐
│  Filter Options                                           │
├───────────────────────────────────────────────────────────┤
│  Certificate Type:                                        │
│  ┌─────────────────────────────────────────────────┐     │
│  │ [x] Central System Root Certificates            │     │
│  │ [x] Manufacturer Root Certificates              │     │
│  │ [x] Charge Point Certificates                   │     │
│  └─────────────────────────────────────────────────┘     │
│                                                           │
│  [  Get Installed Certificates  ]                        │
└───────────────────────────────────────────────────────────┘
```

### Results Display

After clicking "Get Installed Certificates":

```
╔═══════════════════════════════════════════════════════════╗
║  Installed Certificates on CP-SITE-002                    ║
╚═══════════════════════════════════════════════════════════╝

┌─────┬──────────────────┬──────────────────┬────────────────┬─────────────┐
│ #   │ Type             │ Serial Number    │ Issuer Hash    │ Valid Until │
├─────┼──────────────────┼──────────────────┼────────────────┼─────────────┤
│ 1   │ CentralSystemRoot│ 7ce1d1602ccd... │ 2edf...        │ 2035-11-11  │
│ 2   │ ManufacturerRoot │ a3f4e21908bc... │ 5a1c...        │ 2030-05-15  │
│ 3   │ ChargePointCert  │ 1d5b4397a3fd... │ 2edf...        │ 2026-11-13  │
└─────┴──────────────────┴──────────────────┴────────────────┴─────────────┘

Total: 3 certificates found

[  View Details  ]  [  Export List  ]  [  Delete Selected  ]
```

---

## New Page: Delete Certificate

### Interface

```
╔═══════════════════════════════════════════════════════════╗
║  ⚠️  Delete Certificate                                    ║
║  (OCPP 1.6 Security Whitepaper - Use Case N12)          ║
╚═══════════════════════════════════════════════════════════╝

⚠️ WARNING: Deleting certificates may disrupt communication!

┌───────────────────────────────────────────────────────────┐
│  Charge Point Selection                                   │
├───────────────────────────────────────────────────────────┤
│  Select Charge Point:                                     │
│  [CP-SITE-002 ▼]                                         │
└───────────────────────────────────────────────────────────┘

┌───────────────────────────────────────────────────────────┐
│  Certificate Identification                               │
├───────────────────────────────────────────────────────────┤
│  Certificate Type:                                        │
│  [Central System Root Certificate ▼]                     │
│                                                           │
│  Issuer Name Hash (SHA-256):                             │
│  [2edf...c264_____________________________]              │
│                                                           │
│  Issuer Key Hash (SHA-256):                              │
│  [c264...5a1c_____________________________]              │
│                                                           │
│  Serial Number (Hex):                                     │
│  [7ce1d1602ccdce9053465ddf01474fdc________]              │
│                                                           │
│  ℹ️ Get these values from "Get Installed Certificates"   │
│                                                           │
│  ⚠️ [x] I understand this action cannot be undone        │
│                                                           │
│  [  Delete Certificate  ]                                │
└───────────────────────────────────────────────────────────┘
```

---

## Security Event Log Viewer (New Feature)

### URL
```
/manager/data/security-events
```

### Interface

```
╔═══════════════════════════════════════════════════════════╗
║  🔒 Security Event Log                                     ║
║  (OCPP 1.6 Security Whitepaper)                          ║
╚═══════════════════════════════════════════════════════════╝

┌───────────────────────────────────────────────────────────┐
│  Filters                                                  │
├───────────────────────────────────────────────────────────┤
│  Charge Point: [All ▼]                                   │
│  Event Type:   [All ▼]                                   │
│  Date Range:   [Last 7 Days ▼]                           │
│                                                           │
│  [  Apply Filters  ]  [  Export CSV  ]                   │
└───────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────────┐
│ Security Events                                                         │
├──────────┬──────────────┬──────────────────────┬─────────────────────────┤
│ Time     │ Charge Point │ Event Type           │ Technical Info          │
├──────────┼──────────────┼──────────────────────┼─────────────────────────┤
│ 15:30:01 │ CP-SITE-002  │ ⚠️ InvalidCertificate │ Cert expired           │
│ 14:22:15 │ CP-SITE-003  │ ✅ CertInstalled      │ Root CA installed       │
│ 12:05:33 │ CP-SITE-001  │ ⚠️ InvalidTLSVersion  │ TLS 1.0 rejected       │
│ 11:45:02 │ CP-SITE-004  │ 🔄 CertificateSigned  │ New cert signed        │
│ 09:15:20 │ CP-SITE-002  │ ✅ CSRSent            │ CSR to CA              │
│ 08:33:11 │ CP-SITE-005  │ ⚠️ FailedAuthAttempt  │ Wrong password         │
├──────────┴──────────────┴──────────────────────┴─────────────────────────┤
│ Showing 6 of 142 events                            [◀ Previous] [Next ▶] │
└─────────────────────────────────────────────────────────────────────────┘

Event Types Legend:
✅ Success  ⚠️ Warning  ❌ Error  🔄 Info  🔒 Security
```

---

## Certificate Details View (Drill-down)

When viewing an installed certificate:

```
╔═══════════════════════════════════════════════════════════╗
║  Certificate Details - CP-SITE-002                        ║
╚═══════════════════════════════════════════════════════════╝

┌───────────────────────────────────────────────────────────┐
│  General Information                                      │
├───────────────────────────────────────────────────────────┤
│  Certificate ID:       #1234                             │
│  Charge Point:         CP-SITE-002                       │
│  Certificate Type:     Central System Root Certificate   │
│  Status:               ✅ Active                          │
│  Installed Date:       2025-11-13 01:55:00 UTC          │
└───────────────────────────────────────────────────────────┘

┌───────────────────────────────────────────────────────────┐
│  Certificate Properties                                   │
├───────────────────────────────────────────────────────────┤
│  Subject:              CN=SteVe Root CA, O=SteVe OCPP,   │
│                        OU=Charging, L=City, ST=State,    │
│                        C=US                               │
│                                                           │
│  Issuer:               CN=SteVe Root CA, O=SteVe OCPP,   │
│                        OU=Charging, L=City, ST=State,    │
│                        C=US                               │
│                                                           │
│  Serial Number:        7ce1d1602ccdce9053465ddf01474fdc  │
│  Version:              3 (X.509v3)                       │
│  Signature Algorithm:  SHA256withRSA                      │
│  Public Key:           RSA 4096 bits                     │
│                                                           │
│  Valid From:           2025-11-13 01:28:28 UTC          │
│  Valid Until:          2035-11-11 01:28:28 UTC          │
│  Days Remaining:       ✅ 3650 days                       │
└───────────────────────────────────────────────────────────┘

┌───────────────────────────────────────────────────────────┐
│  Hash Values (for OCPP)                                   │
├───────────────────────────────────────────────────────────┤
│  Issuer Name Hash:     2edfc26433...                     │
│  Issuer Key Hash:      c264331ace...                     │
└───────────────────────────────────────────────────────────┘

┌───────────────────────────────────────────────────────────┐
│  Certificate PEM Data                                     │
├───────────────────────────────────────────────────────────┤
│  -----BEGIN CERTIFICATE-----                             │
│  MIIDrzCCApegAwIBAgIQCDvgVpBCRrGhdWrJWZHHSjANBgkq...  │
│  BQADVjBUMQswCQYDVQQGEwJHQjEYMBYGA1UEChMPU2VjdGln...  │
│  ... (full certificate data)                             │
│  -----END CERTIFICATE-----                               │
│                                                           │
│  [  Copy to Clipboard  ]  [  Download PEM  ]            │
└───────────────────────────────────────────────────────────┘

[  Delete This Certificate  ]  [  Back to List  ]
```

---

## Dashboard Widget (Optional Enhancement)

Add a certificate status widget to the main dashboard:

```
┌─────────────────────────────────────────────────────┐
│  🔒 Certificate Status                               │
├─────────────────────────────────────────────────────┤
│  ✅ 45 Valid Certificates                            │
│  ⚠️  3 Expiring Soon (< 30 days)                    │
│  ❌  2 Expired Certificates                          │
│                                                     │
│  Recent Security Events:                            │
│  • 15:30 - CP-002: Invalid cert rejected           │
│  • 14:22 - CP-003: New root CA installed           │
│  • 12:05 - CP-001: TLS version mismatch            │
│                                                     │
│  [  View All Certificates  ]                        │
└─────────────────────────────────────────────────────┘
```

---

## Mobile Responsiveness

The current SteVe UI is **not fully mobile-optimized**. For certificate management:

### Desktop (> 1024px)
```
┌─────────────┬───────────────────────────┐
│   Sidebar   │    Main Content           │
│   (20%)     │    (80%)                  │
└─────────────┴───────────────────────────┘
```

### Tablet (768px - 1024px)
```
┌─────────────┬───────────────────┐
│  Collapsed  │   Main Content    │
│  Menu (☰)   │   (90%)           │
└─────────────┴───────────────────┘
```

### Mobile (< 768px)
```
┌─────────────────────────────────┐
│  ☰ Menu (Hamburger)             │
├─────────────────────────────────┤
│  Main Content (100%)            │
│  (Forms stack vertically)       │
└─────────────────────────────────┘
```

---

## JavaScript Interactions

### Client-side Features

```javascript
// Current SteVe uses minimal JavaScript:

1. jQuery DateTimePicker
   - For date/time fields
   - Future-only dates for operations like UpdateFirmware

2. Table Sorting (Stupidtable.js)
   - Click column headers to sort
   - Multi-column sorting

3. Form Validation
   - Basic client-side validation
   - Server-side validation is primary

4. Charge Point Multi-Select
   - Standard HTML multi-select
   - Hold Ctrl/Cmd for multiple selection
```

### Proposed Enhancements for Certificate UI

```javascript
// Optional enhancements:

1. Certificate Paste Helper
   - Auto-detect PEM format
   - Remove extra whitespace
   - Validate BEGIN/END markers

2. File Upload
   - Browse for .pem, .crt, .cer files
   - Auto-populate textarea

3. Live Validation
   - Check certificate format as you type
   - Show character count (max 5500)
   - Parse and display cert info

4. Copy to Clipboard
   - Quick copy of cert data
   - Copy hash values

5. Certificate Preview
   - Expand/collapse full PEM data
   - Show human-readable details
```

---

## Accessibility Features

Current SteVe has basic accessibility:

✅ **Good:**
- Semantic HTML
- Form labels properly associated
- Keyboard navigation works
- No JavaScript required for basic operations

⚠️ **Needs Improvement:**
- ARIA labels could be added
- Screen reader announcements for async operations
- Better focus management
- Color contrast could be improved in some areas

---

## Form Validation Display

### Client-side Validation Example

```
╔══════════════════════════════════════════════════════════╗
║  ⚠️ Please fix the following errors:                     ║
╠══════════════════════════════════════════════════════════╣
║  • Certificate Type is required                          ║
║  • Certificate is required                               ║
║  • Certificate must not exceed 5500 characters           ║
║  • At least one Charge Point must be selected            ║
╚══════════════════════════════════════════════════════════╝
```

### Field-level Validation

```
Certificate (PEM format):
┌────────────────────────────────────────────┐
│ -----BEGIN CERTIFICATE-----               │
│ MIIDrzCCApegAwIBAgIQCDvgVpBCRrGhd...     │
│                                            │
└────────────────────────────────────────────┘
✅ Valid PEM format (1,245 / 5,500 characters)

vs.

Certificate (PEM format):
┌────────────────────────────────────────────┐
│ This is not a valid certificate            │
│                                            │
└────────────────────────────────────────────┘
❌ Invalid PEM format. Must start with -----BEGIN CERTIFICATE-----
```

---

## Comparison: Old vs New

### Before (Current Operations)
```
Standard OCPP Operations Only
├── No certificate management
├── No security event logging
├── Manual certificate installation on charge points
└── No visibility into installed certificates
```

### After (With Certificate Management)
```
Complete Certificate Lifecycle Management
├── Install certificates remotely
├── View installed certificates
├── Delete expired certificates
├── Track certificate signing requests
├── Monitor security events
└── Automated certificate validation
```

---

## Implementation Notes

### CSS Classes to Use (Existing)

```css
/* Form containers */
.userInput          - Standard form table
.userInputFullPage  - Full-width form

/* Results tables */
.res                - Results table with sorting
.cpd                - Charge point details

/* Content areas */
.content            - Main content wrapper
.left-menu          - Side navigation
.op16-content       - OCPP 1.6 content area

/* Buttons */
.submit-button      - Primary action button

/* Highlighting */
.highlight          - Current menu item
```

### New CSS Needed (Minimal)

```css
/* Security-specific styling */
.security-warning {
    background: #fff3cd;
    border-left: 4px solid #ffc107;
    padding: 10px;
    margin: 10px 0;
}

.cert-preview {
    font-family: monospace;
    font-size: 11px;
    background: #f8f9fa;
    padding: 10px;
    border: 1px solid #dee2e6;
    max-height: 300px;
    overflow-y: auto;
}

.cert-status-valid {
    color: #28a745;
    font-weight: bold;
}

.cert-status-expiring {
    color: #ffc107;
    font-weight: bold;
}

.cert-status-expired {
    color: #dc3545;
    font-weight: bold;
}

.security-event-icon {
    font-size: 16px;
    margin-right: 5px;
}
```

---

## User Workflow Examples

### Workflow 1: Install New Root CA Certificate

1. Navigate: **Operations → v1.6 → Security → Install Certificate**
2. Select target charge points (multi-select)
3. Choose certificate type: "Central System Root Certificate"
4. Paste PEM certificate in textarea
5. (Optional) Click "Validate Certificate" to preview
6. Click "Install Certificate"
7. View task results showing success/failure per charge point

### Workflow 2: Check Installed Certificates

1. Navigate: **Operations → v1.6 → Security → Get Installed Certificates**
2. Select one charge point
3. Select certificate types to query
4. Click "Get Installed Certificates"
5. View table of installed certificates with details
6. Click "View Details" to see full certificate information

### Workflow 3: Remove Expired Certificate

1. Navigate: **Operations → v1.6 → Security → Delete Certificate**
2. Select charge point
3. Enter certificate identification (hash values, serial)
4. Confirm deletion warning
5. Click "Delete Certificate"
6. View confirmation of deletion

### Workflow 4: Monitor Security Events

1. Navigate: **Data Management → Security Events**
2. Filter by charge point, event type, date range
3. Review security event log
4. Export to CSV for compliance reporting

---

## Conclusion

### Current UI Strengths
✅ Clean, functional design  
✅ Easy to navigate  
✅ Consistent patterns  
✅ Works without JavaScript  
✅ Fast and lightweight  

### Proposed Certificate UI Advantages
✅ Follows existing patterns (easy to implement)  
✅ Minimal design changes needed  
✅ Leverages existing components  
✅ Intuitive for current SteVe users  
✅ Can be implemented incrementally  

### UI Development Effort
- **Design**: 1-2 days (uses existing patterns)
- **JSP Templates**: 3-4 days (5-6 new pages)
- **CSS**: 1 day (minimal new styles)
- **JavaScript**: 2-3 days (optional enhancements)
- **Total UI Effort**: ~1 week

The certificate management UI integrates seamlessly with SteVe's existing design language and requires minimal new styling or JavaScript. Users familiar with current operations will immediately understand how to use the new certificate features.

---

**Document Version**: 1.0  
**Last Updated**: November 20, 2025  
**For**: SteVe 3.8.0 OCPP 1.6 Security Implementation

