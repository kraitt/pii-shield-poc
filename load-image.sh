#!/bin/bash
eval $(minikube -p minikube docker-env -u)
docker save -o /tmp/pii-shield-service.tar pii-shield-service:latest
eval $(minikube -p minikube docker-env)
docker load -i /tmp/pii-shield-service.tar