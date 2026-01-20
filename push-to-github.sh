#!/bin/bash
# Script to test SSH and push to GitHub

echo "🔑 Testing SSH connection to GitHub..."
if ssh -T git@github.com 2>&1 | grep -q "successfully authenticated"; then
    echo "✅ SSH authentication successful!"
    echo ""
    echo "📤 Pushing commits to GitHub..."
    cd /opt/steve
    git push -u origin main
    
    if [ $? -eq 0 ]; then
        echo ""
        echo "✅ Successfully pushed to GitHub!"
        echo "🌐 View your repository at: https://github.com/hugochf/SteVe-customised"
    else
        echo ""
        echo "❌ Push failed. Check the error above."
    fi
else
    echo "❌ SSH authentication failed."
    echo ""
    echo "Please make sure you've added the SSH key to GitHub:"
    echo "  https://github.com/settings/ssh/new"
    echo ""
    echo "Your SSH public key:"
    cat ~/.ssh/id_rsa.pub
fi

