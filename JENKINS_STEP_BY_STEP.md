# Jenkins Deployment - Step-by-Step Execution Guide

**Practical hands-on guide to deploy TechArtifcat using Jenkins**

---

## 🚀 Quick Start (30 minutes)

### Step 1: Verify Prerequisites (5 minutes)

```bash
# Check Java version (should be 17+)
java -version

# Check Maven is installed
mvn -version

# Check Docker is installed
docker --version

# Check Git is installed
git --version
```

If any are missing, install them first.

### Step 2: Build Locally (5 minutes)

```bash
# Navigate to project
cd D:\MyZone\2026\techartifcat

# Clean and build
./mvnw clean package

# Output should show: BUILD SUCCESS
```

**Expected Output:**
```
BUILD SUCCESS
Total time: XX.XXs
Finished at: YYYY-MM-DDTHH:MM:SS±HH:MM
```

### Step 3: Build Docker Image (5 minutes)

```bash
# Build image
docker build -t your-registry/techartifcat:latest .

# Verify image
docker images | grep techartifcat

# Test image locally
docker run -p 8585:8585 your-registry/techartifcat:latest

# In another terminal, test the app
curl http://localhost:8585/actuator/health

# Stop the container
docker stop <container-id>
```

### Step 4: Push to Registry (5 minutes)

```bash
# Login to registry
docker login your-registry

# Tag image
docker tag your-registry/techartifcat:latest your-registry/techartifcat:v1.0.0

# Push to registry
docker push your-registry/techartifcat:latest
docker push your-registry/techartifcat:v1.0.0

# Verify push
docker images your-registry/techartifcat
```

### Step 5: Deploy to Kubernetes (5 minutes)

```bash
# Apply configurations
kubectl apply -f k8s/dev/namespace.yaml
kubectl apply -f k8s/dev/configmap-secrets.yaml
kubectl apply -f k8s/dev/deployment.yaml
kubectl apply -f k8s/dev/service.yaml

# Verify deployment
kubectl get pods -n dev
kubectl get svc -n dev

# Port forward for testing
kubectl port-forward svc/techartifcat 8585:8585 -n dev

# Test application
curl http://localhost:8585/actuator/health
```

---

## 🔧 Jenkins Installation Guide (30 minutes)

### On Windows (Recommended for Learning)

#### Step 1: Install Java 17
1. Download: https://www.oracle.com/java/technologies/downloads/#java17
2. Select: Windows x64 Installer
3. Run installer, follow wizard
4. Set `JAVA_HOME` environment variable:
   - Go to: System Properties → Environment Variables
   - New Variable: `JAVA_HOME` = `C:\Program Files\Java\jdk-17`
   - New Variable: `MAVEN_HOME` = `C:\Program Files\Apache\maven`
5. Add to PATH: `%JAVA_HOME%\bin;%MAVEN_HOME%\bin`
6. Verify: Open PowerShell, run `java -version`

#### Step 2: Install Maven
1. Download: https://maven.apache.org/download.cgi
2. Extract to: `C:\Program Files\Apache\maven`
3. Verify: `mvn -version`

#### Step 3: Install Jenkins
1. Download: https://www.jenkins.io/download/ → Windows
2. Run installer: `jenkins-2.xxx.msi`
3. Follow wizard:
   - Install as service: YES
   - Port: 8080
   - JDK path: `C:\Program Files\Java\jdk-17`
4. Jenkins starts automatically

#### Step 4: Initial Setup
1. Open: `http://localhost:8080`
2. Get admin password:
   - Windows: Check `C:\Users\<username>\AppData\Local\Jenkins\.jenkins\secrets\initialAdminPassword`
   - Or: `cat C:\Program Files\Jenkins\.jenkins\secrets\initialAdminPassword`
3. Enter password, click Continue
4. Click: **Install suggested plugins**
5. Create admin user
6. Jenkins ready!

---

### On Linux/Mac (Docker)

#### Step 1: Pull Jenkins Image
```bash
docker pull jenkins/jenkins:lts-jdk17
```

#### Step 2: Create Jenkins Volume
```bash
docker volume create jenkins-data
```

