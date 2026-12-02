# Domain model

## Glossary

- **Joker** — RTP's daily game show this app tracks.
- **Contest** — one episode of the show. Created manually or auto-discovered
  from RTP's EPG by `ContestScraperService`.
- **Team** — the two contestants of an episode play *together*: the
  **Concorrente Principal** and the **Super Joker** (`ContestContestant.isSuperJoker`).
  They do **not** compete against each other.
- **Prize ladder** — the only values anyone may bet on or publish:
  **0, 200, 500, 1000, 3000, 10000, 50000 €** (`PrizeLadder.VALUES`).
- **Bet** — a user's prediction of the **final prize value the team wins**.
- **Result** — the actual final prize value, published by an admin on
  `Contest.prize`. `NULL` means the episode hasn't been resolved yet.

## Entities

- `Contest` — episode. `prize` doubles as *the published result*: it is NULL
  at creation (you cannot know the outcome beforehand) and only ever set by
  the admin "publish result" flow.
- `Contestant` — a person appearing on the show.
- `ContestContestant` — team membership (composite key, `isSuperJoker` flag).
  Purely informational; no counters, no voting on contestants.
- `Vote` — one bet: `(username, contestId, prize, date)`.
- `User` — `ROLE_USER` or `ROLE_ADMIN`. Everyone registers as USER; admins are
  promoted manually in the DB (see README).

## Invariants

1. **One bet per user per contest** — service check + DB unique constraint
   `uk_vote_username_contest (username, contestid)`.
2. **Bets only on ladder values** — `PrizeLadder.isValid`, else 400.
3. **Betting closes when the result is published** — backend rejects bets with
   409 once `Contest.prize != null`; the frontend also hides the form.
4. **The bet's owner comes from the JWT**, never from the request body.
5. **`Contest.prize` is write-once through the admin flow only** —
   `PUT /contests/result/{id}` (ADMIN); create/edit contest endpoints never
   touch it.
6. The result must also be on the ladder (admin publish validates).

## Lifecycle of a contest

```
created (prize NULL) → users bet on ladder values → episode airs
→ admin publishes result → betting closed, everyone sees Acertaste/Erraste
```
