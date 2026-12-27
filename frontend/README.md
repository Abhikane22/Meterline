# Meterline frontend

A React and TypeScript application for Meterline's existing Spring Boot API. It provides a public product site, model catalogue, workload optimizer and estimate results. Estimates are simulations; the frontend does not run inference or route production traffic.

## Requirements

- Node.js 20.19+ or 22.12+
- The Meterline Spring Boot backend on `http://localhost:8080` for live catalogue, intake and estimate requests

## Setup

```sh
cp .env.example .env.local
npm install
npm run dev
```

Vite proxies `/api` to `http://localhost:8080`. `VITE_API_BASE_URL` is optional and should be an origin plus API base path when using a reverse proxy. The client uses relative `/api` paths by default. Never put provider or Gemini secrets in frontend environment variables.

## Scripts

- `npm run dev` — local development server
- `npm run build` — strict TypeScript project check and production build
- `npm run lint` — ESLint
- `npm run preview` — serve the production build locally

## API integration

- `GET /api/v1/models` and `GET /api/v1/models/{id}` — live catalogue
- `POST /api/v1/workload-intake/interpret` — optional AI draft creation
- `POST /api/v1/cost-estimates` — authoritative cost calculation and recommendations

AI drafts do not contain database model IDs. The optimizer matches provider and model identifiers against the fetched catalogue, then requires an explicit choice when no unique exact match exists. Missing values remain blank. Routing is submitted only when configured and its shares total exactly 100%. Manual entry works without AI intake.

Prices are displayed in USD per million tokens from backend catalogue fields. Pricing assumptions and limitations are documented in the repository's `PRICING_SOURCES.md`; API responses do not include per-model source URLs or check dates.

## Routes

- `/` — marketing site
- `/app` — workspace overview
- `/app/optimizer` — workload intake and cost simulation
- `/app/catalogue` — searchable and filterable live catalogue
- `/report/:id` — public, client-rendered saved report

Estimates are calculated without automatic persistence. The results page can explicitly save an estimate and generate a public link; anyone with that link can view the report. Report-specific crawler/Open Graph previews are not implemented.
