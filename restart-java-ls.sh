#!/bin/bash
echo "=== Restarting Java Language Server ==="
echo ""
echo "Current Java language server processes:"
ps aux | grep "redhat.java" | grep -v grep | awk '{print $2, $11, $12, $13, $14, $15, $16, $17, $18, $19, $20}' | head -2
echo ""
echo "Killing Java language server processes..."
pkill -f "redhat.java.*jdt_ws"
sleep 2
echo ""
echo "Java language server processes killed. Cursor will automatically restart them."
echo "Check in a few seconds with: bash /opt/steve/check-memory.sh"
