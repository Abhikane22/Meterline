# Architecture

```mermaid
flowchart LR
  Browser[React + TypeScript / Vite] -->|same-origin /api| Vercel[Vercel static SPA + rewrites]
  Vercel -->|/api/*| API[Spring Boot on Railway]
  API --> Models[Model catalogue service]
  API --> Estimate[Deterministic cost engine]
  Models --> MySQL[(Railway MySQL)]
  API --> Reports[Saved reports and leads]
  Reports --> MySQL
  API -. optional, disabled in production .-> Gemini[Gemini Interactions API]
  API -. optional configuration .-> Resend[Resend email API]
```

## Request and data flows

- The React client uses relative `/api` URLs. Vercel rewrites `/api/:path*` to the Railway backend; the Vite dev server proxies `/api` to local Spring Boot. Client-side routes use the SPA fallback.
- `GET /api/v1/models` reads the active catalogue from MySQL. The current production response contained 16 models during the 2026-12-27 smoke check.
- `POST /api/v1/cost-estimates` validates workload DTOs, reads model prices, and calculates costs without calling an LLM or persisting the estimate. Cost arithmetic and alternative selection live in `CostEstimationServiceImpl`.
- `POST /api/v1/workload-intake/interpret` is optional. When enabled and configured, Spring sends a JSON-encoded description to Gemini's Interactions API with a JSON schema and `store: false`. The output is deserialized and validated independently. Manual entry does not depend on Gemini.
- Production uses the `prod` Spring profile, Flyway migrations, then Hibernate schema validation. `V1__initial_schema.sql` creates `models`, `saved_reports`, and `leads`; production uses `ddl-auto=validate`. Local default configuration differs and uses Hibernate `update` with Flyway disabled.
- Saving a report stores the typed estimate JSON and a 192-bit random URL-safe public ID. A public lookup returns the report ID, timestamp, and estimate. It does not query or return lead fields. Anyone holding the URL can view the estimate and workload assumptions.
- Unsaved estimator draft state is held in React component/form state; there is no browser storage persistence across reloads. Only the explicit report-save endpoint persists a completed estimate.
- `docs/screenshots/` contains captured views of the landing page, catalogue, and optimizer intake state. They document those UI states; they do not serve as end-to-end test evidence or establish that a particular production request succeeded.
- If an email is submitted with a report, a separate lead row is written and the optional Resend service is called. Provider delivery has not been verified in production. Report and lead writes are not wrapped in one controller-level transaction, and the lead's report ID is not a database foreign key.

## Technology choices in the implemented system

- React, TypeScript, and Vite produce a static client bundle that Vercel can serve; relative `/api` requests let a rewrite connect the UI to Railway without a browser-visible API key.
- Spring Boot owns validation, catalogue reads, deterministic cost arithmetic, report persistence, and optional provider integrations behind a JSON API.
- MySQL stores catalogue, reports, and leads because these records survive application restarts. Flyway controls production schema changes and Hibernate validates the resulting schema at startup.
- Gemini is optional rather than part of the calculation path: schema-constrained intake can prepare drafts, but the Java validator checks the response and the cost engine still computes estimates.

## Production controls and trade-offs

- Gemini defaults to disabled and is confirmed disabled in production. There is no durable daily spend ledger or enforced $5/day cap. Do not enable Gemini until a fail-closed persistent cap is implemented and tested.
- If enabled in another environment, intake input is limited to 4,000 characters and 10 workload drafts by default. The client uses a 3-second connect timeout, 25-second read timeout, two attempts per configured model, a short retry delay, and a configured fallback model. These limit input/latency and provide retry behavior; they do not enforce a daily dollar budget.
- `RateLimitFilter` is an in-memory fixed-window limiter. By default it limits POST workload-intake and report-save requests to 10 per minute per `getRemoteAddr()` key. It does not coordinate replicas and does not rate-limit estimates or public report reads. End-user IP attribution through Vercel/Railway proxies has not been validated.
- Vercel provides a same-origin frontend API path; no wildcard CORS policy is required. Direct browser calls to Railway are not the intended client path.
- Production exposes Actuator health only, hides health details, and suppresses stack traces, messages, and binding errors. The live health response returned `UP` with liveness/readiness groups.
- MySQL is managed on Railway. V1 was previously verified against disposable MySQL 8.4.13; the live service's catalogue endpoint confirms application data access. Backup schedule and restore rehearsal still require dashboard evidence.
- Saved reports and leads have no implemented deletion/retention workflow. Public report IDs are unguessable, but reports are public to anyone with a link.
- The report page is client-rendered. Server-rendered report metadata, crawler-specific Open Graph previews, and dynamic social images do not exist.
- This system has not been load-tested. The process-local limiter, external email call in the request path, report retention, and database connection plan need operational review before scaling.

## Scale discussion: 10,000 reports per day

10,000 reports/day averages about 0.12 saves/second, but peak traffic and estimate/read volume matter more than the daily average. That target is a planning scenario, not a tested capacity claim. Before increasing replicas, move rate-limit state to a shared store or gateway, validate forwarded client identity, measure Hikari/MySQL connection totals across replicas, and load-test the actual report-save and public-read mix. Keep deterministic estimation stateless where possible, add request and database latency/error metrics, and set database pool limits from the managed MySQL connection budget. Move email delivery to a durable queue with retry/idempotency if provider latency affects report saves. Define backup/restore and report-retention operations. This architecture has not yet implemented those scaling measures, so no capacity estimate is claimed.

## Known schema note

The initial migration and `SavedReport` mapping declare two unique indexes for `saved_reports.public_id` (in addition to the unique column mapping). This is redundant and may produce duplicate-index warnings. It has not been changed in this documentation pass; a corrective schema migration would need a separate reviewed change.
