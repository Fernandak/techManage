#!/usr/bin/env bash
set -euo pipefail
# Disposable hosted runner only. No production credentials, external runtime networking or host mounts.
test "${GITHUB_ACTIONS:-}" = true
test "${RUNNER_ENVIRONMENT:-}" = github-hosted
tag="techmanage-validation:${EXPECTED_SHA:?}"
docker build --tag "$tag" .
test "$(docker image inspect --format '{{.Config.User}}' "$tag")" = '10001:10001'
reader="$(openssl rand -hex 32)"
editor="$(openssl rand -hex 32)"
admin="$(openssl rand -hex 32)"
digest() { printf '%s' "$1" | sha256sum | cut -d' ' -f1; }
export TECHMANAGE_READER_SHA256="$(digest "$reader")"
export TECHMANAGE_EDITOR_SHA256="$(digest "$editor")"
export TECHMANAGE_ADMIN_SHA256="$(digest "$admin")"
cid="$(docker run -d --network none --read-only --tmpfs /tmp:rw,size=128m --cap-drop ALL --security-opt no-new-privileges \
  -e TECHMANAGE_READER_SHA256 -e TECHMANAGE_EDITOR_SHA256 -e TECHMANAGE_ADMIN_SHA256 "$tag")"
cleanup() { docker rm -f -v "$cid" >/dev/null 2>&1 || true; }
trap cleanup EXIT
test "$(docker inspect --format '{{.HostConfig.NetworkMode}}' "$cid")" = none
test "$(docker inspect --format '{{.HostConfig.ReadonlyRootfs}}' "$cid")" = true
test "$(docker exec "$cid" id -u)" = 10001
echo 'PASS non-root, read-only, isolated runtime'
# All HTTP probes stay inside the container over loopback; no published ports.
# Send credentials only in HTTP headers; never log them.
request() {
  local method="$1" path="$2" token="$3"
  TOKEN="$token" docker exec -i -e TOKEN "$cid" bash -c '
    exec 3<>/dev/tcp/127.0.0.1/8080 || exit 1
    printf "%s %s HTTP/1.1\r\nHost: localhost\r\nConnection: close\r\n" "$1" "$2" >&3
    if [[ -n "$TOKEN" ]]; then printf "Authorization: Bearer %s\r\n" "$TOKEN" >&3; fi
    printf "Content-Length: 0\r\n\r\n" >&3
    IFS= read -r -t 5 line <&3
    printf "%s\n" "$line" | tr -d "\r" | cut -d" " -f2
  ' -- "$method" "$path"
}
ready=0
for i in $(seq 1 60); do
  code="$(request GET /api/users "" 2>/dev/null || true)"
  if [[ "$code" = 401 ]]; then ready=1; break; fi
  if [[ "$(docker inspect --format '{{.State.Running}}' "$cid")" != true ]]; then
    echo 'Container exited before readiness' >&2; exit 1
  fi
  sleep 2
done
test "$ready" = 1
echo 'PASS anonymous access rejected'
test "$(request GET /api/users "$reader")" = 200
echo 'PASS reader HTTP access'
test "$(request DELETE /api/users/1 "$editor")" = 403
echo 'PASS editor deletion denied'
test "$(request GET /h2-console/ "$admin")" = 403
echo 'PASS console denied even for administrator'
echo 'CONTAINER VALIDATION PASSED'
