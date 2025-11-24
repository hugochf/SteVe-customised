# 🚀 Quick Access - InstallCertificate Prototype

## ✅ Ready to Use!

Your prototype is live and accessible!

## 🌐 Access URL

**Public URL** (from anywhere):
```
http://54.199.167.120:8889/InstallCertificate.html
```

**Local URL** (from server):
```
http://localhost:8889/InstallCertificate.html
```

## ✨ Features Available

1. **Upload Certificate File** (.pem, .crt, .cer)
2. **Or Paste Certificate** directly into text area
3. **Select Certificate Type** (Central System Root, Manufacturer Root)
4. **Select Charge Points** (simulated)
5. **Real-time Validation** of PEM format
6. **Character Counter** (5,500 limit per OCPP spec)
7. **Preview & Execute** with visual feedback

## 🧪 Test It Now

### Quick Test Commands:
```bash
# Test from server
curl -I http://localhost:8889/InstallCertificate.html

# Test from anywhere
curl -I http://54.199.167.120:8889/InstallCertificate.html

# Should return: HTTP/1.0 200 OK
```

### Test Certificate
A sample certificate is available for testing at:
```
/opt/steve/prototype/views/test-cert.pem
```

## 🎯 What This Is

- ✅ **Functional UI** - Complete interface design
- ✅ **File Upload** - Working file handling
- ✅ **Validation** - Real format checking
- ✅ **Visual Feedback** - Success/error messages
- ⚠️ **Simulation Only** - Does NOT send real OCPP messages
- ⚠️ **No Database** - Does NOT persist data
- ⚠️ **Not Integrated** - Separate from SteVe authentication

## 📋 Use Cases

### ✅ Perfect For:
- Stakeholder demonstrations
- UI/UX feedback gathering  
- Concept approval
- Feature discussion
- Requirements validation

### ❌ NOT For:
- Production use
- Real charge point testing
- Actual certificate installation
- Security audits

## 🔄 Integration Options

### Current: Standalone Demo
- **Status**: ✅ Working now
- **Effort**: ✅ Done
- **Use**: Demo and approval

### Option: Copy to SteVe Static
- **Status**: ⏳ Needs rebuild
- **Effort**: 1-2 hours
- **Use**: Integrated demo look

### Option: Full Production
- **Status**: ⏳ Not started
- **Effort**: 8-11 weeks
- **Use**: Real functionality
- **Plan**: See `/opt/steve/OCPP16_SECURITY_IMPLEMENTATION_PLAN.md`

## 🛠️ Server Management

### Check Status
```bash
ps aux | grep "http.server 8889"
```

### Start Server (if stopped)
```bash
cd /opt/steve/prototype/views
python3 -m http.server 8889 --bind 0.0.0.0 &
```

### Stop Server
```bash
pkill -f "http.server 8889"
```

### Restart Server
```bash
pkill -f "http.server 8889"
sleep 2
cd /opt/steve/prototype/views
python3 -m http.server 8889 --bind 0.0.0.0 &
```

## 🔐 AWS Security Group

Ensure port 8889 is open:
- **Type**: Custom TCP
- **Port**: 8889
- **Source**: 0.0.0.0/0 (or specific IPs)
- **Description**: InstallCertificate Prototype Demo

## 📱 Share With Team

Just send them this URL:
```
http://54.199.167.120:8889/InstallCertificate.html
```

No login required! Works immediately!

## 🎬 Demo Script

See detailed demo script at:
```
/opt/steve/prototype/docs/DEMO-SCRIPT.md
```

Quick talking points:
1. "This is the proposed UI for certificate installation"
2. "You can upload a file or paste certificate content"
3. "Real-time validation ensures correct PEM format"
4. "Select one or multiple charge points"
5. "This is a prototype - production version will send real OCPP messages"

## 📊 Next Steps

### Phase 1: Demo & Feedback (Now) ✅
1. Access prototype
2. Show stakeholders
3. Gather feedback
4. Document requirements

### Phase 2: Approval (Week 1)
1. Present to decision makers
2. Get budget approval
3. Allocate development resources
4. Set timeline

### Phase 3: Development (Weeks 2-10)
1. Backend implementation
2. Database integration
3. OCPP communication
4. Testing & validation

### Phase 4: Deployment (Weeks 11-12)
1. Production testing
2. Documentation
3. Deployment
4. Training

## ❓ FAQ

**Q: Can I install real certificates with this?**
A: No, this is a demo only. It simulates the response.

**Q: Why is it on a different port than SteVe?**
A: Easier demo access without requiring SteVe login.

**Q: How do I integrate it into SteVe's menu?**
A: That requires full production implementation (8-11 weeks).

**Q: Can I customize the UI?**
A: Yes! Edit `/opt/steve/prototype/views/InstallCertificate.html`

**Q: The page isn't loading?**
A: Check:
   1. Server is running: `ps aux | grep http.server`
   2. Port 8889 is open in AWS Security Group
   3. Using correct IP: 54.199.167.120 (not 54.248.208.140)

## 🎉 Ready to Demo!

Your prototype is fully functional and ready to demonstrate!

**Access now**: http://54.199.167.120:8889/InstallCertificate.html

---

*Last Updated: November 20, 2025*
*Status: ✅ Live and Ready*

