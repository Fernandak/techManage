#!/bin/sh
# Reviewed exact package versions; fail if signed distro repositories no longer offer them.
set -eu
. /etc/os-release
test "$ID" = ubuntu
test "$VERSION_ID" = 26.04
export DEBIAN_FRONTEND=noninteractive
apt-get update
set --
for pkg in libssl3t64 openssl openssl-provider-legacy libperl5.40 perl perl-base perl-modules-5.40 bsdutils libblkid1 libmount1 libsmartcols1 libuuid1 login mount util-linux; do
    status="$(dpkg-query -W -f='${db:Status-Status}' "$pkg" 2>/dev/null || true)"
    [ "$status" = installed ] || continue
    case "$pkg" in
        libssl3t64|openssl|openssl-provider-legacy) wanted='3.5.5-1ubuntu3.8';;
        libperl5.40|perl|perl-base|perl-modules-5.40) wanted='5.40.1-7ubuntu0.5';;
        login) wanted='1:4.16.0-2+really2.41.3-3ubuntu2.4';;
        bsdutils) wanted='1:2.41.3-3ubuntu2.4';;
        *) wanted='2.41.3-3ubuntu2.4';;
    esac
    current="$(dpkg-query -W -f='${Version}' "$pkg")"
    # Preserve the distribution epoch from the installed binary when present.
    case "$current" in
        *:*) case "$wanted" in *:*) ;; *) wanted="${current%%:*}:$wanted";; esac;;
    esac
    if dpkg --compare-versions "$current" gt "$wanted"; then
        echo "Unexpected newer version for $pkg; update reviewed pin" >&2
        exit 1
    fi
    set -- "$@" "$pkg=$wanted"
done
test "$#" -ge 12
apt-get -s install --only-upgrade --no-install-recommends --no-remove "$@"
apt-get install -y --only-upgrade --no-install-recommends --no-remove "$@"
for item in "$@"; do
    pkg="${item%%=*}"; version="${item#*=}"
    test "$(dpkg-query -W -f='${Version}' "$pkg")" = "$version"
    printf 'PATCHED %s %s\n' "$pkg" "$version"
done
# Pebble is an unused supervisor in the upstream image; our build runs Maven
# and our runtime entrypoint runs Java directly. Remove only the unmanaged,
# regular executable in the derived filesystem. If upstream packaging changes,
# stop for human review rather than uninstalling unknown packages.
if [ -e /usr/bin/pebble ] || [ -L /usr/bin/pebble ]; then
    test -f /usr/bin/pebble
    test ! -L /usr/bin/pebble
    if dpkg-query -S /usr/bin/pebble >/dev/null 2>&1; then
        echo 'Pebble is package-managed; review vendor-supported removal' >&2
        exit 1
    fi
    rm -- /usr/bin/pebble
    echo 'Removed unused unmanaged Pebble executable from derived filesystem'
fi
test ! -e /usr/bin/pebble
test ! -L /usr/bin/pebble
if command -v pebble >/dev/null 2>&1; then
    echo 'Unexpected Pebble executable on PATH' >&2
    exit 1
fi
rm -rf /var/lib/apt/lists/* /var/cache/apt/archives/*.deb
