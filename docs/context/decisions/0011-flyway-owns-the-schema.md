# ADR-0011: Flyway owns the schema

Status: Accepted (2026-12-02)

## Context

Until now the schema was managed by `spring.jpa.hibernate.ddl-auto=update`
with `db.sql` as a hand-maintained reference. That worked for solo
development, but it bit twice during the December 2026 revival: the
bet-on-prize reshape required manual `psql` surgery (drop/recreate the
`vote` table; drop dead columns Hibernate would never remove), and one
migration silently rolled itself back because multiple `psql -c` statements
run as a single transaction. With a homelab deployment planned, ad-hoc
schema edits stop being acceptable.

## Decision

- **Flyway** (`flyway-core` + `flyway-database-postgresql`, versions managed
  by Spring Boot) runs on startup and owns the schema:
  `voting-backend/src/main/resources/db/migration/`.
- **`V1__baseline.sql`** is a verbatim `pg_dump --schema-only` of the live
  development database (2026-12-02, post-reshape), minus the
  `\restrict`/`\unrestrict` psql meta-commands that recent PostgreSQL point
  releases emit and Flyway cannot execute. It is **immutable** after being
  applied.
- **Every future schema change is a new `V{N}__description.sql` file** —
  never an edit to an applied one, and never a live `psql` edit of a
  Flyway-managed database.
- **`spring.flyway.baseline-on-migrate=true`**: databases that predate Flyway
  (like the local container) are baselined at V1 and skip it; fresh
  databases build from V1 directly. Both paths verified 2026-12-02.
- **`ddl-auto` flips from `update` to `validate`** (env-overridable via
  `DDL_AUTO` for emergencies): Hibernate now *checks* the schema instead of
  mutating it, so entity/migration drift fails loudly at startup.

## Consequences

- Schema changes become a deliberate step: write the SQL file, restart,
  Flyway applies it in order, Hibernate validates the entity mappings
  against the result.
- `db.sql` is superseded as documentation — the migration folder is the
  source of truth (a note to that effect was added to `db.sql`).
- Fresh clones and the future homelab instance get identical, auditable
  schemas; the psql-single-transaction gotcha is retired from the workflow
  (still documented in `state.md` for history).
- Local dev note: a brand-new local database must exist (e.g.
  `CREATE DATABASE joker;`) before the app starts; Flyway then builds it.
