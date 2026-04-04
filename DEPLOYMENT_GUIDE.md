# TechArtifcat - Jenkins CI/CD & Kubernetes Deployment Guide

## Table of Contents
1. [Overview](#overview)
2. [Architecture](#architecture)
3. [Prerequisites](#prerequisites)
4. [Docker Setup](#docker-setup)
5. [Kubernetes Setup](#kubernetes-setup)
6. [Jenkins Setup](#jenkins-setup)
7. [Deployment Instructions](#deployment-instructions)
8. [Monitoring & Alerts](#monitoring--alerts)
9. [Troubleshooting](#troubleshooting)
10. [Best Practices](#best-practices)

---

## Overview

TechArtifcat is a Spring Boot 4.0.5 application with Java 17, deployed using Jenkins CI/CD pipelines and Kubernetes orchestration across three environments: Development (Dev), Integration Testing (IT), and Production.

### Key Features
- **Multi-Environment Deployment**: Dev, IT, and Production
- **CI/CD Pipeline**: Jenkins with Maven and Docker
- **Container Orchestration**: Kubernetes with comprehensive manifests
- **Security**: Network policies, RBAC, non-root containers, security scanning
- **High Availability**: Pod replication, auto-scaling, health checks
- **Monitoring**: Prometheus metrics, custom alerts
- **Load Balancing**: Multiple service types and ingress configurations

---

## Architecture

### Deployment Topology

```
┌─────────────────────────────────────────────────────────┐
│                    Jenkins Master                        │
│                                                           │
│  ┌──────────┐  ┌──────────┐  ┌──────────┐              │
│  │ Dev Job  │  │  IT Job  │  │ Prod Job │              │
│  └──────────┘  └──────────┘  └──────────┘              │
└─────────────────────────────────────────────────────────┘
         │               │               │
         ▼               ▼               ▼
┌──────────────┐ ┌──────────────┐ ┌──────────────┐
│ Dev Cluster  │ │  IT Cluster  │ │ Prod Cluster │
│              │ │              │ │              │
│ Namespace:   │ │ Namespace:   │ │ Namespace:   │
│ dev          │ │ it           │ │ production   │
│              │ │              │ │              │
│ Replicas: 2  │ │ Replicas: 3  │ │ Replicas: 5  │
└──────────────┘ └──────────────┘ └──────────────┘
```

### Resource Limits by Environment

| Resource | Dev | IT | Production |
|----------|-----|-----|-----------|
| Replicas | 2 | 3 | 5 |
| CPU Request | 250m | 500m | 1000m |
| CPU Limit | 500m | 1000m | 2000m |
| Memory Request | 256Mi | 512Mi | 1024Mi |
| Memory Limit | 512Mi | 1024Mi | 2048Mi |
| HPA Min | 2 | 3 | 5 |
| HPA Max | 5 | 8 | 20 |
| Image Pull | Always | Always | IfNotPresent |

---

## Prerequisites

### System Requirements
- **Kubernetes Cluster**: 1.24+
- **Docker**: 20.10+
- **Jenkins**: 2.350+
- **Maven**: 3.8+
- **Git**: 2.30+
- **kubectl**: 1.24+

### Required Kubernetes Components
- Ingress Controller (nginx-ingress)
- Cert-Manager (for SSL/TLS)
- Prometheus Operator (for monitoring)
- Kube-state-metrics

### Required Jenkins Plugins
```
- Kubernetes Plugin
- Docker Pipeline
- Pipeline
- Git
- SonarQube Scanner
- Slack Notification
- Email Extension Plugin
```

---

## Docker Setup

### Dockerfile Overview
The multi-stage Dockerfile builds the Spring Boot application efficiently:

1. **Stage 1 (Builder)**: Compiles the application using Maven
2. **Stage 2 (Runtime)**: Runs the compiled application with minimal footprint

### Key Features
- **Non-root user**: Application runs as user `appuser` (UID 1001)
- **Alpine base**: Minimal image size
- **Health checks**: Integrated liveness/readiness probes
- **Build arguments**: Support for build date, VCS ref, and version

### Build Command
```bash
docker build -t your-registry/techartifcat:latest \
  --build-arg BUILD_DATE=$(date -u +"%Y-%m-%dT%H:%M:%SZ") \
  --build-arg VCS_REF=$(git rev-parse --short HEAD) \
  --build-arg VERSION=1.0.0 \
  -f Dockerfile .
```

### Push Command
```bash
docker push your-registry/techartifcat:latest
```

---

## Kubernetes Setup

### 1. Namespace Creation

Each environment has its own namespace with specific configurations:

```bash
# Create dev namespace
kubectl apply -f k8s/dev/namespace.yaml

# Create IT namespace
kubectl apply -f k8s/it/namespace.yaml

# Create production namespace
kubectl apply -f k8s/production/namespace.yaml
```

### 2. ConfigMaps and Secrets

Configure environment-specific settings:

```bash
# Dev environment
kubectl apply -f k8s/dev/configmap-secrets.yaml

# IT environment
kubectl apply -f k8s/it/configmap-secrets.yaml

# Production environment
kubectl apply -f k8s/production/configmap-secrets.yaml
```

#### Important: Update Secrets Before Deployment

Replace placeholder values in `configmap-secrets.yaml`:

```yaml
# Database credentials
spring.datasource.url: "jdbc:mysql://mysql-prod.production.svc.cluster.local:3306/techdb_prod"
spring.datasource.username: "techuser_prod"
spring.datasource.password: "your-secure-password"

# JWT Secret
jwt.secretKey: "your-secure-jwt-key"
```

### 3. Deploy Applications

```bash
# Deploy to dev
kubectl apply -f k8s/dev/deployment.yaml
kubectl apply -f k8s/dev/service.yaml

# Deploy to IT
kubectl apply -f k8s/it/deployment.yaml
kubectl apply -f k8s/it/service.yaml

# Deploy to production
kubectl apply -f k8s/production/deployment.yaml
kubectl apply -f k8s/production/service.yaml
```

### 4. Verify Deployments

```bash
# Check deployment status
kubectl rollout status deployment/techartifcat -n dev
kubectl rollout status deployment/techartifcat -n it
kubectl rollout status deployment/techartifcat -n production

# Check pods
kubectl get pods -n dev -l app=techartifcat
kubectl get pods -n it -l app=techartifcat
kubectl get pods -n production -l app=techartifcat

# Check services
kubectl get svc -n dev
kubectl get svc -n it
kubectl get svc -n production
```

---

## Jenkins Setup

### 1. Install Jenkins Plugins

Navigate to **Manage Jenkins** > **Manage Plugins** and install:

```
kubernetes
docker-pipeline
pipeline-stage-view
git
sonarqube-scanner
slack
email-ext
```

### 2. Configure Credentials

Create the following credentials in Jenkins:

#### Docker Registry Credentials
- **ID**: `docker-registry-credentials`
- **Type**: Username with password
- **Username**: `your-docker-username`
- **Password**: `your-docker-password`

#### Docker Registry URL
- **ID**: `docker-registry-url`
- **Type**: Secret text
- **Secret**: `docker.io` or your registry URL

#### Kubernetes Config
- **ID**: `kubeconfig-dev`
- **Type**: Secret file
- **File**: Your dev cluster kubeconfig

- **ID**: `kubeconfig-it`
- **Type**: Secret file
- **File**: Your IT cluster kubeconfig

- **ID**: `kubeconfig-production`
- **Type**: Secret file
- **File**: Your production cluster kubeconfig

#### SonarQube Credentials
- **ID**: `sonarqube-url`
- **Type**: Secret text
- **Secret**: `https://sonarqube.example.com`

- **ID**: `sonarqube-token`
- **Type**: Secret text
- **Secret**: `sonarqube-token-from-admin`

#### Slack Webhook
- **ID**: `slack-webhook-production`
- **Type**: Secret text
- **Secret**: `https://hooks.slack.com/services/YOUR/WEBHOOK/URL`

### 3. Create Jenkins Shared Library

In Jenkins, configure the shared library:

**Manage Jenkins** > **Configure System** > **Global Pipeline Libraries**

- **Name**: `techartifcat-shared-library`
- **Default version**: `main`
- **Modern SCM**: Select Git
- **Project Repository**: `https://github.com/your-org/jenkins-shared-library.git`

### 4. Create Multi-Branch Pipeline Jobs

#### Job 1: Development
- **Name**: `techartifcat-dev`
- **Repository URL**: `https://github.com/your-org/techartifcat.git`
- **Script path**: `jenkins/Jenkinsfile.dev`
- **Branch**: `develop`

#### Job 2: Integration Testing
- **Name**: `techartifcat-it`
- **Repository URL**: `https://github.com/your-org/techartifcat.git`
- **Script path**: `jenkins/Jenkinsfile.it`
- **Branch**: `release/*`

#### Job 3: Production
- **Name**: `techartifcat-prod`
- **Repository URL**: `https://github.com/your-org/techartifcat.git`
- **Script path**: `jenkins/Jenkinsfile.prod`
- **Branch**: `main`

---

## Deployment Instructions

### Development Deployment

1. **Create a feature branch and push code**:
```bash
git checkout -b feature/my-feature
# Make changes
git commit -m "Feature implementation"
git push origin feature/my-feature
```

2. **Jenkins will automatically trigger** if using multi-branch pipeline

3. **Monitor the build**:
```bash
# Check Jenkins UI at http://jenkins.example.com:8080
# Build logs are available in the console output
```

4. **Verify deployment**:
```bash
kubectl get pods -n dev -l app=techartifcat
kubectl logs -n dev deployment/techartifcat
```

### Integration Testing Deployment

1. **Create a release branch**:
```bash
git checkout -b release/v1.0.0
git push origin release/v1.0.0
```

2. **Pipeline will execute** with SonarQube quality gates and integration tests

3. **Verify IT deployment**:
```bash
kubectl describe svc techartifcat -n it
# Access service via the provided IP/hostname
```

### Production Deployment

1. **Merge to main branch**:
```bash
git checkout main
git merge release/v1.0.0
git push origin main
```

2. **Pipeline will build** and wait for manual approval

3. **Approve deployment** in Jenkins UI

4. **Verify production deployment**:
```bash
kubectl get deployment techartifcat -n production
kubectl get hpa techartifcat-hpa -n production
kubectl top pods -n production
```

---

## Monitoring & Alerts

### 1. Install Prometheus Monitoring

```bash
# Apply monitoring configuration
kubectl apply -f k8s/dev/monitoring.yaml
kubectl apply -f k8s/it/monitoring.yaml
kubectl apply -f k8s/production/monitoring.yaml
```

### 2. View Metrics

Access Prometheus dashboard:
```
http://prometheus.example.com:9090
```

Example queries:
```
# CPU usage
rate(container_cpu_usage_seconds_total{pod=~"techartifcat-.*"}[5m])

# Memory usage
container_memory_usage_bytes{pod=~"techartifcat-.*"}

# Pod restarts
kube_pod_container_status_restarts_total{pod=~"techartifcat-.*"}

# HTTP requests
http_server_requests_seconds_count{application="techartifcat"}
```

### 3. Configure Alerts

Alerts are automatically configured in the `monitoring.yaml` files:

- **Pod Down Alert**: Triggers when pods are unavailable
- **Memory Alert**: Triggers when memory exceeds thresholds
- **CPU Alert**: Triggers when CPU exceeds thresholds
- **Restart Alert**: Triggers when pods restart frequently
- **Production-specific alerts**: Additional critical alerts for production

---

## Troubleshooting

### Issue: Pod Not Starting

```bash
# Check pod events
kubectl describe pod <pod-name> -n <namespace>

# Check logs
kubectl logs <pod-name> -n <namespace>

# Check resource availability
kubectl describe nodes
```

### Issue: Image Pull Error

```bash
# Verify image exists in registry
docker pull your-registry/techartifcat:latest

# Check image pull secrets
kubectl get secrets -n <namespace>

# Create image pull secret if needed
kubectl create secret docker-registry regcred \
  --docker-server=docker.io \
  --docker-username=<username> \
  --docker-password=<password> \
  -n <namespace>
```

### Issue: Service Not Accessible

```bash
# Check service
kubectl get svc -n <namespace>

# Check endpoints
kubectl get endpoints -n <namespace>

# Test connectivity
kubectl run -it --rm debug --image=busybox --restart=Never -- \
  wget -O- http://techartifcat:8585/actuator/health -n <namespace>
```

### Issue: High Memory/CPU Usage

```bash
# Check resource requests/limits
kubectl describe deployment techartifcat -n <namespace>

# Check actual usage
kubectl top pods -n <namespace>

# Scale deployment if needed
kubectl scale deployment techartifcat --replicas=3 -n <namespace>
```

---

## Best Practices

### 1. Security
- ✅ Always use network policies
- ✅ Enable RBAC for service accounts
- ✅ Use secrets for sensitive data (never in ConfigMaps)
- ✅ Regularly scan images with Trivy
- ✅ Use non-root containers
- ✅ Enable pod security policies

### 2. Resource Management
- ✅ Set resource requests and limits
- ✅ Use HPA for auto-scaling
- ✅ Monitor resource usage regularly
- ✅ Use node selectors for workload distribution

### 3. High Availability
- ✅ Run multiple replicas in production
- ✅ Use pod disruption budgets
- ✅ Implement proper health checks
- ✅ Use rolling updates for zero-downtime deployments

### 4. Monitoring & Logging
- ✅ Enable Prometheus metrics
- ✅ Set up alerting rules
- ✅ Configure centralized logging (ELK, Loki)
- ✅ Monitor Jenkins pipelines

### 5. CI/CD Pipeline
- ✅ Run unit tests
- ✅ Perform code quality analysis with SonarQube
- ✅ Scan images for vulnerabilities
- ✅ Use approval gates for production deployments
- ✅ Keep build logs for audit trail

### 6. Database Management
- ✅ Use managed database services when possible
- ✅ Implement database backups
- ✅ Use read replicas for high availability
- ✅ Test disaster recovery procedures

### 7. Documentation
- ✅ Keep deployment procedures up to date
- ✅ Document environment-specific configurations
- ✅ Maintain runbooks for common issues
- ✅ Document emergency procedures

---

## Advanced Configuration

### Using Helm (Optional)

For Helm-based deployments, use the provided `values.yaml` files:

```bash
# Create a Helm chart
helm create techartifcat

# Deploy using values files
helm install techartifcat ./techartifcat \
  -f k8s/dev/values.yaml \
  -n dev

helm install techartifcat ./techartifcat \
  -f k8s/production/values.yaml \
  -n production
```

### GitOps Approach (Optional)

Consider using ArgoCD for GitOps deployments:

```bash
# Install ArgoCD
kubectl create namespace argocd
kubectl apply -n argocd -f https://raw.githubusercontent.com/argoproj/argo-cd/stable/manifests/install.yaml

# Create ArgoCD Application
kubectl apply -f - <<EOF
apiVersion: argoproj.io/v1alpha1
kind: Application
metadata:
  name: techartifcat-prod
  namespace: argocd
spec:
  project: default
  source:
    repoURL: https://github.com/your-org/techartifcat
    targetRevision: main
    path: k8s/production
  destination:
    server: https://kubernetes.default.svc
    namespace: production
  syncPolicy:
    automated:
      prune: true
      selfHeal: true
EOF
```

---

## File Structure

```
techartifcat/
├── Dockerfile                          # Multi-stage Docker build
├── .dockerignore                       # Docker ignore file
├── Jenkinsfile                         # Main Jenkinsfile
├── pom.xml                             # Maven configuration
├── src/                                # Source code
├── jenkins/
│   ├── Jenkinsfile.dev                 # Dev pipeline
│   ├── Jenkinsfile.it                  # IT pipeline
│   ├── Jenkinsfile.prod                # Production pipeline
│   ├── dev/
│   │   └── agent-config.groovy         # Dev agent config
│   ├── it/
│   │   └── agent-config.groovy         # IT agent config
│   ├── production/
│   │   └── agent-config.groovy         # Prod agent config
│   └── shared-library/
│       ├── vars/
│       │   ├── kubeDeployment.groovy  # Deployment helper
│       │   └── dockerBuild.groovy     # Docker helper
│       └── src/com/techgroup/
│           └── Constants.groovy        # Constants
├── k8s/
│   ├── dev/
│   │   ├── namespace.yaml
│   │   ├── configmap-secrets.yaml
│   │   ├── deployment.yaml
│   │   ├── service.yaml
│   │   ├── values.yaml
│   │   └── monitoring.yaml
│   ├── it/
│   │   ├── namespace.yaml
│   │   ├── configmap-secrets.yaml
│   │   ├── deployment.yaml
│   │   ├── service.yaml
│   │   ├── values.yaml
│   │   └── monitoring.yaml
│   └── production/
│       ├── namespace.yaml
│       ├── configmap-secrets.yaml
│       ├── deployment.yaml
│       ├── service.yaml
│       ├── values.yaml
│       └── monitoring.yaml
└── DEPLOYMENT_GUIDE.md                 # This file
```

---

## Support & Maintenance

### Regular Maintenance Tasks

1. **Weekly**
   - Review deployment logs
   - Check resource utilization
   - Verify backups

2. **Monthly**
   - Update dependencies
   - Review security patches
   - Analyze performance metrics

3. **Quarterly**
   - Update Kubernetes version
   - Audit RBAC policies
   - Test disaster recovery

### Contact & Support

For issues or questions:
- **DevOps Team**: devops-team@example.com
- **On-call Support**: Check PagerDuty schedule
- **Documentation**: https://wiki.example.com/techartifcat

---

## Version History

| Version | Date | Changes |
|---------|------|---------|
| 1.0 | 2026-04-04 | Initial release with Dev, IT, and Production environments |

---

**Last Updated**: 2026-04-04
**Document Owner**: DevOps Team

