# A1 — Threat Model: Parking Management System

## Scope
- **App**: Flutter mobile client + Spring Boot REST API + MySQL
- **Users**: USER (register/login, check-in/out own vehicle), OPERATOR (manage slots/records), ADMIN (manage users)
- **Trust boundary**: the Flutter client is untrusted (device can be rooted/decompiled, requests can be forged/replayed). Everything from the Spring Boot API inward — JwtAuthFilter, controllers, services, MySQL — is server-side and trusted, *provided* it correctly validates everything crossing the boundary.
- **Data flow**: see the DFD above. All traffic crosses the boundary at the REST API (`/api/v1/parking/**`); the only data store is MySQL, reached exclusively through Spring Data JPA / parameterized queries.

## STRIDE threat list

| # | STRIDE category | Threat | OWASP Top 10:2025 | Mitigation |
|---|---|---|---|---|
| 1 | **Spoofing** | Attacker forges/steals a JWT, or replays an expired one, to impersonate another user | A07:2025 – Authentication Failures | JWT signed with `JwtUtil`, signature + expiry checked on every request in `JwtAuthFilter`; short expiry configured via `JWT_EXPIRATION` |
| 2 | **Spoofing** | Credential stuffing / brute-force against `/auth/login` to guess a password | A07:2025 – Authentication Failures | *(gap — add rate-limiting/lockout, see remaining work)*; passwords are bcrypt-hashed so guessing offline is infeasible even if the DB leaks |
| 3 | **Tampering** | Client sends `"role": "ROLE_ADMIN"` in the register request body to self-promote | A01:2025 – Broken Access Control | Fixed: `AuthService.register()` now hard-codes `Role.ROLE_USER`, ignoring any client-supplied role |
| 4 | **Tampering** | SQL injection via a crafted slot ID, email, or search field | A05:2025 – Injection | All queries go through Spring Data JPA repositories (parameterized under the hood) — no string-concatenated SQL anywhere in the codebase |
| 5 | **Repudiation** | A user denies performing a check-in/check-out or an admin denies a role change | A09:2025 – Security Logging & Alerting Failures | `SLF4J`/Logback logs authenticated actions with user identity + timestamp (`JwtAuthFilter`, service layer) |
| 6 | **Information disclosure** | Verbose error messages leak whether an email is already registered (user enumeration) | A09:2025 – Security Logging & Alerting Failures | Fixed: `AuthController` now returns a generic "Registration failed" / "Invalid email or password" regardless of cause; real exception logged server-side only |
| 7 | **Information disclosure** | JWT or DB secrets committed to source control or logged | A02:2025 – Security Misconfiguration | Secrets loaded via `${DB_PASSWORD}` / `${JWT_SECRET}` env vars, never hardcoded; `.gitignore` excludes `.env`; `JwtAuthFilter` no longer logs token contents |
| 8 | **Denial of service** | Attacker floods `/auth/login` or `/parking/check-in` with requests | A10:2025 – Mishandling of Exceptional Conditions | *(gap — add rate-limiting, e.g. Bucket4j, at the gateway or filter level)* |
| 9 | **Elevation of privilege** | A logged-in USER calls an ADMIN-only endpoint directly (e.g. `DELETE /api/admin/users/{id}`) by guessing the URL | A01:2025 – Broken Access Control | `@PreAuthorize("hasRole('ADMIN')")` on every admin endpoint in `AdminController`; Spring Security returns 403 by default-deny, verified live in the demo |
| 10 | **Elevation of privilege** | An OPERATOR account is created by a non-admin via the public registration endpoint | A01:2025 – Broken Access Control | Same fix as #3 — role is never taken from client input on the public path; only `AdminController.createUser()` (itself `@PreAuthorize`-gated) can set non-USER roles |

## Presentation notes
- Lead with #3 and #6 as your "we found a real bug" story — show the before/after (register as admin → fails now, generic error instead of enumeration leak).
- #2 and #8 are your honest, disclosed gaps — call them out proactively rather than waiting for Q&A to surface them; graders reward "we know what's missing" over a talk that implies everything is solved.
- Tie #4 directly to the SCA/SAST slide (A5/A6) — this is one of the "shared control" hand-off points into the DevOps half of the talk.
