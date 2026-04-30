# Jenkins Deployment Guide for TechArtifcat

**Complete Step-by-Step Guide for Jenkins Setup and Pipeline Deployment**

---

## Table of Contents
1. [Jenkins Installation](#jenkins-installation)
2. [Required Plugins](#required-plugins)
3. [Jenkins Configuration](#jenkins-configuration)
4. [Pipeline Setup](#pipeline-setup)
5. [Environment Configuration](#environment-configuration)
6. [Deployment Steps](#deployment-steps)
7. [Troubleshooting](#troubleshooting)

---

## Part 1: Jenkins Installation

### Option A: Jenkins on Docker (Recommended for Quick Start)

#### Step 1: Pull Jenkins Docker Image
```bash
docker pull jenkins/jenkins:lts-jdk17
```

#### Step 2: Create Jenkins Volume
```bash
docker volume create jenkins-data
```

#### Step 3: Run Jenkins Container
```bash
docker run -d \
  -p 8080:8080 \
  -p 50000:50000 \
  -v jenkins-data:/var/jenkins_home \
  -v /var/run/docker.sock:/var/run/docker.sock \
  --name jenkins \
  jenkins/jenkins:lts-jdk17
```

#### Step 4: Get Initial Admin Password
```bash
docker exec jenkins cat /var/jenkins_home/secrets/initialAdminPassword
```

#### Step 5: Access Jenkins
- Open: `http://localhost:8080`
- Enter the password from Step 4
- Follow setup wizard

---

### Option B: Jenkins on Linux Server

#### Step 1: Update System
```bash
sudo apt update
sudo apt upgrade -y
```

#### Step 2: Install Java 17
```bash
sudo apt install openjdk-17-jdk -y
java -version
```

#### Step 3: Add Jenkins Repository
```bash
wget -q -O - https://pkg.jenkins.io/debian-stable/jenkins.io.key | sudo apt-key add -
sudo sh -c 'echo deb https://pkg.jenkins.io/debian-stable binary/ > /etc/apt/sources.list.d/jenkins.list'
```

#### Step 4: Install Jenkins
```bash
sudo apt update
sudo apt install jenkins -y
```

#### Step 5: Start Jenkins
```bash
sudo systemctl start jenkins
sudo systemctl enable jenkins
sudo systemctl status jenkins
```

#### Step 6: Access Jenkins
- Open: `http://your-server-ip:8080`
- Get password: `sudo cat /var/lib/jenkins/secrets/initialAdminPassword`

---

### Option C: Jenkins on Windows

#### Step 1: Install Java 17
- Download from: https://www.oracle.com/java/technologies/downloads/
- Add JAVA_HOME to Environment Variables

#### Step 2: Download Jenkins
- Visit: https://www.jenkins.io/download/
- Download: Windows installer (.msi)

#### Step 3: Run Installer
```
jenkins-2.xxx.msi
```

#### Step 4: Complete Installation
- Follow installer wizard
- Choose plugins to install
- Create admin user

#### Step 5: Access Jenkins
- Open: `http://localhost:8080`

---

## Part 2: Required Plugins

### Step 1: Navigate to Plugin Manager
1. Jenkins Dashboard → **Manage Jenkins**
2. Click **Manage Plugins**
3. Go to **Available Plugins** tab

### Step 2: Install Required Plugins

Search and install each plugin:

#### Core Plugins
- [ ] **Pipeline** - Declarative and scripted pipeline support
- [ ] **Blue Ocean** - Modern Jenkins UI
- [ ] **Git** - Git repository support
- [ ] **GitHub** - GitHub integration

#### Container & Orchestration
- [ ] **Kubernetes** - Kubernetes integration
- [ ] **Docker** - Docker support
- [ ] **Docker Pipeline** - Docker commands in pipelines

#### Code Quality & Testing
- [ ] **SonarQube Scanner** - SonarQube integration
- [ ] **JaCoCo** - Code coverage
- [ ] **Cobertura** - Code coverage reports

#### Build Tools
- [ ] **Maven Integration** - Maven support
- [ ] **Gradle** - Gradle support (optional)

#### Notifications
- [ ] **Slack Notification** - Slack integration
- [ ] **Email Extension** - Enhanced email support
- [ ] **webhooks** - Webhook support

#### Security
- [ ] **Credentials Binding** - Credentials management
- [ ] **SSH Slaves** - SSH agent support
- [ ] **API Token** - API token support

#### Artifact & Repository
- [ ] **Artifact Manager** - Artifact storage
- [ ] **Nexus Artifact Uploader** - Nexus integration

#### Monitoring
- [ ] **Log Parser** - Log parsing
- [ ] **AnsiColor** - ANSI color output
- [ ] **Build Name Updater** - Update build names

#### Additional Utilities
- [ ] **Timestamper** - Add timestamps to logs
- [ ] **Restart Safely** - Safe restart plugin
- [ ] **Simple Build Wrapper** - Build wrapper support

### Step 3: Batch Install via Script

Create a file: `install-plugins.txt`
```
pipeline:latest
blueocean:latest
git:latest
github:latest
kubernetes:latest
docker-plugin:latest
docker-workflow:latest
sonar:latest
jacoco:latest
maven-plugin:latest
slack:latest
email-ext:latest
credentials-binding:latest
ssh-slaves:latest
artifact-manager-s3:latest
timestamper:latest
ansicolor:latest
```

Then in Jenkins CLI:
```bash
java -jar jenkins-cli.jar -s http://localhost:8080 install-plugin @install-plugins.txt
```

---

## Part 3: Jenkins Configuration

### Step 1: Configure System

1. **Manage Jenkins** → **Configure System**

#### Configure Git
- Git executable: `/usr/bin/git` (or find with `which git`)

#### Configure Maven
- Go to: **Configure System** → **Maven installations**
- Click: **Add Maven**
  - Name: `Maven 3.9`
  - Installation directory: `/usr/share/maven` (or custom path)

#### Configure JDK
- Go to: **Configure System** → **JDK installations**
- Name: `JDK 17`
- JAVA_HOME: `/usr/lib/jvm/java-17-openjdk` (or your path)

#### Configure Docker
- Go to: **Configure System** → **Docker**
- Add Docker instance
- Docker URL: `unix:///var/run/docker.sock`

#### Configure SonarQube
- Go to: **Configure System** → **SonarQube servers**
- Add SonarQube
  - Name: `SonarQube`
  - Server URL: `http://sonarqube:9000`
  - Server authentication token: `your-sonarqube-token`

### Step 2: Configure Credentials

1. **Manage Jenkins** → **Manage Credentials**

#### Add Docker Registry Credentials
1. Click **System** → **Global credentials**
2. **Add Credentials**
   - Kind: **Username with password**
   - Username: `your-docker-username`
   - Password: `your-docker-password`
   - ID: `docker-registry-credentials`

#### Add Git Credentials
1. **Add Credentials**
   - Kind: **Username with password** (or SSH Key)
   - Username: `your-git-username`
   - Password: `your-git-token`
   - ID: `git-credentials`

#### Add Slack Webhook
1. **Add Credentials**
   - Kind: **Secret text**
   - Secret: `https://hooks.slack.com/services/YOUR/WEBHOOK/URL`
   - ID: `slack-webhook`

#### Add SonarQube Token
1. **Add Credentials**
   - Kind: **Secret text**
   - Secret: `your-sonarqube-token`
   - ID: `sonarqube-token`

#### Add Kubernetes Config (if using K8s)
1. **Add Credentials**
   - Kind: **Secret file**
   - File: `kubeconfig` file
   - ID: `kubeconfig`

### Step 3: Configure Slack Integration

1. **Manage Jenkins** → **Configure System**
2. Scroll to **Slack**
3. Configure:
   - Workspace: `your-workspace`
   - Channel: `#jenkins-notifications`
   - Credentials: Select Slack webhook created above

---

## Part 4: Pipeline Setup

### Step 1: Create Pipeline Job

1. Jenkins Dashboard → **New Item**
2. Enter job name: `techartifcat-dev`
3. Select: **Pipeline**
4. Click: **OK**

### Step 2: Configure Pipeline

#### Option A: Pipeline from Git Repository

1. **Pipeline section**
2. Definition: **Pipeline script from SCM**
3. SCM: **Git**
4. Repository URL: `https://github.com/your-org/techartifcat.git`
5. Credentials: Select git-credentials
6. Branch: `*/develop`
7. Script Path: `Jenkinsfile.dev`

#### Option B: Inline Pipeline

1. **Pipeline section**
2. Definition: **Pipeline script**
3. Copy your Jenkinsfile content to the text area

### Step 3: Configure Build Triggers

1. **Build Triggers** section
2. Check: **GitHub hook trigger for GITscm polling**
3. (or) Check: **Poll SCM** with schedule: `H/5 * * * *` (every 5 minutes)

### Step 4: Save and Build

1. Click **Save**
2. Click **Build Now** to test

---

## Part 5: Environment Configuration

### Step 1: Update Environment Variables

Add to Jenkins Global Properties:

**Manage Jenkins** → **Configure System** → **Global properties** → Check **Environment variables**

Add:
```
APP_NAME: techartifcat
DOCKER_REGISTRY: your-registry
DOCKER_IMAGE_NAME: techartifcat
MAVEN_HOME: /usr/share/maven
JAVA_HOME: /usr/lib/jvm/java-17-openjdk
```

### Step 2: Configure Maven Settings

Create: `/var/jenkins_home/tools/maven/settings.xml`

```xml
<settings>
    <servers>
        <server>
            <id>docker-registry</id>
            <username>${env.DOCKER_USERNAME}</username>
            <password>${env.DOCKER_PASSWORD}</password>
        </server>
        <server>
            <id>sonarqube</id>
            <token>${env.SONARQUBE_TOKEN}</token>
        </server>
    </servers>

    <mirrors>
        <mirror>
            <id>central</id>
            <url>https://repo1.maven.org/maven2</url>
            <mirrorOf>*</mirrorOf>
        </mirror>
    </mirrors>

    <profiles>
        <profile>
            <id>sonar</id>
            <properties>
                <sonar.host.url>http://sonarqube:9000</sonar.host.url>
                <sonar.login>${env.SONARQUBE_TOKEN}</sonar.login>
            </properties>
        </profile>
    </profiles>
</settings>
```

---

## Part 6: Deployment Steps

### Complete Step-by-Step Deployment Procedure

#### Step 1: Prepare Repository
```bash
# Clone repository
git clone https://github.com/your-org/techartifcat.git
cd techartifcat

# Update pom.xml (already done)
# Verify Docker registry in Jenkinsfiles

# Commit changes
git add .
git commit -m "Add Jenkins pipeline configuration"
git push origin develop
```

#### Step 2: Create Jenkins Jobs

**For Development (develop branch):**
1. New Item → Pipeline → `techartifcat-dev`
2. Configure with Jenkinsfile.dev
3. Repository: main repo, Branch: develop

**For Integration Testing (release branch):**
1. New Item → Pipeline → `techartifcat-it`
2. Configure with Jenkinsfile.it
3. Repository: main repo, Branch: release/*

**For Production (main branch):**
1. New Item → Pipeline → `techartifcat-prod`
2. Configure with Jenkinsfile.prod
3. Repository: main repo, Branch: main

#### Step 3: Test Development Pipeline

```bash
# Push to develop branch
git checkout develop
git add .
git commit -m "Test dev pipeline"
git push origin develop
```

Jenkins will automatically trigger. Check:
1. Jenkins Dashboard → techartifcat-dev
2. Monitor build progress
3. Verify deployment to dev cluster

#### Step 4: Promote to IT

```bash
# Create release branch
git checkout -b release/v1.0.0
git push origin release/v1.0.0
```

Jenkins triggers IT pipeline. Verify:
1. Build succeeds
2. SonarQube analysis passes
3. Deployment to IT cluster

#### Step 5: Deploy to Production

```bash
# Merge to main
git checkout main
git merge release/v1.0.0
git push origin main
```

Jenkins triggers production pipeline:
1. Build & test
2. Await manual approval in Jenkins UI
3. Click Approve in pipeline
4. Deployment proceeds to production

---

## Part 7: Troubleshooting

### Issue: Pipeline Fails at Maven Build

**Error**: `mvn: command not found`

**Solution**:
```bash
# Install Maven
sudo apt install maven -y

# Verify Maven
mvn -version

# Configure in Jenkins
Manage Jenkins → Configure System → Maven installations
```

### Issue: Docker Build Fails

**Error**: `Cannot connect to Docker daemon`

**Solution**:
```bash
# Ensure Docker is running
sudo systemctl start docker

# Add Jenkins user to docker group
sudo usermod -aG docker jenkins

# Restart Jenkins
sudo systemctl restart jenkins
```

### Issue: Cannot Access Git Repository

**Error**: `Permission denied (publickey)`

**Solution**:
1. Generate SSH key: `ssh-keygen -t rsa -b 4096`
2. Add public key to GitHub
3. Add private key to Jenkins credentials
4. Use SSH URL instead of HTTPS

### Issue: Kubernetes Deployment Fails

**Error**: `connection refused`

**Solution**:
1. Verify kubeconfig is added to Jenkins credentials
2. Test kubeconfig locally: `kubectl get pods`
3. Check Kubernetes cluster is accessible
4. Verify Jenkins pod has network access

### Issue: SonarQube Analysis Fails

**Error**: `Unable to access SonarQube`

**Solution**:
1. Verify SonarQube is running
2. Check URL: `curl http://sonarqube:9000`
3. Verify token is correct
4. Check firewall rules

### Issue: Slack Notifications Not Sent

**Error**: `Failed to notify Slack`

**Solution**:
1. Verify webhook URL is correct
2. Test webhook manually: `curl -X POST -H 'Content-type: application/json' --data '{"text":"test"}' YOUR_WEBHOOK_URL`
3. Verify Slack plugin is installed
4. Check Jenkins logs for errors

---

## Common Commands Reference

### Jenkins CLI Commands

```bash
# Get Jenkins CLI JAR
wget http://your-jenkins:8080/jnlpJars/jenkins-cli.jar

# List jobs
java -jar jenkins-cli.jar -s http://localhost:8080 list-jobs

# Build job
java -jar jenkins-cli.jar -s http://localhost:8080 build techartifcat-dev

# Get job status
java -jar jenkins-cli.jar -s http://localhost:8080 get-job techartifcat-dev

# Restart Jenkins
java -jar jenkins-cli.jar -s http://localhost:8080 restart

# Reload configuration
java -jar jenkins-cli.jar -s http://localhost:8080 reload-configuration
```

### Maven Commands for Local Testing

```bash
# Clean build
./mvnw clean package

# Run tests
./mvnw test

# Skip tests
./mvnw clean package -DskipTests

# Run integration tests
./mvnw clean verify

# SonarQube analysis
./mvnw sonar:sonar \
  -Dsonar.projectKey=techartifcat \
  -Dsonar.host.url=http://sonarqube:9000 \
  -Dsonar.login=your-token

# Build Docker image
docker build -t your-registry/techartifcat:latest .

# Push Docker image
docker push your-registry/techartifcat:latest
```

### Kubernetes Deployment Verification

```bash
# Check deployments
kubectl get deployments -n dev
kubectl get deployments -n it
kubectl get deployments -n production

# Check pods
kubectl get pods -n dev
kubectl get pods -n it
kubectl get pods -n production

# Check services
kubectl get svc -n dev
kubectl get svc -n it
kubectl get svc -n production

# View logs
kubectl logs deployment/techartifcat -n dev
kubectl logs deployment/techartifcat -n it
kubectl logs deployment/techartifcat -n production

# Port forward for testing
kubectl port-forward svc/techartifcat 8585:8585 -n dev
```

---

## Verification Checklist

### Pre-Deployment
- [ ] Jenkins installed and running
- [ ] All plugins installed
- [ ] All credentials configured
- [ ] Maven/Java configured
- [ ] Docker configured
- [ ] SonarQube available (if using)
- [ ] Kubernetes cluster accessible
- [ ] Git repository accessible

### Pipeline Setup
- [ ] Development pipeline created
- [ ] IT pipeline created
- [ ] Production pipeline created
- [ ] Jenkinsfiles in repository
- [ ] Build triggers configured
- [ ] Environment variables set

### First Build
- [ ] Dev pipeline builds successfully
- [ ] Docker image created
- [ ] Image pushed to registry
- [ ] Deployment to dev succeeds
- [ ] Health checks pass
- [ ] Logs show no errors

### Ongoing
- [ ] Monitor build times
- [ ] Review test coverage
- [ ] Check SonarQube results
- [ ] Verify deployments
- [ ] Monitor Slack notifications
- [ ] Archive build artifacts

---

## Additional Resources

- **Jenkins Official Docs**: https://www.jenkins.io/doc/
- **Jenkins Pipeline**: https://www.jenkins.io/doc/book/pipeline/
- **Docker Integration**: https://plugins.jenkins.io/docker-workflow/
- **Kubernetes Plugin**: https://plugins.jenkins.io/kubernetes/
- **SonarQube Integration**: https://docs.sonarqube.org/latest/analysis/scan/sonarscanner-for-jenkins/
- **Maven Documentation**: https://maven.apache.org/

---

**Date Created**: April 4, 2026  
**Version**: 1.0  
**Status**: Complete ✅

