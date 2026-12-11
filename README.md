# CLASH ARENA

CLASH ARENA is a mobile-first Free Fire tournament platform built with vanilla HTML, CSS, JavaScript modules and Firebase.

## Apps
- Player portal: `/player/`
- Separate owner console: `/admin/`
- Shared styles, Firebase client configuration and brand assets: `/shared/`

## Current features
- Email/password and Google authentication flows, password reset and player profiles.
- Tournament publishing, mode filters, tournament search and share action.
- Free-entry registration and paid-entry requests for owner review.
- Player wallet with deposit proof submission, winning-balance withdrawal requests and transaction history.
- Owner tools for tournaments, players, room credentials, match results, wallet review, settings, announcements and maintenance notice.
- PWA manifest and service-worker offline shell with network-first updates for app files.

## Important production notes
- Firebase web configuration is public client configuration. Never add service-account credentials or payment secrets to this repository.
- Owner access requires the configured owner email to be verified in Firebase Authentication. The Firestore and Storage rules also require the verified-email token claim. Keep the same email in `shared/firebase-config.js`, `firestore.rules`, and `storage.rules`.
- The browser app is not a trusted payment verifier. UPI screenshots and UTRs must be checked by the owner against the actual payment record before approving a deposit.
- For real-money production use, move wallet credits/debits, entry-fee capture, payout and idempotency enforcement into trusted Cloud Functions or another authenticated server. Do not treat a client-side approval screen as a payment gateway.
- Review Firestore rules with the Firebase Emulator Suite before opening the platform to the public. Never weaken wallet or owner-only rules to work around a permissions error.

## Deploy Firebase security rules\n1. Install Firebase CLI and sign in with the project owner account.\n2. Run `firebase deploy --only firestore:rules,storage` from the repository root.\n3. Verify the owner account email is verified in Firebase Authentication before opening the admin console.\n\n## Deploy and test
1. Push changes to the default GitHub branch and confirm the GitHub Pages deployment completed.
2. Open the player portal and owner console in a fresh browser session.
3. Test email login, password reset, player signup, profile update, tournament filters/search, joining, wallet requests, owner approvals, room release timing and result publishing.
4. Test Android viewport sizes and install/update behavior. The service worker uses network-first for same-origin app requests so newly deployed code is not hidden behind a stale cache.
5. Test Firebase Authentication authorized domains and Firestore rules in the Firebase console.

The live Firebase account and payment lifecycle must be tested with the project owner's credentials and real payment records; repository source checks alone do not establish that these external services are working.
