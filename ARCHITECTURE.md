# TechArtifcat - Reference Architecture & Configuration Summary

## 📋 Configuration Overview

This document provides a quick reference for all configurations across Dev, IT, and Production environments.

---

## 1. Environment Specifications

### Development Environment (Dev)

```yaml
Namespace: dev
Replicas: 2
Container Resources:
  CPU Request: 250m
  CPU Limit: 500m
  Memory Request: 256Mi
  Memory Limit: 512Mi

Auto Scaling:
  Min Replicas: 2
  Max Replicas: 5
  CPU Threshold: 70%
  Memory Threshold: 80%

Database:
  Host: mysql-dev.dev.svc.cluster.local
  Port: 3306
  Database: techdb_dev
  User: techuser_dev

Image Pull Policy: Always
Network Policy: Permissive
Resource Quota: None
```

### Integration Testing Environment (IT)

```yaml
Namespace: it
Replicas: 3
Container Resources:
  CPU Request: 500m
  CPU Limit: 1000m
  Memory Request: 512Mi
  Memory Limit: 1024Mi

Auto Scaling:
  Min Replicas: 3
  Max Replicas: 8
  CPU Threshold: 65%
  Memory Threshold: 75%

Database:
  Host: mysql-it.it.svc.cluster.local
  Port: 3306
  Database: techdb_it
  User: techuser_it

Image Pull Policy: Always
Network Policy: Moderate
Resource Quota: None
Monitoring: Enabled
```

### Production Environment (Prod)

```yaml
Namespace: production
Replicas: 5
Container Resources:
  CPU Request: 1000m
  CPU Limit: 2000m
  Memory Request: 1024Mi
  Memory Limit: 2048Mi

Auto Scaling:
  Min Replicas: 5
  Max Replicas: 20
  CPU Threshold: 60%
  Memory Threshold: 70%

Database:
  Host: mysql-prod.production.svc.cluster.local
  Port: 3306
  Database: techdb_prod
  User: techuser_prod
  SSL: Enabled

Image Pull Policy: IfNotPresent
Network Policy: Strict
Resource Quota: Enabled
Pod Disruption Budget: 3 min available
Monitoring: Enabled with Critical Alerts
Security Scanning: Enabled
Backup: Daily at 2 AM UTC
```

---

## 2. Jenkins Pipeline Configuration

### Pipeline Triggers

