# Walz Backend

Spring Boot 3 / Java 17 API for Walz Store. Companion UI: [walz-Frontend](https://github.com/saeedelsabagh/walz-Frontend).

## Run locally

Requires Java 17+, Maven 3.9+, and MySQL 8+.

Create a database named walz_store. Set DB_URL, DB_USERNAME, DB_PASSWORD, and WALZ_ADMIN_KEY in your process environment, or copy walz-secrets.properties.example to walz-secrets.properties and fill in local Spring properties. The real file is ignored by Git. No real credentials or generated initial key are included in this repository.

Default DB_URL: jdbc:mysql://localhost:3306/walz_store?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC

Run:

```sh
mvn spring-boot:run
```

The API listens on port 8083. Set SERVER_PORT for hosting if needed. Configure the cloud database URL and TLS parameters according to your database provider.

## Admin key

WALZ_ADMIN_KEY seeds only an empty admin_credentials table. Existing credentials are preserved. At the owner's explicit request, admin_credentials.admin_key stores the key as plaintext; database readers can read it.

The frontend provides separate long routes for dashboard login and key changes. POST /api/admin/credentials/key requires the current key in X-Admin-Key and JSON fields newKey and confirmKey. Replacement keys must differ from the old key, match confirmation, and contain 16–128 characters without whitespace. The old key stops working after a successful change. No new table is required.

Use your existing key when the admin row already exists. If an older installation stored a hash, an authorized database administrator must replace that value with a chosen plaintext key before using this version.

## Verify

```sh
mvn test
mvn package
```

30 backend tests passed. Integration tests use isolated H2, not the configured MySQL database. Desktop/mobile Chrome verification also covered key rotation and a complete test order. See SECURITY_REVIEW.md for scope and remaining findings.

## Deployment notes

- Provide secrets using hosting environment variables; never put them in frontend VITE_ variables.
- Current CORS permits localhost and HTTPS vercel.app subdomains. A custom frontend domain requires a reviewed CORS change.
- Store product uploads on persistent storage; uploads/ is intentionally not committed.
- Hibernate schema update and SQL logging are currently enabled. Review production database permissions, schema migrations, logging, rate limits, and TLS before public launch.
- Optional push environment variables: WALZ_PUSH_PUBLIC_KEY, WALZ_PUSH_PRIVATE_KEY, WALZ_PUSH_SUBJECT. The frontend now reads the public key from the authenticated push configuration endpoint; no frontend VAPID build value is required. See PUSH_NOTIFICATIONS.md.
# Current VPS deployment

The matching frontend repository contains `compose.yaml`, the central Caddy
domain snippet and `README_DEPLOYMENT.md`. It runs this Java 17 backend on
internal port 8083 with 512 MiB container memory / 256 MiB maximum heap.
Use its VAPID environment settings with the notification implementation here.
The separate local host-Nginx deployment folder is the historical layout.
