#!/bin/bash
# Deployment Helper Script for TechArtifcat
# This script helps with common deployment operations

set -e

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Functions
print_usage() {
    cat << EOF
Usage: ./deploy.sh [COMMAND] [OPTIONS]

Commands:
    setup-dev               Setup development environment
    setup-it                Setup IT environment
    setup-prod              Setup production environment
    deploy-dev              Deploy to development
    deploy-it               Deploy to IT
    deploy-prod             Deploy to production
    check-dev               Check development deployment
    check-it                Check IT deployment
    check-prod              Check production deployment
    scale-dev [REPLICAS]    Scale dev deployment
    scale-it [REPLICAS]     Scale IT deployment
    scale-prod [REPLICAS]   Scale prod deployment
    logs-dev [POD]          View dev logs
    logs-it [POD]           View IT logs
    logs-prod [POD]         View prod logs
    delete-dev              Delete dev deployment
    delete-it               Delete IT deployment
    delete-prod             Delete prod deployment
    help                    Show this help message

Options:
    --namespace             Specify namespace (overrides default)
    --dry-run               Show what would happen without making changes

Examples:
    ./deploy.sh setup-dev
    ./deploy.sh deploy-prod
    ./deploy.sh check-dev
    ./deploy.sh logs-dev techartifcat-xyz123
    ./deploy.sh scale-prod 10

EOF
}

# Helper functions
info() {
    echo -e "${GREEN}[INFO]${NC} $1"
}

error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

warning() {
    echo -e "${YELLOW}[WARNING]${NC} $1"
}

# Setup functions
setup_namespace() {
    local ns=$1
    info "Setting up namespace: $ns"
    kubectl create namespace $ns --dry-run=client -o yaml | kubectl apply -f -
    kubectl apply -f k8s/$ns/namespace.yaml
    info "Namespace setup complete for: $ns"
}

deploy_to_env() {
    local env=$1
    info "Deploying to environment: $env"

    # Create namespace
    kubectl create namespace $env --dry-run=client -o yaml | kubectl apply -f - || true

    # Apply configurations
    kubectl apply -f k8s/$env/namespace.yaml
    kubectl apply -f k8s/$env/configmap-secrets.yaml
    kubectl apply -f k8s/$env/deployment.yaml
    kubectl apply -f k8s/$env/service.yaml

    # Wait for rollout
    kubectl rollout status deployment/techartifcat -n $env --timeout=10m

    info "Deployment complete for: $env"
}

check_deployment() {
    local env=$1
    info "Checking deployment status for: $env"

    echo ""
    echo "=== Pods ==="
    kubectl get pods -n $env -l app=techartifcat

    echo ""
    echo "=== Services ==="
    kubectl get svc -n $env

    echo ""
    echo "=== Deployment Status ==="
    kubectl describe deployment techartifcat -n $env

    echo ""
    echo "=== Resource Usage ==="
    kubectl top pods -n $env || warning "Metrics not available"
}

scale_deployment() {
    local env=$1
    local replicas=$2

    if [ -z "$replicas" ]; then
        error "Please specify number of replicas"
        exit 1
    fi

    info "Scaling deployment in $env to $replicas replicas"
    kubectl scale deployment/techartifcat --replicas=$replicas -n $env
    kubectl rollout status deployment/techartifcat -n $env --timeout=5m
    info "Scaling complete"
}

view_logs() {
    local env=$1
    local pod=$2

    if [ -z "$pod" ]; then
        # Get first pod if not specified
        pod=$(kubectl get pods -n $env -l app=techartifcat -o jsonpath='{.items[0].metadata.name}' 2>/dev/null)
    fi

    if [ -z "$pod" ]; then
        error "No pods found in $env"
        exit 1
    fi

    info "Viewing logs for pod: $pod"
    kubectl logs -f $pod -n $env
}

delete_deployment() {
    local env=$1

    warning "About to delete deployment in: $env"
    read -p "Are you sure? (yes/no): " confirm

    if [ "$confirm" != "yes" ]; then
        info "Cancelled"
        exit 0
    fi

    info "Deleting deployment in: $env"
    kubectl delete deployment techartifcat -n $env || true
    kubectl delete svc --all -n $env || true
    info "Deletion complete"
}

# Main script
main() {
    local command=$1
    local option=$2

    case $command in
        setup-dev)
            setup_namespace "dev"
            ;;
        setup-it)
            setup_namespace "it"
            ;;
        setup-prod)
            setup_namespace "production"
            ;;
        deploy-dev)
            deploy_to_env "dev"
            ;;
        deploy-it)
            deploy_to_env "it"
            ;;
        deploy-prod)
            deploy_to_env "production"
            ;;
        check-dev)
            check_deployment "dev"
            ;;
        check-it)
            check_deployment "it"
            ;;
        check-prod)
            check_deployment "production"
            ;;
        scale-dev)
            scale_deployment "dev" "$option"
            ;;
        scale-it)
            scale_deployment "it" "$option"
            ;;
        scale-prod)
            scale_deployment "production" "$option"
            ;;
        logs-dev)
            view_logs "dev" "$option"
            ;;
        logs-it)
            view_logs "it" "$option"
            ;;
        logs-prod)
            view_logs "production" "$option"
            ;;
        delete-dev)
            delete_deployment "dev"
            ;;
        delete-it)
            delete_deployment "it"
            ;;
        delete-prod)
            delete_deployment "production"
            ;;
        help|--help|-h)
            print_usage
            ;;
        *)
            error "Unknown command: $command"
            print_usage
            exit 1
            ;;
    esac
}

# Run main function
if [ $# -eq 0 ]; then
    print_usage
    exit 0
fi

main "$@"

