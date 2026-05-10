#!/usr/bin/env bash
set -euo pipefail

repo_root="$(cd "$(dirname "$0")/../.." && pwd)"
cd "$repo_root"

tracked_sensitive_files="$(
  git ls-files | rg -n -i \
    '(^|/)(\.env(\..*)?|id_rsa|id_dsa|id_ed25519|google-services\.json|service-account.*\.json)$|(\.jks$|\.keystore$|\.p12$|\.pfx$)' || true
)"

if [ -n "$tracked_sensitive_files" ]; then
  echo "Tracked sensitive file patterns detected:"
  echo "$tracked_sensitive_files"
  exit 1
fi

secret_hits="$(
  git grep -nI -E \
    '(AKIA[0-9A-Z]{16}|ghp_[A-Za-z0-9]{36}|AIza[0-9A-Za-z_-]{35}|-----BEGIN (RSA|EC|OPENSSH|PGP|PRIVATE KEY)-----)' \
    -- . || true
)"

if [ -n "$secret_hits" ]; then
  echo "Potential secret material detected:"
  echo "$secret_hits"
  exit 1
fi

echo "Secret baseline scan passed."
