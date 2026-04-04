pipeline {
    agent any

    options {
        buildDiscarder(logRotator(numToKeepStr: '10'))
        timeout(time: 1, unit: 'HOURS')
    }

    parameters {
        choice(name: 'ENVIRONMENT', choices: ['dev', 'it', 'production'], description: 'Deployment Environment')
        booleanParam(name: 'DEPLOY', defaultValue: false, description: 'Deploy to Kubernetes')
    }

    environment {
        REGISTRY = credentials('docker-registry-url')
        REGISTRY_CREDENTIALS = credentials('docker-registry-credentials')
        KUBECONFIG = credentials("kubeconfig-${params.ENVIRONMENT}")
        APP_NAME = 'techartifcat'
        IMAGE_TAG = "${BUILD_NUMBER}"
        DOCKER_IMAGE = "${REGISTRY}/${APP_NAME}:${IMAGE_TAG}"
        NAMESPACE = "${params.ENVIRONMENT}"
    }

    stages {
        stage('Checkout') {
            steps {
                echo '============ Checkout Source Code ============'
                checkout scm
            }
        }

        stage('Build') {
            steps {
                echo '============ Building Application ============'
                sh 'chmod +x mvnw'
                sh './mvnw clean package -DskipTests'
            }
        }

        stage('Test') {
            steps {
                echo '============ Running Unit Tests ============'
                sh './mvnw test'
            }
        }

        stage('SonarQube Analysis') {
            when {
                branch 'main'
            }
            steps {
                echo '============ Running SonarQube Analysis ============'
                sh '''
                    ./mvnw sonar:sonar \
                      -Dsonar.projectKey=${APP_NAME} \
                      -Dsonar.sources=src/main/java \
                      -Dsonar.java.binaries=target/classes \
                      -Dsonar.host.url=${SONARQUBE_URL} \
                      -Dsonar.login=${SONARQUBE_TOKEN}
                '''
            }
        }

        stage('Build Docker Image') {
            steps {
                echo '============ Building Docker Image ============'
                sh '''
                    docker build -t ${DOCKER_IMAGE} \
                      --build-arg BUILD_DATE=$(date -u +"%Y-%m-%dT%H:%M:%SZ") \
                      --build-arg VCS_REF=$(git rev-parse --short HEAD) \
                      --build-arg VERSION=${IMAGE_TAG} \
                      -f Dockerfile .
                '''
            }
        }

        stage('Push to Registry') {
            steps {
                echo '============ Pushing Docker Image to Registry ============'
                sh '''
                    echo ${REGISTRY_CREDENTIALS_PSW} | docker login -u ${REGISTRY_CREDENTIALS_USR} --password-stdin ${REGISTRY}
                    docker push ${DOCKER_IMAGE}
                    docker tag ${DOCKER_IMAGE} ${REGISTRY}/${APP_NAME}:latest
                    docker push ${REGISTRY}/${APP_NAME}:latest
                '''
            }
        }

        stage('Deploy to Kubernetes') {
            when {
                expression { params.DEPLOY == true }
            }
            steps {
                echo '============ Deploying to Kubernetes (${NAMESPACE}) ============'
                sh '''
                    kubectl config use-context ${NAMESPACE}
                    kubectl create namespace ${NAMESPACE} --dry-run=client -o yaml | kubectl apply -f -

                    # Update the image tag in deployment
                    kubectl set image deployment/${APP_NAME} \
                      ${APP_NAME}=${DOCKER_IMAGE} \
                      -n ${NAMESPACE} || \
                    kubectl apply -f k8s/${NAMESPACE}/deployment.yaml

                    kubectl rollout status deployment/${APP_NAME} -n ${NAMESPACE} --timeout=5m
                '''
            }
        }

        stage('Health Check') {
            when {
                expression { params.DEPLOY == true }
            }
            steps {
                echo '============ Running Health Checks ============'
                sh '''
                    kubectl get pods -n ${NAMESPACE} -l app=${APP_NAME}
                    kubectl get svc -n ${NAMESPACE}

                    # Wait for service to be ready
                    SERVICE_IP=$(kubectl get svc ${APP_NAME} -n ${NAMESPACE} -o jsonpath='{.status.loadBalancer.ingress[0].ip}')
                    echo "Service IP: $SERVICE_IP"

                    # Health check
                    for i in {1..30}; do
                        if curl -f http://localhost:8585/actuator/health || curl -f http://${SERVICE_IP}:8585/actuator/health; then
                            echo "Health check passed"
                            exit 0
                        fi
                        echo "Attempt $i/30: Waiting for application to be ready..."
                        sleep 10
                    done
                    exit 1
                '''
            }
        }
    }

    post {
        always {
            echo '============ Cleaning up ============'
            sh 'docker logout ${REGISTRY} || true'
            cleanWs()
        }
        success {
            echo '============ Build and Deployment Successful ============'
            // Add notification logic (email, Slack, etc.)
        }
        failure {
            echo '============ Build or Deployment Failed ============'
            // Add notification logic (email, Slack, etc.)
        }
    }
}

