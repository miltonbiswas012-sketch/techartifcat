# Jenkins Configuration for Development Environment
# This file contains environment-specific Jenkins agent and job configuration

agent {
    kubernetes {
        yaml '''
            apiVersion: v1
            kind: Pod
            spec:
              serviceAccountName: jenkins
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
              - name: helm
                image: alpine/helm:latest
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
    // Development specific environment variables
    ENVIRONMENT_NAME = 'dev'
    NAMESPACE = 'dev'
    CLUSTER_NAME = 'dev-cluster'
    DOCKER_REGISTRY = 'docker.io'
    IMAGE_PULL_POLICY = 'Always'
    REPLICAS = '2'
    CPU_REQUEST = '250m'
    CPU_LIMIT = '500m'
    MEMORY_REQUEST = '256Mi'
    MEMORY_LIMIT = '512Mi'
    LOG_LEVEL = 'DEBUG'
}

options {
    // Development specific options
    buildDiscarder(logRotator(numToKeepStr: '15', artifactNumToKeepStr: '5'))
    timeout(time: 45, unit: 'MINUTES')
    timestamps()
    disableConcurrentBuilds()
}

post {
    always {
        // Development specific cleanup
        sh '''
            echo "Cleanup Dev environment artifacts..."
            docker system prune -f --volumes
        '''
    }
    failure {
        // Development specific failure notifications
        mail to: 'dev-team@example.com',
             subject: "Jenkins Build FAILED: ${JOB_NAME} - ${BUILD_NUMBER}",
             body: "Build failed. Check console output at ${BUILD_URL}console"
    }
}

