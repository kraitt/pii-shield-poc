#!/bin/bash
set -euo pipefail

HELM_ARGS=()

usage() {
    echo "Usage: $0 [--pii-shield]"
    echo ""
    echo "  --pii-shield   Enable the PII Shield log-sanitization sidecar"
    echo "                 (overrides piiShield.enabled in values.yaml)"
    exit 1
}

while [[ $# -gt 0 ]]; do
    case "$1" in
        --pii-shield)
            HELM_ARGS+=(--set piiShield.enabled=true)
            shift
            ;;
        --help|-h)
            usage
            ;;
        *)
            echo "Unknown argument: $1"
            usage
            ;;
    esac
done

helm dependency build ./helm/pii-shield-service
helm upgrade --install pii-shield-service ./helm/pii-shield-service ${HELM_ARGS[@]+"${HELM_ARGS[@]}"}
sleep 2
echo "PII shield service url"
minikube service pii-shield-service --url
echo "Grafana dashboard url (admin/admin)"
minikube service pii-shield-service-grafana --url
