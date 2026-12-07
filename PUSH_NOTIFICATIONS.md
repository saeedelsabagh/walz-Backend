# Walz mobile push (iPhone + supported browsers)

## Current shared-Caddy deployment

For the replacement VPS, use `README_DEPLOYMENT.md` and
`deploy/configure-push.mjs` in the matching frontend checkout. Its Compose
passes all three WALZ_PUSH settings, retains `walz_mysql` / `walz_uploads`,
and uses the existing central Caddy. The Python helper and host-Nginx
procedure below describe the previous deployment only; do not run them on
the new layout. Real keys remain in the server `.env`, never in Git.

## What changed

New orders, customer-submitted reviews and complaints enqueue background notifications after their existing save operations. Review moderation remains unchanged. Generic messages contain record IDs, not names, phone numbers or complaint text. A bounded single-worker queue and HTTP timeouts keep push failures from failing an already-saved request. There is no durable outbox/retry guarantee; queue rejection/provider failures are logged without secret values. Expired subscriptions (404/410) are removed as before.

Existing X-Admin-Key protects all notification configuration/subscription/test endpoints. No schema changes or new authentication system were added. The existing subscription entity only gained a key-update method. Required Apache HTTP client 4.5.14 was added; the existing web-push library requires its classes. Stored standard-Base64 device keys are normalized to Base64URL before loading by the library, fixing the previously failing plus/slash-key case.

## Setup after deployment approval

Generate/validate a matching P-256 key pair on the Walz server, keeping the PRIVATE key out of frontend code, logs and Git. The local deployment helper scripts/configure-push.py is scoped to /opt/walz/walz-deployment/.env. It preserves DB/admin settings and an existing complete valid pair, stops if only one old key exists, and writes atomically with permissions 600. It invokes a pinned official Node container with no network/volumes for key work; Docker may download the image if not cached. No backups, BABA access, service restart or Nginx reload are performed by the helper. Execution itself still requires explicit approval; the helper was not run against a server during local preparation.

Future approved command from the Walz deployment directory:

```bash
python3 scripts/configure-push.py --subject mailto:saeed.elsabagh123@gmail.com
```

Then build a NEW backend image and recreate ONLY Walz backend after approval. MySQL, named volumes, BABA and shared Nginx are not recreated. Build/export and publish a new frontend release separately. Keep old app image/frontend releases for rollback. No live setting has yet been changed by this local feature work.

The frontend reads the public key at runtime from GET /api/admin/push-subscriptions/config; VITE_VAPID_PUBLIC_KEY is no longer required for activation. The private key is never returned. Missing/invalid pairs are reported unconfigured. HTTPS and supported browser APIs are required.

## iPhone use

Requires iOS 16.4 or newer and a Home Screen web app. In Safari open the admin URL, choose Share > Add to Home Screen, then open the installed WALZ icon. Log into admin, tap the mobile-notifications button, and allow notifications. Permission is requested directly from this tap, before asynchronous registration/network work. Focus/notification/device settings still control display. Existing Safari installations may need their Home Screen icon updated/re-added to pick up changed manifest icons.

The manifest/Apple touch icon uses a W in site green. The service worker provides the same W notification icon and a monochrome badge; iOS/system UI determines which icon/color is rendered. Clicking a notification opens the matching orders/reviews/complaints tab, retaining normal authentication requirements. No admin key is embedded in the manifest, worker, payload or link.

Use the test-notification button to test the registered devices without creating fake business records. Accepted/queued does not mean a provider/device definitely displayed it. True iPhone/APNs delivery must be checked on the user's actual phone after deployment; local Chrome simulations do not prove it.

## Local verification

30 backend tests passed, including real encrypted aes128gcm/VAPID request preparation WITHOUT making an external push request, event payloads, key matching, subscriptions, provider-failure handling and authorization. 11 frontend tests passed, including iPhone guards, permission ordering, icons, SW routing and existing routes. Four Chrome UI checks passed with simulated iPhone notification APIs and a real isolated H2 backend. No production provider, phone, VPS or database was accessed. The frontend production build passed.

References: [Apple web push requirements](https://developer.apple.com/documentation/usernotifications/sending-web-push-notifications-in-web-apps-and-browsers), [WebKit Home Screen web push](https://webkit.org/blog/13878/web-push-for-web-apps-on-ios-and-ipados/).
