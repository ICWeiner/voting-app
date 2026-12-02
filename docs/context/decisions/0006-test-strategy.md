# ADR-0006: Test strategy — pure unit tests, no DB dependency

Status: Accepted (2026-12-01, reaffirmed 2026-12-02)

## Context
The original suite was a lone `@SpringBootTest` context-load stub. It needs a
live PostgreSQL, so `mvn test` failed on any fresh clone/CI runner without a
database — and it asserted nothing.

## Decision
- Backend: **Mockito-only service tests** (no Spring context, no DB).
  Covered: betting rules (ladder validation, duplicates, closed contests,
  unknown contest), result publishing, auth rate limiting, forced USER role,
  JWT roundtrip/tampering/expiry.
- Frontend: **Vitest + Testing Library**; the API layer is always mocked;
  routed components render under `MemoryRouter` with a real `Route`.
- CI (fresh GitHub runners, no services) can run everything: backend
  `./mvnw test`, frontend lint + test + build.

## Consequences
- JPA mappings and security wiring have **no automated coverage** —
  integration testing would need a DB service in CI (deferred deliberately;
  smoke-testing against the local Postgres is the manual stopgap).
- If full integration tests are ever wanted, add a `postgres` service
  container to the CI job and a dedicated `@SpringBootTest` profile — do not
  resurrect the DB-dependent default context test.
