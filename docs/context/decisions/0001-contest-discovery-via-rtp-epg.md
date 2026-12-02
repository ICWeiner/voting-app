# ADR-0001: Contests are auto-discovered from RTP's EPG

Status: Accepted (pre-existing design, kept during the 2026-12 revival)

## Context
Contests = episodes of RTP's Joker show. Episodes appear in RTP's public EPG
JSON (`/EPG/json/rtp-channels-page/list-grid/tv/1/{date}`) before they air.

## Decision
A scheduled job (`ContestScraperService`, cron `0 0 6 * * ?`) fetches today's
schedule, looks for programs named "joker" in the afternoon/evening blocks and
creates a Contest with the broadcast start time as `startDateTime`. Title
defaults to the episode title (TODO in code: episode number not captured).

## Consequences
- No manual entry needed for routine episodes; manual creation still exists.
- Fragile to RTP changing their EPG format; failures are logged, not retried.
- The scraper creates the contest but knows nothing about the team —
  contestants are still entered manually (or via the create form).
