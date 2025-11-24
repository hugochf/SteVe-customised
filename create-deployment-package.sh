#!/bin/bash

# SteVe OCPP 1.6 Security - Deployment Package Creator
# This script creates a complete deployment package for another server

set -e

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PACKAGE_NAME="steve-ocpp16-security-$(date +%Y%m%d-%H%M%S)"
PACKAGE_DIR="/tmp/${PACKAGE_NAME}"

echo "🎁 Creating deployment package: ${PACKAGE_NAME}"
echo "================================================"

# Create package structure
mkdir -p "${PACKAGE_DIR}"/{app,sql,config,docs,files-to-integrate}

echo "📦 Copying application JAR..."
cp "${SCRIPT_DIR}/target/steve.jar" "${PACKAGE_DIR}/app/" 2>/dev/null || echo "⚠️  Warning: steve.jar not found, you may need to build first"

echo "📄 Copying SQL migrations..."
cp "${SCRIPT_DIR}/src/main/resources/db/migration/V1_0_3__add_certificate_tables.sql" \
   "${PACKAGE_DIR}/sql/" 2>/dev/null || echo "⚠️  Warning: Migration file not found"

echo "⚙️  Copying configuration template..."
cp "${SCRIPT_DIR}/src/main/resources/config/prod/main.properties" \
   "${PACKAGE_DIR}/config/main.properties.template" 2>/dev/null || echo "⚠️  Warning: Config file not found"

echo "📚 Copying documentation..."
cp "${SCRIPT_DIR}/DEPLOYMENT_GUIDE.md" "${PACKAGE_DIR}/docs/" 2>/dev/null
cp "${SCRIPT_DIR}/INTEGRATION_PATCH.md" "${PACKAGE_DIR}/docs/" 2>/dev/null
cp "${SCRIPT_DIR}/IMPLEMENTATION_COMPLETE.md" "${PACKAGE_DIR}/docs/" 2>/dev/null || true

echo "📂 Copying source files for integration..."

# New Java files
echo "  → Java controllers..."
mkdir -p "${PACKAGE_DIR}/files-to-integrate/java/web/controller"
cp "${SCRIPT_DIR}/src/main/java/de/rwth/idsg/steve/web/controller/Ocpp16SecurityController.java" \
   "${PACKAGE_DIR}/files-to-integrate/java/web/controller/" 2>/dev/null || true

echo "  → Java services..."
mkdir -p "${PACKAGE_DIR}/files-to-integrate/java/service"
cp "${SCRIPT_DIR}/src/main/java/de/rwth/idsg/steve/service/CertificateService.java" \
   "${PACKAGE_DIR}/files-to-integrate/java/service/" 2>/dev/null || true

echo "  → Java repositories..."
mkdir -p "${PACKAGE_DIR}/files-to-integrate/java/repository"
mkdir -p "${PACKAGE_DIR}/files-to-integrate/java/repository/impl"
mkdir -p "${PACKAGE_DIR}/files-to-integrate/java/repository/dto"
cp "${SCRIPT_DIR}/src/main/java/de/rwth/idsg/steve/repository/CertificateRepository.java" \
   "${PACKAGE_DIR}/files-to-integrate/java/repository/" 2>/dev/null || true
cp "${SCRIPT_DIR}/src/main/java/de/rwth/idsg/steve/repository/impl/CertificateRepositoryImpl.java" \
   "${PACKAGE_DIR}/files-to-integrate/java/repository/impl/" 2>/dev/null || true
cp "${SCRIPT_DIR}/src/main/java/de/rwth/idsg/steve/repository/dto/InstalledCertificate.java" \
   "${PACKAGE_DIR}/files-to-integrate/java/repository/dto/" 2>/dev/null || true

echo "  → Java OCPP tasks..."
mkdir -p "${PACKAGE_DIR}/files-to-integrate/java/ocpp/task"
cp "${SCRIPT_DIR}/src/main/java/de/rwth/idsg/steve/ocpp/task/InstallCertificateTask.java" \
   "${PACKAGE_DIR}/files-to-integrate/java/ocpp/task/" 2>/dev/null || true

echo "  → Java DTOs..."
mkdir -p "${PACKAGE_DIR}/files-to-integrate/java/web/dto/ocpp"
cp "${SCRIPT_DIR}/src/main/java/de/rwth/idsg/steve/web/dto/ocpp/InstallCertificateParams.java" \
   "${PACKAGE_DIR}/files-to-integrate/java/web/dto/ocpp/" 2>/dev/null || true

