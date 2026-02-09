# SteVe Access and Stability

## Correct URLs (context path is /steve)

- HTTP: http://13.230.126.117:8080/steve/manager
- HTTPS: https://ocpp-iil.ddns.net/steve/manager
- Do not use http://13.230.126.117:8080 alone (404).

## Stability fix applied

ecosystem.config.js now sets JVM heap: -Xms256m -Xmx768m and -XX:+UseG1GC so the process stays under 1G and does not get killed by PM2 in a restart loop.

## Apply

mkdir -p /opt/steve/logs
cd /opt/steve && pm2 delete steve; pm2 start ecosystem.config.js
pm2 save

## Check

pm2 status steve
pm2 logs steve

## If you cannot visit http://13.230.126.117:8080/steve/manager

Run on the server:

  bash /opt/steve/check-8080.sh

Then fix as below.

### 1. Open port 8080 on the server (Linux firewall)

  sudo ufw allow 8080/tcp
  sudo ufw reload
  sudo ufw status

### 2. Open port 8080 in AWS Security Group (IP 13.230.x.x is likely EC2)

- AWS Console: EC2 -> Security Groups -> select the group for this instance.
- Inbound rules: Add rule: Type = Custom TCP, Port = 8080, Source = 0.0.0.0/0 (or your IP), Save.

### 3. If curl from localhost fails in check-8080.sh

SteVe may not be running or not binding. Restart and check logs:

  pm2 restart steve
  pm2 logs steve --lines 100
  tail -50 /opt/steve/logs/pm2-error.log

## Ports are open but still cannot visit the page

Do this on the server.

### Step A: Run full diagnostic

  bash /opt/steve/check-8080.sh

Check the output:

- **"Nothing on 8080/443"** – SteVe is not listening. Go to Step B.
- **8080 shows 127.0.0.1** – HTTP is bound to localhost only; the app will not accept connections from the network. Go to Step C.
- **8080 shows 0.0.0.0** – Binding is correct. If curl to 127.0.0.1 works but browser to 13.230.126.117 does not, recheck firewall and AWS Security Group (and try from another network).

### Step B: SteVe not listening on 8080

1. Stop PM2 and run SteVe in the foreground to see startup messages:
   - pm2 stop steve
   - chmod +x /opt/steve/run-steve-foreground.sh
   - /opt/steve/run-steve-foreground.sh
   - Watch for errors or "Started" and which port/host is printed. Stop with Ctrl+C when done.
2. Check that the JAR was built with prod config:
   - unzip -l /opt/steve/target/steve.jar | grep main.properties
   - Should show main.properties (from config/prod). If missing, rebuild: cd /opt/steve && mvn package -DskipTests -P prod
3. Start again with PM2: pm2 start ecosystem.config.js

### Step C: Force bind to 0.0.0.0 (if 8080 was 127.0.0.1)

Run SteVe with an external main.properties that sets server.host=0.0.0.0:

1. Copy and edit:
   - cp /opt/steve/src/main/resources/config/prod/main.properties /opt/steve/main-external.properties
   - Ensure these lines exist: server.host=0.0.0.0, http.enabled=true, http.port=8080
2. In ecosystem.config.js, change the java args to pass the system property before -jar:
   - args: '-Xms256m -Xmx768m -Dmain.properties=/opt/steve/main-external.properties -jar /opt/steve/target/steve.jar --spring.profiles.active=prod'
3. Restart: pm2 delete steve; pm2 start ecosystem.config.js
