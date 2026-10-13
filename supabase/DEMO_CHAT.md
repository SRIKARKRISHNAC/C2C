# Demo chat rollout

Use the existing C2C project (`redntalzgaodmzltnjju`). The project owner can sign in,
or invite your Supabase account to the project's organization. Do not create a new
project or replace the app's connection settings for this change.

## Hosted verification — 2026-10-05

Both chat migrations were applied successfully to the existing project in one
transaction through the Supabase SQL editor. Verification found one auth account,
one matching profile, zero missing profiles, and zero messages. Chat RLS is enabled
with the three expected participant/sender/recipient policies. Anonymous reads and
content/participant edits are blocked; authenticated inserts and `is_read` updates
are permitted subject to RLS. The Realtime publication includes `chat_messages`,
and the signup profile trigger is enabled.

Local validation passed: 15 Android unit tests, the debug APK build, 21 database
security checks, and five bootstrap checks. Two-device acceptance remains pending;
at least one more real account must register to exchange messages. No connected
Android devices or configured emulators were available during validation.

## Database first

1. If the app tables are missing, first run `migrations/202610040000_chat_prerequisites.sql`.
   It creates the profile/message tables, installs profile creation on signup,
   and backfills only missing profiles for existing auth accounts.
   Then run `migrations/202610040001_private_demo_chat.sql` in that project's SQL editor
   as the database owner. It runs in a transaction, preserves message data, and
   can be rerun. Unexpected existing chat policies cause a rollback for review.
2. Run `verify_demo_chat.sql`. Confirm zero missing profiles, the three chat
   policies, the expected permissions, and the Realtime publication entry.
3. If an existing account is missing its profile, repair that specific profile
   using its real auth UUID and intended unique username before testing. Local
   fallback accounts are not registered accounts and cannot use real chat.
4. Only distribute the new APK after the migration succeeds. The old schema
   exposes chat messages publicly and does not permit the new read updates.

The complete `supabase_schema.sql` includes the same chat rules for fresh setups;
do not rerun the complete setup script on an existing database.

## Local validation

Run with JDK 17 or 21 and the installed Android SDK:

```powershell
.\gradlew.bat :composeApp:testDebugUnitTest :composeApp:assembleDebug
```

The tests cover list ordering and self exclusion, realtime/history overlap,
reconnection, account isolation, draft retention, retry IDs, duplicate send taps,
unread updates, and retryable failures. The APK is generated at
`composeApp/build/outputs/apk/debug/composeApp-debug.apk`.

Run the database policy checks in a disposable in-memory PostgreSQL runtime:

```powershell
npm install --prefix build/chat-sql-check --no-save --package-lock=false --ignore-scripts @electric-sql/pglite
node supabase/tests/chat_security.mjs
node supabase/tests/chat_bootstrap.mjs
```

This installs a test-only dependency in the ignored build folder, makes no
connection to Supabase, and checks permissions as sender, recipient, third user,
and anonymous user. It also verifies repeatable migrations and data preservation.
Hosted Realtime still needs the device checks below.

## Device acceptance

- Sign into two devices with different real accounts. With five total accounts,
  each Chat tab must show the other four, including people never messaged.
- Search by name and username, tap a person, send both ways, and verify names,
  avatars, timestamps, previews, sorting, and live arrivals.
- Leave a conversation, receive messages, and verify its unread badge. Open it
  to clear the badge. Backgrounding the app must not mark new messages read.
- Restart the app; history and unread counts must load from the server.
- Disconnect the network while sending. The draft must stay with a visible
  error. Reconnect and retry; the same message must appear only once.
- Disconnect the receiving device, send from the other device, then reconnect;
  missed messages must load. Switch accounts and confirm no old messages or
  drafts appear.
- A third account must not receive another pair's messages. Check an empty
  directory, missing avatar, no search matches, and a failed directory request.

This change provides text chat. Push notifications, attachments, groups,
presence, typing indicators, and sender-facing read receipts are not implemented.
The original local sound shortcuts (Fah, Huh, Sorry, Meme, Haha, GM, GN) are restored.
Tapping a shortcut plays its bundled audio; sending text containing a shortcut's
label also plays that sound locally. These effects do not send audio to the recipient.
