# TM-02 / TM-08 — Residual image advisory triage

Source: exact SHA `47f7c5fa45064042b52ef227d67a0e7ee4878715`, [Trivy job 146978259352](https://github.com/Fernandak/techManage/actions/runs/47919474158/job/146978259352), database 2026-12-07. Counts are package/advisory occurrences, not independent vulnerabilities or proof of exploitability. No suppressions. This is first-pass applicability triage by image exposure and fix availability, not a CVE-by-CVE reachability determination.

| Image | Matches | With listed fix | No listed fix | Distinct IDs |
| --- | ---: | ---: | ---: | ---: |
| Builder | 242 | 64 | 178 | 70 |
| Runtime | 145 | 49 | 96 | 59 |

## Disposition

1. Prioritize the runtime OpenSSL/libssl family (27 fixable occurrences), Perl base (5), util-linux family (16) and Go stdlib (1; identify the owning binary). Review vendor advisories and refresh the official base digest or replace the affected package through a reviewed reproducible image build. The reported login fixed version has different epoch formatting; confirm with distribution metadata, do not copy scanner strings blindly into apt commands.
2. Builder fixes: OpenSSL family 27, Perl family 20, util-linux family 16, Go stdlib 1. Builder-only exposures do not automatically apply to runtime, but untrusted build inputs and supply-chain execution remain risks. No real credentials in builds.
3. For the 178 builder / 96 runtime matches without listed fixes, monitor the vendor and keep explicit open status. The binutils family accounts for 80 builder occurrences; not present in runtime findings. Native glibc, GCC runtime, TLS and system libraries require vendor-specific review. Non-root, read-only and limited-network operation are defense in depth, not a finding waiver.
4. Preserve the verified pinned image digests until a replacement is independently verified and re-scanned; no unpinned apt upgrade, severity suppression, or claim of remediation in this PR. Review residual advisories and actual exploit prerequisites before release.
5. Record Java binary version in both actual images, separate from OS package scan. Resolve Maven plugins/dependencies in a clean Central-only cache and query public coordinates; this includes resolution tooling and is not an exact runtime graph. JDK vendor advisory matching and remaining reachability analysis stay open.

## Package-level inventory (all returned packages with matches)

### builder

| Package | Installed | Matches | With fix | Listed fixed version(s) |
| --- | --- | ---: | ---: | --- |
| libssl3t64 | 3.5.5-1ubuntu3.7 | 14 | 9 | 3.5.5-1ubuntu3.8 |
| openssl | 3.5.5-1ubuntu3.7 | 14 | 9 | 3.5.5-1ubuntu3.8 |
| openssl-provider-legacy | 3.5.5-1ubuntu3.7 | 14 | 9 | 3.5.5-1ubuntu3.8 |
| libperl5.40 | 5.40.1-7ubuntu0.4 | 5 | 5 | 5.40.1-7ubuntu0.5 |
| perl | 5.40.1-7ubuntu0.4 | 5 | 5 | 5.40.1-7ubuntu0.5 |
| perl-base | 5.40.1-7ubuntu0.4 | 5 | 5 | 5.40.1-7ubuntu0.5 |
| perl-modules-5.40 | 5.40.1-7ubuntu0.4 | 5 | 5 | 5.40.1-7ubuntu0.5 |
| bsdutils | 1:2.41.3-3ubuntu2.2 | 2 | 2 | 2.41.3-3ubuntu2.4 |
| libblkid1 | 2.41.3-3ubuntu2.2 | 2 | 2 | 2.41.3-3ubuntu2.4 |
| libmount1 | 2.41.3-3ubuntu2.2 | 2 | 2 | 2.41.3-3ubuntu2.4 |
| libsmartcols1 | 2.41.3-3ubuntu2.2 | 2 | 2 | 2.41.3-3ubuntu2.4 |
| libuuid1 | 2.41.3-3ubuntu2.2 | 2 | 2 | 2.41.3-3ubuntu2.4 |
| login | 1:4.16.0-2+really2.41.3-3ubuntu2.2 | 2 | 2 | 2.41.3-3ubuntu2.4 |
| mount | 2.41.3-3ubuntu2.2 | 2 | 2 | 2.41.3-3ubuntu2.4 |
| util-linux | 2.41.3-3ubuntu2.2 | 2 | 2 | 2.41.3-3ubuntu2.4 |
| stdlib | v1.27.3 | 1 | 1 | 1.26.11, 1.27.4 |
| binutils | 2.46-3ubuntu2.1 | 10 | 0 | Not listed |
| binutils-common | 2.46-3ubuntu2.1 | 10 | 0 | Not listed |
| binutils-x86-64-linux-gnu | 2.46-3ubuntu2.1 | 10 | 0 | Not listed |
| libbinutils | 2.46-3ubuntu2.1 | 10 | 0 | Not listed |
| libctf-nobfd0 | 2.46-3ubuntu2.1 | 10 | 0 | Not listed |
| libctf0 | 2.46-3ubuntu2.1 | 10 | 0 | Not listed |
| libgprofng0 | 2.46-3ubuntu2.1 | 10 | 0 | Not listed |
| libsframe3 | 2.46-3ubuntu2.1 | 10 | 0 | Not listed |
| libgnutls30t64 | 3.8.12-2ubuntu1.1 | 7 | 0 | Not listed |
| gcc-16-base | 16-20260322-1ubuntu1 | 6 | 0 | Not listed |
| libc-bin | 2.43-2ubuntu2.7 | 6 | 0 | Not listed |
| libc-gconv-modules-extra | 2.43-2ubuntu2.7 | 6 | 0 | Not listed |
| libc6 | 2.43-2ubuntu2.7 | 6 | 0 | Not listed |
| libgcc-s1 | 16-20260322-1ubuntu1 | 6 | 0 | Not listed |
| libstdc++6 | 16-20260322-1ubuntu1 | 6 | 0 | Not listed |
| locales | 2.43-2ubuntu2.7 | 6 | 0 | Not listed |
| dash | 0.5.12-12ubuntu3 | 2 | 0 | Not listed |
| libp11-kit0 | 0.26.2-2 | 2 | 0 | Not listed |
| libsystemd0 | 259.9-0ubuntu0.1 | 2 | 0 | Not listed |
| libudev1 | 259.9-0ubuntu0.1 | 2 | 0 | Not listed |
| login.defs | 1:4.17.4-2ubuntu3 | 2 | 0 | Not listed |
| p11-kit | 0.26.2-2 | 2 | 0 | Not listed |
| p11-kit-modules | 0.26.2-2 | 2 | 0 | Not listed |
| passwd | 1:4.17.4-2ubuntu3 | 2 | 0 | Not listed |
| rust-coreutils | 0.10.0-1ubuntu2~26.04.1 | 2 | 0 | Not listed |
| tar | 1.35+dfsg-4ubuntu0.4 | 2 | 0 | Not listed |
| wget | 1.25.0-2ubuntu4.4 | 2 | 0 | Not listed |
| dirmngr | 2.4.8-4ubuntu3.1 | 1 | 0 | Not listed |
| dpkg | 1.23.7ubuntu1 | 1 | 0 | Not listed |
| git | 1:2.53.0-1ubuntu1.2 | 1 | 0 | Not listed |
| git-man | 1:2.53.0-1ubuntu1.2 | 1 | 0 | Not listed |
| gnupg | 2.4.8-4ubuntu3.1 | 1 | 0 | Not listed |
| gpg | 2.4.8-4ubuntu3.1 | 1 | 0 | Not listed |
| gpg-agent | 2.4.8-4ubuntu3.1 | 1 | 0 | Not listed |
| gpgconf | 2.4.8-4ubuntu3.1 | 1 | 0 | Not listed |
| gpgsm | 2.4.8-4ubuntu3.1 | 1 | 0 | Not listed |
| gpgv | 2.4.8-4ubuntu3.1 | 1 | 0 | Not listed |
| libexpat1 | 2.7.4-1ubuntu0.4 | 1 | 0 | Not listed |
| librtmp1 | 2.4+20151223.gitfa8646d.1-3 | 1 | 0 | Not listed |

### runtime

| Package | Installed | Matches | With fix | Listed fixed version(s) |
| --- | --- | ---: | ---: | --- |
| libssl3t64 | 3.5.5-1ubuntu3.7 | 14 | 9 | 3.5.5-1ubuntu3.8 |
| openssl | 3.5.5-1ubuntu3.7 | 14 | 9 | 3.5.5-1ubuntu3.8 |
| openssl-provider-legacy | 3.5.5-1ubuntu3.7 | 14 | 9 | 3.5.5-1ubuntu3.8 |
| perl-base | 5.40.1-7ubuntu0.4 | 5 | 5 | 5.40.1-7ubuntu0.5 |
| bsdutils | 1:2.41.3-3ubuntu2.2 | 2 | 2 | 2.41.3-3ubuntu2.4 |
| libblkid1 | 2.41.3-3ubuntu2.2 | 2 | 2 | 2.41.3-3ubuntu2.4 |
| libmount1 | 2.41.3-3ubuntu2.2 | 2 | 2 | 2.41.3-3ubuntu2.4 |
| libsmartcols1 | 2.41.3-3ubuntu2.2 | 2 | 2 | 2.41.3-3ubuntu2.4 |
| libuuid1 | 2.41.3-3ubuntu2.2 | 2 | 2 | 2.41.3-3ubuntu2.4 |
| login | 1:4.16.0-2+really2.41.3-3ubuntu2.2 | 2 | 2 | 2.41.3-3ubuntu2.4 |
| mount | 2.41.3-3ubuntu2.2 | 2 | 2 | 2.41.3-3ubuntu2.4 |
| util-linux | 2.41.3-3ubuntu2.2 | 2 | 2 | 2.41.3-3ubuntu2.4 |
| stdlib | v1.27.3 | 1 | 1 | 1.26.11, 1.27.4 |
| libgnutls30t64 | 3.8.12-2ubuntu1.1 | 7 | 0 | Not listed |
| gcc-16-base | 16-20260322-1ubuntu1 | 6 | 0 | Not listed |
| libc-bin | 2.43-2ubuntu2.7 | 6 | 0 | Not listed |
| libc-gconv-modules-extra | 2.43-2ubuntu2.7 | 6 | 0 | Not listed |
| libc6 | 2.43-2ubuntu2.7 | 6 | 0 | Not listed |
| libgcc-s1 | 16-20260322-1ubuntu1 | 6 | 0 | Not listed |
| libstdc++6 | 16-20260322-1ubuntu1 | 6 | 0 | Not listed |
| locales | 2.43-2ubuntu2.7 | 6 | 0 | Not listed |
| dash | 0.5.12-12ubuntu3 | 2 | 0 | Not listed |
| libp11-kit0 | 0.26.2-2 | 2 | 0 | Not listed |
| libsystemd0 | 259.9-0ubuntu0.1 | 2 | 0 | Not listed |
| libudev1 | 259.9-0ubuntu0.1 | 2 | 0 | Not listed |
| login.defs | 1:4.17.4-2ubuntu3 | 2 | 0 | Not listed |
| p11-kit | 0.26.2-2 | 2 | 0 | Not listed |
| p11-kit-modules | 0.26.2-2 | 2 | 0 | Not listed |
| passwd | 1:4.17.4-2ubuntu3 | 2 | 0 | Not listed |
| rust-coreutils | 0.10.0-1ubuntu2~26.04.1 | 2 | 0 | Not listed |
| tar | 1.35+dfsg-4ubuntu0.4 | 2 | 0 | Not listed |
| wget | 1.25.0-2ubuntu4.4 | 2 | 0 | Not listed |
| dirmngr | 2.4.8-4ubuntu3.1 | 1 | 0 | Not listed |
| dpkg | 1.23.7ubuntu1 | 1 | 0 | Not listed |
| gnupg | 2.4.8-4ubuntu3.1 | 1 | 0 | Not listed |
| gpg | 2.4.8-4ubuntu3.1 | 1 | 0 | Not listed |
| gpg-agent | 2.4.8-4ubuntu3.1 | 1 | 0 | Not listed |
| gpgconf | 2.4.8-4ubuntu3.1 | 1 | 0 | Not listed |
| gpgsm | 2.4.8-4ubuntu3.1 | 1 | 0 | Not listed |
| gpgv | 2.4.8-4ubuntu3.1 | 1 | 0 | Not listed |
| libexpat1 | 2.7.4-1ubuntu0.4 | 1 | 0 | Not listed |
| librtmp1 | 2.4+20151223.gitfa8646d.1-3 | 1 | 0 | Not listed |

## Targeted patch candidate

Vendor notices confirmed for Ubuntu 26.04: [USN-9466-1](https://ubuntu.com/security/notices/USN-9466-1) OpenSSL 3.5.5-1ubuntu3.8; [USN-9471-1](https://ubuntu.com/security/notices/USN-9471-1) Perl 5.40.1-7ubuntu0.5; [USN-9444-1](https://ubuntu.com/security/notices/USN-9444-1) util-linux 2.41.3-3ubuntu2.4. Preserve original pinned base digests; apply only reviewed exact installed package upgrades, signed APT repository metadata, no removals, no unauthenticated repositories, no blanket upgrade. Verify exact binary versions after installation, including epoch-aware login and bsdutils. Fail rather than silently substitute if versions unavailable. The patched builder base and actual assembled runtime are scanned separately and runtime security smoke tests rerun. Signed live package repositories can retire versions; this is version-pinned, not a bit-for-bit reproducible snapshot. Future version changes need a reviewed PR. Go stdlib binary, JDK and other residual findings remain open. No image publication.
