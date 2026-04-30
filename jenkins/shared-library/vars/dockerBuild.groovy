// Jenkins Shared Library - Docker Build Helper
// Location: vars/dockerBuild.groovy

def call(Map config) {
    def appName = config.appName ?: 'techartifcat'
    def dockerFile = config.dockerfile ?: 'Dockerfile'
    def registry = config.registry ?: 'docker.io'
    def buildTag = config.buildTag ?: "${BUILD_NUMBER}"
    def dockerImage = "${registry}/${appName}"

    echo "=========================================="
    echo "Docker Build and Push"
    echo "=========================================="
    echo "Image: ${dockerImage}:${buildTag}"

    // Build Docker image
    sh '''
        docker build -t ${dockerImage}:${buildTag} \
          --build-arg BUILD_DATE=$(date -u +"%Y-%m-%dT%H:%M:%SZ") \
          --build-arg VCS_REF=$(git rev-parse --short HEAD) \
          --build-arg VERSION=${buildTag} \
          -f ${dockerFile} .
    '''

    // Tag as latest
    sh "docker tag ${dockerImage}:${buildTag} ${dockerImage}:latest"

    // Login to registry
    sh '''
        echo "${REGISTRY_PASSWORD}" | docker login -u ${REGISTRY_USERNAME} --password-stdin ${registry}
    '''

    // Push to registry
    sh '''
        docker push ${dockerImage}:${buildTag}
        docker push ${dockerImage}:latest
    '''

    // Scan image with Trivy
    sh '''
        trivy image --severity HIGH,CRITICAL ${dockerImage}:${buildTag} || true
    '''

    echo "Docker image pushed successfully"
    echo "Image: ${dockerImage}:${buildTag}"
    echo "Latest: ${dockerImage}:latest"
}

