---
type: map
title: Sign-in request and credential admission
description: >-
  Validate configured-server credentials and required account settings before
  storing a session.
tags:
  - android
  - ui
  - credentials
kk_schema_version: 3
kk_id: map-sign-in-request-and-credential-admission
kk_derived_from:
  - '10bbbf6f-c8dc-4617-8119-44c0a28505ca:map:42'
kk_relates_to:
  - map-shared-http-client-and-configured-server-security
  - map-api-token-store-and-backup-exclusion
  - map-account-time-fields-and-validation
  - map-account-settings-loading-and-refresh
kk_depends_on: []
kk_confidence: high
---
`signin/` holds the sign-in screen. `SignInViewModel` checks the form before anything is sent. The view model takes the `SignIn` interface. `ServerSignIn`, in `SignIn.kt`, sends an attempt: one `GET /api/v9/me` with Basic auth, then `GET /api/v9/me/preferences` with the token it keeps, for the time resolution of Tokkl 2.8.0 and later, each inside `ConfiguredServer.signingIn`, so the host guard lets the URL being tried through. `SignInViewModelTest` answers `SignIn` in memory to check the form, and `ServerSignInTest` checks what an attempt sends and what each answer becomes against a MockWebServer. `ServerSignIn` runs each attempt in the application's scope and the view model only waits for its answer, so a sign-in the server accepted is stored also when the form goes meanwhile. Only once the server accepts do the URL and the token go to `Session`, and the account settings from the same `/me`, with the time resolution from `/me/preferences`, go to `AccountSettingsSource`. When the preferences request fails, sign-in keeps the resolution from `/me`. A `/me` without `timezone` or `beginning_of_week` fails as `SignInResult.NotTokkl`. With email and password, the app keeps the `api_token` from that response and writes the password nowhere. A 429 blocks sign-in for its `Retry-After`, or a default delay without one. `signin/SignInCooldownStore` keeps one deadline per server origin, so a new process still waits it out. The deadline is wall-clock time because Tokkl's lockout runs on the server's clock, and a phone reboot does not lift it. The screen draws the large brand on Tokkl's scene and the form on a surface card above it, with failures in an error banner. `SignInViewModel` keeps the form across configuration changes. The secrets stay in memory, never in saved instance state, and `toString` leaves them out.

<!-- kk:related:start -->
# Related

- Related: [map-shared-http-client-and-configured-server-security](../../api-and-security/api-client/map-shared-http-client-and-configured-server-security.md)
- Related: [map-api-token-store-and-backup-exclusion](../../api-and-security/map-api-token-store-and-backup-exclusion.md)
- Related: [map-account-time-fields-and-validation](../../data-and-offline/account-settings-and-time/map-account-time-fields-and-validation.md)
- Related: [map-account-settings-loading-and-refresh](../../data-and-offline/account-settings-and-time/map-account-settings-loading-and-refresh.md)
<!-- kk:related:end -->

<!-- kk:citations:start -->
# Citations

[1] 10bbbf6f-c8dc-4617-8119-44c0a28505ca:map:42
<!-- kk:citations:end -->
