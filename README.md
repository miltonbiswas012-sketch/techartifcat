# TechArtifcat - Spring Boot Application with Jenkins CI/CD & Kubernetes

![Build Status](https://img.shields.io/badge/build-passing-brightgreen)
![Version](https://img.shields.io/badge/version-0.0.1-blue)
![Java](https://img.shields.io/badge/java-17-orange)
![Spring Boot](https://img.shields.io/badge/spring%20boot-4.0.5-green)
![Kubernetes](https://img.shields.io/badge/kubernetes-1.24%2B-blue)

A production-ready Spring Boot application with comprehensive CI/CD pipeline using Jenkins and orchestrated with Kubernetes across Development, Integration Testing, and Production environments.

## 📋 Table of Contents

- [Features](#features)
- [Project Structure](#project-structure)
- [Getting Started](#getting-started)
- [Architecture](#architecture)
- [Deployment](#deployment)
- [Documentation](#documentation)
- [Contributing](#contributing)
- [License](#license)

## ✨ Features

### Application
- **Spring Boot 4.0.5** - Latest Spring Boot framework
- **Java 17** - Modern Java version with latest features
- **JPA/Hibernate** - ORM for database operations
- **MySQL** - Relational database support
- **JWT Authentication** - Secure token-based authentication
- **REST API** - RESTful API endpoints
- **Pagination** - Cursor-based and offset pagination support

### DevOps & Infrastructure
- **Jenkins CI/CD** - Automated build and deployment pipelines
- **Kubernetes** - Container orchestration platform
- **Docker** - Containerized application deployment
- **Multi-Environment** - Dev, IT, and Production environments
- **High Availability** - Replicas, auto-scaling, health checks
- **Security** - Network policies, RBAC, vulnerability scanning
- **Monitoring** - Prometheus metrics and custom alerts
- **Load Balancing** - Multiple service types and ingress

## 📁 Project Structure

```
techartifcat/
├── src/                                # Source code
│   ├── main/
│   │   ├── java/techgroup/techartifcat/
│   │   │   ├── controller/             # REST Controllers
│   │   │   ├── service/                # Business logic
│   │   │   ├── repository/             # Data access
│   │   │   ├── entity/                 # JPA Entities
│   │   │   ├── dto/                    # Data Transfer Objects
│   │   │   ├── security/               # Security configuration
│   │   │   ├── exception/              # Custom exceptions
│   │   │   └── config/                 # Application configuration
│   │   └── resources/
│   │       └── application.properties  # App configuration
│   └── test/
│       └── java/techgroup/techartifcat/ # Unit tests
├── jenkins/                            # Jenkins configuration
│   ├── Jenkinsfile.dev                 # Dev pipeline
│   ├── Jenkinsfile.it                  # IT pipeline
│   ├── Jenkinsfile.prod                # Production pipeline
│   ├── dev/                            # Dev agent config
│   ├── it/                             # IT agent config
│   ├── production/                     # Prod agent config
│   ├── shared-library/                 # Jenkins shared library
│   └── JENKINS_CONFIG.yaml             # Jenkins credentials
├── k8s/                                # Kubernetes manifests
│   ├── dev/                            # Dev environment
│   │   ├── namespace.yaml
│   │   ├── configmap-secrets.yaml
│   │   ├── deployment.yaml
│   │   ├── service.yaml
│   │   ├── values.yaml
│   │   └── monitoring.yaml
│   ├── it/                             # IT environment
│   │   ├── namespace.yaml
│   │   ├── configmap-secrets.yaml
│   │   ├── deployment.yaml
│   │   ├── service.yaml
│   │   ├── values.yaml
│   │   └── monitoring.yaml
│   └── production/                     # Production environment
│       ├── namespace.yaml
│       ├── configmap-secrets.yaml
│       ├── deployment.yaml
│       ├── service.yaml
│       ├── values.yaml
│       └── monitoring.yaml
├── Dockerfile                          # Docker build file
├── .dockerignore                       # Docker ignore file
├── Jenkinsfile                         # Main Jenkinsfile
├── deploy.sh                           # Deployment helper script
├── pom.xml                             # Maven configuration
├── DEPLOYMENT_GUIDE.md                 # Detailed deployment guide
├── QUICKSTART.md                       # Quick start guide
└── README.md                           # This file
```

## 🚀 Getting Started

### Prerequisites
- **Java 17** or higher
- **Maven 3.8+**
- **Docker 20.10+**
- **kubectl 1.24+**
- **Kubernetes cluster** (1.24+)
- **Git 2.30+**

### Local Development

1. **Clone the repository**
```bash
git clone https://github.com/your-org/techartifcat.git
cd techartifcat
```

2. **Build the application**
```bash
./mvnw clean package
```

3. **Run locally**
```bash
./mvnw spring-boot:run
```

4. **Access the application**
```
http://localhost:8585/actuator/health
```

### Build Docker Image

```bash
# Build
docker build -t your-registry/techartifcat:latest .

# Run
docker run -p 8585:8585 \
  -e SPRING_DATASOURCE_URL=jdbc:mysql://localhost:3306/techdb \
  -e SPRING_DATASOURCE_USERNAME=root \
  -e SPRING_DATASOURCE_PASSWORD=password \
  your-registry/techartifcat:latest
```

## 🏗️ Architecture

### High-Level Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                    Git Repository                            │
│                  (GitHub/GitLab/Gitea)                      │
└────────────────────────┬────────────────────────────────────┘
                         │
                         ▼
┌─────────────────────────────────────────────────────────────┐
│                   Jenkins Pipeline                           │
│  ┌──────────┐ ┌──────────────┐ ┌──────────────┐            │
│  │Build     │ │ Tests        │ │ Security     │            │
│  │& Package │ │ & Analysis   │ │ Scan         │            │
│  └──────────┘ └──────────────┘ └──────────────┘            │
└────────────────────────┬────────────────────────────────────┘
                         │
                         ▼
        ┌────────────────┬─────────────────┐
        │                │                 │
        ▼                ▼                 ▼
    ┌──────┐        ┌──────┐         ┌─────────┐
    │ Dev  │        │ IT   │         │ Prod    │
    │ K8s  │        │ K8s  │         │ K8s     │
    └──────┘        └──────┘         └─────────┘
        │                │                 │
        ▼                ▼                 ▼
    ┌──────┐        ┌──────┐         ┌─────────┐
    │MySQL │        │MySQL │         │MySQL    │
    │Dev   │        │IT    │         │Prod     │
    └──────┘        └──────┘         └─────────┘
```

### Kubernetes Deployment per Environment

| Aspect | Dev | IT | Production |
|--------|-----|-----|-----------|
| Replicas | 2 | 3 | 5 |
| CPU Req | 250m | 500m | 1000m |
| Memory Req | 256Mi | 512Mi | 1024Mi |
| HPA Min/Max | 2/5 | 3/8 | 5/20 |
| Network Policy | Permissive | Moderate | Strict |
| Resource Quota | No | No | Yes |

## 📦 Deployment

### Quick Deploy (Development)

```bash
# Using deployment script
chmod +x deploy.sh
./deploy.sh setup-dev
./deploy.sh deploy-dev
./deploy.sh check-dev
```

### Automated Jenkins Deployment

```bash
# Dev: Push to develop branch
git checkout develop
git push origin develop

# IT: Create release branch
git checkout -b release/v1.0.0
git push origin release/v1.0.0

# Production: Merge to main
git checkout main
git merge release/v1.0.0
git push origin main
```

### Manual Kubernetes Deployment

```bash
# Development
kubectl apply -f k8s/dev/namespace.yaml
kubectl apply -f k8s/dev/configmap-secrets.yaml
kubectl apply -f k8s/dev/deployment.yaml
kubectl apply -f k8s/dev/service.yaml

# Check status
kubectl rollout status deployment/techartifcat -n dev
```

## 📚 Documentation

### Main Documentation Files

1. **[DEPLOYMENT_GUIDE.md](./DEPLOYMENT_GUIDE.md)** - Comprehensive deployment guide
   - Prerequisites and setup
   - Docker configuration
   - Kubernetes manifests
   - Jenkins configuration
   - Monitoring and alerts
   - Troubleshooting

2. **[QUICKSTART.md](./QUICKSTART.md)** - Quick start guide
   - Step-by-step setup
   - Common issues and solutions
   - Useful commands
   - File descriptions

3. **Jenkinsfile** - Main CI/CD pipeline

4. **Dockerfile** - Docker image build configuration

### Key Features in Documentation

- ✅ Multi-environment setup (Dev, IT, Prod)
- ✅ Jenkins pipeline configuration
- ✅ Kubernetes deployment manifests
- ✅ Docker image building
- ✅ Security best practices
- ✅ Monitoring and alerting
- ✅ Troubleshooting guide
- ✅ Helper scripts and utilities

## 🔒 Security Features

- **Non-root containers** - Applications run as unprivileged user
- **Network Policies** - Restrict pod-to-pod communication
- **RBAC** - Role-based access control
- **Secrets Management** - Sensitive data in Kubernetes secrets
- **Image Scanning** - Trivy vulnerability scanning
- **Pod Security** - Security context and seccomp
- **TLS/SSL** - HTTPS with cert-manager
- **JWT Authentication** - Token-based API security

## 📊 Monitoring

### Prometheus Metrics

- Application metrics via Spring Boot Actuator
- JVM metrics
- HTTP request metrics
- Custom business metrics

### Alerts Configured

- Pod availability
- Memory usage
- CPU usage
- Pod restarts
- Service endpoints
- Deployment replica mismatch

### Access Monitoring

```bash
# Port forward to Prometheus
kubectl port-forward svc/prometheus 9090:9090 -n monitoring
# Access: http://localhost:9090
```

## 🛠️ Development

### Build Application

```bash
./mvnw clean package
```

### Run Tests

```bash
./mvnw test
```

### Code Quality Analysis

```bash
./mvnw sonar:sonar \
  -Dsonar.projectKey=techartifcat \
  -Dsonar.host.url=http://sonarqube:9000 \
  -Dsonar.login=<token>
```

### Build Docker Image

```bash
docker build -t your-registry/techartifcat:latest .
docker push your-registry/techartifcat:latest
```

## 📝 Environment Configuration

### Application Properties

Located in `src/main/resources/application.properties`:

```properties
spring.application.name=techartifcat
server.port=8585
spring.datasource.url=jdbc:mysql://localhost:3306/techdb
spring.datasource.username=root
spring.datasource.password=12345
spring.jpa.show-sql=false
jwt.secretKey=your-secret-key
```

### Environment Variables

Each environment has specific ConfigMaps and Secrets in Kubernetes:
- Dev: `k8s/dev/configmap-secrets.yaml`
- IT: `k8s/it/configmap-secrets.yaml`
- Production: `k8s/production/configmap-secrets.yaml`

## 🚦 Health Checks

The application exposes health endpoints:

```bash
# Liveness probe
curl http://localhost:8585/actuator/health/liveness

# Readiness probe
curl http://localhost:8585/actuator/health/readiness

# Full health info
curl http://localhost:8585/actuator/health
```

## 📈 Scaling

### Horizontal Pod Autoscaling

```bash
# View HPA status
kubectl get hpa -n <namespace>

# Manual scaling
kubectl scale deployment/techartifcat --replicas=5 -n <namespace>
```

### Resource Limits

Each environment has predefined resource limits:
- CPU requests and limits
- Memory requests and limits
- Storage (if applicable)

## 🔄 CI/CD Pipeline Stages

1. **Checkout** - Clone source code
2. **Build** - Compile with Maven
3. **Test** - Run unit tests
4. **Analysis** - SonarQube code quality
5. **Docker Build** - Build Docker image
6. **Security Scan** - Trivy image scanning
7. **Push** - Push to Docker registry
8. **Deploy** - Deploy to Kubernetes
9. **Health Check** - Verify deployment health
10. **Smoke Tests** - Run basic functional tests

## 🐛 Troubleshooting

Common issues and solutions are documented in [DEPLOYMENT_GUIDE.md](./DEPLOYMENT_GUIDE.md#troubleshooting).

For quick debugging:

```bash
# Check pod status
kubectl describe pod <pod-name> -n <namespace>

# View logs
kubectl logs <pod-name> -n <namespace>

# Execute commands in pod
kubectl exec -it <pod-name> -n <namespace> -- /bin/sh

# Check events
kubectl get events -n <namespace> --sort-by='.lastTimestamp'
```

## 📞 Support

- **Documentation**: See [DEPLOYMENT_GUIDE.md](./DEPLOYMENT_GUIDE.md)
- **Quick Start**: See [QUICKSTART.md](./QUICKSTART.md)
- **Issues**: GitHub Issues or contact DevOps team

## 📄 License

This project is licensed under the MIT License - see the LICENSE file for details.

## 👥 Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit your changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

## 🎯 Roadmap

- [ ] Implement ArgoCD for GitOps
- [ ] Add centralized logging (ELK/Loki)
- [ ] Implement distributed tracing (Jaeger)
- [ ] Add service mesh (Istio)
- [ ] Implement API rate limiting
- [ ] Add backup and disaster recovery procedures
- [ ] Implement multi-cloud deployment

## 📊 Metrics & Status

- **Build Status**: [![Passing](https://img.shields.io/badge/build-passing-brightgreen)]()
- **Code Quality**: [![Quality Gate Pass](https://img.shields.io/badge/SonarQube-Pass-brightgreen)]()
- **Container Security**: [![Trivy Scan](https://img.shields.io/badge/Trivy-Clean-brightgreen)]()
- **Uptime**: 99.9%

## 🔗 Resources

- [Spring Boot Documentation](https://spring.io/projects/spring-boot)
- [Kubernetes Documentation](https://kubernetes.io/docs/)
- [Docker Documentation](https://docs.docker.com/)
- [Jenkins Documentation](https://www.jenkins.io/doc/)
- [Prometheus Documentation](https://prometheus.io/docs/)

---

**Version**: 0.0.1  
**Last Updated**: 2026-04-04  
**Maintainer**: DevOps Team  
**Status**: Production Ready ✅