echo "  → JSP views..."
mkdir -p "${PACKAGE_DIR}/files-to-integrate/webapp/WEB-INF/views/op16/security"
mkdir -p "${PACKAGE_DIR}/files-to-integrate/webapp/WEB-INF/views/op-forms"
cp "${SCRIPT_DIR}/src/main/resources/webapp/WEB-INF/views/op16/security/InstallCertificate.jsp" \
   "${PACKAGE_DIR}/files-to-integrate/webapp/WEB-INF/views/op16/security/" 2>/dev/null || true
cp "${SCRIPT_DIR}/src/main/resources/webapp/WEB-INF/views/op16/security/CertificateList.jsp" \
   "${PACKAGE_DIR}/files-to-integrate/webapp/WEB-INF/views/op16/security/" 2>/dev/null || true
cp "${SCRIPT_DIR}/src/main/resources/webapp/WEB-INF/views/op-forms/InstallCertificateForm.jsp" \
   "${PACKAGE_DIR}/files-to-integrate/webapp/WEB-INF/views/op-forms/" 2>/dev/null || true

# Create a modified files list
echo "📝 Creating modified files list..."
cat > "${PACKAGE_DIR}/docs/MODIFIED_FILES.md" << 'EOF'
# Modified and New Files

## New Files (Can be copied directly)

### Java Files
- `src/main/java/de/rwth/idsg/steve/web/controller/Ocpp16SecurityController.java`
- `src/main/java/de/rwth/idsg/steve/service/CertificateService.java`
- `src/main/java/de/rwth/idsg/steve/repository/CertificateRepository.java`
- `src/main/java/de/rwth/idsg/steve/repository/impl/CertificateRepositoryImpl.java`
- `src/main/java/de/rwth/idsg/steve/repository/dto/InstalledCertificate.java`
- `src/main/java/de/rwth/idsg/steve/ocpp/task/InstallCertificateTask.java`
- `src/main/java/de/rwth/idsg/steve/web/dto/ocpp/InstallCertificateParams.java`

### JSP Views
- `src/main/resources/webapp/WEB-INF/views/op16/security/InstallCertificate.jsp`
- `src/main/resources/webapp/WEB-INF/views/op16/security/CertificateList.jsp`
- `src/main/resources/webapp/WEB-INF/views/op-forms/InstallCertificateForm.jsp`

### SQL Migration
- `src/main/resources/db/migration/V1_0_3__add_certificate_tables.sql`

## Modified Files (Requires manual merging)

### Configuration Files
1. `src/main/java/de/rwth/idsg/steve/config/SecurityConfiguration.java`
   - Added CSRF exception for InstallCertificate endpoint
   
2. `src/main/java/de/rwth/idsg/steve/config/BeanConfiguration.java`
   - Added multipart resolver bean

3. `src/main/java/de/rwth/idsg/steve/SteveAppContext.java`
   - Added multipart configuration to DispatcherServlet

### Service Files
4. `src/main/java/de/rwth/idsg/steve/service/ChargePointServiceClient.java`
   - Added installCertificate() method
   - Added CertificateService dependency

**See INTEGRATION_PATCH.md for exact code changes.**

EOF

# Create README for the package
cat > "${PACKAGE_DIR}/README.md" << 'EOF'
# SteVe OCPP 1.6 Security - Deployment Package

This package contains everything needed to deploy or integrate the InstallCertificate feature.

## Package Contents

```
.
├── app/
│   └── steve.jar                    # Pre-built application
├── sql/
│   └── V1_0_3__add_certificate_tables.sql  # Database migration
├── config/
│   └── main.properties.template     # Configuration template
├── docs/
│   ├── DEPLOYMENT_GUIDE.md          # Full deployment instructions
│   ├── INTEGRATION_PATCH.md         # Integration into existing SteVe
│   ├── IMPLEMENTATION_COMPLETE.md   # Technical implementation details
│   └── MODIFIED_FILES.md            # List of all changes
└── files-to-integrate/              # Source files for integration
    ├── java/
    └── webapp/

```

## Quick Start

### Option 1: Deploy to New Server (Complete Installation)
1. Read `docs/DEPLOYMENT_GUIDE.md`
2. Setup MySQL database
3. Run SQL migration from `sql/`
4. Configure `config/main.properties`
5. Deploy `app/steve.jar`

### Option 2: Integrate into Existing SteVe
1. Read `docs/INTEGRATION_PATCH.md`
2. Backup your existing installation
3. Apply database migration from `sql/`
4. Copy new files from `files-to-integrate/`
5. Apply code changes from `INTEGRATION_PATCH.md`
6. Rebuild your SteVe

