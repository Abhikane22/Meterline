# Meterline production deployment

## Verified deployment state — 2026-12-27

- Frontend: <https://meterline-drab.vercel.app/> (Vercel).
- Backend: <https://meterline-backend-production.up.railway.app/> (Railway).
- Health endpoint: `/actuator/health`.
- Model catalogue: `/api/v1/models`.
- Vercel same-origin `/api/*` proxy and report SPA fallback passed HTTP smoke checks in Checkpoint 6F.2.
- Railway MySQL is attached; Flyway V1 and Hibernate validation were reported successful at deployment. The disposable MySQL 8.4.13 test is recorded in Checkpoint 6B.
- Gemini remains disabled. There is no implemented persistent $5/day spend cap.
- Resend delivery, backup schedule/restore, and production report/lead writes have not been verified by this repository audit.

## Service setup

The existing Railway project contains a MySQL service and the `Meterline Backend` service. Its source is this repository, with the **backend directory as the Docker build context** and `backend/Dockerfile` as its Dockerfile. The image builds the Maven application in a Java 25 build stage, copies only the packaged application into a Java 25 JRE image, and runs as UID 10001.

The JAR path is `target/backend-0.0.1-SNAPSHOT.jar`. The container activates Spring's `prod` profile. It listens on Railway's injected `PORT` through the existing Spring `server.port=${PORT:8080}` configuration. Set Railway's healthcheck path to `/actuator/health`.

## Variables

Set these in the backend service's Railway Variables. Use Railway reference variables, not pasted credentials:

- `SPRING_PROFILES_ACTIVE=prod`
- `DB_URL=jdbc:mysql://${{MySQL.MYSQLHOST}}:${{MySQL.MYSQLPORT}}/${{MySQL.MYSQLDATABASE}}?sslMode=REQUIRED&serverTimezone=UTC`
- `DB_USERNAME=${{MySQL.MYSQLUSER}}`
- `DB_PASSWORD=${{MySQL.MYSQLPASSWORD}}`
- `DB_POOL_MAX=10`
- `DB_POOL_MIN_IDLE=2`
- `DB_CONNECTION_TIMEOUT_MS=30000`
- `GEMINI_ENABLED=false` until the persisted daily spend cap is implemented and verified
- `RESEND_API_KEY` and `EMAIL_FROM` only after email delivery is intentionally enabled
- `APP_PUBLIC_URL` set to the eventual Vercel public URL

Railway documents the MySQL variables above and private service-to-service networking. The backend and MySQL must be in the same Railway project environment; use the private `MYSQLHOST`/`MYSQLPORT` references, not a public TCP proxy. Confirm the generated host, port, database name, and TLS support in Railway before deploying; do not print variable values in logs. Railway private networking is transport-protected by its WireGuard network, while `sslMode=REQUIRED` requests MySQL TLS as well. If the selected MySQL endpoint does not support TLS, resolve that with Railway before removing the requirement.

The current Hikari pool defaults to 10 maximum connections and 2 idle connections per backend instance. This is a bounded starting point, not a statement of Railway's database connection allowance. Before scaling replicas, check the selected Railway MySQL plan and service count, then budget `DB_POOL_MAX × backend replicas` plus migration/admin connections against that limit. Lower `DB_POOL_MAX` if needed; do not increase it without confirming the database limit.

## Backups and restore

Before accepting production data, open the MySQL service's **Backups** settings and confirm an automatic schedule is enabled for the selected Railway plan. Railway's schedule defaults differ by plan and database age, so verify the dashboard rather than assuming backups are on. Perform a restore rehearsal into a separate new service/environment and confirm application data and the `flyway_schema_history` table are present. Never rehearse restore against the live service. Consider MySQL point-in-time recovery if the plan and operational need support it. Keep the backend and database in the same Railway region/environment.

## Deploy and verify

1. Review the Variables and networking references in the Railway dashboard.
2. Deploy the backend image and inspect deployment logs for Flyway migration and Hibernate validation success. Never paste log lines containing environment values.
3. Confirm `/actuator/health` returns HTTP 200 without revealing component details.
4. Check model catalogue and manual estimate endpoints. Test Gemini only after budget protection is implemented. Test report save and public lookup after email configuration if desired.
5. For failures, inspect sanitized application errors and Railway service/database connectivity settings. Avoid enabling public MySQL networking.

After setting the deployed service URL in your shell (do not put credentials in it), run these smoke checks:

```sh
export BACKEND_URL='https://<your-railway-domain>'
curl --fail --silent --show-error "$BACKEND_URL/actuator/health"
curl --fail --silent --show-error "$BACKEND_URL/api/v1/models"
```

For the currently deployed service, `BACKEND_URL` is `https://meterline-backend-production.up.railway.app`.

Then submit a manual estimate in the app and open a saved public report URL directly. Keep `GEMINI_ENABLED=false`; do not test live AI intake until a persisted daily spend cap has been implemented and verified. These commands use the deployed URL and are safe read-only smoke checks.

## Database warning

Production requires `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` with no localhost fallback, enables Flyway, then validates the schema with Hibernate. V1 was executed against a fresh disposable MySQL 8.4.13 database; Hibernate validation passed at startup and after restart, and Flyway recorded one successful V1 migration. A fresh Railway database can therefore initialize from V1. Existing local MySQL has not been baselined. Do not deploy to a database containing existing Meterline tables until schema equivalence and a reviewed Flyway baseline have been completed. Do not switch production Hibernate to `update` to bypass this.

The current limiter is process-local, so it is not a shared cap across multiple replicas. Gemini remains disabled because the persistent $5/day safety cap is not implemented. Production URLs and the 2026-12-27 HTTP smoke checks are listed at the top; this does not verify email delivery, report/lead writes, backups, restore, or multi-replica behavior.
