#!/bin/bash

# Leo Dev Toolkit - GitHub Deployment Script
# This script helps you deploy the toolkit to GitHub Packages

set -e

echo "================================================"
echo "Leo Dev Toolkit - GitHub Deployment"
echo "================================================"
echo ""

# Check if git is initialized
if [ ! -d ".git" ]; then
    echo "Error: Not a git repository. Please run 'git init' first."
    exit 1
fi

# Get GitHub username
read -p "Enter your GitHub username: " GITHUB_USERNAME

if [ -z "$GITHUB_USERNAME" ]; then
    echo "Error: GitHub username cannot be empty"
    exit 1
fi

echo ""
echo "Updating pom.xml with your GitHub username..."

# Update parent pom.xml with GitHub username
sed -i "s|https://maven.pkg.github.com/lmutuku/leo-dev-toolkit|https://maven.pkg.github.com/$GITHUB_USERNAME/leo-dev-toolkit|g" pom.xml

echo "✓ Updated pom.xml"
echo ""

# Check if Maven settings.xml exists
MAVEN_SETTINGS="$HOME/.m2/settings.xml"

if [ ! -f "$MAVEN_SETTINGS" ]; then
    echo "Maven settings.xml not found at: $MAVEN_SETTINGS"
    read -p "Do you want to create it now? (y/n): " CREATE_SETTINGS

    if [ "$CREATE_SETTINGS" = "y" ] || [ "$CREATE_SETTINGS" = "Y" ]; then
        read -sp "Enter your GitHub Personal Access Token: " GITHUB_TOKEN
        echo ""

        mkdir -p "$HOME/.m2"

        cat > "$MAVEN_SETTINGS" << EOF
<settings xmlns="http://maven.apache.org/SETTINGS/1.0.0"
          xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
          xsi:schemaLocation="http://maven.apache.org/SETTINGS/1.0.0
          http://maven.apache.org/xsd/settings-1.0.0.xsd">

  <servers>
    <server>
      <id>github</id>
      <username>$GITHUB_USERNAME</username>
      <password>$GITHUB_TOKEN</password>
    </server>
  </servers>

</settings>
EOF

        echo "✓ Created Maven settings.xml"
        echo ""
    else
        echo "Please create $MAVEN_SETTINGS manually (see DEPLOYMENT.md)"
        exit 1
    fi
else
    echo "✓ Maven settings.xml exists at: $MAVEN_SETTINGS"
    echo "  Make sure it contains your GitHub credentials!"
    echo ""
fi

# Ask if user wants to commit changes
read -p "Do you want to commit the pom.xml changes? (y/n): " COMMIT_CHANGES

if [ "$COMMIT_CHANGES" = "y" ] || [ "$COMMIT_CHANGES" = "Y" ]; then
    git add pom.xml
    git commit -m "Configure GitHub Packages for $GITHUB_USERNAME

Generated with Claude Code
Co-Authored-By: Claude Sonnet 4.5 <noreply@anthropic.com>"
    echo "✓ Changes committed"
    echo ""
fi

# Check if remote exists
if ! git remote | grep -q "^origin$"; then
    echo "Adding GitHub remote..."
    read -p "Enter repository URL (e.g., https://github.com/$GITHUB_USERNAME/leo-dev-toolkit.git): " REPO_URL

    if [ -z "$REPO_URL" ]; then
        REPO_URL="https://github.com/$GITHUB_USERNAME/leo-dev-toolkit.git"
        echo "Using default: $REPO_URL"
    fi

    git remote add origin "$REPO_URL"
    echo "✓ Remote added"
    echo ""
else
    echo "✓ Remote 'origin' already exists"
    echo ""
fi

# Ask if user wants to push
read -p "Do you want to push to GitHub now? (y/n): " PUSH_NOW

if [ "$PUSH_NOW" = "y" ] || [ "$PUSH_NOW" = "Y" ]; then
    echo "Pushing to GitHub..."
    git branch -M main
    git push -u origin main
    echo "✓ Pushed to GitHub"
    echo ""
fi

# Ask if user wants to deploy
read -p "Do you want to deploy to GitHub Packages now? (y/n): " DEPLOY_NOW

if [ "$DEPLOY_NOW" = "y" ] || [ "$DEPLOY_NOW" = "Y" ]; then
    echo "Building and deploying to GitHub Packages..."
    mvn clean deploy
    echo ""
    echo "================================================"
    echo "✓ Deployment Complete!"
    echo "================================================"
    echo ""
    echo "Your package is now available at:"
    echo "https://github.com/$GITHUB_USERNAME/leo-dev-toolkit/packages"
    echo ""
else
    echo ""
    echo "================================================"
    echo "Setup Complete!"
    echo "================================================"
    echo ""
    echo "To deploy later, run:"
    echo "  mvn clean deploy"
    echo ""
fi

echo "Next steps:"
echo "1. Check your package at: https://github.com/$GITHUB_USERNAME/leo-dev-toolkit"
echo "2. See DEPLOYMENT.md for how to use it in other projects"
echo ""
