# TM-02 / TM-08 — Image vulnerability inventory

Target: TechManage build base and assembled runtime image. Base PR #10 5f4ea23b300db565bd23c186587d4305cc6a9444. Scanner: Trivy 0.77.0, pinned official Docker Hub manifest digest, registry metadata retrieved 2026-12-07. Documentation: https://trivy.dev/docs/latest/guide/references/configuration/cli/trivy_image/ and https://trivy.dev/docs/dev/configuration/db/ .

## Separation and custody

Hosted disposable runner only. Resolve the pinned Dockerfile base, build without credentials, and export image archives. Download public vulnerability and Java index databases in separate scanner containers before accessing archives. Scanner analysis receives read-only archive, no Docker socket, no credentials, no source checkout mount, no runtime network, dropped capabilities and no-new-privileges. Report database timestamps, image IDs and all returned package/advisory/severity/fixed-version tuples. Report findings without automatic suppressions. Missing database, empty recognized targets, tool failure or unsupported output is a failed inventory, not a clean result.

## Limits

The scan covers recognized OS/library packages in these Linux/amd64 images, including detected application JARs. A binary-distributed JDK may not be fully represented by OS package advisories; verify Temurin vendor release/advisories separately. The build base scan is not the complete ephemeral Maven plugin graph. No guarantees about unrecognized packages, newly disclosed CVEs, runtime reachability, other architectures or the scanner's own vulnerabilities. High/critical and unfixed findings must be triaged for actual applicability before release; a green report-only scan is not a release authorization. No image is published. No host configuration change. Use existing governance and exact SHA approval.

## Initial observed inventory — 2026-12-07

At exact SHA `969fc20e6a5c2ea337375b66b85ca703a3a7fce9`, [Trivy job](https://github.com/Fernandak/techManage/actions/runs/47918830563/job/146975979751) passed. DB updated 2026-12-07 13:03:22 UTC, Java index 2026-12-07 01:00:23 UTC. Builder Ubuntu 24.04: 208 packages, 1,154 package/advisory occurrences (431 distinct IDs), 20 HIGH / 936 MEDIUM / 198 LOW, 987 occurrences with a listed fixed version. Eight distinct HIGH IDs: CVE-2026-109518, CVE-2025-68973, CVE-2025-48384, CVE-2026-111497, CVE-2026-45447, CVE-2026-84782, CVE-2026-102554 and CVE-2025-67030; no CRITICAL. Affected packages include apt, GnuPG family, git, brotli, OpenSSL, Maven's bundled Guava and Plexus. Final runtime Ubuntu 26.04: 227 packages, 145 occurrences (59 distinct IDs), 133 MEDIUM / 12 LOW, 49 occurrences with a listed fixed version, no HIGH or CRITICAL. The runtime does not contain the complete builder package set. No production exploitability claimed. All matches are recorded in the job log.

## Targeted builder remediation

Replace the old pinned Maven 3.9.9 builder with official GA Maven 3.10.2 on Java 17, released 2026-11-18 and image manifest refreshed 2026-12-02. Official release history: https://maven.apache.org/docs/history.html ; Maven 3.9.15 already included a Plexus security upgrade per https://maven.apache.org/docs/3.9.15/release-notes.html . Keep the runtime digest and application code unchanged; verify the newly resolved builder and runtime in CI. No package suppression, no blind claim that all HIGH findings are fixed. Remaining OS/library findings require review by actual package, reachability, fix availability and lifecycle. Do not downgrade to an unsupported toolchain as an exposed rollback.

See [residual package triage](residual-triage.md) for the final inventory disposition, JDK binary version and build-resolution audit follow-up.
