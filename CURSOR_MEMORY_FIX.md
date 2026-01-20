# Cursor Memory Issue Fix

## Problem Identified

Your EC2 instance is crashing due to memory exhaustion caused by Cursor's Java language server extensions.

### Root Cause:
1. **EC2 Instance**: Only 2GB total RAM
2. **No Swap Space**: System has 0KB swap configured
3. **Java Language Server**: Configured with `-Xmx2G` (2GB max heap) - **This exceeds available RAM!**
4. **Memory Usage Breakdown**:
   - Cursor extension host: ~342MB (17%)
   - SteVe Java application: ~319MB (15.8%)
   - Two Java language servers: ~327MB total (each trying to allocate up to 2GB!)
   - Cursor server: ~110MB
   - MariaDB: ~108MB
   - **Total: ~1.4GB used, competing for 2GB total**

### Evidence:
- Multiple crashes shown in `last` command output
- System has only 1.9GB available memory
- Java processes configured with `-Xmx2G` on a 2GB system
- No swap space to handle memory pressure

## Solutions

### Solution 1: Reduce Java Language Server Memory (Recommended)

Create a Cursor settings file to limit Java language server memory:

```bash
mkdir -p /home/ubuntu/.cursor-server/data/User
cat > /home/ubuntu/.cursor-server/data/User/settings.json << 'EOF'
{
    "java.jdt.ls.vmargs": "-XX:+UseParallelGC -XX:GCTimeRatio=4 -XX:AdaptiveSizePolicyWeight=90 -Xmx512m -Xms100m",
    "java.configuration.runtimes": [],
    "java.import.generatesMetadataFilesAtProjectRoot": false
}
EOF
```

**Note**: This requires restarting Cursor/VS Code to take effect. The next time you connect, the Java language server will use 512MB instead of 2GB.

### Solution 2: Add Swap Space (Immediate Fix)

Add 2GB swap file to prevent OOM kills:

```bash
# Create 2GB swap file
sudo fallocate -l 2G /swapfile
sudo chmod 600 /swapfile
sudo mkswap /swapfile
sudo swapon /swapfile

# Make it permanent
echo '/swapfile none swap sw 0 0' | sudo tee -a /etc/fstab

# Verify
free -h
```

### Solution 3: Upgrade EC2 Instance (Long-term)

Consider upgrading to a larger instance type:
- **t3.small**: 2GB RAM (current) - **Not enough for Cursor + SteVe**
- **t3.medium**: 4GB RAM - **Recommended minimum**
- **t3.large**: 8GB RAM - **Better for development**

## Immediate Actions

1. **Add swap space** (Solution 2) - This will prevent immediate crashes
2. **Configure Java memory limits** (Solution 1) - This will reduce memory pressure
3. **Monitor memory usage**: `watch -n 5 free -h`

## Verification

After applying fixes:

```bash
# Check swap
free -h

# Check Java processes memory
ps aux | grep java | grep -E '(Xmx|Xms)'

# Monitor memory
watch -n 5 'free -h && echo "---" && ps aux --sort=-%mem | head -10'
```

## Prevention

To prevent this issue in the future:
1. Always configure swap on small EC2 instances
2. Limit language server memory in Cursor/VS Code settings
3. Monitor memory usage regularly
4. Consider using larger instance types for development workloads


