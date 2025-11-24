#!/bin/bash
# Quick authentication checker

echo "🔍 Checking Authentication for SteVe"
echo "======================================"
echo ""

echo "1. Checking web_user table..."
mysql -u steve -pchangeme stevedb -e "SELECT username, enabled, authorities FROM web_user WHERE username='admin';"
echo ""

echo "2. Testing unauthenticated access..."
curl -k -s -o /dev/null -w "Status: %{http_code}\n" https://localhost:8443/steve/manager/operations/v1.6/security/InstallCertificate
echo ""

echo "3. Testing with authentication..."
# Use form login
curl -k -v -c /tmp/cookies.txt -d "username=admin&password=1234" https://localhost:8443/steve/manager/signin 2>&1 | grep -E "(Location|Set-Cookie|HTTP/)"
echo ""

echo "4. Accessing the page with session cookie..."
curl -k -b /tmp/cookies.txt -s -o /dev/null -w "Status: %{http_code}\n" https://localhost:8443/steve/manager/operations/v1.6/security/InstallCertificate
echo ""

echo "5. Testing another v1.6 page for comparison..."
curl -k -b /tmp/cookies.txt -s -o /dev/null -w "Status: %{http_code}\n" https://localhost:8443/steve/manager/operations/v1.6/Reset
echo ""

rm -f /tmp/cookies.txt
echo "Done!"

