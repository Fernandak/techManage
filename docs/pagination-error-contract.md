# TM-03 — Pagination and error contract

DEC-013, refs #3. This PR builds on the isolated H2 tests and CI of PR #7; the prior SHA remains unchanged. Review the new delta independently and integrate only after human approval.

- New additive GET /api/users/page endpoint: zero-based page (default 0, maximum 10000), size (default 20, range 1–100), ascending ID order. Stable response DTO includes content, page, size, totalElements and totalPages. Pagination is executed by the repository, not in memory.
- Existing unpaged GET and CRUD contracts retained for compatibility. New clients should use pagination; deprecation/removal of unbounded GET and conversion of all legacy request/response entities to DTOs remain pending.
- Creation always clears a supplied ID before persistence. Existing updates retain path identity. No authorization policy is added: userType remains management data and cannot be relied on as an authorization control.
- Malformed input and invalid paging return sanitized 400; unsupported method and absent resource retain 405/404; unexpected exceptions return a fixed 500 body without internal messages. Existing field validation and conflict response shape preserved.
- Tests use isolated H2 and synthetic records. No production data or services. Offset pagination can shift during concurrent writes; cursor pagination is not in scope. No CVE verdict, merge, or issue closure.

## DEC-013 follow-up — explicit HTTP DTO boundary

The controller no longer accepts or serializes JPA User entities at HTTP boundaries. UserRequest declares the existing writable fields and preserves existing validation messages; legacy body id is accepted but ignored for both POST and PUT. The service and persistence contracts are unchanged. UserResponse exposes the same six JSON fields (id, fullName, email, phone, birthDate, userType) for create, update, get, list and paginated content. No new field constraints, routes, status changes or authorization changes are intended; unpaged GET remains for compatibility. A future removal or stricter validation requires a separately reviewed breaking-change ADR. Existing ADR-0002 continues to govern authentication/authorization. Strict JSON regression tests check exact response shape and path ID precedence. No production data or deployment. CI at the new head is required before claiming compatibility.