#### Step 3: Run Jenkins
```bash
docker run -d \
  --name jenkins \
  -p 8080:8080 \
  -p 50000:50000 \
  -v jenkins-data:/var/jenkins_home \
  -v /var/run/docker.sock:/var/run/docker.sock \
  -u jenkins \
  jenkins/jenkins:lts-jdk17
```

#### Step 4: Get Admin Password
```bash
docker exec jenkins cat /var/jenkins_home/secrets/initialAdminPassword
```

#### Step 5: Setup Jenkins
1. Open: `http://localhost:8080`
2. Enter password
3. Install suggested plugins
4. Create admin user

---

## 📦 Install Required Plugins (15 minutes)

### Method 1: Manual Installation (GUI)

1. Jenkins Dashboard → **Manage Jenkins**
2. Click **Manage Plugins**
3. Go to **Available Plugins** tab
4. Search and install each:

**Copy-Paste these names one by one:**

```
Pipeline
Blue Ocean
Git
GitHub
Kubernetes
Docker
Docker Pipeline
Maven Integration
SonarQube Scanner
Slack Notification
Email Extension
Credentials Binding
Timestamper
AnsiColor
```

For each plugin:
1. Type name in search
2. Check the checkbox
3. After searching all, scroll down
4. Click **Install without restart**
5. Check **Restart Jenkins when installation is complete**

### Method 2: Command Line (Advanced)

```bash
# Navigate to Jenkins home
cd /var/jenkins_home

# Create plugin script
cat > install-plugins.txt << 'EOF'
pipeline:latest
blueocean:latest
git:latest
github:latest
kubernetes:latest
docker-plugin:latest
docker-workflow:latest
maven-plugin:latest
sonar:latest
slack:latest
email-ext:latest
credentials-binding:latest
timestamper:latest
ansicolor:latest
EOF

# Install plugins
java -jar jenkins-cli.jar -s http://localhost:8080 install-plugin $(cat install-plugins.txt | tr '\n' ' ')

# Restart Jenkins
java -jar jenkins-cli.jar -s http://localhost:8080 restart
```

---

## 🔐 Configure Jenkins (20 minutes)

### Step 1: Configure System Settings

1. Go to: **Manage Jenkins** → **Configure System**

#### Configure Git
- Find: Git section
- Git executable: Leave default or set to `/usr/bin/git`

#### Configure Maven
- Find: Maven installations
- Click: **Add Maven**
  - Name: `Maven 3.9`
  - MAVEN_HOME: Leave blank (auto-detect) or set manually
  - Check: **Install automatically**

#### Configure JDK
- Find: JDK installations
- Name: `JDK 17`
- JAVA_HOME: Leave blank (auto-detect)

#### Configure Docker
- Find: Docker section
- Docker URL: `unix:///var/run/docker.sock` (Linux) or `tcp://docker:2376` (remote)

### Step 2: Add Credentials

1. Go to: **Manage Jenkins** → **Manage Credentials**

#### Add Docker Registry Credentials
1. Click: **System** → **Global credentials (unrestricted)**
2. Click: **Add Credentials** (left sidebar)
3. Fill:
   - Kind: **Username with password**
   - Scope: **Global**
   - Username: `your-docker-username` (e.g., your Docker Hub username)
   - Password: `your-docker-password` or access token
   - ID: `docker-registry-credentials`
   - Description: Docker Registry Credentials
4. Click: **Create**

#### Add Git Credentials
1. Click: **Add Credentials**
2. Fill:
   - Kind: **Username with password**
   - Scope: **Global**
   - Username: `your-github-username`
   - Password: `your-github-token` (generate from GitHub Settings → Developer settings → Personal access tokens)
   - ID: `git-credentials`
   - Description: GitHub Credentials
3. Click: **Create**

#### Add Slack Webhook (Optional)
1. Click: **Add Credentials**
2. Fill:
   - Kind: **Secret text**
   - Scope: **Global**
   - Secret: `https://hooks.slack.com/services/YOUR/WEBHOOK/URL`
   - ID: `slack-webhook`
3. Click: **Create**

#### Add SonarQube Token (Optional)
1. Click: **Add Credentials**
2. Fill:
   - Kind: **Secret text**
   - Scope: **Global**
   - Secret: `your-sonarqube-token`
   - ID: `sonarqube-token`
