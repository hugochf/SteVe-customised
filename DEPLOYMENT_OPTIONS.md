# SteVe OCPP 1.6 Security - Deployment Options Summary

## 🎯 You Have 3 Main Options

### **Option 1: Deploy Complete Package to New Server** ⭐ EASIEST

**Best for:** Fresh installations, test environments, duplicate production systems

**What you get:**
- ✅ Pre-built `steve.jar` (ready to run)
- ✅ SQL migration scripts
- ✅ Configuration templates
- ✅ Complete documentation
- ✅ Quick deployment script

**Time required:** ~30 minutes

**Steps:**
```bash
# 1. Transfer package to target server
scp /tmp/steve-ocpp16-security-*.tar.gz user@target-server:/opt/

# 2. Extract on target server
ssh user@target-server
cd /opt
tar -xzf steve-ocpp16-security-*.tar.gz
cd steve-ocpp16-security-*

# 3. Read the README
cat README.md

# 4. Use quick deploy script (optional)
./quick-deploy.sh

# 5. Or manually:
# - Setup MySQL database
# - Apply SQL migration
# - Configure main.properties
# - Run: java -jar app/steve.jar
```

**Package location:** `/tmp/steve-ocpp16-security-20251124-055200.tar.gz`

---

### **Option 2: Integrate into Existing SteVe** ⚙️ MODERATE

**Best for:** Production systems with existing data and customizations

**What you need:**
- ✅ Working SteVe installation (v3.0.0+)
- ✅ Access to source code
- ✅ Ability to rebuild application
- ✅ Database backup (IMPORTANT!)

**Time required:** ~2-3 hours

**Steps:**
```bash
# 1. Extract the package
cd /opt
tar -xzf steve-ocpp16-security-*.tar.gz
cd steve-ocpp16-security-*

# 2. Read integration guide
cat docs/INTEGRATION_PATCH.md

# 3. Backup your existing SteVe
mysqldump stevedb > backup_$(date +%Y%m%d).sql
tar -czf steve_backup.tar.gz /path/to/your/steve/

# 4. Apply database migration
mysql stevedb < sql/V1_0_3__add_certificate_tables.sql

# 5. Copy new files from files-to-integrate/
cp -r files-to-integrate/java/* /path/to/your/steve/src/main/java/
cp -r files-to-integrate/webapp/* /path/to/your/steve/src/main/resources/webapp/

# 6. Apply code patches (see INTEGRATION_PATCH.md)
# Modify these 4 files:
# - ChargePointServiceClient.java
# - SecurityConfiguration.java
# - BeanConfiguration.java
# - SteveAppContext.java

# 7. Rebuild
cd /path/to/your/steve
mvn clean package -DskipTests

# 8. Restart and test
```

**Rollback:** Use your backups if something goes wrong

---

### **Option 3: Git-Based Deployment** 🔄 PROFESSIONAL

**Best for:** Long-term maintenance, team environments, version control

**What you need:**
- ✅ Git repository
- ✅ Understanding of Git workflows
- ✅ CI/CD pipeline (optional)

**Time required:** ~1 hour (initial setup)

**Steps:**
```bash
# Option 3A: Clone this entire customized SteVe
cd /opt
git init steve-security
cd steve-security
# Copy all files from current installation
cp -r /opt/steve/* .
git add .
git commit -m "OCPP 1.6 Security - InstallCertificate implementation"
git remote add origin git@your-server:steve-security.git
git push -u origin main

# On target server:
git clone git@your-server:steve-security.git
cd steve-security
mvn clean package -DskipTests
java -jar target/steve.jar

# Option 3B: Create patch file
cd /opt/steve
git diff > ocpp16-security.patch

# On target server with existing SteVe:
cd /path/to/steve
git apply /path/to/ocpp16-security.patch
mvn clean package -DskipTests
```

**Benefits:**
- Version control
- Easy rollback
- Team collaboration
- Change tracking
- CI/CD integration

---

## 📊 Comparison Table

| Feature | Option 1 (Package) | Option 2 (Integrate) | Option 3 (Git) |
|---------|-------------------|---------------------|----------------|
| **Difficulty** | ⭐ Easy | ⭐⭐ Moderate | ⭐⭐⭐ Advanced |
| **Time** | 30 min | 2-3 hours | 1 hour + learning |
| **Existing Data** | ❌ Lost | ✅ Preserved | ✅ Preserved |
| **Customizations** | ❌ Lost | ✅ Preserved | ✅ Preserved |
| **Maintenance** | Independent | Manual merges | Git workflows |
| **Rollback** | Reinstall | Use backup | `git revert` |
| **Team Work** | Manual | Manual | ✅ Collaborative |
| **Updates** | Replace JAR | Manual patch | `git pull` |

