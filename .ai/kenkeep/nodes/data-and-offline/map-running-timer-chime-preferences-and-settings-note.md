---
type: map
title: Running timer chime preferences and Settings note
description: >-
  ChimeSetting is a SyncedPreference (on, 15 min, 5 to 120). Settings shows a
  note when the chime cannot sound, with a version-aware button.
tags:
  - chime
  - preferences
  - settings
  - notification
kk_schema_version: 3
kk_id: map-running-timer-chime-preferences-and-settings-note
kk_derived_from:
  - 'ae9cbe0a-abb9-4482-a27b-3b009e5dbec7:map:1'
kk_relates_to:
  - map-pomodoro-defaults-four-preferences-with-offline-persistence
  - map-account-refresh-steps-and-preference-readers
  - map-session-stores-and-pre-frame-preferences
  - map-tokkl-toggl-api
kk_depends_on: []
kk_confidence: medium
---
`ChimeSetting` in `core/session` is a `SyncedPreference<ChimePreferences>` kept like the reminder setting. The defaults are on and 15 minutes, and `clamped()` holds the minutes in `5..120`. The phone sends only `running_timer_chime_enabled` and `running_timer_chime_minutes` (`ChimeChange` in `core/api`) to `/me/preferences`. The server keeps them only when an account refresh (`AppRefreshSteps`) finds both keys. Older Tokkl servers and Toggl Track keep them on the phone.

The Settings chime section (`ChimeSection`) has the switch, the minutes row and a note when `ChimeAudibility` is not `AUDIBLE`. `NEEDS_PERMISSION` applies only on Android 13 and later without `POST_NOTIFICATIONS`. `MUTED` means the app's notifications or the chime channel are off. The button reads "Allow notifications" and asks for the permission only while Android can still show the prompt. Otherwise, and always on Android 12, it reads "Open chime settings" and opens the chime channel's system settings. Settings checks audibility again on resume.

When changing this, make instrumented tests expect the button label for the device's Android version, and reset the chime preferences before a test opens Settings: app data can stay on the test AVD between runs, so a value left by an earlier manual check changes what the test sees.

<!-- kk:related:start -->
# Related

- Related: [map-pomodoro-defaults-four-preferences-with-offline-persistence](map-pomodoro-defaults-four-preferences-with-offline-persistence.md)
- Related: [map-account-refresh-steps-and-preference-readers](account-cache/map-account-refresh-steps-and-preference-readers.md)
- Related: [map-session-stores-and-pre-frame-preferences](../screens/session-and-navigation/map-session-stores-and-pre-frame-preferences.md)
- Related: [map-tokkl-toggl-api](../api-and-security/map-tokkl-toggl-api.md)
<!-- kk:related:end -->

<!-- kk:citations:start -->
# Citations

[1] ae9cbe0a-abb9-4482-a27b-3b009e5dbec7:map:1
<!-- kk:citations:end -->
