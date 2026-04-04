# Jenkins Configuration for Integration Testing Environment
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
              - name: sonar-scanner
                image: sonarsource/sonar-scanner-cli:latest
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
    // Integration Testing specific environment variables
    ENVIRONMENT_NAME = 'it'
    NAMESPACE = 'it'
    CLUSTER_NAME = 'it-cluster'
    DOCKER_REGISTRY = 'docker.io'
    IMAGE_PULL_POLICY = 'Always'
    REPLICAS = '3'
    CPU_REQUEST = '500m'
    CPU_LIMIT = '1000m'
    MEMORY_REQUEST = '512Mi'
    MEMORY_LIMIT = '1024Mi'
    LOG_LEVEL = 'INFO'
    SONARQUBE_ENABLED = 'true'
}

options {
    // Integration Testing specific options
    buildDiscarder(logRotator(numToKeepStr: '20', artifactNumToKeepStr: '10'))
    timeout(time: 60, unit: 'MINUTES')
    timestamps()
    disableConcurrentBuilds()
}

post {
    always {
        // Integration Testing specific cleanup
        sh '''
            echo "Cleanup IT environment artifacts..."
            docker system prune -f --volumes
            kubectl get pods -n it | grep -v NAME | grep -v Completed
        '''
    }
    failure {
        // Integration Testing specific failure notifications
        mail to: 'qa-team@example.com',
             subject: "Jenkins Build FAILED: ${JOB_NAME} - ${BUILD_NUMBER}",
             body: "Build failed in IT environment. Check console output at ${BUILD_URL}console"
    }
}

