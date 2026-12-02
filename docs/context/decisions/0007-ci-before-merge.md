# ADR-0007: CI runs before merge into dev

Status: Accepted (2026-12-01)

## Context
`dev` is mainline; PRs merge into it. The owner wanted tests to gate merges.

## Decision
`.github/workflows/ci.yml` runs on every PR and push to `dev`/`main`:
- **Backend tests** — Temurin 21, Maven cache, `./mvnw test`
- **Frontend tests** — Node 24, `npm ci` → lint → test → build

Merging is enforced by a **GitHub branch ruleset** on `dev` requiring both
status checks. The ruleset is a one-time manual step in repo settings
(Workflows cannot self-install branch protection; the `gh` CLI was not
available locally).

## Consequences
- The ruleset must be configured once by a repo admin; until then CI is
  advisory only.
- Jobs are unit-test-only, so they are fast (~2 min) and need no services
  (see ADR-0006).
