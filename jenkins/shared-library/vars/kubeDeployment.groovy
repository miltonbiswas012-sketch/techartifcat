// Jenkins Shared Library - Kubernetes Deployment Helper
// Location: vars/kubeDeployment.groovy

def call(Map config) {
    def environment = config.environment ?: 'dev'
    def namespace = config.namespace ?: 'dev'
    def appName = config.appName ?: 'techartifcat'
    def imageTag = config.imageTag ?: 'latest'
    def dockerImage = "${config.registry}/${appName}:${imageTag}"

    echo "=========================================="
    echo "Kubernetes Deployment: ${environment}"
    echo "=========================================="

    // Setup kubeconfig
    sh '''
        mkdir -p ~/.kube
        echo "${KUBECONFIG_CONTENT}" | base64 -d > ~/.kube/config
        chmod 600 ~/.kube/config
    '''

    // Create namespace if not exists
    sh "kubectl create namespace ${namespace} --dry-run=client -o yaml | kubectl apply -f -"

    // Apply ConfigMaps and Secrets
    sh "kubectl apply -f k8s/${environment}/configmap-secrets.yaml"

    // Update deployment
    sh '''
        kubectl set image deployment/${appName} \
          ${appName}=${dockerImage} \
          -n ${namespace} || \
        kubectl apply -f k8s/${environment}/deployment.yaml
    '''

    // Wait for rollout
    sh "kubectl rollout status deployment/${appName} -n ${namespace} --timeout=10m"

    // Health check
    sh '''
        for i in {1..30}; do
            if kubectl exec -n ${namespace} deployment/${appName} -- curl -f http://localhost:8585/actuator/health; then
                echo "Health check passed"
                exit 0
            fi
            echo "Attempt $i/30: Waiting for application to be ready..."
            sleep 10
        done
        exit 1
    '''

    // Get service endpoints
    sh '''
        echo "Service Endpoints:"
        kubectl get svc -n ${namespace}
        echo "Pod Status:"
        kubectl get pods -n ${namespace} -l app=${appName}
    '''
}

