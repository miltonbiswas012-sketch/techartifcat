# Quick Start Setup Guide

## Prerequisites Checklist
- [ ] Kubernetes cluster (1.24+) with 3+ nodes
- [ ] kubectl configured and working
- [ ] Docker registry (Docker Hub, ECR, or private registry)
- [ ] Jenkins server (2.350+) running
- [ ] Git repository access

## Step-by-Step Setup

### 1. Clone Repository and Navigate
```bash
git clone https://github.com/your-org/techartifcat.git
cd techartifcat
```

### 2. Build Docker Image
```bash
# Build the Docker image locally
docker build -t your-registry/techartifcat:latest .

# Push to registry
docker push your-registry/techartifcat:latest
```

### 3. Setup Kubernetes Namespaces

```bash
# Create namespaces
kubectl create namespace dev
kubectl create namespace it
kubectl create namespace production

# Verify
kubectl get namespaces
```

### 4. Create Secrets for Database and JWT

For each environment, update the secrets with your actual values:

```bash
# Dev Environment
kubectl apply -f k8s/dev/configmap-secrets.yaml -n dev

# IT Environment
kubectl apply -f k8s/it/configmap-secrets.yaml -n it

# Production Environment
kubectl apply -f k8s/production/configmap-secrets.yaml -n production
```

**IMPORTANT**: Edit the YAML files first and replace:
- Database URL and credentials
- JWT secret key

### 5. Deploy to Development

```bash
# Create RBAC and namespace configuration
kubectl apply -f k8s/dev/namespace.yaml

# Deploy application
kubectl apply -f k8s/dev/deployment.yaml
kubectl apply -f k8s/dev/service.yaml

# Verify deployment
kubectl rollout status deployment/techartifcat -n dev
kubectl get pods -n dev -l app=techartifcat
```

### 6. Configure Jenkins

#### 6.1 Install Required Plugins
1. Go to Jenkins: `Manage Jenkins` > `Manage Plugins`
2. Install these plugins:
   - Kubernetes
   - Docker Pipeline
   - Pipeline
   - Git
   - SonarQube Scanner

#### 6.2 Add Credentials
1. Go to `Manage Jenkins` > `Manage Credentials` > `System`
2. Add credentials as per `jenkins/JENKINS_CONFIG.yaml`

#### 6.3 Create Pipeline Jobs
1. New Job > Pipeline > `Jenkinsfile.dev`
2. New Job > Pipeline > `Jenkinsfile.it`
3. New Job > Pipeline > `Jenkinsfile.prod`

### 7. Deploy Using Helper Script

```bash
# Make script executable
chmod +x deploy.sh

# Setup dev environment
./deploy.sh setup-dev
./deploy.sh deploy-dev

# Check deployment
./deploy.sh check-dev

# View logs
./deploy.sh logs-dev
```

### 8. Verify All Three Environments

```bash
# Dev
kubectl get pods -n dev -l app=techartifcat
kubectl get svc -n dev

# IT
kubectl get pods -n it -l app=techartifcat
kubectl get svc -n it

# Production
kubectl get pods -n production -l app=techartifcat
kubectl get svc -n production
```

### 9. Test Application

```bash
# Port forward to test locally
kubectl port-forward svc/techartifcat 8585:8585 -n dev

# In another terminal
curl http://localhost:8585/actuator/health

# Expected response:
# {"status":"UP",...}
```

### 10. Setup Monitoring (Optional)

```bash
# Apply monitoring configuration
kubectl apply -f k8s/dev/monitoring.yaml
kubectl apply -f k8s/it/monitoring.yaml
kubectl apply -f k8s/production/monitoring.yaml
```

## Common Issues and Solutions

### Issue: Image Pull Error
```bash
# Create image pull secret
kubectl create secret docker-registry regcred \
  --docker-server=docker.io \
  --docker-username=<username> \
  --docker-password=<password> \
  -n dev
```

### Issue: Pod Not Starting
```bash
# Check pod events
kubectl describe pod <pod-name> -n dev

# Check logs
kubectl logs <pod-name> -n dev

# Check resource availability
kubectl describe nodes
```

### Issue: Service Not Accessible
```bash
# Check if service exists
kubectl get svc -n dev

# Check endpoints
kubectl get endpoints -n dev

# Test connectivity
kubectl run -it --rm test --image=busybox --restart=Never -- wget -O- http://techartifcat:8585/actuator/health -n dev
```

## Next Steps

1. **Configure Jenkins Pipeline**: Set up automated deployments
2. **Setup Monitoring**: Install Prometheus and Grafana
3. **Configure Logging**: Setup ELK or Loki stack
4. **Setup CD Triggers**: Configure webhook triggers for auto-deployment
5. **Configure Alerts**: Set up Slack/PagerDuty notifications

## Useful Commands

```bash
# Check cluster info
kubectl cluster-info

# Check node status
kubectl get nodes

# Check all resources
kubectl get all -n dev
kubectl get all -n it
kubectl get all -n production

# Watch deployment
kubectl rollout status deployment/techartifcat -n dev -w

# Scale deployment
kubectl scale deployment/techartifcat --replicas=3 -n dev

# Restart deployment
kubectl rollout restart deployment/techartifcat -n dev

# Get service IP/endpoint
kubectl get svc -n dev -o wide

# Check resource usage
kubectl top nodes
kubectl top pods -n dev
```

## File Descriptions

| File | Purpose |
|------|---------|
| `Dockerfile` | Multi-stage Docker build configuration |
| `.dockerignore` | Excludes files from Docker build |
| `Jenkinsfile` | Main Jenkins pipeline |
| `Jenkinsfile.dev` | Dev environment specific pipeline |
| `Jenkinsfile.it` | IT environment specific pipeline |
| `Jenkinsfile.prod` | Production environment specific pipeline |
| `deploy.sh` | Bash helper script for deployments |
| `k8s/*/namespace.yaml` | Kubernetes namespace and RBAC config |
| `k8s/*/configmap-secrets.yaml` | Application configuration and secrets |
| `k8s/*/deployment.yaml` | Kubernetes deployment manifest |
| `k8s/*/service.yaml` | Kubernetes service manifest |
| `k8s/*/values.yaml` | Helm values for each environment |
| `k8s/*/monitoring.yaml` | Prometheus monitoring config |
| `DEPLOYMENT_GUIDE.md` | Comprehensive deployment guide |
| `QUICKSTART.md` | This file |

## Support

For issues or questions, refer to:
- `DEPLOYMENT_GUIDE.md` - Detailed documentation
- Jenkins console logs
- Kubernetes event logs: `kubectl describe pod <pod-name> -n <namespace>`
- Application logs: `kubectl logs <pod-name> -n <namespace>`

---

**Document Version**: 1.0
**Last Updated**: 2026-04-04