| Environment | Trigger | Branch | Auto-Deploy |
|-------------|---------|--------|------------|
| Dev | Push | develop | Yes |
| IT | Push | release/* | Yes |
| Prod | Push | main | Approval Required |

### Build Stages

```
1. Checkout (all)
   └─ Clone repository

2. Build (all)
   └─ Maven package

3. Test (all)
   ├─ Unit tests
   └─ Integration tests (IT/Prod only)

4. Analysis (all)
   ├─ SonarQube scan (main branch/release)
   └─ Code coverage

5. Docker (all)
   ├─ Build image
   ├─ Security scan (Trivy)
   └─ Push to registry

6. Deploy (all)
   ├─ Create namespace
   ├─ Apply configs
   ├─ Deploy pods
   └─ Verify rollout

7. Health Check (all)
   ├─ Pod readiness
   ├─ Service endpoints
   └─ Application response

8. Approval (Prod only)
   └─ Manual approval gate
```

### Jenkins Agents

```
Agent Type: Kubernetes Pod
Containers:
  - maven:3.9-eclipse-temurin-17
  - docker:24-dind
  - bitnami/kubectl:latest
  - alpine/helm:latest
  - sonarsource/sonar-scanner-cli:latest (IT/Prod)
  - aquasec/trivy:latest (Prod)

Volumes:
  - docker-sock (hostPath)
```

---

## 3. Docker Configuration

### Dockerfile Strategy

```
Multi-Stage Build:
  Stage 1: Builder
    Base: maven:3.9-eclipse-temurin-17
    Build: Maven clean package
    
  Stage 2: Runtime
    Base: eclipse-temurin:17-jre-alpine
    User: appuser (UID 1001)
    Healthcheck: /actuator/health
    Exposed Port: 8585
```

### Image Specifications

```
Image Registry: your-registry/
Image Name: techartifcat
Tags:
  - latest (always updated)
  - {BUILD_NUMBER} (specific build)
  - {git-commit-hash} (optional)

Image Size: ~250MB (with JRE)
Base OS: Alpine Linux
Java Version: OpenJDK 17
Non-root: Yes
Healthcheck: Enabled
```

---

## 4. Kubernetes Manifests

### Applied Resources per Environment

```
Dev:
  ├─ Namespace
  ├─ ServiceAccount + RBAC Role/RoleBinding
  ├─ NetworkPolicy
  ├─ ConfigMap (app config)
  ├─ Secret (credentials)
  ├─ Deployment (2 replicas)
  ├─ Service (ClusterIP)
  ├─ Service (LoadBalancer)
  ├─ Service (Headless)
  ├─ HorizontalPodAutoscaler
  ├─ PodDisruptionBudget
  ├─ Ingress
  └─ ServiceMonitor (monitoring)

IT:
  └─ Same as Dev + stricter NetworkPolicy

Production:
  ├─ Same as IT
  ├─ ResourceQuota
  ├─ PriorityClass
  ├─ Additional NetworkPolicy (deny-all by default)
  ├─ Enhanced monitoring alerts
  ├─ Additional health checks
  └─ More aggressive auto-scaling
```

### Pod Specifications

```
Security Context:
  runAsNonRoot: true
  runAsUser: 1001
  fsGroup: 1001
  readOnlyRootFilesystem: true
  allowPrivilegeEscalation: false

Probes:
  Liveness: /actuator/health/liveness (30s initial delay)
  Readiness: /actuator/health/readiness (20s initial delay)
  Startup: /actuator/health (30 failure threshold)

Affinity:
  Pod Anti-Affinity: Preferred (Dev/IT), Required (Prod)
  Node Selector: environment label

Tolerations:
  Key: workload
  Value: {dev|it|production}
  Effect: NoSchedule

Resources:
  See environment specifications above

Volumes:
  - tmp (emptyDir)
  - cache (emptyDir)
```

---

## 5. Monitoring & Alerting

### Prometheus Scraping

```
Endpoint: /actuator/prometheus
Port: 8585
Interval: 30s
Timeout: 10s
Path: /actuator/prometheus
```

### Metrics Collected

```
JVM Metrics:
  - jvm_memory_used_bytes
  - jvm_memory_max_bytes
  - jvm_gc_pause_seconds
  - jvm_threads_live

Application Metrics:
  - http_server_requests_seconds
  - techartifcat_business_metrics (custom)

Container Metrics:
  - container_cpu_usage_seconds_total
  - container_memory_usage_bytes
  - container_network_io_bytes

Kubernetes Metrics:
  - kube_pod_status_phase
  - kube_pod_container_status_restarts_total
  - kube_deployment_status_replicas
```

### Alert Rules by Environment

**Development:**
- PodDown: < 1 pod for 2 min
- HighMemory: > 400MB for 5 min
- HighCPU: > 40% for 5 min

**Integration Testing:**
- PodDown: < 2 pods for 2 min
- HighMemory: > 800MB for 5 min
- HighCPU: > 70% for 5 min
- PodRestarting: > 0.1 restarts/15min

**Production (CRITICAL):**
- PodDown: < 3 pods for 1 min
- HighMemory: > 1600MB for 5 min
- HighCPU: > 80% for 5 min
- PodRestarting: > 0.05 restarts/15min
- ReplicasMismatch: spec ≠ available for 2 min
- ServiceDown: no endpoints for 1 min

---

## 6. Security Configuration

### Network Policies

**Dev:**
- Allows: same namespace, labeled pods, specific ports
- Default: Allow all other traffic

**IT:**
- Allows: same namespace, labeled pods, specific ports
- Default: Allow with logging

**Production:**
- Allows: only explicitly defined rules
- Default: Deny all ingress and egress (except DNS)
- Egress: DB, DNS, HTTPS only

### RBAC Configuration

**Service Account:** techartifcat-sa

**Permissions:**
- get/list/watch configmaps
- get/list secrets
- get/list pods

**Scope:** Per namespace

### Secret Management

```
Secrets Stored in Kubernetes:
  - Database URL
  - Database Username
  - Database Password
  - JWT Secret Key

Never in ConfigMap or Code:
  - Passwords
  - API Keys
  - Private Keys
  - Credentials
```

---

## 7. Health Check Configuration

### Liveness Probe
```yaml
HTTP GET: /actuator/health/liveness
Initial Delay: 30-45s (depends on env)
Period: 10s
Timeout: 5s
Failure Threshold: 3
Action: Restart pod
```

### Readiness Probe
```yaml
HTTP GET: /actuator/health/readiness
Initial Delay: 20-30s (depends on env)
Period: 5s
Timeout: 3s
Failure Threshold: 2
Action: Remove from load balancer
```

### Startup Probe
```yaml
HTTP GET: /actuator/health
Initial Delay: 0s
Period: 5s
Timeout: 3s
Failure Threshold: 30 (max 150s wait)
Action: Fail pod startup
```

---

## 8. Service Configuration

### Service Types Deployed

**ClusterIP Service**
- Type: ClusterIP
- Port: 8585
- Access: Internal only
- Annotations: Prometheus scraping enabled

**Headless Service**
- Type: ClusterIP (clusterIP: None)
- Port: 8585
- Use: DNS resolution for all pods

**LoadBalancer Service (AWS)**
- Type: LoadBalancer
- Port 80 → 8585
- Port 443 → 8585 (Prod)
- Cross-zone: Enabled
- Policy: Local

### Ingress Configuration

**Domain:**
- Dev: techartifcat-dev.example.com
- IT: techartifcat-it.example.com
- Prod: techartifcat.example.com, api.techartifcat.example.com

**TLS:**
- Certificate Issuer: Let's Encrypt (staging/prod)
- Auto-renewal: Enabled

**Security:**
- Rate limiting: 10 req/min (Dev), 50 (IT), 100 (Prod)
- ModSecurity: Enabled (Prod only)
- CORS: Enabled (Prod only)
- SSL Redirect: Enabled

---

## 9. Deployment Strategy

### Rolling Update Strategy

```yaml
Strategy: RollingUpdate
MaxSurge: 1 (Dev/IT), 2 (Prod)
MaxUnavailable: 0 (all)

Process:
1. Create new pod with new version
2. Wait for readiness probe to pass
3. Remove old pod
4. Repeat for all replicas
```

### Rollback Procedure

```bash
# View rollout history
kubectl rollout history deployment/techartifcat -n <env>

# Rollback to previous
kubectl rollout undo deployment/techartifcat -n <env>

# Rollback to specific revision
kubectl rollout undo deployment/techartifcat -n <env> --to-revision=2
```

---

## 10. Backup & Disaster Recovery

### Production Backup Schedule

```
Database Backups:
  Frequency: Daily at 2:00 AM UTC
  Retention: 30 days
  Location: AWS S3
  Encryption: AES-256

Configuration Backup:
  Frequency: With every deployment
  Retention: 30 days
  Location: Git repository
  Version Control: Enabled

Testing Schedule:
  Frequency: Monthly
  Procedure: Full restore test
  Duration: 4 hours
```

---

## 11. Quick Reference Commands

### Deployment

```bash
# Deploy to environment
kubectl apply -f k8s/{dev|it|production}/

# Check status
kubectl rollout status deployment/techartifcat -n {env}

# Scale
kubectl scale deployment/techartifcat --replicas=5 -n {env}

# Update image
kubectl set image deployment/techartifcat \
  techartifcat=registry/techartifcat:v2 -n {env}
```

### Debugging

```bash
# Logs
kubectl logs -f deployment/techartifcat -n {env}

# Shell access
kubectl exec -it pod/techartifcat-xxx -n {env} -- /bin/sh

# Describe pod
kubectl describe pod techartifcat-xxx -n {env}

# Check events
kubectl get events -n {env} --sort-by='.lastTimestamp'
```

### Monitoring

```bash
# Metrics
kubectl top pods -n {env}
kubectl top nodes

# Resource usage
kubectl describe node <node-name>

# HPA status
kubectl get hpa -n {env}
```

---

## 12. File Checklist

- [x] Dockerfile - Multi-stage build
- [x] .dockerignore - Exclude files
- [x] Jenkinsfile - Main pipeline
- [x] Jenkinsfile.dev - Dev specific
- [x] Jenkinsfile.it - IT specific
- [x] Jenkinsfile.prod - Production specific
- [x] k8s/dev/* - Dev manifests
- [x] k8s/it/* - IT manifests
- [x] k8s/production/* - Prod manifests
- [x] jenkins/shared-library/ - Reusable functions
- [x] jenkins/JENKINS_CONFIG.yaml - Credentials
- [x] deploy.sh - Helper script
- [x] DEPLOYMENT_GUIDE.md - Comprehensive guide
- [x] QUICKSTART.md - Quick start
- [x] README.md - Main documentation
- [x] ARCHITECTURE.md - This file

---

## 13. Troubleshooting Quick Guide

| Issue | Cause | Solution |
|-------|-------|----------|
| Pod not starting | Image pull error | Check registry credentials, image exists |
| High memory | Memory leak or insufficient limit | Check app logs, increase limit if needed |
| Pod restarts | Liveness probe fail | Check health endpoint, increase delay |
| Service unreachable | No endpoints | Check readiness probe, pod logs |
| Scaling not working | HPA metrics not available | Install metrics-server, check requests |
| Build fails | Maven or Docker error | Check Jenkins logs, run locally |

---

**Document Version**: 1.0
**Last Updated**: 2026-04-04
**Status**: Complete ✅

