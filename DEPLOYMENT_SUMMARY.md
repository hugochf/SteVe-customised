# SteVe 3.8.0 Deployment with TLS - Summary

## Deployment Information
- **SteVe Version**: 3.8.0
- **Server IP**: 172.31.45.131
- **Installation Date**: 2025-11-13
- **Installation Path**: /opt/steve

## Services Running

### HTTP Access (Port 8080)
- Web Interface: http://172.31.45.131:8080/steve/manager
- SOAP Service: http://172.31.45.131:8080/steve/services/CentralSystemService
- WebSocket/JSON: ws://172.31.45.131:8080/steve/websocket/CentralSystemService

### HTTPS/TLS Access (Port 8443)
- Web Interface: https://172.31.45.131:8443/steve/manager  
- SOAP Service: https://172.31.45.131:8443/steve/services/CentralSystemService
- WebSocket/JSON Secure: wss://172.31.45.131:8443/steve/websocket/CentralSystemService

## Default Credentials
- **Username**: admin
- **Password**: 1234

⚠️ **IMPORTANT**: Change these credentials immediately after first login!

## Database Configuration
- **Database**: MariaDB 10.11.13
- **Schema**: stevedb
- **User**: steve
- **Password**: changeme

## TLS Certificate Information

### CA Root Certificate for Chargers
**Location**: `/opt/steve/ca-root-cert-for-charger.pem`

To download this certificate to install on your charger:
```bash
scp ubuntu@172.31.45.131:/opt/steve/ca-root-cert-for-charger.pem ./
```

Or view it directly:
```bash
cat /opt/steve/ca-root-cert-for-charger.pem
```

### Certificate Details
- **Type**: Self-signed CA Root Certificate
- **Key Size**: 4096-bit RSA
- **Validity**: 10 years (expires 2035-11-11)
- **Common Name**: SteVe Root CA
- **Subject Alternative Names**: 
  - DNS: localhost
  - IP: 172.31.45.131
  - IP: 127.0.0.1

### Certificate Files Location
- CA Root Certificate: `/opt/steve/certs/ca-root-cert.pem`
- CA Root Private Key: `/opt/steve/certs/ca-root-key.pem`
- Server Certificate: `/opt/steve/certs/server-cert.pem`
- Server Private Key: `/opt/steve/certs/server-key.pem`
- Keystore (PKCS12): `/opt/steve/certs/steve-keystore.p12`
- Keystore Password: `stevekeystore`

## PM2 Process Management

### Check Status
```bash
pm2 status
```

### View Logs
```bash
pm2 logs steve
pm2 logs steve --lines 100
```

### Restart Service
```bash
pm2 restart steve
```

### Stop Service
```bash
pm2 stop steve
```

### Start Service
```bash
pm2 start steve
```

### Auto-start Configuration
PM2 is configured to automatically start SteVe on system boot.
- Service: pm2-ubuntu.service
- Status: enabled

## Log Files
- **SteVe Application Log**: `/home/ubuntu/logs/steve.log`
- **PM2 Output Log**: `/opt/steve/logs/pm2-out.log`
- **PM2 Error Log**: `/opt/steve/logs/pm2-error.log`

## Configuration Files
- **Main Config**: `/opt/steve/src/main/resources/config/prod/main.properties`
- **PM2 Ecosystem**: `/opt/steve/ecosystem.config.js`
- **Built JAR**: `/opt/steve/target/steve.jar`

## Firewall Configuration

If you're using a firewall, make sure to allow traffic on these ports:
```bash
sudo ufw allow 8080/tcp
sudo ufw allow 8443/tcp
```

## Configure Your Charger

1. **Copy the CA root certificate** from `/opt/steve/ca-root-cert-for-charger.pem` to your charger

2. **Configure charger OCPP settings**:
   - **For SOAP (XML)**:
     - URL: `https://172.31.45.131:8443/steve/services/CentralSystemService`
   - **For WebSocket/JSON**:
     - URL: `wss://172.31.45.131:8443/steve/websocket/CentralSystemService`
   
3. **Register charger in SteVe**:
   - Login to web interface
   - Go to: Data Management → Charge Points → Add
   - Enter your charger's ChargeBox ID

## Rebuilding After Configuration Changes

If you modify configuration files:
```bash
cd /opt/steve
./mvnw clean package -DskipTests
pm2 restart steve
```

## Useful Commands

### Check if ports are listening
```bash
sudo ss -tlnp | grep -E ':(8080|8443)'
```

### Check Java process
```bash
ps aux | grep java
```

### Monitor resources
```bash
pm2 monit
```

## Support
- SteVe GitHub: https://github.com/steve-community/steve
- OCPP Documentation: https://www.openchargealliance.org/

---
**Deployment completed successfully on 2025-11-13**
