#!/usr/bin/env bash
set -euo pipefail
for attempt in {1..60}; do
  if curl --max-time 2 -fs http://localhost:5173/actuator/health >/dev/null &&
     curl --max-time 2 -fs http://localhost:8081/realms/consenthub/.well-known/openid-configuration >/dev/null &&
     curl --max-time 2 -fs http://localhost:8082/actuator/health >/dev/null &&
     curl --max-time 2 -fs http://localhost:8083/actuator/health >/dev/null; then
    exit 0
  fi
  sleep 2
done
echo "ConsentHub services did not become ready" >&2
exit 1
