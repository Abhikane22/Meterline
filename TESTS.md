# Tests and verification

## Latest local run — 2026-12-27 (rerun with the screenshot update)

- Frontend `npm run lint`: **passed**.
- Frontend `npm test`: **passed**, 4 tests in 1 file.
- Frontend `npm run build`: **passed**. The build includes `tsc -b`; Vite emitted non-fatal dependency annotation notices and an empty React chunk notice.
- Backend `mvn test`: **passed**, 45 tests, 0 failures, 0 errors, 0 skipped.
- Backend `mvn -DskipTests package`: **passed**; produced `backend/target/backend-0.0.1-SNAPSHOT.jar`.
- `git diff --check`: **passed** after documentation edits.

Exact commands run in this final pass:

```sh
cd frontend && npm run lint && npm test && npm run build
cd backend && mvn --batch-mode test && mvn --batch-mode -DskipTests package
git diff --check
```

The local Maven test runtime reported Java 27.0.1.1; the CI workflow is configured for Java 25. The tests passed locally but this does not substitute for a GitHub Actions result on the submitted commit.

Backend tests use the test application configuration/H2. This run did not connect to Railway or local MySQL. The disposable MySQL 8.4.13 Flyway verification is recorded in the earlier Checkpoint 6B session; it was not repeated in this run. No production report, lead, email, or Gemini request was submitted as part of verification.

## Test files and counts

| Test file | Cases | Coverage focus |
|---|---:|---|
| `backend/src/test/java/com/meterwise/backend/BackendApplicationTests.java` | 1 | Application context starts |
| `backend/src/test/java/com/meterwise/backend/config/ModelCatalogueSeederTest.java` | 3 | Repeat seeding, pricing features, provenance |
| `backend/src/test/java/com/meterwise/backend/config/RateLimitFilterTest.java` | 2 | POST limits and excluded public reads |
| `backend/src/test/java/com/meterwise/backend/controller/CostEstimationControllerTest.java` | 2 | Manual estimate and input validation |
| `backend/src/test/java/com/meterwise/backend/controller/ReportControllerTest.java` | 2 | Save response and public lookup privacy |
| `backend/src/test/java/com/meterwise/backend/controller/WorkloadIntakeControllerTest.java` | 3 | Intake validation and safe error mapping |
| `backend/src/test/java/com/meterwise/backend/service/CostEstimationServiceTest.java` | 13 | Deterministic cost, routing, cache, batch, capacity, reconciliation |
| `backend/src/test/java/com/meterwise/backend/service/GeminiWorkloadInterpreterTest.java` | 13 | Prompt-output JSON, bounds, provenance, disabled behavior |
| `backend/src/test/java/com/meterwise/backend/service/impl/GeminiApiClientTest.java` | 6 | Retry, fallback, provider response and disabled behavior |
| `frontend/src/features/results/ResultsPage.test.tsx` | 4 | Results guidance and contribution display |

## Test coverage evidence

The backend suite has 45 test methods across nine test classes. Examples meeting the assignment's cost-engine and LLM-output coverage requirement:

### Cost engine — 13 tests in `CostEstimationServiceTest`

- `shouldCalculateMonthlyInputAndOutputCostCorrectly`
- `shouldOnlyRecommendFrontierModelsWhenRequired`
- `shouldCalculateWeightedRoutingCostCorrectly`
- `shouldApplyBatchDiscountOnlyToEligibleTraffic`
- `shouldUseCacheReadAndWritePricesForRepeatedSynchronousInput`
- `shouldNotDoubleCountBatchCachingAndCommittedCapacity`
- `shouldReconcileAllSavingsContributions`
- Additional cases cover economy recommendations, invalid models/routes, routing quality, duplicate routes, and committed capacity.

### LLM structured-output validation — 13 tests in `GeminiWorkloadInterpreterTest`

- `rejectsMalformedGeminiJson`
- `rejectsNumericValuesOutsideSupportedRange`
- `rejectsMissingFieldProvenance`
- `rejectsAValueMarkedAsMissing`
- Additional cases cover blank/oversized input, workload limits, valid single/multiple drafts, safe provider failures, and disabled Gemini.

### Other backend tests

- `GeminiApiClientTest`: 6 tests for response handling, retry, and fallback behavior.
- `WorkloadIntakeControllerTest`: 3 tests for validation and safe errors.
- `CostEstimationControllerTest`: 2 tests.
- `ModelCatalogueSeederTest`: 3 tests.
- `ReportControllerTest`: 2 mocked tests (save without email and public lookup privacy); not a database/email integration test.
- `RateLimitFilterTest`: 2 tests (configured POST limits and public reads).
- `BackendApplicationTests`: 1 test-context startup.

### Frontend

`ResultsPage.test.tsx`: 4 Vitest/jsdom tests for signed contribution display, negative savings guidance, large savings context, and modest savings context. There are no automated end-to-end browser tests for the whole production journey.

## CI

`.github/workflows/ci.yml` runs on pushes and pull requests. The frontend job runs `npm ci`, lint, tests, then `npm run build` (which runs TypeScript `tsc -b` and Vite). The backend job runs Maven tests with Java 25. CI does not run MySQL migration integration, production HTTP smoke checks, Lighthouse, email delivery, or lead persistence tests.

The latest GitHub Actions run checked before this screenshot update was [run #3](https://github.com/Abhikane22/Meterline/actions/runs/52132118891), successful for commit `417b28c6be151e9af5a9c8299a0cc391d99b802f` on `feat/plain-english-workload-intake`. A successful run on the feature branch does not mean the commit is merged to `main`.

## Production checks

Checkpoint 6F.2 verified on 2026-12-27: Vercel catalogue proxy returned HTTP 200 with 16 models; an unknown API path returned a backend JSON 404; and a report sentinel URL returned the React/Vite SPA HTML with HTTP 200. Railway health and direct catalogue checks also returned HTTP 200 in the production audit.

Three genuine frontend screenshots are present under `docs/screenshots/` and linked from `README.md`; these UI captures are not browser end-to-end tests or proof of current production connectivity. No Lighthouse report, demo recording, live Resend delivery, or live report/lead write test is present. Do not claim those checks passed.
