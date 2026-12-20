# SearchHub

Local catalog search with React, Material UI, TanStack Query and Axios, plus independent Spring Boot authentication and catalog services backed by MongoDB. The source repository was not cloned.

## Requirements

Java 21, Maven, Node.js 20 or newer, npm, and Docker with Compose. Commands below use PowerShell and run from this directory. The MongoDB Compose service binds only to localhost and is for local development.

The Java services use Lombok to generate constructors for dependency injection. Enable annotation processing and Lombok support in your IDE; Maven configures the annotation processor for builds.

## Run locally

1. Start MongoDB and seed products (the seed inserts missing rows and does not reset existing data):

   ```powershell
   docker compose up -d
   docker compose cp infrastructure/seed-products.js mongo:/tmp/searchhub-seed-products.js
   docker compose exec -T mongo mongosh --quiet /tmp/searchhub-seed-products.js
   ```

2. Set the same secret in both service terminals. Supply initial demo passwords through environment variables; users are created only when missing. Use a random secret of at least 32 UTF-8 bytes. The viewer password below is the specification's local demo password; choose your own admin password.

   ```powershell
   $env:JWT_SECRET = '<your-random-secret-of-at-least-32-bytes>'
   $env:VIEWER_PASSWORD = 'ViewerDemo123!'
   $env:ADMIN_PASSWORD = '<your-local-admin-password>'
   mvn -pl auth-service spring-boot:run
   ```

3. In another terminal, set the same `JWT_SECRET` and run `mvn -pl catalog-service spring-boot:run`. The services default to ports 8081 and 8082, and MongoDB databases `auth` and `catalog`. Override with `AUTH_PORT`, `CATALOG_PORT`, `AUTH_MONGO_URI`, and `CATALOG_MONGO_URI` as needed; update the Vite proxy if service ports change.

4. In another terminal, run `cd frontend`, `npm install`, and `npm run dev`. Open the URL Vite displays. Sign in with `viewer` or `admin` and the corresponding configured password. The browser keeps the token in memory only.

Admins can use the visibility switch on each row to hide a product. Select **Hidden products** to find and switch hidden products back on. This view uses the admin-only `GET /api/products/hidden` endpoint; the existing search endpoint continues to return active products only.

The seeder does not reset passwords or visibility on subsequent runs. For an isolated clean test, use a separate MongoDB instance/database; do not reset shared data.

## Verification

Run `mvn test` for backend unit tests. In `frontend`, run `npm run build` and `npm run test:e2e` after `npx playwright install chromium`. Browser tests use mocked API responses and do not establish real backend security or MongoDB behavior. Full API/security tests against real MongoDB and the full-dataset benchmark and explain-plan measurements remain to be completed.

## Design notes

The catalog Mongo adapter applies literal prefix filtering, category filtering, deterministic sort and pagination in the database. The two compound indexes target searches with and without a category; their actual use must be checked with `explain('executionStats')` on the seeded database. Exact counts and deeper offset pages can be expensive. Count and page retrieval are separate queries, so concurrent visibility changes can briefly make their results differ. For larger catalogs, cursor pagination or a different count requirement could be considered, but the API contract requires page numbers and exact counts here.

For a diagnostic local benchmark, obtain a token through the login API, then run `./infrastructure/benchmark.ps1 -AccessToken $token` in PowerShell. Do not put tokens in shared logs. Record machine details, dataset size, p50, p95 and max alongside MongoDB `executionStats` for both the page and count queries; timing alone does not prove index use. No measurements have been recorded yet.

Both services require the same local signing secret. This setup is a lab only: production needs TLS, managed secret rotation, database authentication, rate limiting, observability, and a suitable identity provider. Material UI replaces Bootstrap at the user's request. No gateway or additional infrastructure is required.
