# ADR-0005: Secrets in .env; explicit annotation processors for modern JDKs

Status: Accepted (2026-12-01/02)

## Context
Two unrelated build/config decisions, recorded together because they both
came out of the revival's hygiene pass.

**Secrets:** the JWT signing secret was hardcoded (and committed) in
`application.properties`. Worse, `JwtService` never read it — it read
`security.jwt.token.secret-key` with a literal `"secret-key"` fallback, so
tokens were signed with a known constant. Token expiry was hardcoded 10h.

**Build:** the dev machine moved to JDK 25. Since JDK 23, `javac` no longer
discovers annotation processors from the classpath by default, so Lombok /
MapStruct silently stopped running under JDK 25 (only noticed because
recompilation was triggered).

## Decision
- All secrets/env-specific values flow through `${...}` placeholders from a
  gitignored `.env` (committed `.env.example` documents them).
  `app.jwt.secret` (via `JWT_SECRET`) has **no default** — startup fails fast
  if missing. Expiry default 1h (`JWT_EXPIRATION_SECONDS`).
- The previously committed secret is **burned** — generate fresh ones.
- `maven-compiler-plugin` declares `annotationProcessorPaths` explicitly
  (Lombok ≥ 1.18.42, MapStruct 1.6.3, `lombok-mapstruct-binding`), so the
  build works on any JDK ≥ 21 regardless of classpath discovery rules.

## Consequences
- Fresh clones need `cp .env.example .env` before running — documented in
  README and surfaced by fail-fast startup.
- Upgrading Lombok/MapStruct means editing both the dependency and the
  processor path (keep versions in the shared pom properties).
