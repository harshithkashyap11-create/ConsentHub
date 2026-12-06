#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
if [[ -e .env ]]; then exit 0; fi
umask 077
set -o noclobber
{
  echo 'KEYCLOAK_ADMIN=local-admin'
  for key in KEYCLOAK_ADMIN_PASSWORD DEMO_STUDENT_PASSWORD DEMO_RECRUITER_PASSWORD DEMO_DEVELOPER_PASSWORD DEMO_ADMIN_PASSWORD TALENTPORTAL_SECRET UNIVAULT_SECRET; do
    printf '%s=%s\n' "$key" "$(openssl rand -hex 24)"
  done
} > .env
