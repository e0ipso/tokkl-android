---
type: map
title: Running timer notification follows the cache's running entry
description: >-
  notification/RunningNotificationSync posts, replaces and removes the ongoing
  notification from the cache and the held timer state. Stop works offline,
  Pause needs the server.
tags:
  - notification
  - offline
  - android
kk_schema_version: 3
kk_id: map-running-timer-notification-follows-the-cache
kk_derived_from:
  - '10bbbf6f-c8dc-4617-8119-44c0a28505ca:map:22'
kk_relates_to:
  - map-online-timer-actions-and-native-control-failures
  - map-timer-event-stream-and-service-lifetime
  - practice-never-wait-for-server-on-start-stop
  - map-ordered-entry-sending-and-refusals
  - map-offline-entry-mutations-and-local-id-mapping
  - practice-talk-only-to-configured-server
kk_depends_on: []
kk_confidence: high
---
`notification/RunningNotificationSync` keeps the running timer's ongoing notification (`docs/PRD.md` N1) in step with the cache's running entry. Its `RunningNotificationHook` (second in the app's hook order in `di/HooksModule.kt`, right after the refresh requests, since later hooks may change the notification), which `AppStartup` runs from `TokklApplication.onCreate`, starts it in every process, off the main thread, and reposts it when the user allows notifications. Every start, stop and edit lands in the cache first, whichever surface makes it, so following the cache covers the app, an offline start, the notification's own Stop and a refresh that finds a timer started elsewhere. Do not post the notification from a screen. The running timer chime (`docs/PRD.md` N9) lives in this feature too: `chime/ChimeHook` hands each change of the cache's running entry, the held timer controls and `ChimeSetting` to `ChimeSync`, which keeps one alarm set for the next chime and posts a short notification on the `running_timer_chime` channel.

`RunningNotifier` shows the description, the project and a system chronometer that counts from the entry's start, so this notification needs no foreground service and the app sets no alarm to update it. The timer sync service has its own notification (see the timer state node). Its Stop action reaches `StopTimerReceiver`, which is not exported, stops the entry on the phone and queues the change without opening the app, so it works offline. The receiver keeps `goAsync` only for that local write. Pause, Resume and Stop while paused go to the server through `TimerSurfaceActions` in an expedited `TimerActionWorker`, which `sendTimerAction` enqueues and the Koin worker factory builds, which keeps the process alive while the server answers and which runs once, with no retry. It sits in the `timernotice` package of core:timersync, the Android layer above the timer state, bound in that package's `timerNoticeModule`, because the Timer widget sends its server actions through it too. These actions need a connection, and a failure shows a toast through the `TimerFailureNotice` that this feature binds as `ToastTimerFailureNotice`, and the notification stays as it was. While the server's chain is paused, a quiet notification that is not ongoing shows the paused total with Resume and Stop, and its Stop is the server's Discard. Pause is absent without the `timerState` capability and during a Pomodoro session. Each action carries the `TimerTarget` it was drawn for: the entry id or the paused revision, and an account name, so an old notification does nothing. Pause's target carries no revision: it sends the one `TimerRevisions.forPause` chooses when the worker runs, so a rename after the notification was drawn does not get it refused. The first timer start requests `POST_NOTIFICATIONS` on Android 13 and later. Until the user allows it, `post` does nothing. A later grant reposts the current timer.

`RunningNotificationContent.Running` carries the running target and chronometer start. `Paused` carries the paused revision and frozen duration, with no placeholder entry id or timestamp. A paused notification persists its key alone and never asks the queue to remap an entry.

A swiped-away notification stays away until the running entry changes, also across a new process. `RunningNotificationStore` keeps the followed entry's key and id in its own preferences file. The key (`RunningNotificationContent.key`) is a SHA-256 hash of the entry's fields with its start to the second, so the file holds no description or name. The server's echo of a phone-made start brings a new id, whole seconds, a trimmed description and the account's tag case, and the key does not change for any of them. The followed id is mapped through `ChangeQueue.currentId`, so when the server has answered the create, its id counts as the same entry and nothing is posted again. Two starts with the same fields within one second share a key, and the id tells them apart, so the newer one still posts. Sign-out calls `forget()`.

<!-- kk:related:start -->
# Related

- Related: [map-online-timer-actions-and-native-control-failures](timer-state-and-sync/map-online-timer-actions-and-native-control-failures.md)
- Related: [map-timer-event-stream-and-service-lifetime](timer-state-and-sync/map-timer-event-stream-and-service-lifetime.md)
- Related: [practice-never-wait-for-server-on-start-stop](practice-never-wait-for-server-on-start-stop.md)
- Related: [map-ordered-entry-sending-and-refusals](change-queue/map-ordered-entry-sending-and-refusals.md)
- Related: [map-offline-entry-mutations-and-local-id-mapping](change-queue/map-offline-entry-mutations-and-local-id-mapping.md)
- Related: [practice-talk-only-to-configured-server](../api-and-security/practice-talk-only-to-configured-server.md)
<!-- kk:related:end -->

<!-- kk:citations:start -->
# Citations

[1] 10bbbf6f-c8dc-4617-8119-44c0a28505ca:map:22
<!-- kk:citations:end -->
