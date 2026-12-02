---
type: map
title: 'Android stack: shipped UI, cache and native timer surfaces'
description: >-
  Compose, Room, WorkManager, OkHttp, Glance, the Quick Settings tile and
  favorite shortcuts are built.
tags:
  - architecture
  - android
  - offline
kk_schema_version: 3
kk_id: map-planned-android-stack
kk_derived_from:
  - docs/PRD.md
  - '9c8de91d-411b-498c-b4ed-241fabaa877e:map:0'
  - '10bbbf6f-c8dc-4617-8119-44c0a28505ca:map:4'
kk_relates_to: []
kk_depends_on: []
kk_confidence: high
---
Section 6 of `docs/PRD.md` opens with what is built and what is not. Nothing in the stack is proposed.

- Kotlin and Jetpack Compose with Compose Material 3. Built. Compose is not available from Java.
- Room (SQLite) for the cache and the queue of unsent changes. Built, through KSP, with `CacheDatabase` at version 10.
- WorkManager to send the queue when the network comes back, also with the app closed. Built at 2.12.0 in `cache/BackgroundSend.kt`. Its manifest adds `WAKE_LOCK`, `RECEIVE_BOOT_COMPLETED`, `FOREGROUND_SERVICE` and `SystemForegroundService`; the app's manifest removes `SystemForegroundService`, which serves only workers that call `setForeground`.
- OkHttp and kotlinx.serialization for the API, with a trust manager that adds the pinned self-signed certificate (S3). Built. The API client's calls suspend through kotlinx-coroutines-core, which core:api declares at 1.9.0, the version the AndroidX and Koin libraries bring.
- Kotlin ports from `../tokkl`, all built. In `com.github.e0ipso.tokkl.time`: `parseDuration` and `formatDuration` from `packages/common/duration.ts`, `parseTimeOfDay` from `packages/common/timeOfDay.ts`, `snapSpan` from `packages/common/snap.ts`, `formatTime` from `packages/web/src/lib/settings.ts`, and `zonedToUtc` from `packages/common/time.ts`. In `history/HistoryRows.kt`: `similarityKey` and `rowsForDay` from `packages/web/src/components/EntryList.tsx`. `formatTime` and the grouping live in the web package. Each time port reuses the cases of its source's test file, except `formatTime`, which has none there, so `FormatTimeTest` holds cases of its own. Later ports outside `time/` (the stop and switch spans, the split, the calendar drags and the description suggestions) are listed in the porting practice node, which also says where the cases come from now.
- Jetpack Glance for the Timer and Pomodoro home screen widgets, built in `widget/`. Its native Chronometer ticks in the launcher, and cache changes drive redraws without a periodic widget update.
- `tile/RunningTileService` implements the Quick Settings tile, with what it shows from `tile/RunningTileContents`. `shortcuts/` publishes cached favorites as launcher shortcuts. Both use the offline change queue.
- The running timer's notification (N1) is built, with its Live Update on Android 16 (N2), and runs no foreground service. `cache/RunningCheck` schedules the connected 15-minute current-entry check only while a cached timer runs.
- The Compose Material 3 adaptive library (`androidx.compose.material3.adaptive`) for the window size classes behind the navigation rail and the wide layouts. Built.

Every dependency must be free software.

<!-- kk:citations:start -->
# Citations

[1] [docs/PRD.md](../../../../../docs/PRD.md)
[2] 9c8de91d-411b-498c-b4ed-241fabaa877e:map:0
[3] 10bbbf6f-c8dc-4617-8119-44c0a28505ca:map:4
<!-- kk:citations:end -->
