# AGENTS.md

Before changing anything in this repo, read the project context folder:
**[`docs/context/`](docs/context/)** — especially:

- [`domain.md`](docs/context/domain.md) — the data model and its invariants.
  **Read this before touching anything bet/vote/contest related.** The
  contestants are a *team*; users bet on the final *prize value*, not on a
  contestant (ADR-0002 — an earlier agent got this wrong).
- [`state.md`](docs/context/state.md) — what works, what's deliberately dead,
  parked ideas, and machine-specific gotchas (Podman, JDK 25).
- [`conventions.md`](docs/context/conventions.md) — how code is written here
  (constructor injection, `AppException` + Portuguese messages, all frontend
  HTTP through `axios_helper`, etc.).
- [`decisions/`](docs/context/decisions/) — why things are the way they are.

## Quick facts

- Spring Boot backend (`voting-backend/`, port 8000) + React/Vite SPA
  (`voting-frontend/`, port 5173); PostgreSQL from `.env` credentials.
- Run/test commands: root `README.md`.
- `mvn test` and `npm test` must stay green and must not require a running
  database (ADR-0006).
- Never commit secrets; `.env` is gitignored, `.env.example` documents the keys.
- Made a design decision? Record it as an ADR and update `state.md`.
