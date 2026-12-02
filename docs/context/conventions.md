# Working conventions

## Backend
- **Constructor injection only.** No `@Autowired` fields (there was a
  field+constructor double-injection cleanup pass in Dec 2026; don't reintroduce it).
- **Errors:** throw `AppException(message, HttpStatus)` — `GlobalExceptionHandler`
  renders it as `{ "message": ... }`. User-facing messages are **in Portuguese**.
  404 = not found, 409 = duplicate/state conflict, 400 = validation.
- **DTOs:** Lombok `@Data @Builder`; entities stay hand-written (the original
  code style) — don't convert entities to Lombok without a reason.
- **Authorization:** URL rules in `SecurityConfig` (POST `/auth/**` public,
  GET `/contests|/contestants` public, `/vote/**` USER/ADMIN,
  PUT `/contests/result/**` ADMIN) *plus* `@PreAuthorize` on sensitive methods
  (`@EnableMethodSecurity` is on — it was once silently missing; keep it).
- **Identity:** controllers take `Authentication` and use `getName()`; never
  trust usernames/roles from request bodies.
- **Config:** everything secret or environment-specific goes through
  `${...}` placeholders sourced from `.env` (see `.env.example`); no secrets
  in `application.properties`.
- **DB:** **Flyway owns the schema** (ADR-0011). Schema changes are new
  `V{N}__description.sql` files in `voting-backend/src/main/resources/db/migration/`
  — never edits to applied files, never live `psql` edits of a Flyway-managed
  database. Hibernate runs with `ddl-auto=validate`: if your entity mapping
  and the migrations disagree, startup fails loudly — that is the point.
  Service-level rules are always backed by real DB constraints where
  possible (unique indexes etc.).

## Frontend
- **All HTTP through `helpers/axios_helper.jsx`** (`request(method, url, data)`)
  — it attaches the JWT. Never use raw `fetch` (there was a whole cleanup pass
  for that; the auth-required endpoints 401 raw fetches).
- **Auth state** lives in localStorage: `auth_token`, `auth_username`,
  `auth_role` (managed via `setAuthHeader`/`setAuthUser`/`logout` helpers).
  Role is captured at login time — role changes in the DB require re-login.
- **UI language is Portuguese.**
- **Theme classes:** `bg-custom`, `text-custom`, `btn-custom`, cards with
  `border-warning` + `card-header bg-custom`. Follow the existing card idiom.
- **Tests:** Vitest + Testing Library. Mock `../helpers/axios_helper`
  (`request`, `getAuthUser`) and `../pages/Layout`; wrap routed components in
  `MemoryRouter` + `Route` (params need the route, not just the router).
  Locale-format numbers with the same `toLocaleString('pt-PT')` call the
  component uses.

## Process
- Commits: lowercase, short, one concern per commit (matches existing history).
- Branching: `dev` is mainline; work happens on feature branches → PR into
  `dev`; CI (backend tests + frontend lint/test/build) must pass.
- When a decision is made (especially one that reverses a previous one), add
  or update an ADR in `docs/context/decisions/` in the same effort.
- `docs/context/state.md` tracks known gaps — update it when you close or
  discover one.