3. Click: **Create**

---

## 🔨 Create Jenkins Pipeline Job (10 minutes)

### Step 1: Create New Job

1. Jenkins Dashboard → **New Item**
2. Enter job name: `techartifcat-dev`
3. Select: **Pipeline**
4. Click: **OK**

### Step 2: Configure Pipeline

1. **General** tab:
   - Description: `Development deployment for TechArtifcat`

2. **Build Triggers** tab:
   - Check: **GitHub hook trigger for GITscm polling**
   - OR Check: **Poll SCM**
     - Schedule: `H/5 * * * *` (every 5 minutes)

3. **Pipeline** tab:
   - Definition: **Pipeline script from SCM**
   - SCM: **Git**
   - Repository URL: `https://github.com/your-org/techartifcat.git`
   - Credentials: Select **git-credentials**
   - Branch Specifier: `*/develop`
   - Script Path: `Jenkinsfile.dev`

4. Click: **Save**

### Step 3: Test Pipeline

1. Click: **Build Now**
2. Monitor build in: **Build History** on left
3. Click on build number to see details
4. Click: **Console Output** to see logs

**Expected Output:**
```
[Pipeline] node
[Pipeline] stage
[Pipeline] Checkout
[Pipeline] git
[Pipeline] stage
[Pipeline] Build
[Pipeline] sh
[Pipeline] stage
[Pipeline] Docker Build
... (more stages)
[Pipeline] End of Pipeline
SUCCESSFUL
```

---

## 🚀 Deploy Through Jenkins (Complete Workflow)

### Workflow 1: Automatic Deployment on Code Push

#### Setup GitHub Webhook

1. Go to: GitHub Repository → Settings → Webhooks
2. Click: **Add webhook**
3. Fill:
   - Payload URL: `http://your-jenkins-url:8080/github-webhook/`
   - Content type: **application/json**
   - Events: **Just the push event**
   - Active: Check
4. Click: **Add webhook**

#### Trigger Deployment

```bash
# Make a change to develop branch
git checkout develop
echo "# Test change" >> README.md

# Commit and push
git add README.md
git commit -m "Test Jenkins trigger"
git push origin develop
```

Jenkins automatically builds! Check:
1. Jenkins Dashboard → techartifcat-dev
2. Should see new build in progress
3. Monitor console output

### Workflow 2: Manual Deployment

#### For Development
```bash
# In Jenkins Dashboard
1. Click: techartifcat-dev
2. Click: Build Now
3. Monitor build
4. Check Kubernetes deployment
kubectl get pods -n dev
```

#### For Integration Testing
```bash
# Create release branch locally
git checkout -b release/v1.0.0

# Make changes if needed, then push
git push origin release/v1.0.0

# Jenkins automatically triggers IT pipeline
# Monitor: techartifcat-it in Jenkins Dashboard
```

#### For Production
```bash
# Only from main branch - requires manual approval
git checkout main
git merge release/v1.0.0
git push origin main

# Jenkins builds and waits for approval
# In Jenkins Dashboard:
1. Click: techartifcat-prod
2. Find: Input Required section
3. Click: Approve or Reject
4. Build continues to production
```

---

## ✅ Verification After Deployment

### Verify Kubernetes Deployment

```bash
# Check deployment status
kubectl rollout status deployment/techartifcat -n dev

# Get pods
kubectl get pods -n dev
# Expected: techartifcat-xxxxx pods should be RUNNING

# Get services
kubectl get svc -n dev

# Port forward for testing
kubectl port-forward svc/techartifcat 8585:8585 -n dev
```

### Test Application

```bash
# Health check
curl http://localhost:8585/actuator/health

# Expected response:
# {"status":"UP",...}

# Check logs
kubectl logs deployment/techartifcat -n dev
```

### View Jenkins Build Details

1. Jenkins Dashboard → techartifcat-dev
2. Click latest build number
3. **Console Output**: Full build log
4. **Blue Ocean**: Visual pipeline view
5. **Artifacts**: Downloaded artifacts

---

## 🐛 Troubleshooting

