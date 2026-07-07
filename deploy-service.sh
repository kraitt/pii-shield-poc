#!/bin/bash
set -euo pipefail

# PII sanitization happens centrally in the Grafana Alloy log collector
# (see k8s-monitoring.podLogsViaLoki in helm/pii-shield-service/values.yaml),
# so there is no sidecar to enable and no flags to pass.

helm dependency build ./helm/pii-shield-service
helm upgrade --install pii-shield-service ./helm/pii-shield-service
sleep 2
echo "PII shield service url"
minikube service pii-shield-service --url
echo "Grafana dashboard url (admin/admin)"
minikube service pii-shield-service-grafana --url
