# CLASH ARENA — lightweight starter

A clean, mobile-first project foundation for a Free Fire tournament platform.

## Device-friendly choices
- Vanilla HTML/CSS/JavaScript; no frontend build step.
- Responsive layout and small local assets.
- No large UI framework or mandatory animation library.
- Works in modern mobile and desktop browsers.

## Current status
This package is **Phase 1 foundation / visual shell**, not a production tournament system.
The tournament cards are sample content. Authentication, live data, registration, wallet,
payments, notifications, support and admin operations are not yet implemented.

## Project layout
- `index.html` — player-facing visual shell
- `admin.html` — admin setup screen (not an active admin console)
- `styles.css`, `js/app.js` — responsive design and mobile navigation
- `firebase-config.js` — configuration template
- `database-rules.json` — deny-by-default initial rules
- `functions/` — Cloud Functions starter
- `manifest.json`, `sw.js` — PWA foundation

## Run locally
You can open `index.html` directly for a visual preview. For service-worker/PWA testing,
serve the folder over localhost (for example with VS Code Live Server or `npx serve .`).

## Firebase setup (next phase)
1. Create a Firebase project.
2. Enable Authentication providers (Google and Email/Password).
3. Create a Realtime Database in the intended region.
4. Add the web app config values to `firebase-config.js`.
5. Install Firebase CLI on the development laptop and run `firebase login`.
6. Initialize Hosting, Realtime Database and Functions.
7. Deploy rules only after reviewing the full data model and testing with the Emulator Suite.

Do not deploy the starter rules as a finished production policy. They are a restrictive starting
point and will be expanded with tested role-aware access rules.

## Financial safety architecture
The browser must never write wallet balances. Every credit, debit, entry-fee capture,
refund and payout state transition must be authorized in Cloud Functions and recorded as
append-only ledger entries with idempotency keys. Payment provider webhooks/server-side
verification are required; screenshots alone are not proof of payment.

## Android
The PWA can be installed from a supported browser. APK packaging with Capacitor is a later
phase and requires Android Studio/Android SDK on a computer. The app should use the same
Firebase project as the website.

## Low-end laptop workflow
A laptop with a modern browser and modest memory is enough for editing this code.
Avoid running Android Studio and multiple emulators at the same time. Build and test the
web app first; package the Android app after the backend and player flows are stable.


## Firebase connection
- Firebase SDK initializes Authentication, Cloud Firestore and Realtime Database.
- Player UI includes Google popup sign-in, email/password sign-in, account creation and password reset.
- Add your Hosting domain and `localhost` to Firebase Authentication → Settings → Authorized domains.
- Serve over localhost or HTTPS; do not open through `file://`.
- Firestore and Realtime Database are initialized, but tournament, wallet, payments and other application data workflows are not implemented yet.
- Restrict the browser API key to intended domains and required APIs in Google Cloud Console.
- Never put service-account JSON or payment-provider secrets in frontend files.