### Problem: Build Fails with "maven not found"

**Solution:**
```bash
# Verify Maven installed
mvn -version

# If not found:
# Windows: Download from maven.apache.org, add to PATH
# Linux: sudo apt install maven
# Docker: Maven already in image

# Verify in Jenkins:
Manage Jenkins → Configure System → Maven installations → Add Maven
```

### Problem: Docker Push Fails

**Error:** `failed to authenticate`

**Solution:**
```bash
# Verify credentials
docker login your-registry

# Check Jenkins credentials are correct
Manage Jenkins → Manage Credentials → docker-registry-credentials

# Test manually
docker push your-registry/techartifcat:latest
```

### Problem: Kubernetes Deployment Fails

**Error:** `connection refused`

**Solution:**
```bash
# Verify cluster is accessible
kubectl get nodes

# Verify namespaces exist
kubectl get namespaces | grep dev

# Create namespace if needed
kubectl create namespace dev

# Apply manifests manually
kubectl apply -f k8s/dev/namespace.yaml
kubectl apply -f k8s/dev/configmap-secrets.yaml
```

### Problem: Pipeline Hangs

**Solution:**
1. Check Jenkins logs: **Manage Jenkins** → **Log Recorders**
2. Kill hung build: Click build → **Stop**
3. Check system resources: `kubectl top nodes`
4. Increase timeout: Edit Jenkinsfile, increase timeout value

### Problem: Tests Fail

**Solution:**
```bash
# Run tests locally first
./mvnw test

# Check test output
less target/surefire-reports/*.txt

# If database-related, verify:
# 1. Database is running
# 2. Connection string is correct in application.properties
# 3. Database schema is created
```

---

## 📊 Monitoring & Logs

### View Jenkins Logs

```bash
# Docker Jenkins
docker logs -f jenkins

# Linux Jenkins
sudo tail -f /var/log/jenkins/jenkins.log

# Windows Jenkins Service
Event Viewer → Windows Logs → Application
```

### View Build Logs

1. Jenkins Dashboard → Job → Build Number
2. **Console Output**
3. Scroll through to find errors

### View Application Logs

```bash
# Kubernetes
kubectl logs deployment/techartifcat -n dev -f

# Follow logs
kubectl logs deployment/techartifcat -n dev --follow

# Previous pod logs (if crashed)
kubectl logs deployment/techartifcat -n dev --previous
```

---

## 📈 Next Steps

### After Successful Dev Deployment
1. Create IT pipeline job (techartifcat-it)
2. Create Production pipeline job (techartifcat-prod)
3. Test release workflow
4. Setup Slack notifications
5. Configure SonarQube if desired

### Optimization
1. Setup artifact caching
2. Parallelize tests
3. Setup database backups
4. Configure monitoring
5. Setup email notifications

### Production Hardening
1. Enable authentication on Jenkins
2. Setup SSL/TLS
3. Configure firewall rules
4. Setup Jenkins backup
5. Setup monitoring dashboards

---

## 🎓 Reference Commands

```bash
# Build locally
./mvnw clean package

# Build with tests
./mvnw clean package

# Skip tests
./mvnw clean package -DskipTests

# Run tests only
./mvnw test

# Run integration tests
./mvnw verify

# Docker commands
docker build -t your-registry/techartifcat:latest .
docker push your-registry/techartifcat:latest
docker run -p 8585:8585 your-registry/techartifcat:latest

# Kubernetes commands
kubectl apply -f k8s/dev/
kubectl get pods -n dev
kubectl logs deployment/techartifcat -n dev
kubectl port-forward svc/techartifcat 8585:8585 -n dev
```

---

## ✅ Completion Checklist

- [ ] Java 17 installed
- [ ] Maven installed
- [ ] Docker installed
- [ ] Jenkins installed
- [ ] All plugins installed
- [ ] Credentials configured
- [ ] Development pipeline created
- [ ] First build successful
- [ ] Deployment to Kubernetes verified
- [ ] Application health check passing
- [ ] IT pipeline created
- [ ] Production pipeline created

---

**Date**: April 4, 2026  
**Version**: 1.0  
**Status**: Complete ✅

Happy Deploying! 🚀

