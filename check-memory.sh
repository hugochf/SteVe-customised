#!/bin/bash
echo "=== Java Language Server Memory Settings ==="
ps aux | grep "redhat.java" | grep -v grep | grep -oP 'Xmx\d+[mMgG]' | head -2 || echo "No Java language server processes found"
echo ""
echo "=== Current Memory Usage ==="
free -h
echo ""
echo "=== Top Memory Consumers ==="
ps aux --sort=-%mem | head -10 | grep -E "(USER|java|cursor)"
