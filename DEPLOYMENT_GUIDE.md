# SteVe with OCPP 1.6 Security - Deployment Guide

## Quick Deployment to New Server

### Prerequisites
- Java 17 or later
- MySQL 8.0 or later
- PM2 (optional, for process management)

### Step 1: Transfer Files
```bash
# On source server, create deployment package
cd /opt/steve
tar -czf steve-security-deployment.tar.gz \
    target/steve.jar \
    src/main/resources/config/prod/main.properties \
    src/main/resources/db/migration/*.sql

# Transfer to target server
scp steve-security-deployment.tar.gz user@target-server:/opt/
```

### Step 2: Database Setup on Target Server
```bash
# Create database
sudo mysql -e "CREATE DATABASE IF NOT EXISTS stevedb CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"

# Run migrations (in order)
sudo mysql stevedb < V0_0_1__init.sql
# ... other migrations ...
sudo mysql stevedb < V1_0_3__add_certificate_tables.sql
```

### Step 3: Configuration
```bash
# Edit main.properties
nano /opt/steve/src/main/resources/config/prod/main.properties

# Update:
# - db.ip, db.port, db.schema
# - db.user, db.password
# - jetty.host, jetty.http.port, jetty.https.port
```

### Step 4: Start Application
```bash
java -jar /opt/steve/target/steve.jar
# Or with PM2:
pm2 start java --name steve -- -jar /opt/steve/target/steve.jar
```

---

## Integration into Existing SteVe Installation

### Prerequisites
- Existing SteVe installation (any version >= 3.0.0)
- Access to modify source code and rebuild
- Database backup (IMPORTANT!)

### Step 1: Database Migration
```sql
-- Apply certificate tables
-- See: src/main/resources/db/migration/V1_0_3__add_certificate_tables.sql
```

### Step 2: Add New Java Files
Copy these NEW files to your existing SteVe:
- `src/main/java/de/rwth/idsg/steve/web/controller/Ocpp16SecurityController.java`
- `src/main/java/de/rwth/idsg/steve/service/CertificateService.java`
- `src/main/java/de/rwth/idsg/steve/repository/CertificateRepository.java`
- `src/main/java/de/rwth/idsg/steve/repository/impl/CertificateRepositoryImpl.java`
- `src/main/java/de/rwth/idsg/steve/repository/dto/InstalledCertificate.java`
- `src/main/java/de/rwth/idsg/steve/ocpp/task/InstallCertificateTask.java`
- `src/main/java/de/rwth/idsg/steve/web/dto/ocpp/InstallCertificateParams.java`

### Step 3: Add JSP Views
Copy these NEW view files:
- `src/main/resources/webapp/WEB-INF/views/op16/security/InstallCertificate.jsp`
- `src/main/resources/webapp/WEB-INF/views/op16/security/CertificateList.jsp`
- `src/main/resources/webapp/WEB-INF/views/op-forms/InstallCertificateForm.jsp`

### Step 4: Modify Existing Files
These files need modifications (see INTEGRATION_PATCH.md for exact changes):
- `src/main/java/de/rwth/idsg/steve/service/ChargePointServiceClient.java`
  - Add `installCertificate()` method
- `src/main/java/de/rwth/idsg/steve/config/SecurityConfiguration.java`
  - Add CSRF exception for InstallCertificate endpoint
- `src/main/java/de/rwth/idsg/steve/config/BeanConfiguration.java`
  - Add multipart resolver bean
- `src/main/java/de/rwth/idsg/steve/SteveAppContext.java`
  - Add multipart configuration to DispatcherServlet

### Step 5: Rebuild and Test
```bash
mvn clean package -DskipTests
# Test the application
```

---

## Option Comparison

| Aspect | Full Deployment | Integration |
|--------|----------------|-------------|
| **Difficulty** | Easy | Moderate |
| **Time Required** | 30 minutes | 2-3 hours |
| **Existing Data** | Fresh install | Preserved |
| **Customizations** | Lost | Preserved |
| **Maintenance** | Independent | Needs merge on updates |
| **Best For** | New servers, test environments | Production systems with data |

---

## Git-Based Approach (Professional)

### Create a Fork/Branch
```bash
# On source server
cd /opt/steve
git init
git add .
git commit -m "OCPP 1.6 Security Whitepaper - InstallCertificate implementation"
git remote add origin <your-repo-url>
git push -u origin main

# On target server
git clone <your-repo-url>
cd steve
mvn clean package -DskipTests
```

**Benefits:**
- Version control
- Easy updates
- Team collaboration
- Change tracking

---

## Files Changed Summary

### New Files (28 total)
- 7 Java classes (controllers, services, repositories, tasks, DTOs)
- 3 JSP views
- 1 SQL migration script

### Modified Files (4 total)
- `ChargePointServiceClient.java` - Added InstallCertificate operation
- `SecurityConfiguration.java` - CSRF handling for multipart forms
- `BeanConfiguration.java` - Multipart resolver
- `SteveAppContext.java` - Servlet multipart config

### Database Changes
- 1 new table: `installed_certificate`
- Columns: certificate_id, charge_box_id, certificate_type, certificate_data, installed_timestamp, installation_status, ocpp_task_id, notes

---

## Recommended Approach

**For Duplication (New Server):**
→ Use **Option 1** (Full Deployment Package)

**For Existing Installation:**
→ Use **Integration** approach with careful file merging

**For Long-term Maintenance:**
→ Use **Git-Based** approach for version control

---

## Support & Documentation

- Implementation details: `IMPLEMENTATION_COMPLETE.md`
- Integration patches: `INTEGRATION_PATCH.md` (to be generated)
- SQL scripts: `src/main/resources/db/migration/`
- Test guide: Test with OCPP 1.6 compliant chargers


