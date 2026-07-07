#!/bin/bash
set -euo pipefail

HOST="localhost"
PORT="9001"

usage() {
    echo "Usage: $0 [--host HOST] [--port PORT]"
    echo ""
    echo "  --host, -H   Host of the pii-shield-service (default: ${HOST})"
    echo "  --port, -p   Port of the pii-shield-service (default: ${PORT})"
    exit 1
}

while [[ $# -gt 0 ]]; do
    case "$1" in
        --host|-H)
            HOST="$2"
            shift 2
            ;;
        --port|-p)
            PORT="$2"
            shift 2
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

if command -v uuidgen > /dev/null 2>&1; then
    PII_ID=$(uuidgen)
elif command -v python3 > /dev/null 2>&1; then
    PII_ID=$(python3 -c 'import uuid; print(uuid.uuid4())')
else
    PII_ID=$(od -An -N16 -tx1 /dev/urandom | tr -d ' \n')
fi

PAYLOAD=$(cat <<EOF
{
  "id": "${PII_ID}",
  "firstName": "John",
  "lastName": "Doe",
  "cardNumber": "4111111111111111",
  "accountNumber": "12345678",
  "sortCode": "12-34-56",
  "policyNumber": "98-76-54"
}
EOF
)

URL="http://${HOST}:${PORT}/pii"

echo "POST ${URL}"
echo "Payload: ${PAYLOAD}"

curl -sS -X POST "${URL}" \
    -H "Content-Type: application/json" \
    -d "${PAYLOAD}" \
    -w "\nHTTP status: %{http_code}\n"
