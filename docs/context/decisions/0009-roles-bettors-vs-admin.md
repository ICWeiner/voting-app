# ADR-0009: Role-based capabilities — users bet, admins manage

Status: Accepted (2026-12-02)

## Context
Previously any authenticated user could create, edit and delete contests
(`anyRequest().authenticated()` covered the mutations), and the UI showed
management buttons to everyone. The owner's intent: regular users are pure
bettors — they look at contests and bet on the final prize of open ones;
only the admin (the owner) manages episodes and publishes results.

While implementing this, a second, latent bug surfaced: a **role-denied
request returned 401** (indistinguishable from "not logged in") instead of
403. Root cause (confirmed with a security TRACE): the default
`AccessDeniedHandlerImpl` responds via `sendError(403)`, which triggers the
container's error dispatch to `/error`; `OncePerRequestFilter` (our JWT
filter) does not run on ERROR dispatches, so `/error` arrived as anonymous,
was denied by `anyRequest().authenticated()`, and the authentication entry
point overwrote the response with 401 "Unauthorized path".

## Decision
- **Authorization matrix** (URL rules in `SecurityConfig`, backed by
  `@PreAuthorize` on sensitive methods):
  - anonymous: browse contests (`GET /contests/**`, `/contestants/**`),
    register/login
  - USER/ADMIN: bet (`/vote/**`)
  - ADMIN only: all `POST/PUT/DELETE` on `/contests/**`, `/contestants/**`,
    `/contest-contestants/**` (including result publishing)
- **Frontend mirrors it:** management buttons render only for
  `auth_role === "ADMIN"`, and the create/edit routes are wrapped in a
  `RequireAdmin` guard (defense in depth — the backend is the real gate).
- **Clean 403s:** a dedicated `UserAccessDeniedHandler` writes the 403 JSON
  directly (no `sendError`), plus `/error` is `permitAll` so container error
  dispatches (any `sendError`, e.g. 404s) can no longer be rewritten to 401.

## Consequences
- Everyone must log out/in once after their role changes in the DB (the
  role is cached in localStorage at login).
- A 403 body now tells the frontend "Sem permissão para efetuar esta
  operação." — distinct from 401 "log in first".
- If a USER-role account ever needs management rights, promote via SQL.
