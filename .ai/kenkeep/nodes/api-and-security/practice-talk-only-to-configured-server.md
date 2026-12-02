---
type: practice
title: Talk only to the configured server and use only free software
description: >-
  No telemetry, analytics, crash reporting, ads or proprietary libraries. The
  app sends requests only to the configured server.
tags:
  - privacy
  - network
  - fdroid
  - security
kk_schema_version: 3
kk_id: practice-talk-only-to-configured-server
kk_derived_from:
  - docs/PRD.md
  - '10bbbf6f-c8dc-4617-8119-44c0a28505ca:practice:16'
kk_relates_to:
  - map-shared-http-client-and-configured-server-security
  - map-timer-event-stream-and-service-lifetime
kk_depends_on: []
kk_confidence: high
---
Data stays between the phone and the server. The app has no telemetry, analytics, crash reporting or ads, and sends no request to any host other than the configured server. This carries Tokkl's first principle over and matches F-Droid's rules. `ConfiguredServerGuard` on the app's single OkHttp client refuses every other host, and `SingleHttpClientTest` fails when code builds a second client. The merged manifest holds thirteen platform permissions, all listed in `MergedPermissionsTest`: `INTERNET`; `ACCESS_NETWORK_STATE`, which lets the picker say when the phone is offline and lets the background send wait for a network; `WAKE_LOCK` and `RECEIVE_BOOT_COMPLETED`, which WorkManager merges in and the background send needs; `POST_NOTIFICATIONS` and `POST_PROMOTED_NOTIFICATIONS` for the notifications; `FOREGROUND_SERVICE` with `FOREGROUND_SERVICE_MEDIA_PLAYBACK` for the Pomodoro ringing service and `FOREGROUND_SERVICE_SPECIAL_USE` for the timer sync service; `VIBRATE`; `USE_FULL_SCREEN_INTENT` for the lock-screen alarm; and `SCHEDULE_EXACT_ALARM` (through API 32) or `USE_EXACT_ALARM` (from API 33). Two services may run in the foreground: the ringing service and the sync service, which holds a stream to the configured server only. WorkManager's `SystemForegroundService` stays removed with `tools:node="remove"`, because the queue's worker never calls `setForeground`. Every entry in `app/src/main/AndroidManifest.xml` except `INTERNET` has a comment that says why it is there. `MergedPermissionsTest` pins the merged permissions and services, so a new library that adds one fails the unit tests. androidx.core adds a signature permission of the app's own, `<applicationId>.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`. Check the merged manifest, not `app/src/main/AndroidManifest.xml`, before saying what the app asks for. None of them reaches another host.

Every dependency must be free software. F-Droid builds the app from source with a free toolchain and rejects proprietary libraries such as Google Play Services and Firebase. So the app has no push through FCM; on a Tokkl server with the timer API a foreground service holds an event stream to the configured server instead (see the timer state node).

`:app:checkDeniedDependencies` enforces this. It fails when the release runtime classpath holds a module from a group listed in `gradle/denied-dependency-groups.txt`, or from a group below one, and prints the path that pulled it in. Each line of that file reads `<group> # <reason>`. `check` depends on the task, and CI runs `./gradlew assembleDebug check`.

<!-- kk:related:start -->
# Related

- Related: [map-shared-http-client-and-configured-server-security](api-client/map-shared-http-client-and-configured-server-security.md)
- Related: [map-timer-event-stream-and-service-lifetime](../data-and-offline/timer-state-and-sync/map-timer-event-stream-and-service-lifetime.md)
<!-- kk:related:end -->

<!-- kk:citations:start -->
# Citations

[1] [docs/PRD.md](../../../../docs/PRD.md)
[2] 10bbbf6f-c8dc-4617-8119-44c0a28505ca:practice:16
<!-- kk:citations:end -->
