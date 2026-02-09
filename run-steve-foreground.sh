#!/bin/bash
# Run SteVe in foreground to see startup logs and confirm HTTP bind address/port.
# Stop with Ctrl+C. Then start again with: pm2 start ecosystem.config.js
cd /opt/steve
echo "Starting SteVe in foreground (Ctrl+C to stop). Look for lines like 'Started JettyServer' or port 8080."
echo "If you see 127.0.0.1:8080 then HTTP is local-only; we need 0.0.0.0:8080."
echo ""
exec java -Xms256m -Xmx768m -XX:+UseG1GC -jar /opt/steve/target/steve.jar --spring.profiles.active=prod