## Features

✅ OCPP 1.6 Security Whitepaper Edition 3 - InstallCertificate operation
✅ Web UI for certificate installation
✅ File upload support (.pem, .crt, .cer)
✅ Certificate format validation
✅ Real-time status tracking
✅ Auto-refresh status page (5 seconds)
✅ Database persistence

## Requirements

- Java 17+
- MySQL 8.0+
- SteVe 3.0.0+ (for integration)

## Support

For issues or questions:
1. Check logs in `logs/steve.log`
2. Review documentation in `docs/`
3. Verify database migration succeeded

## License

Same as SteVe - GNU General Public License v3.0

EOF

# Create quick deployment script
cat > "${PACKAGE_DIR}/quick-deploy.sh" << 'EOFSCRIPT'
#!/bin/bash
# Quick deployment script for new server

set -e

echo "🚀 SteVe OCPP 1.6 Security - Quick Deployment"
echo "============================================="
echo ""
echo "This script will help you deploy SteVe with InstallCertificate support."
echo ""

# Check prerequisites
echo "Checking prerequisites..."

if ! command -v java &> /dev/null; then
    echo "❌ Java not found. Please install Java 17 or later."
    exit 1
fi

JAVA_VERSION=$(java -version 2>&1 | head -n 1 | cut -d'"' -f2 | cut -d'.' -f1)
if [ "$JAVA_VERSION" -lt 17 ]; then
    echo "❌ Java 17 or later required. Found: $JAVA_VERSION"
    exit 1
fi

if ! command -v mysql &> /dev/null; then
    echo "❌ MySQL client not found. Please install MySQL."
    exit 1
fi

echo "✅ Prerequisites check passed"
echo ""

# Get database configuration
read -p "Enter MySQL host [localhost]: " DB_HOST
DB_HOST=${DB_HOST:-localhost}

read -p "Enter MySQL port [3306]: " DB_PORT
DB_PORT=${DB_PORT:-3306}

read -p "Enter MySQL database name [stevedb]: " DB_NAME
DB_NAME=${DB_NAME:-stevedb}

read -p "Enter MySQL username [steve]: " DB_USER
DB_USER=${DB_USER:-steve}

read -sp "Enter MySQL password: " DB_PASS
echo ""

# Test database connection
echo "Testing database connection..."
if ! mysql -h "$DB_HOST" -P "$DB_PORT" -u "$DB_USER" -p"$DB_PASS" -e "SELECT 1;" &> /dev/null; then
    echo "❌ Database connection failed. Please check credentials."
    exit 1
fi

echo "✅ Database connection successful"

# Run migration
echo ""
read -p "Apply database migration? [y/N]: " APPLY_MIGRATION
if [[ "$APPLY_MIGRATION" =~ ^[Yy]$ ]]; then
    echo "Applying migration..."
    mysql -h "$DB_HOST" -P "$DB_PORT" -u "$DB_USER" -p"$DB_PASS" "$DB_NAME" < sql/V1_0_3__add_certificate_tables.sql
    echo "✅ Migration applied"
fi

echo ""
echo "📝 Next steps:"
echo "1. Configure config/main.properties with your settings"
echo "2. Run: java -jar app/steve.jar"
echo "3. Access web UI at: https://your-server:8443/steve/manager"
echo ""
echo "For detailed instructions, see docs/DEPLOYMENT_GUIDE.md"

EOFSCRIPT

chmod +x "${PACKAGE_DIR}/quick-deploy.sh"

# Create the tarball
echo ""
echo "🗜️  Creating tarball..."
cd /tmp
tar -czf "${PACKAGE_NAME}.tar.gz" "${PACKAGE_NAME}"

echo ""
echo "✅ Package created successfully!"
echo "================================================"
echo "📦 Package: /tmp/${PACKAGE_NAME}.tar.gz"
echo "📏 Size: $(du -h /tmp/${PACKAGE_NAME}.tar.gz | cut -f1)"
echo ""
echo "To deploy to another server:"
echo "  scp /tmp/${PACKAGE_NAME}.tar.gz user@target-server:/opt/"
echo "  ssh user@target-server"
echo "  cd /opt && tar -xzf ${PACKAGE_NAME}.tar.gz"
echo "  cd ${PACKAGE_NAME} && cat README.md"
echo ""

# Cleanup
rm -rf "${PACKAGE_DIR}"

echo "🎉 Done!"

