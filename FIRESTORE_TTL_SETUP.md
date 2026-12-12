# Firestore 24-hour cleanup setup

The app writes an `expiresAt` timestamp on temporary records. To make deletion happen automatically even when nobody opens the Admin panel, enable Firestore Time-to-live (TTL) once in the Firebase Console.

1. Open Firebase Console → project `clash-arena-a2a7f` → Firestore Database.
2. Open the **Time-to-live** tab (or TTL policies in Google Cloud Firestore).
3. Create and enable one TTL policy for each collection group below. Use the exact field path shown.

| Collection group | TTL field |
|---|---|
| `notifications` | `expiresAt` |
| `announcements` | `expiresAt` |
| `matchRooms` | `expiresAt` |
| `messages` | `expiresAt` |
| `mail` | `expiresAt` |

The app also runs a best-effort cleanup when the owner opens Admin, but Firestore TTL is what guarantees background deletion without an Admin visit. Firestore TTL deletion is asynchronous; expired documents can remain briefly after the expiry time.

**Do not configure TTL on `settings` / `announcementExpiresAt`:** the public settings document contains payment, theme and banner configuration. Announcements are stored separately in the `announcements` collection so their expiry cannot delete all public settings.

Winner screenshots are intentionally not time-expired. They remain available for review and are deleted only when the owner confirms that winners were announced and payouts were completed, then deletes the tournament. The tournament summary and result/payout ledger are retained in `tournamentHistory`, `results`, `leaderboard` and `walletTransactions`.
