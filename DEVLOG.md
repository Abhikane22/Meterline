# Development log

This chronological log separates commit-backed facts from later checkpoint evidence. Commit dates are reliable for when Git recorded a change; they do not prove the exact time the work began or ended.

## 2026-12-22 — repository and configuration foundation

- **Verified in Git:** `a568061` initializes the project; `e3cca28` records secure database configuration work.
- **Not reconstructable:** hours, intermediate iterations, and personal lessons.

## 2026-12-24 — workload interpretation

- **Verified in Git:** `1b58367` adds Gemini-powered workload intake.
- **Verified in source/tests:** structured workload parsing has range and provenance validation; the feature can be disabled by configuration.

## 2026-12-25 — validation and estimation tests

- **Verified in Git:** `0abcd6e` hardens intake and manual-estimation coverage.
- **Verified in source/tests:** cost calculations are deterministic and test cases cover routing, batch, caching, capacity, malformed AI output, provenance, and safe failures.

## 2026-12-26 — web client

- **Verified in Git:** `a90734d` adds the React/Vite application.
- **Verified in current source:** manual workload entry, catalogue selection, results, optimization comparisons, and client-side routing are implemented.

## 2026-12-27 — deployment and final verification evidence

- **Verified from assignment checkpoint results:** Railway backend health and catalogue checks passed; Vercel API forwarding, backend JSON 404 behavior, and SPA report-route fallback passed.
- **Verified from local test records:** frontend lint, four frontend tests, frontend production build, 45 backend tests, and production Maven package passed. The current CI workflow is in the working tree; GitHub reports no workflow runs on the latest public `main` commit.
- **Verified limitations:** production Gemini is disabled; no persisted $5/day LLM spend cap exists; Resend delivery, Lighthouse results, and dynamic report Open Graph images are unverified or absent.

## Current submission gaps

No genuine screenshot set, demo video, verified customer interviews, or owner-authored personal reflection is in the repository. Later work present only in the working tree cannot be dated or attributed from commit history alone. Keep those claims out until evidence or owner input is supplied.
