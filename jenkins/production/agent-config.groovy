# Jenkins Configuration for Production Environment
# This file contains environment-specific Jenkins agent and job configuration with enhanced security

agent {
    kubernetes {
        yaml '''
            apiVersion: v1
            kind: Pod
            spec:
              serviceAccountName: jenkins
              securityContext:
                runAsNonRoot: true
                runAsUser: 1000
              containers:
              - name: maven
                image: maven:3.9-eclipse-temurin-17
                command:
                - sleep
                args:
                - 99999
                volumeMounts:
                - name: docker-sock
                  mountPath: /var/run/docker.sock
                securityContext:
                  allowPrivilegeEscalation: false
                  readOnlyRootFilesystem: true
              - name: docker
                image: docker:24-dind
                securityContext:
                  privileged: true
                volumeMounts:
                - name: docker-sock
                  mountPath: /var/run/docker.sock
              - name: kubectl
                image: bitnami/kubectl:latest
                command:
                - sleep
                args:
                - 99999
                securityContext:
                  allowPrivilegeEscalation: false
              - name: helm
                image: alpine/helm:latest
                command:
                - sleep
                args:
                - 99999
                securityContext:
                  allowPrivilegeEscalation: false
              - name: sonar-scanner
                image: sonarsource/sonar-scanner-cli:latest
                command:
                - sleep
                args:
                - 99999
                securityContext:
                  allowPrivilegeEscalation: false
              - name: trivy
                image: aquasec/trivy:latest
                command:
                - sleep
                args:
                - 99999
              volumes:
              - name: docker-sock
                hostPath:
                  path: /var/run/docker.sock
        '''
    }
}

environment {
    // Production specific environment variables
    ENVIRONMENT_NAME = 'production'
    NAMESPACE = 'production'
    CLUSTER_NAME = 'prod-cluster'
    DOCKER_REGISTRY = 'docker.io'
    IMAGE_PULL_POLICY = 'IfNotPresent'
    REPLICAS = '5'
    CPU_REQUEST = '1000m'
    CPU_LIMIT = '2000m'
    MEMORY_REQUEST = '1024Mi'
    MEMORY_LIMIT = '2048Mi'
    LOG_LEVEL = 'WARN'
    SONARQUBE_ENABLED = 'true'
    TRIVY_SCAN_ENABLED = 'true'
    APPROVAL_REQUIRED = 'true'
}

options {
    // Production specific options
    buildDiscarder(logRotator(numToKeepStr: '30', artifactNumToKeepStr: '20'))
    timeout(time: 120, unit: 'MINUTES')
    timestamps()
    disableConcurrentBuilds()
}

post {
    always {
        // Production specific cleanup
        sh '''
            echo "Cleanup Production environment artifacts..."
            docker system prune -f --volumes
            kubectl get deployments -n production
        '''
    }
    failure {
        // Production specific failure notifications
        mail to: 'devops-team@example.com;prod-support@example.com',
             subject: "CRITICAL: Jenkins Build FAILED in PRODUCTION: ${JOB_NAME} - ${BUILD_NUMBER}",
             body: "Critical build failure in production. Immediate action required! Check console output at ${BUILD_URL}console",
             mimeType: 'text/html'
    }
    success {
        // Production specific success notifications
        mail to: 'devops-team@example.com;prod-support@example.com',
             subject: "Jenkins Build SUCCESS in PRODUCTION: ${JOB_NAME} - ${BUILD_NUMBER}",
             body: "Build successfully deployed to production. Check details at ${BUILD_URL}"
    }
}