---

## 🎯 Recommendations

### Scenario 1: "I want to test this on another server"
→ **Use Option 1** (Package)
- Fastest
- Clean installation
- Easy to discard if not needed

### Scenario 2: "I need this in my production SteVe with existing data"
→ **Use Option 2** (Integration)
- Preserves existing data
- Keeps your customizations
- Take backups first!

### Scenario 3: "I want to maintain this long-term across multiple servers"
→ **Use Option 3** (Git)
- Version control benefits
- Easy to deploy to multiple servers
- Professional workflow
- Easy to track changes

### Scenario 4: "I just want to show my boss/team what this does"
→ **Use Option 1** (Package) + VM or Docker
- Quick demo
- No risk to production
- Can be discarded after demo

---

## 📦 Package Contents

The deployment package includes:

```
steve-ocpp16-security-YYYYMMDD-HHMMSS.tar.gz
├── app/
│   └── steve.jar (1.7MB)              # Ready to run
├── sql/
│   └── V1_0_3__*.sql                  # Database migration
├── config/
│   └── main.properties.template       # Configuration
├── docs/
│   ├── DEPLOYMENT_GUIDE.md            # Full guide
│   ├── INTEGRATION_PATCH.md           # Integration steps
│   ├── IMPLEMENTATION_COMPLETE.md     # Technical details
│   └── MODIFIED_FILES.md              # List of changes
├── files-to-integrate/
│   ├── java/                          # New Java files
│   └── webapp/                        # New JSP files
├── README.md                          # Quick start
└── quick-deploy.sh                    # Automated deployment
```

---

## 🚀 Quick Start Commands

### For New Server (Option 1):
```bash
# Extract and run quick deploy
tar -xzf steve-ocpp16-security-*.tar.gz
cd steve-ocpp16-security-*
./quick-deploy.sh
```

### For Existing Installation (Option 2):
```bash
# Extract and read integration guide
tar -xzf steve-ocpp16-security-*.tar.gz
cd steve-ocpp16-security-*
less docs/INTEGRATION_PATCH.md
```

### For Git Deployment (Option 3):
```bash
# Clone or create patch
# See Option 3 details above
```

---

## ✅ What This Adds to SteVe

1. **New OCPP Operation:** InstallCertificate (OCPP 1.6 Security Whitepaper)
2. **Web UI:** User-friendly form for certificate installation
3. **File Upload:** Support for .pem, .crt, .cer files
4. **Certificate Validation:** PEM format validation (5500 char limit)
5. **Status Tracking:** Real-time status updates (PENDING/ACCEPTED/REJECTED/FAILED)
6. **Auto-refresh:** Status page refreshes every 5 seconds
7. **Database:** Persistent storage of certificate installations
8. **Multi-charger:** Support for multiple charge points

---

## 📋 Files Modified/Added

### New Files (11 total):
- 7 Java classes
- 3 JSP views
- 1 SQL migration

### Modified Files (4 total):
- ChargePointServiceClient.java
- SecurityConfiguration.java
- BeanConfiguration.java
- SteveAppContext.java

**See `docs/MODIFIED_FILES.md` in the package for complete list**

---

## 🆘 Need Help?

### Documentation Available:
1. **DEPLOYMENT_GUIDE.md** - Complete deployment instructions
2. **INTEGRATION_PATCH.md** - Exact code changes for integration
3. **IMPLEMENTATION_COMPLETE.md** - Technical implementation details
4. **MODIFIED_FILES.md** - List of all changed files

### Troubleshooting:
- Check logs: `tail -f logs/steve.log`
- Verify database migration succeeded
- Ensure all files are in correct locations
- Check Java version (17+ required)

### Testing:
- URL: https://your-server:8443/steve/manager/operations/v1.6/security/InstallCertificate
- Default credentials: admin / 1234 (change in production!)

---

## 📍 Current Status

✅ Deployment package created: `/tmp/steve-ocpp16-security-20251124-055200.tar.gz`
✅ Size: 1.7MB
✅ Ready to transfer to another server
✅ Includes all documentation and source files

**Next step:** Choose your option above and follow the instructions!


