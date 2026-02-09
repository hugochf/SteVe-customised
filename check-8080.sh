#!/bin/bash
# Run on the server to see why http://13.230.126.117:8080/steve/manager is not reachable.
set -e
echo "=== 1. PM2 SteVe status ==="
pm2 list 2>/dev/null | grep -E "name|steve" || true
echo ""
echo "=== 2. All listeners on 8080 and 443 (0.0.0.0 = reachable from network, 127.0.0.1 = local only) ==="
ss -tlnp 2>/dev/null | grep -E '8080|443' || netstat -tlnp 2>/dev/null | grep -E '8080|443' || echo "Nothing on 8080/443"
echo ""
echo "=== 3. Curl from localhost (HTTP 8080) ==="
curl -s -o /dev/null -w "HTTP code: %{http_code}\n" --connect-timeout 5 http://127.0.0.1:8080/steve/manager/signin 2>/dev/null || echo "Curl failed (connection refused or timeout)"
echo ""
echo "=== 4. Firewall (ufw) ==="
sudo ufw status 2>/dev/null | head -20 || echo "ufw not available or no permission"
echo ""
echo "=== 5. Curl using public IP from this server ==="
curl -s -o /dev/null -w "HTTP code: %{http_code}\n" --connect-timeout 5 http://13.230.126.117:8080/steve/manager/signin 2>/dev/null || echo "Curl failed"
echo ""
echo "=== 6. Recent PM2 error log ==="
tail -30 /opt/steve/logs/pm2-error.log 2>/dev/null || echo "No error log or empty"
echo ""
echo "=== 7. Recent PM2 out (look for Jetty/8080/Started) ==="
tail -50 /opt/steve/logs/pm2-out.log 2>/dev/null || echo "No out log"
