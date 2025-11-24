# 🔒 AWS Security Group Setup for Prototype

## Problem
Cannot access: http://54.248.208.140:8889/InstallCertificate.html

## Solution
Add port 8889 to your AWS Security Group

---

## Option 1: Open Port 8889 (Quick Demo)

### Step 1: Go to AWS Console
1. Log in to AWS Console
2. Go to **EC2** service
3. Click **Instances** in left menu
4. Find your instance: `54.248.208.140`

### Step 2: Find Security Group
1. Click on your instance
2. Look for **Security** tab
3. Find **Security groups**: Click the link (e.g., `sg-xxxxx`)

### Step 3: Add Inbound Rule
1. Click **Edit inbound rules**
2. Click **Add rule**
3. Configure:
   - **Type**: Custom TCP
   - **Port range**: 8889
   - **Source**: 
     - `My IP` (safest - only your computer)
     - OR `0.0.0.0/0` (anyone - for public demo)
   - **Description**: Prototype demo server
4. Click **Save rules**

### Step 4: Test
Wait 10-30 seconds, then try:
```
http://54.248.208.140:8889/InstallCertificate.html
```

---

## Option 2: Use Existing Port 8080 (Recommended)

Since SteVe is already running on port 8080, which is probably already open:

### Copy prototype to SteVe webapp:
```bash
sudo mkdir -p /opt/steve/target/webapp/prototype
sudo cp /opt/steve/prototype/views/InstallCertificate.html \
    /opt/steve/target/webapp/prototype/
```

### Access via existing port:
```
http://54.248.208.140:8080/steve/prototype/InstallCertificate.html
```

**This will work immediately if port 8080 is already open!**

---

## Option 3: Use SSH Tunnel (Most Secure)

On your local computer:
```bash
ssh -L 8889:localhost:8889 ubuntu@54.248.208.140
```

Then access on your computer:
```
http://localhost:8889/InstallCertificate.html
```

**Advantage**: No need to open firewall ports!

---

## Current Status

✅ Prototype server running on 0.0.0.0:8889
✅ Local firewall (UFW) opened
⏳ AWS Security Group needs configuration

---

## Quick Command Reference

### Check if server is running:
```bash
ps aux | grep "python.*8889"
netstat -tlnp | grep 8889
```

### Restart server:
```bash
pkill -f "python.*8889"
cd /opt/steve/prototype/views
python3 -m http.server 8889 --bind 0.0.0.0 &
```

### Test locally on server:
```bash
curl http://localhost:8889/InstallCertificate.html | head -20
```

### Check firewall:
```bash
sudo ufw status
sudo ufw allow 8889/tcp
```

---

## Recommended: Option 2 (Use Port 8080)

This is the **easiest** solution since port 8080 is probably already open for SteVe:

```bash
# Run this on the server:
sudo mkdir -p /opt/steve/target/webapp/prototype
sudo cp /opt/steve/prototype/views/InstallCertificate.html \
    /opt/steve/target/webapp/prototype/
sudo chown -R ubuntu:ubuntu /opt/steve/target/webapp/prototype

# Then access:
# http://54.248.208.140:8080/steve/prototype/InstallCertificate.html
```

No firewall changes needed! ✅

---

## Troubleshooting

### Still can't access?

1. **Check AWS Security Group**
   ```
   EC2 → Security Groups → Check inbound rules
   Look for: Port 8889 or 8080
   ```

2. **Check server is running**
   ```bash
   ps aux | grep python.*8889
   netstat -tlnp | grep 8889
   ```

3. **Try from server itself**
   ```bash
   curl http://localhost:8889/InstallCertificate.html
   ```

4. **Check SteVe is running** (for Option 2)
   ```bash
   ps aux | grep java.*steve
   curl http://localhost:8080/steve/
   ```

---

## Security Notes

### For Demo/Testing (Temporary):
- Open to `0.0.0.0/0` in security group
- **Remember to close after demo!**

### For Production:
- Only open to specific IPs
- Use `My IP` in security group
- Or use SSH tunnel (Option 3)
- Never leave demo ports open permanently

---

## What to Tell Your Team

"The prototype is ready, but needs AWS Security Group configuration to be accessible externally. This takes 2 minutes in the AWS console, or we can use the existing SteVe port 8080 which is already configured."

---

*Last updated: November 20, 2025*

