# Deployment Guide - GitHub Packages

This guide shows how to deploy the Leo Dev Toolkit to GitHub Packages so you can use it as a Maven dependency in any project.

## Step 1: Create GitHub Repository

1. Go to https://github.com/new
2. Create a new repository named `leo-dev-toolkit`
3. Make it public or private (your choice)
4. Don't initialize with README (we already have one)

## Step 2: Create GitHub Personal Access Token

1. Go to GitHub Settings → Developer settings → Personal access tokens → Tokens (classic)
   - URL: https://github.com/settings/tokens
2. Click "Generate new token (classic)"
3. Give it a name: `Maven Deploy Token`
4. Set expiration (recommended: 90 days or no expiration)
5. Select scopes:
   - ✅ `write:packages` (upload packages to GitHub Package Registry)
   - ✅ `read:packages` (download packages from GitHub Package Registry)
   - ✅ `repo` (full control of private repositories - if your repo is private)
6. Click "Generate token"
7. **COPY THE TOKEN NOW** - you won't see it again!

## Step 3: Configure Maven Settings

Create or edit `~/.m2/settings.xml`:

```xml
<settings xmlns="http://maven.apache.org/SETTINGS/1.0.0"
          xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
          xsi:schemaLocation="http://maven.apache.org/SETTINGS/1.0.0
          http://maven.apache.org/xsd/settings-1.0.0.xsd">

  <servers>
    <server>
      <id>github</id>
      <username>YOUR_GITHUB_USERNAME</username>
      <password>YOUR_GITHUB_TOKEN</password>
    </server>
  </servers>

</settings>
```

**Replace:**
- `YOUR_GITHUB_USERNAME` with your actual GitHub username (e.g., `lmutuku`)
- `YOUR_GITHUB_TOKEN` with the token you just created

## Step 4: Update Repository URL in pom.xml

The parent `pom.xml` already has the distribution management configured, but verify it matches your GitHub username:

```xml
<distributionManagement>
    <repository>
        <id>github</id>
        <name>GitHub Packages</name>
        <url>https://maven.pkg.github.com/YOUR_USERNAME/leo-dev-toolkit</url>
    </repository>
</distributionManagement>
```

Replace `YOUR_USERNAME` with your GitHub username.

## Step 5: Commit and Push to GitHub

```bash
# Commit all files
git add .
git commit -m "Initial commit: Leo Dev Toolkit starter

Generated with Claude Code
Co-Authored-By: Claude Sonnet 4.5 <noreply@anthropic.com>"

# Add remote (replace YOUR_USERNAME)
git remote add origin https://github.com/YOUR_USERNAME/leo-dev-toolkit.git

# Push to GitHub
git branch -M main
git push -u origin main
```

## Step 6: Deploy to GitHub Packages

```bash
# Build and deploy
mvn clean deploy
```

You should see output like:

```
[INFO] Uploading to github: https://maven.pkg.github.com/YOUR_USERNAME/leo-dev-toolkit/...
[INFO] BUILD SUCCESS
```

## Step 7: Verify Deployment

1. Go to your GitHub repository
2. Click on "Packages" (right sidebar)
3. You should see `leo-spring-boot-starter` listed

## Using the Starter in Other Projects

### Option A: Using GitHub Packages (Recommended)

In your new project's `pom.xml`:

```xml
<!-- Add the repository -->
<repositories>
    <repository>
        <id>github</id>
        <url>https://maven.pkg.github.com/YOUR_USERNAME/leo-dev-toolkit</url>
    </repository>
</repositories>

<!-- Add the dependency -->
<dependencies>
    <dependency>
        <groupId>com.lmutuku</groupId>
        <artifactId>leo-spring-boot-starter</artifactId>
        <version>1.0.0-SNAPSHOT</version>
    </dependency>
</dependencies>
```

Users will also need to configure their `~/.m2/settings.xml` with GitHub credentials.

### Option B: Install Locally (Development Only)

For local development without GitHub:

```bash
# In the leo-toolkit directory
mvn clean install
```

Then in your new project, just add the dependency (no repository needed):

```xml
<dependency>
    <groupId>com.lmutuku</groupId>
    <artifactId>leo-spring-boot-starter</artifactId>
    <version>1.0.0-SNAPSHOT</version>
</dependency>
```

This installs to your local `~/.m2/repository` and works only on your machine.

## Releasing Versions

### For Development (SNAPSHOT)

```bash
mvn clean deploy
```

### For Production Release

1. Update version in parent `pom.xml`:

```xml
<version>1.0.0</version>  <!-- Remove -SNAPSHOT -->
```

2. Deploy:

```bash
mvn clean deploy
```

3. Tag the release:

```bash
git tag -a v1.0.0 -m "Release version 1.0.0"
git push origin v1.0.0
```

4. Bump to next SNAPSHOT version:

```xml
<version>1.1.0-SNAPSHOT</version>
```

## Troublesoting

### "Unauthorized" Error

- Check your GitHub token has `write:packages` permission
- Verify `~/.m2/settings.xml` has correct username and token
- Make sure the `<id>` in settings.xml matches the `<id>` in pom.xml (both should be "github")

### "Not Found" Error

- Verify the repository URL in pom.xml matches your GitHub username
- Check the repository exists on GitHub

### "Forbidden" Error

- For private repos, ensure your token has `repo` scope
- Verify you have write access to the repository

## Alternative: Maven Central (Advanced)

For public distribution, consider deploying to Maven Central:
- More complex setup (requires Sonatype account, GPG signing)
- But users don't need GitHub credentials
- Better for widely-used open-source libraries

See: https://central.sonatype.org/publish/

## Environment Variables (CI/CD)

For automated deployments (GitHub Actions, etc.), use environment variables:

```xml
<server>
  <id>github</id>
  <username>${env.GITHUB_ACTOR}</username>
  <password>${env.GITHUB_TOKEN}</password>
</server>
```

## Summary

**For Development:**
```bash
mvn clean install
```

**For Sharing via GitHub:**
1. Create GitHub repo
2. Create GitHub token
3. Configure ~/.m2/settings.xml
4. Push code to GitHub
5. Run `mvn clean deploy`

**In New Projects:**
- Add repository to pom.xml
- Add dependency
- Start coding!

No more copying files manually!
