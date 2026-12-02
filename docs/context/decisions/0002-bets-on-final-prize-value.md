# ADR-0002: Bets are on the final prize value, not on contestants

Status: Accepted (2026-12-02) — supersedes a wrong model built 2026-12-01

## Context
During the revival the vote feature was first rebuilt as **per-contestant
voting** (pick who wins; `voteCount` on `ContestContestant`; admin marks a
"winning contestant"). The owner corrected this: the two contestants of an
episode are a **team** playing together — there is no "winning contestant".
What people predict is the **final prize value the team wins** — exactly the
ladder (0–50000 €) that the app's very first prototype (`VotePage.jsx`,
free-text `option`) had been built around.

## Decision
- `Vote` = `(username, contestId, prize, date)` — one bet per user per
  contest on a single ladder value.
- `PrizeLadder.VALUES` is the single source of truth for allowed values,
  shared by the bet endpoint and the admin result endpoint.
- `ContestContestant` is purely team membership (`isSuperJoker` flag); no
  counters, nothing voted on.
- `Contest.prize` is repurposed as **the published result** (NULL until the
  episode is resolved); it is no longer accepted at contest creation.

## Rejected alternative (for the record)
Per-contestant voting with a denormalized `voteCount` on the join entity and
a `winnerContestantId` on `Contest`. Implemented and then reverted when the
domain was clarified. If anyone is tempted by git archaeology: that model
implies contestants compete with each other — they don't.

## Consequences
- DB migration was needed (old `vote` table had `contestantid NOT NULL`).
- The bet's "rightness" is a simple `myBet === contest.prize` comparison.
- The ladder could theoretically change if the show changes its prize
  structure — it's one constant to edit (`PrizeLadder`) plus the frontend
  copy in `ContestContestantDetail.jsx`.
