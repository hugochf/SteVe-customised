# How to Restart Cursor Connection

## Method 1: Disconnect and Reconnect (Recommended)

### Steps:
1. **In Cursor, click on the Remote Connection indicator** (usually shows "SSH: your-server-name" in the bottom-left corner)
2. **Select "Close Remote Connection"** or click the "X" next to the connection
3. **Wait a few seconds** for the connection to fully close
4. **Reconnect** by:
   - Clicking "Connect to Host" in the Remote Explorer
   - Or using Command Palette (Ctrl+Shift+P / Cmd+Shift+P) → "Remote-SSH: Connect to Host"
   - Select your EC2 instance

### What happens:
- All Cursor server processes will be terminated
- When you reconnect, Cursor will start fresh processes
- The Java language server will read the new settings from:
  - Workspace settings: `/opt/steve/.vscode/settings.json` (takes precedence)
  - User settings: `/home/ubuntu/.cursor-server/data/User/settings.json`
- New Java processes will use 512MB max heap instead of 2GB

### Quick Visual Guide:
```
1. Look at bottom-left corner of Cursor
2. Click on "SSH: ip-172-31-45-131" (or your server name)
3. Click "Close Remote Connection"
4. Wait 5 seconds
5. Click "Connect to Host" → Select your server
6. Wait for connection to establish
7. Run: bash /opt/steve/check-memory.sh
```

---

## Method 2: Reload Window (Faster, but may not always work)

1. **Open Command Palette**: `Ctrl+Shift+P` (Windows/Linux) or `Cmd+Shift+P` (Mac)
2. **Type**: `Developer: Reload Window`
3. **Press Enter**

**Note**: This reloads the window but may not restart all server processes. If memory settings don't change, use Method 1.

---

## Method 3: Restart Java Language Server Script (Easiest)

**Use the provided script** to restart just the Java language server:

```bash
bash /opt/steve/restart-java-ls.sh
```

This will:
- Show current Java language server processes
- Kill them (they auto-restart)
- Cursor will restart them with new settings

**Then verify**:
```bash
bash /opt/steve/check-memory.sh
```

**Warning**: This may cause Cursor to temporarily lose Java language features for a few seconds until it restarts.

---

## Method 4: Kill Java Language Server Processes Manually

If you prefer to do it manually:

```bash
# Find Java language server processes
ps aux | grep "redhat.java" | grep -v grep

# Kill them (they will auto-restart with new settings)
pkill -f "redhat.java.*jdt_ws"

# Wait a few seconds, then verify
bash /opt/steve/check-memory.sh
```

---

## Verify New Settings Are Applied

After reconnecting, verify the Java language server is using 512MB:

```bash
# Check Java processes and their memory settings
ps aux | grep java | grep -E "(Xmx|redhat.java)"

# You should see something like:
# -Xmx512m (instead of -Xmx2G)
```

### Expected Output:
```
ubuntu  ... /home/ubuntu/.cursor-server/extensions/redhat.java-.../bin/java ... -Xmx512m -Xms100m ...
```

### Check Memory Usage:
```bash
# Monitor memory usage
free -h

# Check specific Java process memory
ps aux | grep "redhat.java" | grep -v grep | awk '{print $2, $4, $6, $11}'
```

---

## Troubleshooting

### If settings don't apply:

1. **Check settings file exists**:
   ```bash
   cat /home/ubuntu/.cursor-server/data/User/settings.json
   ```

2. **Check Cursor workspace settings** (may override user settings):
   ```bash
   find /home/ubuntu/.cursor-server -name "settings.json" -type f
   ```

3. **Check Java language server logs**:
   ```bash
   # Look for logs in workspace storage
   find /home/ubuntu/.cursor-server/data/User/workspaceStorage -name "*.log" -type f | head -5
   ```

4. **Manual override via environment variable** (if settings file doesn't work):
   ```bash
   # This would need to be set before Cursor starts
   export JAVA_TOOL_OPTIONS="-Xmx512m"
   ```

---

## Quick Verification Script

Run this to check current Java language server memory settings:

```bash
#!/bin/bash
echo "=== Java Language Server Memory Settings ==="
ps aux | grep "redhat.java" | grep -v grep | grep -oP 'Xmx\d+[mMgG]' | head -2
echo ""
echo "=== Current Memory Usage ==="
free -h
echo ""
echo "=== Top Memory Consumers ==="
ps aux --sort=-%mem | head -10 | grep -E "(USER|java|cursor)"
```

Save as `check-memory.sh` and run: `bash check-memory.sh`

