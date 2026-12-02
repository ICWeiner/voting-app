# ADR-0010: Security audit remediation

Status: Accepted (2026-12-02)

## Context

A full external security audit (read-only source review + black-box testing)
found no authentication bypass, injection, XSS or mass-assignment issues, but
flagged two High findings, seven Medium ones and assorted Low/Info items. The
owner chose what to patch; the rest is consciously accepted for the current
threat model (personal, laptop-bound deployment).

## Patched

- **H-1 rate-limit bypass via spoofed `X-Forwarded-For`** — the limiter
  trusted the header unconditionally and no proxy sits in front. Now:
  `clientIp()` uses `remoteAddr` unless `app.auth.trust-forwarded-for=true`
  (env `TRUST_XFF`) is explicitly enabled for a reverse-proxy deployment;
  login failures are additionally counted **per identifier alone**
  (10 / 15 min) so rotating the IP/key no longer defeats the lockout.
- **M-4 unbounded limiter memory** — identifier capped at 254 chars
  (`CredentialsDto`); limiter maps are swept when they exceed 5000 keys.
- **H-2 published admin credential** — the seed credentials documented in
  `state.md` were pushed to the public repo. Password rotated (new one only
  in the local gitignored `.env`), docs scrubbed, and the not-yet-merged
  commit rewritten so the credential never lands in the remote history.
  Anyone with an old clone should rotate as well.
- **M-3 no DB uniqueness on users** — `uk_users_username` / `uk_users_email`
  unique constraints added; a concurrent duplicate registration now surfaces
  as a clean 409 via `DataIntegrityViolationException` handling.
- **M-5 results not write-once** — re-publishing a published result now
  returns 409 ("O resultado deste concurso já foi publicado."); corrections
  would need an explicit audited flow that doesn't exist yet.
- **M-6 client errors returned as 500** — dedicated handlers added for
  malformed bodies, wrong path-variable types and integrity violations;
  `AccessDeniedException` from method security now maps to a clean 403
  instead of falling into the catch-all.
- **M-7 contest deletion cascaded into shared contestants** — deleting a
  contest now removes only its votes and join rows; `Contestant` rows are
  never deleted there.
- **L-6 failed registrations consumed the signup quota** — the counter is now
  only incremented after a successful insert.

## Consciously accepted (not patched)

- **M-1/M-2 account enumeration** (distinct "Unknown user" vs "Invalid
  password", and duplicate-username/email registration messages): the lockout
  changes mean the enumeration chain can no longer be turned into unlimited
  brute force, and generic messages would wreck the UX of a small
  friends-and-family app. Revisit if the app becomes internet-facing.
- **Low/Info tier**: localStorage tokens (no XSS sink exists to pair with
  them), dependency CVEs (audited as unreachable in our code paths),
  plaintext HTTP on all interfaces, no token revocation, unpinned CI actions,
  request-payload logging behind a DEBUG flag. All deferred; most become
  relevant only for the planned public deployment.

## Future: internet-facing deployment (homelab)

When the app becomes reachable from the internet, re-open this list. Minimum
prerequisites recorded in `state.md`: reverse proxy with TLS, `TRUST_XFF=true`
**only** behind that proxy, loopback binding for backend/Postgres, and
revisiting the enumeration trade-off above.
