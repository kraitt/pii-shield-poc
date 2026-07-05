# PII Shield POC

A proof of concept demonstrating log sanitization for services that handle
personally identifiable information (PII). A Spring Boot REST service manages
PII records (card numbers, account numbers, sort codes, policy numbers) and an
observability stack built on Grafana Alloy, Loki, Prometheus, and Grafana
collects its logs and metrics. An optional [PII Shield](https://pii-shield.com/)
sidecar redacts sensitive values from the logs before they ever leave the pod.

## Quickstart

Bare necessities: Docker, minikube, kubectl, Helm, and JDK 25 with Maven.

```bash
# 1. Start a cluster
minikube start

# 2. Build the service and its container image, and load it into minikube
cd pii-shield-service && mvn package && cd ..
./build-image.sh
./load-image.sh

# 3. Deploy the service plus the full observability stack
./deploy-service.sh                # without the PII Shield sidecar
./deploy-service.sh --pii-shield   # with the PII Shield sidecar

# 4. Generate some traffic (use host/port from the service URL printed above)
./create-pii.sh --host <minikube-ip> --port <node-port>

# 5. Open Grafana (URL printed by deploy-service.sh, login admin/admin)
#    and query the logs in Explore with:
#    {service_name="pii-shield-service"}
```

To tear everything down: `./delete-service.sh` (removes the Helm release) and
`minikube delete` (removes the cluster).

## What is in this repository

| Path                 | Description                                                            |
|----------------------|------------------------------------------------------------------------|
| `pii-shield-service/`| Spring Boot 4 (Java 25) REST service managing PII records in memory    |
| `helm/pii-shield-service/` | Helm chart deploying the service and the observability stack     |
| `Dockerfile`         | Container image for the service (Temurin 25 + executable jar)          |
| `*.sh`               | Helper scripts for building, deploying, and exercising the service     |

## Architecture

```
                          Kubernetes (minikube)
  +---------------------------------------------------------------+
  |  pii-shield-service pod                                       |
  |  +------------------------+   +---------------------------+   |
  |  | pii-shield-service     |   | pii-shield sidecar        |   |
  |  | (Spring Boot, :9001)   |   | (optional)                |   |
  |  |                        |   |                           |   |
  |  | app logs --> shared    |-->| tails file, redacts PII,  |   |
  |  | file (sidecar mode)    |   | prints to its stdout      |   |
  |  | or stdout (default)    |   |                           |   |
  |  | access logs -> stdout  |   |                           |   |
  |  +------------------------+   +---------------------------+   |
  |         | stdout                        | stdout              |
  |         v                               v                     |
  |   /var/log/pods/... (written by the kubelet)                  |
  |         |                                                     |
  |         v                                                     |
  |  Grafana Alloy (DaemonSet, deployed by k8s-monitoring chart)  |
  |         |  push (Loki protocol)                               |
  |         v                                                     |
  |       Loki  <-- queried by -- Grafana (:30300, admin/admin)   |
  |                                                               |
  |  Prometheus scrapes /actuator/prometheus via pod annotations  |
  +---------------------------------------------------------------+
```

Key points:

- The service writes all output to stdout: application logs (Logback console
  appender) and Tomcat access logs (directed to `/dev/stdout` so every
  request, including Kubernetes health probes, produces a line; this keeps
  the service continuously visible in Grafana's service dropdowns).
- Grafana Alloy runs as a DaemonSet (managed by Grafana's `k8s-monitoring`
  Helm chart via the Alloy operator). It tails pod log files from the node
  filesystem and pushes them to Loki using the Loki push protocol. No
  OpenTelemetry components are involved in the log path.
- Loki runs as a single-binary, single-replica deployment with filesystem
  storage and an in-memory ring (memberlist gossip is disabled because it is
  unnecessary with one replica and produces DNS warnings at startup).
- Grafana is provisioned with Loki and Prometheus datasources.

## Prerequisites

| Tool     | Purpose                              | Install (macOS)                          |
|----------|--------------------------------------|------------------------------------------|
| Docker   | Build and run container images       | Docker Desktop                            |
| minikube | Local Kubernetes cluster             | `brew install minikube`                   |
| kubectl  | Kubernetes CLI                       | `brew install kubectl`                    |
| Helm     | Deploy the chart                     | `brew install helm`                       |
| JDK 25   | Build the service                    | `sdk install java` (SDKMAN) or similar    |
| Maven    | Build the service                    | `brew install maven` or SDKMAN            |

## Building

```bash
cd pii-shield-service
mvn package                  # build + tests + checkstyle
cd ..
./build-image.sh             # docker build -t pii-shield-service:latest
./load-image.sh              # transfer the image into minikube's runtime
```

`load-image.sh` saves the image from the host Docker daemon and loads it into
minikube's container runtime, so the deployment's `IfNotPresent` pull policy
finds it without a registry.

Run locally without Kubernetes:

```bash
./run.sh                     # docker run -p 9001:9001 pii-shield-service
```

## Deploying

```bash
./deploy-service.sh [--pii-shield]
```

This builds the chart dependencies and runs `helm upgrade --install`. The
release deploys:

- the pii-shield-service Deployment and NodePort Service (port 30082)
- Grafana `k8s-monitoring` chart: Alloy operator plus `alloy-logs`
  (DaemonSet, log collection) and `alloy-metrics` (StatefulSet, cluster
  metrics) collectors, kube-state-metrics, and node-exporter
- Loki (single binary, filesystem storage, 10 Gi PVC)
- Prometheus (with remote-write receiver enabled)
- Grafana (NodePort 30300, admin/admin, datasources pre-provisioned)

Flags:

- `--pii-shield` passes `--set piiShield.enabled=true` to Helm, enabling the
  log sanitization sidecar (see below). Without the flag the chart default
  from `values.yaml` applies (disabled).

Remove the release with `./delete-service.sh`.

## REST API

Base path: `/pii` on port 9001 (NodePort 30082 in the cluster).

| Endpoint     | Method   | Request body | Status | Response body | Description                                 |
|--------------|----------|--------------|--------|---------------|---------------------------------------------|
| `/pii`       | `GET`    |              | 200    | PII[]         | Get all PII records.                        |
| `/pii`       | `POST`   | PII          | 201    | PII           | Add a new PII record.                       |
|              |          |              | 422    |               | A record with the same ID already exists.   |
| `/pii/{id}`  | `GET`    |              | 200    | PII           | Get the record with the given ID.           |
|              |          |              | 404    |               | No record with the given ID exists.         |
| `/pii/{id}`  | `PUT`    | PII          | 200    | PII           | Update (or create) the record with that ID. |
| `/pii/{id}`  | `DELETE` |              | 204    |               | Delete the record with the given ID.        |

A PII record (all fields required and validated):

```json
{
  "id": "8F2E339C-9B1F-4D86-A3C5-22ADCC72505F",
  "cardNumber": "4111111111111111",
  "accountNumber": "12345678",
  "sortCode": "12-34-56",
  "policyNumber": "98-76-54"
}
```

`./create-pii.sh [--host HOST] [--port PORT]` posts a valid record with a
random UUID, which is handy for generating log traffic.

Actuator endpoints: `/actuator/health` (with liveness/readiness probes) and
`/actuator/prometheus` (scraped by Prometheus via pod annotations).

## Logging pipeline

1. The service logs to stdout (see Architecture above). The kubelet writes
   container stdout to `/var/log/pods/<namespace>_<pod>_<uid>/<container>/`.
2. The `alloy-logs` DaemonSet mounts `/var/log` from the node, discovers pods
   via the Kubernetes API, tails their log files (`loki.source.file`),
   processes them (`loki.process`: CRI parsing, labelling), and pushes to
   Loki (`loki.write`). This is configured by the `podLogsViaLoki` feature of
   the `k8s-monitoring` chart in `helm/pii-shield-service/values.yaml`.
3. Loki indexes the streams with labels such as `service_name`, `namespace`,
   `pod`, `container`, and `stream`.

Useful LogQL queries in Grafana Explore:

```logql
{service_name="pii-shield-service"}                          # everything
{service_name="pii-shield-service", container="pii-shield"}  # sanitized logs only (sidecar mode)
{service_name="pii-shield-service"} != "/actuator/health"    # exclude probe access logs
```

Note that Alloy tails new files from the end, so log lines written before the
collector discovers a pod (for example, very early startup lines on a fresh
install) may not be ingested.

## PII Shield sidecar

[PII Shield](https://pii-shield.com/) ([GitHub](https://github.com/pii-shield/pii-shield))
is an open source log sanitization sidecar. It is not a network log
forwarder: it tails a log file, redacts secrets and PII from each line
(replacing them with salted `[HIDDEN:xxxxx]` hashes), and prints the
sanitized lines to its own stdout, where the normal collector (Alloy) picks
them up.

When `piiShield.enabled=true`:

- An `emptyDir` volume is shared between the app and the sidecar.
- The app is started with the `pii-shield` Spring profile and
  `LOGGING_FILE_NAME=/var/log/app/output.log`. The `logback-spring.xml` in
  the service routes application logs only to that file in this mode, so raw
  (unsanitized) application logs never reach stdout or the collector. Tomcat
  access logs still go to the app container's stdout.
- An init container pre-creates the watch file so the sidecar has something
  to tail immediately.
- The `thelisdeep/pii-shield` sidecar tails the file and emits sanitized
  lines on its stdout. In Loki they appear under
  `{service_name="pii-shield-service", container="pii-shield"}`.

Detection combines Shannon entropy analysis (for unknown secrets) with
context-aware key matching and custom regular expressions. Entropy analysis
alone misses low-entropy values such as card numbers, so the chart configures
`PII_CUSTOM_REGEX_LIST` with patterns for the domain values this service
logs (card numbers, account numbers, sort codes). Example sanitized output:

```
... : Following payload PII[id=A8469FB6-..., cardNumber=[HIDDEN:CARD:3daffd],
      accountNumber=[HIDDEN:ACCOUNT:d98dd3], sortCode=[HIDDEN:SORTCODE:71707d], ...]
```

Sidecar settings in `helm/pii-shield-service/values.yaml` under `piiShield`:

| Key               | Default                        | Description                                              |
|-------------------|--------------------------------|----------------------------------------------------------|
| `enabled`         | `false`                        | Deploy the sidecar and switch the app to file logging     |
| `image`           | `thelisdeep/pii-shield:latest` | Sidecar image                                             |
| `watchFile`       | `/var/log/app/output.log`      | Shared file the app writes and the sidecar tails          |
| `failPolicy`      | `open`                         | `open` passes lines through on processing failure; `closed` drops them |
| `salt`            | `""`                           | Fixed salt so redaction hashes are stable across restarts |
| `customRegexList` | card/sort code/account patterns| JSON array of `{pattern, name}` regexes always redacted   |
| `resources`       | 50m/30Mi requests              | Sidecar container resources                               |

## Grafana

`deploy-service.sh` prints the URLs. Defaults:

- Grafana: NodePort 30300, login `admin` / `admin`
- Service: NodePort 30082
- Datasources: Prometheus (default) and Loki, both pre-provisioned

Logs are under Explore (or Drilldown) with the Loki datasource. Note that the
service dropdowns in Grafana only list services that have log volume within
the selected time range; the access logs generated by the health probes every
few seconds ensure the service always appears.

## Configuration notes

- `pii-shield-service/src/main/resources/application.yml`: server port and
  thread pool, log pattern (includes `trace_id`/`span_id` MDC keys, empty
  unless tracing is added), Tomcat access log to `/dev/stdout`, actuator
  exposure.
- `pii-shield-service/src/main/resources/logback-spring.xml`: console
  appender by default; file-only appender when the `pii-shield` profile is
  active.
- `helm/pii-shield-service/values.yaml`: all deployment configuration,
  including the monitoring subcharts (`k8s-monitoring`, `prometheus`,
  `grafana`, `loki`). The destination and datasource URLs assume the release
  is installed as `pii-shield-service` in the `default` namespace.
- Loki uses an in-memory ring (`loki.loki.commonConfig.ring.kvstore.store:
  inmemory`). This is correct for a single replica only; revert to
  memberlist if Loki is ever scaled out.

## Scripts

| Script              | Description                                                        |
|---------------------|--------------------------------------------------------------------|
| `build-image.sh`    | Build the `pii-shield-service:latest` Docker image                 |
| `load-image.sh`     | Copy the image from the host Docker daemon into minikube           |
| `deploy-service.sh` | Deploy/upgrade the Helm release; `--pii-shield` enables the sidecar |
| `delete-service.sh` | Uninstall the Helm release                                         |
| `run.sh`            | Run the service container locally on port 9001                     |
| `create-pii.sh`     | POST a valid random PII record; `--host`/`--port` to target        |

## Troubleshooting

- Pod logs missing in Loki: check the collector is running
  (`kubectl get pods -l app.kubernetes.io/name=alloy-logs`) and remember the
  service only produces application logs when it receives requests; use
  `create-pii.sh` to generate traffic.
- Service missing from Grafana dropdowns: widen the time range, or confirm
  access logs are flowing (`kubectl logs deploy/pii-shield-service -c
  pii-shield-service`).
- Image changes not picked up: rerun `./build-image.sh` and
  `./load-image.sh`, then `kubectl rollout restart
  deployment/pii-shield-service` (the tag is `latest` with `IfNotPresent`,
  so the image must be reloaded into minikube).
- Inspect the sanitizer output directly:
  `kubectl logs deploy/pii-shield-service -c pii-shield`.
