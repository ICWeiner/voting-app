# ADR-0008: No @EnableWebMvc — let Spring Boot own MVC configuration

Status: Accepted (2026-12-02)

## Context
The home page showed "Invalid Date" for every contest. The API was returning
`java.time` values as **arrays** (`"startDateTime": [2026,12,2,21,0]`),
because `WebConfig` carried `@EnableWebMvc`. That annotation makes Spring
Boot's `WebMvcAutoConfiguration` back off, and the hand-rolled MVC
configuration builds its own message converters whose ObjectMapper does not
get Boot's Jackson defaults — notably `WRITE_DATES_AS_TIMESTAMPS=false` and
the JSR-310 ISO-8601 formatting. So every `LocalDateTime`/`LocalDate` has
serialized as an array since the original code; the bug was pre-existing,
just unnoticed until the app was actually used.

## Decision
Remove `@EnableWebMvc` from `WebConfig` (the CORS filter bean does not need
it). Spring Boot's auto-configured MVC + ObjectMapper now handle date
serialization as ISO-8601 strings. A `@JsonTest` regression test
(`JsonDateFormatTest`) pins both `LocalDateTime` and `LocalDate` output.

## Consequences
- If custom MVC configuration is ever genuinely needed, use
  `WebMvcConfigurer` implementation beans instead of `@EnableWebMvc`, and
  re-check date serialization (the test will catch it).
- Every date field in the API changed wire format in this commit — frontend
  code already parses ISO strings (`new Date(...)`), so no frontend change
  was needed; any external consumer would notice.
