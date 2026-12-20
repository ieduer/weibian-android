# ADR: Weibian Android identity flow

Status: accepted for v1.1 direct release
Date: 2026-07-29

## Decision

Weibian remains a User Center client and does not create an App-local account
system. The v1.1 direct channel uses the native credential form already shipped
in v1.0, posting once over HTTPS directly to
`https://my.bdfz.net/api/login`. The password is not persisted, logged, copied
to command arguments, included in screenshots, or sent to any App-owned
Worker. Only the returned User Center session is retained, encrypted with an
Android Keystore key.

This is a deliberately narrow identity adapter, not a new identity authority.
Registration, password reset, profile management, account revocation and
upstream Seiue policy remain owned by User Center.

## Why this exception is accepted

The existing User Center one-time native handoff is hard-coded to the legacy
Companion client and does not expose a supported browser return flow for
standalone Apps. Reusing that client identity or extracting an HttpOnly browser
cookie would create a false client boundary. A WebView is also rejected for the
core product and is not introduced for login.

Until User Center provides a registered `weibian` Custom Tab/App Link handoff,
the native form is the smallest first-party path that preserves the existing
authority and avoids a second account database.

## Security constraints

- exact HTTPS User Center origin; no configurable runtime login host;
- user-initiated submission only, no automatic retry;
- no credential persistence, analytics, crash attachment or debug logging;
- session validation through `/api/me`;
- encrypted local session storage and explicit server logout plus local clear;
- authenticated production acceptance uses the canonical account once and
  records aggregate evidence only;
- a future browser handoff must register `weibian` as its own client and cannot
  reuse `bdfz-companion`.

## Revisit trigger

Replace this adapter with a system browser or Custom Tab handoff when User
Center publishes a standalone-App client contract with:

1. registered client key `weibian`;
2. claimed HTTPS App Link return URI;
3. 90-second one-time exchange code;
4. exact-client and replay rejection;
5. physical-device cold-start and revocation acceptance.

## Addendum 2026-12-01: forum sign-in through the system browser

Status: implemented in source, not yet released. No version number is assigned
here; the decision above stays the record for the releases it covered
(v1.1 through v1.2.1). Nothing above this line was changed.

### What User Center now provides

User Center has published the standalone-App contract the revisit trigger asked
for. As given to this change:

- a registered client of its own, `weibian-android` (the fleet id). The trigger
  wrote the key as `weibian`; the registered key is `weibian-android`. It is
  not `bdfz-companion` and shares nothing with it;
- an authorize address for the system browser:
  `https://my.bdfz.net/api/native/app/authorize?client=weibian-android&state=…&code_challenge=…&code_challenge_method=S256`
  (PKCE, S256 only);
- a claimed HTTPS App Link return address,
  `https://my.bdfz.net/native/weibian/callback`, with
  `https://my.bdfz.net/.well-known/assetlinks.json` listing package
  `net.bdfz.weibian.direct` and its release signing certificate. The browser
  returns `?code=<64 lowercase hex>&state=…`, or
  `?error=access_denied&state=…` when the person declines;
- a one-time code that lives 90 seconds and can be used once, exchanged by
  `POST https://my.bdfz.net/api/session/native-exchange` with JSON
  `{"client":"weibian-android","code":…,"codeVerifier":…}`. HTTP 200 returns
  `{"ok":true,"client":"weibian-android","token":…,"user":{"slug":…,"displayName":…}}`;
  401 means the code expired or was already used. The exchange is bound to the
  exact client and to the PKCE verifier;
- since 2026-12-01 a first Seiue password sign-in no longer creates a User
  Center account. New people sign in with a forum account; the password form
  is for people who already have an account.

Against the five conditions of the revisit trigger: 1 to 4 are met by that
contract (1 with the key `weibian-android`). Condition 5, physical-device
cold-start and revocation acceptance, has not been run for this App and stays
a gate for the release that ships this change.

### What this change implements

- The account card's primary action is "用论坛账号登录". It opens the authorize
  address in a Custom Tab (`androidx.browser`), or with a plain `ACTION_VIEW`
  when no Custom Tab provider exists. This is the system browser, not a
  WebView: the App cannot read the page or its cookies.
- Each attempt gets a fresh `state` and PKCE verifier (32 random bytes each,
  base64url without padding). The pending attempt (state, verifier, start
  time) is encrypted with the existing Android Keystore key and committed to
  the session preferences file before the browser opens, so it survives the
  process being killed. It expires after 10 minutes and is cleared on success,
  failure, cancel and on any other successful sign-in.
- The App Link is declared with `android:autoVerify="true"` for exactly
  `https://my.bdfz.net/native/weibian/callback` on
  `ForumSignInCallbackActivity`, which only forwards the link to
  `MainActivity` and finishes.
- A callback is accepted only if it is exactly that address with a clean query
  and carries the pending attempt's own `state`. Anything else is ignored
  without a message and never reaches the server. A matching callback ends the
  attempt before the exchange, so a code is sent at most once and is never
  retried.
- The exchange sends `Content-Type: application/json`, no `Origin`, no cookie,
  and does not follow redirects. Only HTTP 200 with the exact shape counts.
  The session is then confirmed through `/api/me` and stored exactly as after
  a password sign-in (`bdfz_uc_session=<token>` under the existing cookie
  rule), followed by the same account switch, feedback flush and sync.
- The code, verifier, state and token are never logged and are kept out of
  `toString()`; server error text is never shown.
- The native password dialog stays as the secondary action, "已有账号？用账号
  密码登录", and now says it is for people who already have an account.

### What stays as decided above

The security constraints above still apply to both paths: the fixed User
Center origin, no credential persistence, `/api/me` validation, encrypted
session storage, and no reuse of `bdfz-companion`. The native credential form
is no longer the only path but is not removed by this change; whether and when
to remove it is a separate decision.

Unit tests cover the attempt logic, the callback rules and the exchange
(`ForumSignInTest`, `ForumSignInExchangeTest`, `ForumSignInStateTest`). The
browser round trip, App Link verification on a device and the cold-start
return have not been exercised on a phone.
