#!/bin/bash
# Script to push to GitHub using Personal Access Token

echo "📤 Pushing to GitHub with Personal Access Token..."
echo ""
echo "When prompted:"
echo "  Username: hugochf"
echo "  Password: [Paste your GitHub Personal Access Token]"
echo ""
echo "Get a token at: https://github.com/settings/tokens/new"
echo "  (Select scope: repo)"
echo ""

cd /opt/steve
git remote set-url origin https://github.com/hugochf/SteVe-customised.git
git push -u origin main

if [ $? -eq 0 ]; then
    echo ""
    echo "✅ Successfully pushed to GitHub!"
    echo "🌐 View your repository at: https://github.com/hugochf/SteVe-customised"
    echo ""
    echo "💡 To save credentials for future pushes:"
    echo "   git config credential.helper store"
else
    echo ""
    echo "❌ Push failed. Check the error above."
fi

