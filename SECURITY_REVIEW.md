# Backend security review — 2026-11-13

Status: approved hardening and the separately approved critical authorization repair are implemented. All 22 backend tests passed; remaining hardening recommendations are listed below. Production deployment has not been tested.

## Scope

Local source review, Spring MVC request tests, isolated H2 database integration tests, and frontend tests/build. Tests explicitly override database settings and disable push notifications; they do not inspect or modify the real MySQL database. No deployed hostname was provided, so hosting, TLS, reverse proxies, production database permissions, and real MySQL concurrency were not tested. This is not an exhaustive penetration test or dependency vulnerability audit.

## Approved changes implemented

- Database URL supports DB_URL. Database username/password require DB_USERNAME and DB_PASSWORD, or local Spring properties in the ignored secrets file. Removed the committed database password. Set these before starting the real application; see backend/walz-secrets.properties.example.
- At the owner's explicit request, admin credentials are stored as plaintext in admin_credentials.admin_key and compared against the current database value on every authenticated request. Manual edits take effect on the next request. Startup preserves existing values. Anyone with read access to this table can recover the admin key. The real database has not been modified by this review. If an earlier application startup already hashed the key, manually replace that value with a new chosen plaintext key; hashes cannot be reversed.
- Product rows are locked during checkout and stock restoration. Products are locked in ID order to reduce deadlock risk. Order rows are locked before status changes, detail changes, and deletion. Admin product updates/deactivation also participate in locking.
- Git ignores build outputs, dependencies, local environment files, local uploads, IDE metadata, and logs. No Git repository was initialized, commit created, or GitHub upload performed.
- Added unit/request tests plus H2 integration tests. Updated setup documentation.

## Critical finding — authorization bypass (fixed after approval)

AdminKeyInterceptor previously checked the raw request URI prefix even though Spring had already matched the admin route. Spring can match paths containing matrix parameters after normalizing them, while the raw prefix check skipped authentication. Before repair, isolated full-application MockMvc tests confirmed anonymous access to admin orders and unauthorized product price modification (HTTP 200 instead of 401).

Impact before repair: exposed administrative reads and writes, including customer information and product prices, depending on which URL forms reach Spring through the deployment's server/proxy. This application-level bypass was confirmed locally; the deployed ingress has not been tested.

Implemented after explicit user approval: require authentication whenever this interceptor is invoked for a matched admin route; removed the raw URI prefix decision. Only genuine CORS preflight requests bypass authentication; a bare OPTIONS request does not. The same altered-path read/write tests now return 401, and the product price remains unchanged. Unit tests also cover altered raw URIs and preflight behavior.

## Price and data manipulation results

- Forged checkout unit price, subtotal, shipping, order status, and ID do not replace server-owned values. Sending price 0.01 and total 1 for two products priced 799 still produces a server total of 1598 and NEW status.
- Negative, zero, and over-limit line quantities are rejected. Inactive products and insufficient stock are rejected.
- Duplicate order lines cannot reserve more stock than exists; failed transactions roll back deductions.
- Simultaneous purchases of the last item permit one purchase. Simultaneous cancellation restores stock once.
- Ordinary and tested altered admin URLs reject anonymous requests; supported routes require authentication. Unsupported HTTP methods return 405.
- Repeated failed admin-key attempts are rate limited. This is per-process/per-address and is not a distributed abuse control.
- Frontend cart contents and UI state can be edited by a visitor. They are not a trusted authority for checkout prices or admin permissions. The admin key is held in React state, not embedded as a secret constant in frontend source.

## Other findings — proposed, not changed

1. CORS allows every HTTPS vercel.app subdomain. Restrict it to the actual storefront origins. CORS is not authentication and does not prevent direct API requests.
2. Public order, complaint, review, and visit submissions have no general rate limiting. Automated spam can create records or reserve stock. Add bounded requests and abuse controls; consider order confirmation and reservation expiry.
3. Checkout does not validate that size/color belong to the chosen product. Several checkout text/list fields have no explicit maximum length; null items are not explicitly prohibited. Add strict request validation.
4. Admin authentication remains a shared bearer key. Anyone who obtains it has admin privileges. A migration to proper authenticated sessions/roles is a separate change.
5. Push subscription endpoints accept arbitrary destinations. Review HTTPS destination allowlisting/private-network restrictions to reduce SSRF risk, especially in conjunction with the authorization bypass. This review did not send any external/internal-network probe.
6. SQL logging and automatic Hibernate schema updates remain enabled. Plan production logging/schema migration settings and a least-privileged database account.
7. Product image upload checks only initial format bytes, not complete image decoding. Consider full decoding/re-encoding and safe response headers.

## Validation

Run `mvn test` in backend, then `npm test` and `npm run build` in frontend.

Backend: 22 tests passed, 0 failures, 0 errors, 0 skipped. Before the authorization repair, the two altered-path regression tests failed; after repair both pass without suppressing tests. Frontend: 3 tests passed and production build succeeded. Detailed local results are in backend/target/surefire-reports (ignored by Git).

The locking approach follows [Spring Data JPA locking](https://docs.spring.io/spring-data/jpa/reference/jpa/locking.html). Plaintext admin-key storage is an explicit owner preference and is weaker than the one-way storage recommended by [Spring Security password storage guidance](https://docs.spring.io/spring-security/reference/features/authentication/password-storage.html).

## Approved admin-key change page

Added separate independently generated 256-bit random frontend paths for dashboard login and key settings. Previous admin paths now resolve to the not-found page. These paths are visible in client code; authentication still relies on the current key.

POST /api/admin/credentials/key requires the current X-Admin-Key, validates a different non-whitespace replacement of 16–128 characters and its confirmation, and locks/rechecks the credential before saving. The response contains no key. On success the UI clears its key fields and local admin state. The old key is rejected on subsequent requests. Existing database credentials are preserved at startup. A generated initial key is stored only in ignored local files and is used only when no credential exists.

Tests cover missing/wrong keys, invalid replacements, altered-path protection, plaintext storage, old-key revocation, and simultaneous rotations. Frontend tests cover the two distinct long paths and retired paths; the production build succeeds. Browser interaction and screenshot checks were subsequently completed in installed Chrome on desktop (1440×1000) and mobile (390×844) layouts.

## Browser verification — 2026-11-13

21 browser checks passed using real Chrome, a local frontend, and a real running Spring Boot API connected exclusively to an isolated H2 in-memory database. No API mocking was used. Covered retired routes, dashboard login/logout, independent key settings, wrong current key, mismatched confirmation, short/whitespace keys, successful desktop/mobile key rotation, old-key rejection, deep-link refresh, product selection, bag, checkout, and order visibility in the dashboard. No uncaught JavaScript errors were observed. Desktop/mobile screenshots were inspected. Test credentials and orders existed only in the temporary database; the real MySQL database and local initial key were not changed.

The browser report and screenshots are in backend/target/browser-qa (ignored build artifacts). This does not validate routing or TLS on a future deployment.
