---
type: map
title: Running timer chime alarm chain
description: >-
  ChimeSync keeps one alarm at the next chime of a running timer. reconcile
  never plays; fire plays the reached chime once, late if needed.
tags:
  - chime
  - alarms
  - notification
  - timer
kk_schema_version: 3
kk_id: map-running-timer-chime-alarm-chain
kk_derived_from:
  - 'ae9cbe0a-abb9-4482-a27b-3b009e5dbec7:map:0'
  - '65e0cc00-946d-42ad-9ab3-2ea4609bc4cb:map:5'
kk_relates_to:
  - map-running-timer-notification-follows-the-cache
  - map-pomodoro-phase-alarms-and-rearming
  - map-sign-out-ordering-and-account-cleanup
  - map-feature-modules-their-koin-modules-and-top-level-pages
kk_depends_on: []
kk_confidence: medium
---
The running timer chime lives in the `chime` package of `feature/notification`. `ChimeHook` starts at process start and feeds `ChimeSync.reconcile` from the cache's running entry, the timer controls and the chime setting. `AccountChime` builds the input from one read of `CurrentTimerState.currentControls()`, so the running entry and its clock always agree. A timer qualifies only while the controls show a running entry and the server holds no Pomodoro session. A resumed pause chain counts its stored seconds, so Resume does not restart the cycle.

`ChimeSync` keeps a `ChimeTimer` (entry id, start, last chime heard, minutes) in `ChimeStore` and holds one lock for `reconcile` and `fire`. `reconcile` never plays a chime: a new timer, a timer with nothing stored and a changed interval record the chime already reached as heard. `fire` plays the latest reached chime once when it is newer than the stored index, and it saves the index before it posts, so a second delivery or process death never plays a chime twice. A chime that came due while the process was dead or the phone was off stays due and plays once, late, at the next reconcile. The owner accepted this late chime over skipping it, because skipping would drop every chime whose alarm wakes a dead process. Stop, Pause, sign-out (`SignOutPhase.CLEAR_DATA`), a disabled setting or a Pomodoro session cancel the alarm and remove the notice.

`ChimeAlarm` sets one `setExactAndAllowWhileIdle` alarm, or `setAndAllowWhileIdle` where Android 12 and 12L have exact alarms revoked. `ChimeAlarmReceiver` handles `com.github.e0ipso.tokkl.chime.FIRE`. `ChimeRearmReceiver` (boot, package replaced, time and timezone changes, exact-alarm grant) is enabled only while the phone is signed in with the chime on (`ChimeAlarms.keepAcrossRestarts`). Never enable or disable it per timer: every component state change sends `PACKAGE_CHANGED`, and the widget service then clears and redraws every placed widget of the app, which broke the widget tests' one-second deadlines. Both receivers log an `IOException` from the store and do not crash. `ChimeNotifier` posts notification ID 5 on channel `running_timer_chime` (`ChimeChannel.ID` in `core/platform`) with its own WAV and a 5 second timeout.

When changing this, keep `chime` in the feature layer of `PackageLayersTest`, which maps `notification` to `reminder` and `chime`.

<!-- kk:related:start -->
# Related

- Related: [map-running-timer-notification-follows-the-cache](map-running-timer-notification-follows-the-cache.md)
- Related: [map-pomodoro-phase-alarms-and-rearming](map-pomodoro-phase-alarms-and-rearming.md)
- Related: [map-sign-out-ordering-and-account-cleanup](../screens/session-and-navigation/map-sign-out-ordering-and-account-cleanup.md)
- Related: [map-feature-modules-their-koin-modules-and-top-level-pages](../build-and-tooling/android-build/gradle-and-modules/module-boundaries/map-feature-modules-their-koin-modules-and-top-level-pages.md)
<!-- kk:related:end -->

<!-- kk:citations:start -->
# Citations

[1] ae9cbe0a-abb9-4482-a27b-3b009e5dbec7:map:0
[2] 65e0cc00-946d-42ad-9ab3-2ea4609bc4cb:map:5
<!-- kk:citations:end -->
