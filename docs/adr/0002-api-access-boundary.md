# ADR-0002 — TechManage API access boundary

DEC-013, TM-04 / TM-08; stacked on PR #8 3face39aa331c085ff8abc61c728b2084d331e9e. Proposed security baseline for a small portfolio API, not a public production identity provider.

## Threats and decision

Anonymous access discloses personal information or enables unauthorized mutation. The domain UserType is data being managed, not an authenticated identity or authority. A submitted ADMIN value cannot grant API privileges. Use three independent operator-provisioned 256-bit random opaque bearer credentials, stored only as SHA-256 digests in server configuration. Fail startup for missing, malformed or equal hashes. Explicit Authorization header only; no session, cookies, Basic, form login, credential in URL or public endpoints. Constant-time comparison across all digests. Disable CSRF only because authentication is exclusively an explicit bearer header; no permissive CORS. Reject all unlisted routes including H2 console. Do not log credentials or request bodies. No anonymous mode.

| Operation | Reader | Editor | Admin |
|---|---|---|---|
| GET list/page/by ID | yes | yes | yes |
| POST create / PUT update | no | yes | yes |
| DELETE | no | no | yes |
| Other endpoints | no | no | no |

All roles have collection-wide access at their privilege level; no per-record ownership. No token issuance, user identity, expiry, audit attribution, automatic rotation, rate limiting or external IdP. Human provision/revoke/rotate by replacing digests and restarting; never commit tokens or deploy test fixtures. TLS/reverse proxy, proper secrets management, scoped individual principals, durable database, dependency audit and access/audit policy required before real personal data. This is a proposed breaking change for existing unauthenticated clients. For multi-user deployment prefer established OIDC/OAuth rather than extending shared credentials. Retain prior branch as rollback evidence; never roll back to anonymous access while externally reachable.

## Runtime

Default H2 in memory, empty database, schema validation, SQL logging off, loopback binding, no console. Explicit lab profile seeds synthetic rows, not real users, without bypassing authentication. Container runs as numeric non-root UID/GID 10001; bind inside container on all interfaces, publish only loopback on host. Use read-only root filesystem and writable /tmp, drop capabilities and no-new-privileges. Build images need dependency access; runtime verification must use synthetic fixtures only. Container base images were subsequently pinned by digest in PR #10; see the dependency modernization and image audit documents. Rollback: stop the new deployment, revoke credentials if exposed, restore verified data separately if introduced later. Do not expose an old unauthenticated deployment.

Hosted container CI builds from an allowlisted Docker context, supplies independently generated synthetic digest fixtures, and uses network-none, read-only root filesystem, tmpfs /tmp, no capabilities, no-new-privileges and no published ports. Loopback HTTP probes prove anonymous denial, reader access, editor denial of delete and admin denial of console. Local Docker daemon unavailable on Sirius; do not modify host settings. CI does not establish production TLS, image CVE status or persistent database behavior.
