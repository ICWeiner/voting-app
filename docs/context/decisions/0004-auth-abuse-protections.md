# ADR-0004: Auth abuse protections

Status: Accepted (2026-12-02)

## Context
"Basic register/login abuse mechanisms should exist" (owner requirement). An
audit of the auth path found two real vulnerabilities beyond the missing
limits:
1. `SignUpDto` carried a **settable `role`** that `register()` honored —
   anyone could self-register as ADMIN.
2. `@PreAuthorize` was **silently inert** because `@EnableMethodSecurity` was
   missing; URL rules had been doing all the actual authorization.

## Decision
- **Forced role:** `role` removed from `SignUpDto`; the mapper ignores it;
   `register()` sets `USER` unconditionally. Admins are promoted by SQL
   (documented in the README).
- **Rate limiting** (`AuthRateLimiter`, in-memory):
  - login: 5 failures per (identifier + client IP) within 15 min → 429
    lockout; success clears the counter.
  - registration: 3 accounts per IP per hour → 429.
  - client IP from `X-Forwarded-For` first hop, else `remoteAddr`.
- **Validation:** username `3–32 [a-zA-Z0-9_.-]`, valid + unique email,
  password ≥ 8 chars; bean-validation failures return 400 with the first
  field message (Portuguese) via `MethodArgumentNotValidException` handling.
- `@EnableMethodSecurity` enabled; sensitive methods carry `@PreAuthorize`
  **in addition to** URL rules (defense in depth — and the method annotations
  only work because the annotation is enabled).

## Consequences
- The limiter is per-process memory — a single-instance deployment only.
  Multi-instance would need a shared store; acceptable for a personal app.
- Lockouts expire on their own; there is no admin unlock (restart clears).
