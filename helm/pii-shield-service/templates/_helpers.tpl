{{/*
Expand the name of the chart.
*/}}
{{- define "pii-shield-service.name" -}}
{{- .Chart.Name | trunc 63 | trimSuffix "-" }}
{{- end }}

{{/*
Create a default fully qualified app name, truncated to the 63-char
DNS name limit.
*/}}
{{- define "pii-shield-service.fullname" -}}
{{- if contains .Chart.Name .Release.Name }}
{{- .Release.Name | trunc 63 | trimSuffix "-" }}
{{- else }}
{{- printf "%s-%s" .Release.Name .Chart.Name | trunc 63 | trimSuffix "-" }}
{{- end }}
{{- end }}

{{/*
Chart name and version as used by the chart label.
*/}}
{{- define "pii-shield-service.chart" -}}
{{- printf "%s-%s" .Chart.Name .Chart.Version | replace "+" "_" | trunc 63 | trimSuffix "-" }}
{{- end }}

{{/*
Common labels
*/}}
{{- define "pii-shield-service.labels" -}}
helm.sh/chart: {{ include "pii-shield-service.chart" . }}
{{ include "pii-shield-service.selectorLabels" . }}
app.kubernetes.io/version: {{ .Chart.AppVersion | quote }}
app.kubernetes.io/managed-by: {{ .Release.Service }}
{{- end }}

{{/*
Selector labels
*/}}
{{- define "pii-shield-service.selectorLabels" -}}
app.kubernetes.io/name: {{ include "pii-shield-service.name" . }}
app.kubernetes.io/instance: {{ .Release.Name }}
{{- end }}
