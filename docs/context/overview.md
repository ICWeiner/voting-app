# Project overview

**What this is:** a personal app for RTP's *Joker* game show. Each episode is a
"contest"; the two contestants form a **team**. Registered users bet on the
final prize value the team wins. When the episode airs, an admin publishes the
actual result and everyone sees whether their bet was right.

**Stack**

| Piece | Tech |
|---|---|
| Backend | Spring Boot 3.5 (Java 21 target), JPA/Hibernate, PostgreSQL 16, JWT auth |
| Frontend | React 19, Vite 7, React Router 7, Bootstrap 5, Axios |
| Infra | PostgreSQL via Docker/Podman Compose; GitHub Actions CI |

**Repo layout**

```
voting-backend/   Spring Boot REST API (port 8000)
voting-frontend/  React SPA (port 5173)
docs/             context/ (this folder), db diagram, run notes
.github/          CI workflow (backend + frontend jobs)
```

**Run / test / CI instructions** live in the root `README.md` — kept in sync
there; this file stays conceptual.

**Where things live (hot paths)**

| Concern | Backend | Frontend |
|---|---|---|
| Auth | `AuthController`, `UserService`, `JwtService`, `AuthRateLimiter`, `SecurityConfig` | `AuthForm`, `LoginRegisterPage`, `NavBar` |
| Contests / team | `ContestContestantController`, `ContestContestantService` | `HomePage`, `Create/EditContestContestantForm`, `ContestContestantDetail` |
| Bets & results | `VoteController`, `VoteService`, `Contest.prize`, `PrizeLadder` | `ContestContestantDetail` ("Aposta no Resultado" + admin publish) |
| Episode discovery | `ContestScraperService` (RTP EPG, daily 06:00 cron) | — |
| HTTP from the SPA | — | `helpers/axios_helper.jsx` (all calls go through `request()`) |

**Decision log:** `decisions/` (ADRs, oldest first). **Current gaps and parked
ideas:** `state.md`. **How we write code:** `conventions.md`.
