# Current state (updated 2026-12-02)

## Working end to end
- Register / login / logout, with abuse protections (see ADR-0004)
- Contest + team CRUD (create/edit/delete forms, list on home page)
- Betting on the prize ladder, one bet per user per contest
- Admin publishes the result; users see Acertaste/Erraste; betting closes
- Auto-discovery of episodes via RTP EPG scraper (daily 06:00)
- CI: backend + frontend jobs on PR/push to `dev`/`main`
- Tests: backend 23 (pure unit, no DB needed), frontend 14 (Vitest)

## Known gaps / dead UI (deliberately parked)
- **Layout top bar** — search and the ❓🔔⚙️👤 icons now route to
  "Brevemente" placeholders (`/soon/pesquisa`, `/soon/faq`, …). The real
  features have no backend yet.
- **HomePage "Estatísticas" card** — placeholder pointing at
  `/soon/estatisticas`; real aggregations don't exist yet.
- **Styling debt** — `NavBar` (the App-level one) uses inline styles; the
  two navbars (App-level + Layout top bar) are planned to merge.
- Delete/edit confirmations are `window.confirm`/`alert` (acknowledged TODOs).
- No community view of bets (how many users picked each value) — the data
  exists, only presentation is missing.

## Theme
- **Dark mode** (Dec 2026): Bootstrap 5.3 color modes. An inline script in
  `index.html` applies the theme before React mounts — explicit user choice
  in localStorage (`theme`) wins, otherwise the system `prefers-color-scheme`,
  otherwise light. `ThemeToggle` (🌙/☀️ in the Layout top bar) flips and
  persists it. Brand colors live as CSS variables in `Home.css`
  (`--brand`, `--brand-text`) with dark variants; card surfaces use
  `bg-body-tertiary`, **not** `bg-light` (which does not flip with the theme).

## Parked ideas (rough priority)
1. **Community tally** per prize value on the detail page (cheap, data exists).
2. **Merge the two navbars** and restyle the remaining inline-styled pieces.
3. **Result scraping** from RTP instead of manual publish (scraper infra exists).
4. History / ranking / stats pages (needs new endpoints).
5. **Internet-facing deployment on the homelab** — see the prerequisites below.

## Internet-facing deployment prerequisites (homelab experiment)
Before exposing the app beyond localhost (ADR-0010 records what was accepted
for the laptop-only threat model and what must change):
- reverse proxy with **TLS** in front of the backend (Caddy/nginx);
- `TRUST_XFF=true` **only** when that proxy overwrites `X-Forwarded-For` —
  the default `false` is what stops clients spoofing their rate-limit key;
- bind the backend and Postgres to **loopback** (or firewall them);
- revisit account-enumeration trade-offs (M-1/M-2 in ADR-0010);
- rotate any credentials that ever lived in git history (done Dec 2026 for
  the admin seed); consider a startup check refusing dev/seed passwords
  outside a dev profile.

## Environment quirks (this machine)
- Fedora 45 ships **JDK 25 only** — fine, it compiles the Java 21 target
  (plain `java-25-openjdk` is a JRE without javac; the `-devel` package is
  required).
- Docker is not installed; **Podman** runs the Postgres container instead
  (`podman run ... docker.io/library/postgres:16`, container `my_postgres`,
  same credentials as `.env`). Compose (incl. pgAdmin) is unavailable without
  installing `podman-compose`.
- DB seed for local testing: an ADMIN account exists (see your local
  `voting-backend/.env` note — credentials are deliberately NOT tracked in
  this repo); contest 1 resolved at 3000 €.

## Gotchas learned the hard way
- `@EnableWebMvc` silently disables Spring Boot's Jackson defaults — dates
  became arrays and the frontend showed "Invalid Date" (fixed, ADR-0008;
  pinned by `JsonDateFormatTest`).
- **Role-denied requests used to come back as 401:** the default access
  denied handler `sendError(403)`s, the container dispatches to `/error`,
  the JWT filter skips ERROR dispatches (OncePerRequestFilter default), and
  the entry point rewrites the response as anonymous. Fixed with a custom
  `UserAccessDeniedHandler` + `/error` permitAll (ADR-0009).
- `psql -c "a; b; c"` runs as **one transaction** — an error in the last
  statement rolls back the earlier ones (this silently undid a migration once).
  Run migrations as separate `psql -c` calls. (Historical — schema changes
  now go through Flyway files, ADR-0011.)
- Recent PostgreSQL point releases (16.16+) make `pg_dump` emit
  `\restrict`/`\unrestrict` psql meta-commands; strip them before using a
  dump as a Flyway migration (they are not valid JDBC SQL).
- Don't run a dev server through `cmd | grep | head -N` — when `head` exits,
  SIGPIPE kills the server mid-startup (cost a Flyway test run once).
- `pkill -f "pattern"` matches your own shell command line — use a bracket
  trick like `pkill -f "ApostasApplica[t]ion"`.
- JDK 23+ ignores classpath annotation processors; the pom declares them
  explicitly (ADR-0005) — keep that config when touching the build.
