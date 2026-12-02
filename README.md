# voting-app

A personal app for tracking episodes of RTP's *Joker* TV show. Contests (show
episodes) can be created manually or are picked up automatically from the
RTP schedule, and registered users bet on the final prize value the
contestants' team will win. Once an admin publishes the actual result,
everyone sees whether their bet was right.

> **Working on this repo (humans and AI agents alike)?** Start with
> [`AGENTS.md`](AGENTS.md) and the project context in
> [`docs/context/`](docs/context/) — domain model, conventions, the decision
> log, and the current list of known gaps.

## Stack

| Piece | Tech |
|---|---|
| Backend | Spring Boot 3.5 (Java 21), JPA/Hibernate, PostgreSQL, JWT auth |
| Frontend | React 19, Vite 7, React Router 7, Bootstrap 5, Axios |
| Database | PostgreSQL 16 (via Docker Compose, with pgAdmin) |

## Project layout

```
voting-backend/   Spring Boot REST API (port 8000)
voting-frontend/  React SPA (port 5173)
docs/             DB diagram + run notes
```

## Prerequisites

- Java 21+ JDK — on Fedora 45 only JDK 25 is packaged, and it compiles the
  Java 21 target fine: `sudo dnf install java-25-openjdk-devel`
  (the plain `java-25-openjdk` package is a JRE and is *not* enough)
- Node.js 18+ (developed with Node 24)
- Docker + Docker Compose (for PostgreSQL and pgAdmin)

## Running it

### 1. Database

```bash
cd voting-backend
cp .env.example .env        # then edit the values (see below)
docker compose up -d        # starts postgres + pgadmin
```

`.env` values:

| Variable | Purpose |
|---|---|
| `POSTGRES_DB` / `POSTGRES_USER` / `POSTGRES_PASSWORD` | PostgreSQL credentials (shared by the container and the app) |
| `PGADMIN_DEFAULT_EMAIL` / `PGADMIN_DEFAULT_PASSWORD` | pgAdmin login (http://localhost:8080) |
| `JWT_SECRET` | signing key for auth tokens — generate with `openssl rand -base64 48` |
| `JWT_EXPIRATION_SECONDS` | token lifetime (defaults to 3600) |

The `.env` file is gitignored; never commit real secrets. The JWT secret that
was previously hardcoded in `application.properties` should be considered
compromised — always generate a fresh one.

### 2. Backend

```bash
cd voting-backend
./mvnw spring-boot:run
```

The API listens on http://localhost:8000. **Flyway** owns the schema
(ADR-0011): on startup it applies `db/migration/V*.sql` in order — existing
databases are baselined at V1, fresh ones build from it — and Hibernate only
*validates* the result (`ddl-auto=validate`, overridable via `DDL_AUTO`).
Schema changes are new versioned SQL files, never live database edits.

### 3. Frontend

```bash
cd voting-frontend
npm install
npm run dev
```

Open http://localhost:5173, register an account, and start voting.

## Tests

```bash
# Backend (unit tests, no database required)
cd voting-backend && ./mvnw test

# Frontend
cd voting-frontend && npm test
```

### CI

GitHub Actions (`.github/workflows/ci.yml`) runs the backend test suite and the
frontend lint + test + build on every pull request and push to `dev`/`main`.
To make the checks block merging, enable branch protection in
**Repo settings → Branches → Add branch ruleset** for `dev`:

- Branch target: `dev`
- Require status checks to pass: **Backend tests** and **Frontend tests**

## How betting works

- The two contestants in a contest (the main player and the Super Joker) are a
  **team** playing the same episode — there is nothing to choose between them.
- What users bet on is the **final prize value the team wins**, restricted to
  the show's ladder: **0€, 200€, 500€, 1.000€, 3.000€, 10.000€, 50.000€**.
- Each user may place **one bet per contest** (enforced in the service layer
  and by a DB unique constraint on `(username, contestId)`).
- The bet UI lives in the contest detail page ("Aposta no Resultado"); after
  betting you see your value until the episode airs.
- When the episode has aired, an **admin publishes the result** — the actual
  final prize ("Publicar Resultado" section on the detail page). Everyone then
  sees the result and, if they bet, whether they were right
  ("Acertaste! ✔" / "Erraste ✘"). Betting closes automatically once the result
  is published.
- A daily scheduled job (`ContestScraperService`) checks RTP's EPG at 06:00 and
  creates a contest automatically when a *Joker* episode airs that day.

### Promoting an admin

Accounts register as plain users and can only browse contests and place
bets. To make yourself admin (managing contests, publishing results):

```bash
podman exec -it my_postgres psql -U apostas -d joker \
  -c "UPDATE users SET role='ADMIN' WHERE username='diogo';"
```

(With Docker use `docker exec` instead. Log in again afterwards so the
frontend picks up your role.)

## Auth abuse protections

- **Login:** 5 failed attempts for the same identifier+IP lock it out for
  15 minutes (HTTP 429); a successful login clears the counter.
- **Registration:** max 3 accounts per IP per hour; usernames are 3-32 chars
  (`a-z0-9_.-`), emails must be valid and unique, passwords at least 8 chars.
- The `role` field was removed from the registration payload — everyone signs
  up as `USER`; admins are promoted manually in the database.

## API overview

| Endpoint | Auth | Description |
|---|---|---|
| `POST /auth/register`, `POST /auth/login` | public | create account / get JWT (rate limited) |
| `GET /contests`, `GET /contests/{id}` | public | list / detail (includes vote counts and winner) |
| `POST /contests/create`, `PUT /contests/edit/{id}`, `DELETE /contests/delete/{id}` | admin | contest CRUD |
| analogous `/contestants/...` and `/contest-contestants/...` routes | admin | contestant CRUD |
| `PUT /contests/result/{id}` | admin | publish the final prize value (`{ prize }`) |
| `POST /vote` | user | place a bet (`{ contestId, prize }`; username comes from the token) |
| `GET /vote/my?contestId=…` | user | your vote in a contest (204 if none) |
