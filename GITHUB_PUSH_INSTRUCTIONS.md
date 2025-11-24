# Push SteVe OCPP 1.6 Security to Your GitHub Account

## Quick Setup

### Step 1: Create a New Repository on GitHub

1. Go to: https://github.com/new
2. Repository name: `steve-ocpp16-security` (or your preferred name)
3. Description: `SteVe with OCPP 1.6 Security Whitepaper - InstallCertificate implementation`
4. Choose: **Private** (recommended) or Public
5. **DO NOT** initialize with README, .gitignore, or license
6. Click "Create repository"

### Step 2: Connect Your Local Repository

GitHub will show you commands. Use these:

```bash
cd /opt/steve

# Add your GitHub repository as remote
git remote add origin https://github.com/YOUR_USERNAME/steve-ocpp16-security.git

# Or with SSH (if you have SSH keys set up):
git remote add origin git@github.com:YOUR_USERNAME/steve-ocpp16-security.git

# Push to GitHub
git branch -M main
git push -u origin main
```

### Step 3: Authentication

**Option A: Personal Access Token (Recommended)**
```bash
# When prompted for password, use a Personal Access Token instead
# Create token at: https://github.com/settings/tokens
# Required scopes: repo (full control)

# Store credentials to avoid re-entering:
git config --global credential.helper store
```

**Option B: SSH Keys (If already configured)**
```bash
# Use the SSH remote URL instead
git remote set-url origin git@github.com:YOUR_USERNAME/steve-ocpp16-security.git
```

## Alternative: Use the Pre-built Packages

If you just want to share files without Git history:

### Package 1: Deployment Package (Ready to run)
```bash
# Already created at:
/tmp/steve-ocpp16-security-20251124-055200.tar.gz (1.7MB)

# Upload to GitHub Releases:
# 1. Create a release on GitHub
# 2. Upload this tar.gz file as an asset
```

### Package 2: Source Code Archive
```bash
# Already created at:
/tmp/steve-source-code-20251124.tar.gz

# Upload to GitHub or extract and commit:
mkdir ~/steve-for-github
cd ~/steve-for-github
tar -xzf /tmp/steve-source-code-20251124.tar.gz
cd steve
git init
git add .
git commit -m "Initial commit: OCPP 1.6 Security implementation"
git remote add origin https://github.com/YOUR_USERNAME/steve-ocpp16-security.git
git push -u origin main
```

### Package 3: Git Bundle (Complete Git history)
```bash
# Already created at:
/tmp/steve-ocpp16-security.bundle

# To use on another machine:
git clone /tmp/steve-ocpp16-security.bundle steve
cd steve
git remote add origin https://github.com/YOUR_USERNAME/steve-ocpp16-security.git
git push -u origin main
```

## Recommended README.md for GitHub

Add this to your repository:

```markdown
# SteVe with OCPP 1.6 Security Whitepaper Support

This is a customized version of [SteVe](https://github.com/steve-community/steve) with OCPP 1.6 Security Whitepaper Edition 3 support.

## Features

✅ **InstallCertificate Operation** - Full OCPP 1.6 Security implementation
✅ **Web UI** - User-friendly certificate installation interface  
✅ **File Upload** - Support for .pem, .crt, .cer certificate files
✅ **Certificate Validation** - PEM format validation (5500 char limit)
✅ **Status Tracking** - Real-time status updates (PENDING/ACCEPTED/REJECTED/FAILED)
✅ **Auto-refresh** - Status page auto-refreshes every 5 seconds
✅ **Database Persistence** - Certificate installation history
✅ **Multi-charger Support** - Install certificates to multiple charge points

## Quick Start

See [DEPLOYMENT_OPTIONS.md](DEPLOYMENT_OPTIONS.md) for detailed deployment instructions.

### Deploy to New Server
```bash
java -jar target/steve.jar
```

### Integrate into Existing SteVe
See [INTEGRATION_PATCH.md](INTEGRATION_PATCH.md)

## Documentation

- [Deployment Options](DEPLOYMENT_OPTIONS.md) - Choose your deployment method
- [Deployment Guide](DEPLOYMENT_GUIDE.md) - Step-by-step deployment
- [Integration Patch](INTEGRATION_PATCH.md) - Integrate into existing SteVe
- [Implementation Details](IMPLEMENTATION_COMPLETE.md) - Technical documentation

## Requirements

- Java 17+
- MySQL 8.0+
- Maven 3.6+ (for building from source)

## License

Same as SteVe - GNU General Public License v3.0

## Credits

Based on [SteVe](https://github.com/steve-community/steve) by the SteVe Community Team
```

## What to Include in Your Repository

### Essential Files:
- ✅ All source code (`src/` directory)
- ✅ `pom.xml` (Maven configuration)
- ✅ Documentation (`.md` files)
- ✅ SQL migrations (`src/main/resources/db/migration/`)
- ✅ Configuration templates

### Exclude (already in .gitignore):
- ❌ `target/` (build outputs)
- ❌ `logs/` (log files)
- ❌ IDE files (`.idea/`, `.vscode/`)
- ❌ Sensitive configs with passwords

## Next Steps After Pushing

1. **Add a README.md** (see template above)
2. **Create Releases** - Tag versions for easy deployment
3. **Add Documentation** - Already included in the repo
4. **Set up CI/CD** (optional) - GitHub Actions for automated builds
5. **Share** - Give access to your team

## Troubleshooting

### "Permission denied (publickey)"
→ Use HTTPS instead of SSH, or set up SSH keys

### "Authentication failed"
→ Use Personal Access Token instead of password

### "Repository not found"
→ Check the repository URL and your access

### Large files warning
→ The `target/` directory is already excluded

## Get Your GitHub Token

1. Go to: https://github.com/settings/tokens
2. Click "Generate new token (classic)"
3. Select scopes: `repo` (full control of private repositories)
4. Copy the token and use it as your password when pushing

---

**Your repository is ready to push!**

Run these commands with YOUR GitHub username:

```bash
cd /opt/steve
git remote add origin https://github.com/YOUR_USERNAME/steve-ocpp16-security.git
git push -u origin main
```

