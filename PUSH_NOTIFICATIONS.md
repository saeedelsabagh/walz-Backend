# Order push notifications

The admin must enable notifications once in each browser/device. Web Push requires the frontend to be served over HTTPS (localhost is accepted by browsers for local development), browser permission, and the backend to be reachable from the public internet.

This development copy now has a VAPID key pair saved in ignored local config files: `backend/walz-secrets.properties` (private and public keys) and `frontend/.env.local` (public key only). Keep these files on this machine; do not commit or share the private key. The backend imports the local secret file when started from either the project root or `backend`.

For a different server or deployment, create one VAPID key pair and keep it stable. With Node.js, run this from the project folder:

```powershell
node -e "const c=require('crypto').createECDH('prime256v1');c.generateKeys();console.log('WALZ_PUSH_PUBLIC_KEY='+c.getPublicKey().toString('base64url'));console.log('WALZ_PUSH_PRIVATE_KEY='+c.getPrivateKey().toString('base64url'))"
```

Set `WALZ_PUSH_PUBLIC_KEY` and `WALZ_PUSH_PRIVATE_KEY` in the backend process environment. Put the matching public value in `frontend/.env.local` as `VITE_VAPID_PUBLIC_KEY=...`, then rebuild/restart the frontend and backend. Do not commit the private key or publish it to the frontend. Also set `WALZ_PUSH_SUBJECT` to a contact URI such as `mailto:you@example.com`.

Open the admin page in the browser/device where you want to receive alerts, sign in, and press **Enable order notifications**. Allow notifications in the browser prompt. The backend stores that browser subscription and sends an order-created push after an order is saved. Browser/OS notification settings can still suppress delivery.
