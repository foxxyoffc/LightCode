# Optional Backend Contract

LightCode is delivered as a local-first build. Nothing below is required for the app to
run offline, and the app must not claim remote features until the backend is deployed and
tested. All data stays in Room/DataStore when backend configuration is absent.

## Configuration

Add public values to `local.properties` (never commit real secrets) or export them before
building:

```properties
supabase.url=https://YOUR_PROJECT.supabase.co
supabase.anonKey=YOUR_PUBLIC_ANON_KEY
```

Equivalent environment variables: `SUPABASE_URL`, `SUPABASE_ANON_KEY`.

Only the public anon key may be embedded. **Never ship a service-role key in the APK.**
Privileged checks belong in a Supabase Edge Function or another server-side service.

## Implemented backend path

### Developer role verification

- Endpoint: `POST {SUPABASE_URL}/functions/v1/verify-developer-role`
- Auth headers: `apikey` and `Authorization: Bearer <anon key>`
- Request JSON:

```json
{ "userId": "<LightCode user id>" }
```

- Response JSON:

```json
{ "developer": true }
```

The Edge Function must use the service-role key server-side, look up the caller's profile,
and return `developer: true` only when the stored role is `DEVELOPER`. A missing function,
HTTP error, or malformed response locks destructive developer actions. Local role data is
never sufficient in release builds.

### Email/password sign-in adapter

`POST {SUPABASE_URL}/auth/v1/token?grant_type=password` is implemented in the optional
gateway for a future backend-auth flow. The current UI still uses the local account
system, so this adapter is not called by the shipped screens.

### Global leaderboard (contract only, not wired into UI)

The gateway can read a `leaderboard` view with these columns:

| Column | Type |
| --- | --- |
| `public_id` | text |
| `username` | text |
| `total_xp` | integer |
| `total_score` | integer |

The app does not display remote rows yet. The shipped leaderboard remains device-only and
is labeled as such.

### Progress sync (contract only, not wired into UI)

`POST {SUPABASE_URL}/rest/v1/rpc/sync_progress` accepts a JSON payload produced by a future
sync layer. The current build does not enqueue or claim any sync operation.

## Required server-side hardening

1. Enable Row Level Security on every exposed table.
2. Keep `service_role` only in Edge Function secrets/Vault.
3. Verify Supabase auth JWTs before trusting a user id. The current optional function
   contract passes `userId`; production should derive it from the verified JWT instead.
4. Add rate limiting and audit logging to destructive operations.
5. Use HTTPS only (the manifest disables cleartext traffic).
6. Test backend verification in a release build before shipping the developer panel.

## Honest status labels

`BackendConfig` reports one of:

- Backend absent: all data is local; the app displays offline/local labels.
- Backend configured: developer verification may use the Edge Function; progress sync and
  the global leaderboard remain disabled until separately deployed and tested.

No fake global leaderboard, fake cloud sync, or client-side service-role bypass exists in
this build.
