#!/usr/bin/env bash
set -euo pipefail
test "${GITHUB_ACTIONS:-}" = true
test "${RUNNER_ENVIRONMENT:-}" = github-hosted
test "$(git rev-parse HEAD)" = "${EXPECTED_SHA:?}"
root="$(pwd)"
scanner='aquasec/trivy:0.77.0@sha256:2549d88efbca87517ad102cbd43e741624b5ecd04cb86fa17798774f5a80844c'
base="$(awk '$1=="FROM" {print $2; exit}' Dockerfile)"
[[ "$base" =~ @sha256:[0-9a-f]{64}$ ]]
tmp="$(mktemp -d)"
trap 'rm -rf "$tmp"' EXIT
umask 077
mkdir -p "$tmp/cache" "$tmp/reports"
docker pull "$scanner"
docker pull "$base"
builder="techmanage-builder-patched:$EXPECTED_SHA"
docker build --target build-base --tag "$builder" "$root"
tag="techmanage-image-audit:$EXPECTED_SHA"
docker build --tag "$tag" "$root"
docker image inspect --format 'build_base_id={{.Id}} architecture={{.Architecture}}' "$builder"
docker image inspect --format 'runtime_id={{.Id}} architecture={{.Architecture}}' "$tag"
for image in "$builder" "$tag"; do
  docker run --rm --network none --read-only --user 10001:10001 --cap-drop ALL --security-opt no-new-privileges --entrypoint dpkg-query "$image" -W libssl3t64 openssl openssl-provider-legacy perl-base util-linux login
  docker run --rm --network none --read-only --user 10001:10001 --cap-drop ALL --security-opt no-new-privileges --entrypoint /bin/sh "$image" -ec 'test ! -e /usr/bin/pebble; test ! -L /usr/bin/pebble; ! command -v pebble'
  echo "PASS no Pebble executable in merged filesystem or PATH: $image"
  echo "Binary Java version for $image"
  docker run --rm --network none --read-only --user 10001:10001 --cap-drop ALL --security-opt no-new-privileges --entrypoint java "$image" -version
 done
docker run --rm --user "$(id -u):$(id -g)" --cap-drop ALL --security-opt no-new-privileges   -v "$tmp/cache:/cache" "$scanner" image --cache-dir /cache --download-db-only
docker run --rm --user "$(id -u):$(id -g)" --cap-drop ALL --security-opt no-new-privileges   -v "$tmp/cache:/cache" "$scanner" image --cache-dir /cache --download-java-db-only
docker run --rm --network none "$scanner" --version
python3 - "$tmp/cache" <<'PY'
import json, pathlib, sys
root=pathlib.Path(sys.argv[1])
for name in ('db','java-db'):
    path=root/name/'metadata.json'
    data=json.loads(path.read_text())
    print(json.dumps({'database':name,'metadata':data}))
PY
for target in builder runtime; do
  if [[ "$target" = builder ]]; then image="$builder"; else image="$tag"; fi
  docker save --output "$tmp/image.tar" "$image"
  docker run --rm --user "$(id -u):$(id -g)" --network none --read-only --tmpfs /tmp:rw,size=512m     --cap-drop ALL --security-opt no-new-privileges     -v "$tmp/cache:/cache" -v "$tmp/image.tar:/input/image.tar:ro"     -v "$tmp/reports:/reports" "$scanner" image --cache-dir /cache     --input /input/image.tar --offline-scan --skip-db-update --skip-java-db-update     --scanners vuln --list-all-pkgs --format json --output "/reports/$target.json" --exit-code 0 --timeout 8m
  rm "$tmp/image.tar"
done
python3 .ci/summarize-image-audit.py "$tmp/reports"
