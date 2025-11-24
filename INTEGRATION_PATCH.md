# SteVe OCPP 1.6 Security - Integration Patch

This document shows **exact code changes** needed to integrate the InstallCertificate feature into an existing SteVe installation.

## Modified File 1: ChargePointServiceClient.java

**Location:** `src/main/java/de/rwth/idsg/steve/service/ChargePointServiceClient.java`

**Add this import:**
```java
import de.rwth.idsg.steve.web.dto.ocpp.InstallCertificateParams;
```

**Add this method (around line 100, after other OCPP 1.6 operations):**
```java
@SafeVarargs
public final int installCertificate(InstallCertificateParams params,
                                    OcppCallback<String>... callbacks) {
    InstallCertificateTask task = new InstallCertificateTask(params, certificateService); // Pass certificateService
    CallbackHandler<String> handler = new CallbackHandler<>(task, callbacks);
    handler.addCallback(new OcppCallback<String>() {
        @Override
        public void success(String chargeBoxId, String response) {
            addNewResponse(chargeBoxId, String.format("Certificate installation: %s", response));
        }

        @Override
        public void failed(String chargeBoxId, Exception e) {
            addNewError(chargeBoxId, e.getMessage());
        }
    });
    return getTaskManager().add(task, handler);
}
```

**Add this field (if not already present):**
```java
@Autowired private CertificateService certificateService;
```

---

## Modified File 2: SecurityConfiguration.java

**Location:** `src/main/java/de/rwth/idsg/steve/config/SecurityConfiguration.java`

**Find the `.csrf()` configuration and modify it:**

**BEFORE:**
```java
.csrf(c -> c.ignoringRequestMatchers(
    CONFIG.getCxfMapping() + "/**"
))
```

**AFTER:**
```java
.csrf(c -> c.ignoringRequestMatchers(
    CONFIG.getCxfMapping() + "/**",
    prefix + "/operations/v1.6/security/InstallCertificate"  // Disable CSRF for multipart certificate upload
))
```

---

## Modified File 3: BeanConfiguration.java

**Location:** `src/main/java/de/rwth/idsg/steve/config/BeanConfiguration.java`

**Add this import:**
```java
import org.springframework.web.multipart.support.StandardServletMultipartResolver;
```

**Add this bean method (anywhere in the class):**
```java
@Bean
public StandardServletMultipartResolver multipartResolver() {
    return new StandardServletMultipartResolver();
}
```

---

## Modified File 4: SteveAppContext.java

**Location:** `src/main/java/de/rwth/idsg/steve/SteveAppContext.java`

**Add this import:**
```java
import jakarta.servlet.MultipartConfigElement;
```

**Find the `initWebApp()` method and locate where `ServletHolder web` is created.**

**BEFORE:**
```java
ServletHolder web = new ServletHolder("spring-dispatcher", new DispatcherServlet(springContext));
ServletHolder cxf = new ServletHolder("cxf", new CXFServlet());
```

**AFTER:**
```java
ServletHolder web = new ServletHolder("spring-dispatcher", new DispatcherServlet(springContext));
// Configure multipart for the DispatcherServlet
web.getRegistration().setMultipartConfig(new MultipartConfigElement(
    System.getProperty("java.io.tmpdir"), // Location
    50 * 1024 * 1024, // Max file size (50MB)
    100 * 1024 * 1024, // Max request size (100MB)
    5 * 1024 * 1024 // File size threshold (5MB)
));
ServletHolder cxf = new ServletHolder("cxf", new CXFServlet());
```

---

## New Files to Add

### 1. Controller
**File:** `src/main/java/de/rwth/idsg/steve/web/controller/Ocpp16SecurityController.java`
- Copy entire file from customized SteVe

### 2. Service
**File:** `src/main/java/de/rwth/idsg/steve/service/CertificateService.java`
- Copy entire file from customized SteVe

### 3. Repository Interface
**File:** `src/main/java/de/rwth/idsg/steve/repository/CertificateRepository.java`
- Copy entire file from customized SteVe

### 4. Repository Implementation
**File:** `src/main/java/de/rwth/idsg/steve/repository/impl/CertificateRepositoryImpl.java`
- Copy entire file from customized SteVe

### 5. DTO - InstalledCertificate
**File:** `src/main/java/de/rwth/idsg/steve/repository/dto/InstalledCertificate.java`
- Copy entire file from customized SteVe

### 6. Task
**File:** `src/main/java/de/rwth/idsg/steve/ocpp/task/InstallCertificateTask.java`
- Copy entire file from customized SteVe

