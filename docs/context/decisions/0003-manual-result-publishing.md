# ADR-0003: The result is published manually by an admin

Status: Accepted (2026-12-02)

## Context
"Was I right?" requires the actual final prize of the episode. RTP does not
publish structured results in an easily consumable way (unlike the EPG), so
there is no reliable automatic source *yet*.

## Decision
An ADMIN publishes the result: `PUT /contests/result/{id}` with `{ prize }`
(service validates the ladder, ADMIN-only via URL rule + `@PreAuthorize`).
The frontend shows an admin-only "Publicar Resultado" select on the detail
page. Once `Contest.prize != null`:
- betting is closed (backend 409 + UI hidden),
- everyone sees the result and their own Acertaste/Erraste outcome.

## Rejected / deferred alternatives
- **Scrape the result automatically** — deferred; the scraper infra exists
  (ADR-0001) but there is no known structured source.
- **Auto-close betting after `endDateTime`** — rejected: the relevant trigger
  is "result known", not "show ended".

## Consequences
- The app depends on a human (the owner, ADMIN) remembering to publish.
- Admin accounts are created by DB promotion, never self-service (ADR-0004).
