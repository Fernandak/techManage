# TM-02 / TM-08 — Image vulnerability inventory

Target: TechManage build base and assembled runtime image. Base PR #10 5f4ea23b300db565bd23c186587d4305cc6a9444. Scanner: Trivy 0.77.0, pinned official Docker Hub manifest digest, registry metadata retrieved 2026-12-07. Documentation: https://trivy.dev/docs/latest/guide/references/configuration/cli/trivy_image/ and https://trivy.dev/docs/dev/configuration/db/ .

## Separation and custody

Hosted disposable runner only. Resolve the pinned Dockerfile base, build without credentials, and export image archives. Download public vulnerability and Java index databases in separate scanner containers before accessing archives. Scanner analysis receives read-only archive, no Docker socket, no credentials, no source checkout mount, no runtime network, dropped capabilities and no-new-privileges. Report database timestamps, image IDs and all returned package/advisory/severity/fixed-version tuples. Report findings without automatic suppressions. Missing database, empty recognized targets, tool failure or unsupported output is a failed inventory, not a clean result.

## Limits

The scan covers recognized OS/library packages in these Linux/amd64 images, including detected application JARs. A binary-distributed JDK may not be fully represented by OS package advisories; verify Temurin vendor release/advisories separately. The build base scan is not the complete ephemeral Maven plugin graph. No guarantees about unrecognized packages, newly disclosed CVEs, runtime reachability, other architectures or the scanner's own vulnerabilities. High/critical and unfixed findings must be triaged for actual applicability before release; a green report-only scan is not a release authorization. No image is published. No host configuration change. Use existing governance and exact SHA approval.