### 7. Params DTO
**File:** `src/main/java/de/rwth/idsg/steve/web/dto/ocpp/InstallCertificateParams.java`
- Copy entire file from customized SteVe

### 8. JSP Views
**Files:**
- `src/main/resources/webapp/WEB-INF/views/op16/security/InstallCertificate.jsp`
- `src/main/resources/webapp/WEB-INF/views/op16/security/CertificateList.jsp`
- `src/main/resources/webapp/WEB-INF/views/op-forms/InstallCertificateForm.jsp`

Create directory if needed:
```bash
mkdir -p src/main/resources/webapp/WEB-INF/views/op16/security
```

### 9. SQL Migration
**File:** `src/main/resources/db/migration/V1_0_3__add_certificate_tables.sql`

```sql
CREATE TABLE IF NOT EXISTS installed_certificate (
    certificate_id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    charge_box_id VARCHAR(255) NOT NULL,
    certificate_type VARCHAR(50) NOT NULL,
    certificate_data TEXT NOT NULL,
    installed_timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    installation_status VARCHAR(50) DEFAULT 'PENDING',
    ocpp_task_id INT,
    notes TEXT,
    
    CONSTRAINT fk_ic_charge_box 
        FOREIGN KEY (charge_box_id) 
        REFERENCES charge_box(charge_box_id)
        ON DELETE CASCADE,
    
    INDEX idx_charge_box_id (charge_box_id),
    INDEX idx_installed_timestamp (installed_timestamp),
    INDEX idx_installation_status (installation_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
```

---

## Step-by-Step Integration Process

### Step 1: Backup
```bash
# Backup database
mysqldump stevedb > stevedb_backup_$(date +%Y%m%d).sql

# Backup source code
tar -czf steve_backup_$(date +%Y%m%d).tar.gz /path/to/steve/
```

### Step 2: Stop Application
```bash
pm2 stop steve
# or
systemctl stop steve
```

### Step 3: Apply Database Migration
```bash
sudo mysql stevedb < src/main/resources/db/migration/V1_0_3__add_certificate_tables.sql
```

### Step 4: Copy New Files
```bash
# Copy all new Java files
# Copy all JSP files
# Ensure directory structure matches
```

### Step 5: Modify Existing Files
Apply the 4 patches shown above:
1. ChargePointServiceClient.java
2. SecurityConfiguration.java
3. BeanConfiguration.java
4. SteveAppContext.java

### Step 6: Rebuild
```bash
cd /path/to/steve
mvn clean package -DskipTests
```

### Step 7: Start and Test
```bash
pm2 start steve
# or
systemctl start steve

# Check logs
tail -f logs/steve.log
```

### Step 8: Verify
1. Login to SteVe web UI
2. Navigate to: Operations → OCPP 1.6 → InstallCertificate
3. Should see the form with your charge points listed
4. Test certificate installation

---

## Rollback Procedure

If something goes wrong:

```bash
# Stop application
pm2 stop steve

# Restore database
mysql stevedb < stevedb_backup_YYYYMMDD.sql

# Restore source code
tar -xzf steve_backup_YYYYMMDD.tar.gz

# Rebuild original
cd /path/to/steve
mvn clean package -DskipTests

# Start
pm2 start steve
```

---

## Testing Checklist

- [ ] Application starts without errors
- [ ] Can login to web UI
- [ ] Can navigate to InstallCertificate page
- [ ] Charge points appear in dropdown
- [ ] Can upload certificate file
- [ ] Can paste certificate text
- [ ] Certificate validation works
- [ ] Form submission works
- [ ] Redirects to certificate status page
- [ ] Status page auto-refreshes every 5 seconds
- [ ] Status updates from PENDING to ACCEPTED/REJECTED/FAILED
- [ ] Database records certificates correctly

---

## Troubleshooting

### Build Errors
- **Missing classes**: Ensure all new Java files are copied
- **Import errors**: Check package structure matches exactly

### Runtime Errors
- **404 on /InstallCertificate**: Check controller is loaded, verify URL mapping
- **403 on POST**: Verify CSRF configuration in SecurityConfiguration
- **Multipart error**: Check BeanConfiguration and SteveAppContext modifications
- **Database error**: Verify migration script ran successfully

### No Charge Points in List
- Check charge point registration status (must be ACCEPTED or PENDING)
- Verify charge point OCPP version is 1.6
- Check `ChargePointHelperService` is working

---

## Support

For issues during integration:
1. Check logs: `tail -f logs/steve.log`
2. Verify all files are in correct locations
3. Ensure database migration succeeded
4. Confirm all dependencies are in pom.xml (should be unchanged)


