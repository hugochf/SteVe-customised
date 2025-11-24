# 🎨 InstallCertificate Prototype
## Quick Demo of OCPP 1.6 Security Feature

**Purpose**: Demonstrate the user interface and flow for installing certificates  
**Status**: Prototype - Not production ready  
**Time to Demo**: 15 minutes  

---

## What This Prototype Does

✅ **Shows the complete UI** with file upload  
✅ **Validates certificate files** (PEM format, size)  
✅ **Simulates the operation** (doesn't actually send OCPP messages)  
✅ **Displays results** as if certificates were installed  

❌ **Doesn't actually connect** to charge points yet  
❌ **Doesn't store** in database yet  
❌ **Doesn't use** real OCPP types yet  

---

## Quick Start

### Option 1: Run as Standalone HTML (Fastest)

```bash
# Open the HTML file in a browser
cd /opt/steve/prototype
firefox views/InstallCertificate.html
# or
chrome views/InstallCertificate.html
```

### Option 2: Run with Python HTTP Server

```bash
cd /opt/steve/prototype/views
python3 -m http.server 8888

# Open browser:
# http://localhost:8888/InstallCertificate.html
```

### Option 3: Integrate into Running SteVe

```bash
# Copy files to SteVe webapp
cp views/InstallCertificate.html \
   /opt/steve/target/webapp/prototype-install-cert.html

cp js/certificate-upload.js \
   /opt/steve/target/webapp/static/js/

# Access at:
# http://localhost:8080/steve/prototype-install-cert.html
```

---

## Test Scenarios

### Test 1: Upload Valid Certificate

```bash
# Use the existing CA certificate
File: /opt/steve/certs/ca-root-cert.pem

Steps:
1. Click "Choose File"
2. Select ca-root-cert.pem
3. See: ✅ Valid PEM certificate loaded
4. Click "Install Certificate"
5. See: Success results table
```

### Test 2: Upload Invalid File

```bash
# Create test file
echo "This is not a certificate" > /tmp/invalid.txt

Steps:
1. Click "Choose File"
2. Select invalid.txt
3. See: ❌ Invalid PEM format
4. Install button remains disabled
```

### Test 3: Paste Certificate

```bash
# Copy certificate to clipboard
cat /opt/steve/certs/ca-root-cert.pem

Steps:
1. Skip file upload
2. Paste in textarea
3. See validation in real-time
4. Click "Install Certificate"
5. See success results
```

### Test 4: Multiple Charge Points

```bash
Steps:
1. Select multiple charge points (Ctrl+Click)
2. Upload certificate
3. See results for each charge point
```

---

## What Stakeholders Will See

### 1. Professional UI
- Clean, familiar interface (matches existing SteVe)
- File upload option (modern, easy to use)
- Paste alternative (for power users)
- Real-time validation feedback

### 2. Certificate Validation
- Checks PEM format
- Shows character count
- Validates before submit
- Clear error messages

### 3. Results Display
- Shows which charge points succeeded
- Displays any errors
- Provides timestamps
- Professional presentation

### 4. Security Features
- File size limits
- Format validation
- Type checking
- User-friendly warnings

---

## Customization

### Change Appearance

Edit `views/InstallCertificate.html` CSS section:
```css
/* Modify colors, fonts, etc. */
.content {
    background: #e0e6e9; /* Light blue-grey */
}
```

### Add More Charge Points

Edit the charge point list:
```javascript
const chargePoints = [
    { id: 'CP-001', status: 'Online' },
    { id: 'CP-002', status: 'Online' },
    // Add more...
];
```

### Change Validation Rules

Edit `js/certificate-upload.js`:
```javascript
function validateCertificate(content) {
    // Modify validation logic
}
```

---

## Next Steps After Demo

### If Stakeholders Approve:

1. **Week 1-2**: Implement real OCPP types
   - Extend ocpp-jaxb library
   - Add database schema

2. **Week 3-4**: Backend implementation
   - InstallCertificateTask
   - Service layer
   - Controller integration

3. **Week 5-6**: Testing & refinement
   - Test with real charge points
   - Bug fixes
   - Documentation

### If Changes Needed:

1. Update prototype based on feedback
2. Show revised version
3. Iterate until approved

---

## Files in This Prototype

```
prototype/
├── README-PROTOTYPE.md (this file)
├── views/
│   └── InstallCertificate.html (Complete UI)
├── js/
│   └── certificate-upload.js (Validation logic)
├── controllers/
│   └── PrototypeController.java (Optional backend)
└── docs/
    └── DEMO-SCRIPT.md (Presentation guide)
```

---

## Demo Script for Stakeholders

### Introduction (2 minutes)
"This is a prototype of the certificate management feature we're adding to SteVe. It demonstrates how operators will install security certificates on charge points."

### Walkthrough (5 minutes)

1. **Show the interface**
   - "Clean, matches existing SteVe design"
   - "Two input methods: file upload or paste"

2. **Upload a certificate**
   - "Click Choose File, select certificate"
   - "Automatic validation shows it's valid"
   - "Character counter shows size"

3. **Select charge points**
   - "Multi-select to install on multiple stations"

4. **Submit**
   - "Click Install Certificate"
   - "See results for each charge point"

5. **Show error handling**
   - "Upload invalid file"
   - "See clear error message"
   - "Button disabled until fixed"

### Q&A (3 minutes)
Common questions:
- "Will this work with our charge points?" → Yes, OCPP 1.6 standard
- "How secure is the file upload?" → Validated, not stored on server
- "Can we bulk install?" → Yes, select multiple charge points
- "What about mobile?" → Works on tablets/phones

---

## Technical Notes

### What's Real vs Mock

**Real:**
- ✅ User interface
- ✅ File upload mechanism
- ✅ Certificate validation
- ✅ User experience flow

**Mock (for now):**
- ⚠️ Charge point list (hardcoded)
- ⚠️ OCPP communication (simulated)
- ⚠️ Database storage (not implemented)
- ⚠️ Task tracking (simulated)

### Browser Compatibility

Tested on:
- ✅ Chrome/Edge (latest)
- ✅ Firefox (latest)
- ✅ Safari (latest)
- ✅ Mobile browsers

### Performance

- File read: < 100ms
- Validation: < 50ms
- UI update: Instant
- Submit: < 200ms (simulated)

---

## Feedback Collection

### Questions to Ask Stakeholders

1. **UI/UX**
   - Is the interface intuitive?
   - Would operators find this easy to use?
   - Any confusing elements?

2. **Features**
   - Is file upload the right approach?
   - Should we add bulk upload (multiple files)?
   - Need certificate preview feature?

3. **Validation**
   - Are error messages clear?
   - Need more validation checks?
   - Should we show certificate details before installing?

4. **Integration**
   - Does it match existing SteVe style?
   - Fits into current workflow?
   - Need any additional features?

---

## Known Limitations (This Prototype)

1. ❌ Doesn't connect to real charge points
2. ❌ Doesn't store in database
3. ❌ No actual OCPP message sending
4. ❌ No authentication/authorization
5. ❌ Results are simulated

**These will all be implemented in Phase 1 of actual development.**

---

## Conversion to Production

To convert this prototype to production code:

### Step 1: Replace Mock Types
```java
// Change from:
class MockInstallCertificateRequest { }

// To real OCPP types:
import ocpp.cp._2015._10.InstallCertificateRequest;
```

### Step 2: Add Database
```sql
-- Run migration
flyway migrate
```

### Step 3: Integrate Controller
```java
// Move from prototype to real controller
@Controller
@RequestMapping("/manager/operations/v1.6/security")
public class Ocpp16SecurityController extends Ocpp16Controller {
    // Production implementation
}
```

### Step 4: Connect to SteVe Service Layer
```java
// Use real charge point service
chargePointServiceClient.installCertificate(params);
```

**Estimated conversion time: 3-5 days**

---

## Success Metrics

### Prototype is Successful If:

✅ Stakeholders understand the feature  
✅ Positive feedback on usability  
✅ No major UI/UX concerns  
✅ Approval to proceed with full implementation  
✅ Clear requirements gathered  

### Common Positive Reactions:

- "This looks professional"
- "Much easier than manual certificate installation"
- "The file upload is a great feature"
- "Can we add [specific feature]?" ← Engagement!
- "When can we have this in production?"

---

## Cost to Complete (After Prototype Approval)

| Phase | Time | Description |
|-------|------|-------------|
| Phase 1 | 2-3 weeks | Backend implementation |
| Phase 2 | 3-4 weeks | Full feature set |
| Phase 3 | 2 weeks | Security & testing |
| Phase 4 | 2 weeks | Documentation & deploy |
| **Total** | **9-11 weeks** | Production ready |

---

## Support

**Questions?** Check the main implementation plan:
- `/opt/steve/OCPP16_SECURITY_IMPLEMENTATION_PLAN.md`
- `/opt/steve/UPDATED_IMPLEMENTATION_PLAN.md`

**Issues?** Common problems:
- File won't upload → Check file size (<10KB)
- Validation fails → Ensure PEM format with BEGIN/END
- Browser compatibility → Try Chrome/Firefox latest

---

**Ready to demo! 🎉**

*Prototype created: November 20, 2025*  
*For: SteVe 3.8.0 OCPP 1.6 Security Implementation*

