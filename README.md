# Meterline

Meterline is a public planning calculator for estimating LLM API spend from workload assumptions and comparing modeled cost scenarios. It does not route live traffic and does not produce provider invoices. No login is required.

## Live application

- Frontend: <https://meterline-drab.vercel.app/>
- Backend health: <https://meterline-backend-production.up.railway.app/actuator/health>
- Model catalogue API: <https://meterline-backend-production.up.railway.app/api/v1/models>

The Vercel frontend proxies relative `/api/*` requests to the Railway backend. Direct navigation to client-side routes such as `/report/:id` is served by the React SPA. These production routes passed HTTP smoke checks on 2026-12-27.

## Current functionality and limits

- Browse a catalogue of 16 models with pricing provenance fields.
- Enter workloads manually and receive deterministic cost comparisons, alternatives, and modeled routing, cache, batch, and committed-capacity scenarios.
- Optional plain-English intake is implemented, but Gemini is disabled in production. Manual entry works without it. No persistent $5/day Gemini spend cap exists; do not enable AI intake until one is implemented and verified.
- Estimates are not saved automatically. Draft workload form state lives in browser memory and is lost on reload; a visitor can explicitly save a completed report and receive a public link. Anyone with the link can view the report assumptions and estimate.
- Lead capture and a Resend delivery integration are implemented. Production email delivery has not been verified; do not claim an email was delivered.
- Public reports render in the client. Report-specific crawler metadata and dynamic Open Graph images are not implemented.
- Pricing is a dated snapshot. Context thresholds, negotiated rates, taxes, retries, failed requests, and provider-specific behavior can make actual invoices differ. See [PRICING_SOURCES.md](PRICING_SOURCES.md).

## Engineering and product trade-offs

1. The cost engine is deterministic and separate from intake AI, so a Gemini outage does not block manual estimates; users supply more structured inputs themselves.
2. Relative `/api` calls keep the browser same-origin through Vercel, while the static SPA needs rewrite configuration for API and report routes.
3. Reports are shareable without accounts, which keeps the flow short but means anyone holding a public URL can read its workload assumptions and estimate.
4. A small MySQL-backed catalogue makes pricing provenance and model selection explicit, but the stored list-price snapshot can become stale and does not model every provider tier.
5. A process-local rate limiter is simple and dependency-free, but it is not coordinated across replicas and proxy-based client IP attribution is unverified.

## Local development

Requirements: Java 25+, Maven, Node.js 22, npm, and MySQL. Configure `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` in the backend process environment. Keep real values outside Git. Gemini defaults to disabled.

Copy the committed `backend/.env.example` to `backend/.env` only if you want a local environment file; the application does not automatically load that file. Export its variables in the shell before starting Spring Boot, or set them through your IDE. Never commit a real `.env` file.

Start the backend in one terminal from the repository root:

```sh
cd backend && mvn spring-boot:run
```

Start the frontend in another terminal from the repository root:

```sh
cd frontend && npm ci && npm run dev
```

Vite proxies `/api` to `http://localhost:8080`. The frontend client defaults to relative `/api` and contains no provider credentials.

## Checks

```sh
cd frontend && npm run lint && npm test && npm run build
cd backend && mvn test
```

The frontend build runs TypeScript project checks before Vite. Backend tests use test configuration/H2 rather than production MySQL. See [TESTS.md](TESTS.md) for the latest observed results and limits.

## Configuration and deployment

The frontend has no required secret environment variables and uses relative `/api` paths. For local backend configuration, see the placeholder-only [`backend/.env.example`](backend/.env.example); Spring Boot reads process environment variables and does not auto-load `.env`. Production uses Railway MySQL variables `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD`, with `SPRING_PROFILES_ACTIVE=prod` and `GEMINI_ENABLED=false`. Vercel handles the frontend and `/api` rewrite; Railway runs the backend Dockerfile. See [RAILWAY_DEPLOYMENT.md](RAILWAY_DEPLOYMENT.md) for the production setup and smoke checks. Never put credentials in Vite variables or commit local environment files.

## Screenshots

### Landing page

<img src="docs/screenshots/Screenshot%202026-12-27%20at%209.23.14%E2%80%AFPM.png" alt="Meterline landing page with the cost-estimate call to action and illustrative monthly estimate preview" width="960">

*The landing page introduces workload cost planning and shows an illustrative estimate preview.*

### Model catalogue

<img src="docs/screenshots/Screenshot%202026-12-27%20at%209.23.34%E2%80%AFPM.png" alt="Meterline model catalogue showing provider models, quality tiers, prices, and cache and batch indicators" width="960">

*The catalogue view lists models with their displayed standard prices, quality tiers, and capability indicators.*

### Cost optimizer intake

<img src="docs/screenshots/Screenshot%202026-12-27%20at%209.23.24%E2%80%AFPM.png" alt="Meterline cost optimizer with the optional intake description area and empty manual workload list" width="960">

*The optimizer offers an optional description intake area and a manual workload-entry path; this captured state has no workload lines yet.*

**Demo video:** [NEEDS HUMAN INPUT] No genuine demo recording is available in the repository.

## Project documents

[Architecture](ARCHITECTURE.md) · [Development log](DEVLOG.md) · [Build log](BUILD_LOG.md) · [Retrospective](RETRO.md) · [Tests](TESTS.md) · [Pricing](PRICING_SOURCES.md) · [Model tiers](MODEL_TIERS.md) · [Prompt](PROMPTS.md) · [GTM](GTM.md) · [Unit economics](UNIT_ECONOMICS.md) · [Customer conversations](CUSTOMER_CONVERSATIONS.md) · [Landing copy](LANDING_COPY.md) · [Metrics](METRICS.md)
