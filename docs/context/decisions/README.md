# ADR index

Numbered, oldest first. Format: Context → Decision → Consequences.
When a new decision reverses an old one, supersede the old file's status
rather than deleting it.

| # | Decision | Status |
|---|---|---|
| 0001 | Contests are auto-discovered from RTP's EPG | Accepted (pre-existing, kept) |
| 0002 | Bets are on the final prize value, not on contestants | Accepted (supersedes a rejected attempt) |
| 0003 | The result is published manually by an admin | Accepted |
| 0004 | Auth abuse protections: rate limits, forced USER role | Accepted |
| 0005 | Secrets in .env; explicit annotation processors for modern JDKs | Accepted |
| 0006 | Test strategy: pure unit tests, no DB dependency | Accepted |
| 0007 | CI runs before merge into dev | Accepted |
| 0008 | No @EnableWebMvc — Spring Boot owns MVC config (ISO dates) | Accepted |
| 0009 | Users bet, admins manage; clean 403 for role denial | Accepted |
| 0010 | Security audit remediation (H-1, H-2, M-3..M-7, L-6) | Accepted |
| 0011 | Flyway owns the schema (baseline V1, ddl-auto=validate) | Accepted |
