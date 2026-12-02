---
type: map
title: Capability probes and persisted feature flags
description: >-
  Trash and timer probes distinguish absent endpoints from temporary failures
  and load flags before early callers.
tags:
  - api
  - compatibility
  - offline
kk_schema_version: 3
kk_id: map-capability-probes-and-persisted-feature-flags
kk_derived_from:
  - '10bbbf6f-c8dc-4617-8119-44c0a28505ca:map:13'
kk_relates_to:
  - practice-check-capabilities-not-server-version
  - map-timer-state-acceptance-and-persistence
  - map-timer-event-stream-and-service-lifetime
  - map-trash-capability-and-server-operations
  - map-account-refresh-steps-and-preference-readers
kk_depends_on: []
kk_confidence: high
---
`Capabilities`, in core:model, holds the Tokkl-only flags `trash`, `restore`, `favorites`, `timeResolution`, `negatedFilters`, `summaryCsv`, `detailedCsv`, `timerState` and `allDay`; core:session's `capabilities/Capabilities.kt` sets them after each refresh (`updatedWith`). `favorites` follows Tokkl's `role` in `/me` and also covers Tokkl's other preference keys that the app reads and writes, such as `timerView`. `timeResolution` follows the refresh's stored `time_resolution_minutes`, which the account refresh merges from `/me/preferences` (Tokkl 2.8.0 and later) and `/me` (Tokkl 2.7 and older) and hands to the refresh steps. `negatedFilters` also follows `role`: report requests may carry `exclude_project_ids`, `exclude_client_ids` and `exclude_tag_ids`, which every Tokkl release takes and Toggl Track's Reports API v3 lacks. `summaryCsv`, `detailedCsv` and `allDay` are null until a refresh, true on Tokkl until a request proves the feature gone, and false on Toggl Track; a false stays false. A CSV POST's 404 or 410 calls `csvMissing`, and a Tokkl time entry list without `all_day` (Tokkl before 1.11.0) calls `allDayMissing`. `probeTrash` sends `GET /api/app/trash` through `trash.probe()`, which answers whether it is a list: a list is `PRESENT`, a 404 or a 2xx that is not a list is `ABSENT`, and anything else is `UNKNOWN`, which keeps the trash and restore flags as they were. Restore lives in the same router as the trash, so the trash probe decides it too. A trash call outside the probe that gets the same 404 calls `CapabilitiesSource.trashMissing()`, which turns both flags off. `probeTimerState` sends `GET /api/app/timer` the same way: a body that parses as a timer state is `Present`, a 404 or a body that is not a timer state is `Absent`, and anything else is `Unknown`, which keeps the flag as it was. `timerState` is false on Toggl Track and on Tokkl before 1.10.0. When it is false, Pomodoro leaves the navigation, Pause and Resume leave every timer surface and the sync service does not run. A state the probe read goes to the timer state source, so the refresh sends no second request for it (see the timer state node). `CapabilitiesStore` keeps the flags in the private preferences file `capabilities`, and features read them from `CapabilitiesSource`, which loads them at process start off the main thread. Code outside the screens that may run before that load ends reads them through `current()`, the `loaded` flow or the suspending checks, such as `offersTimerApi()`, which wait for it. A class that needs only the timer API check takes it as a `suspend () -> Boolean`, which Koin fills with `CapabilitiesSource::offersTimerApi`; the change sender, the Timer view, the Pomodoro defaults and the app's refresh steps take `CapabilitiesSource` itself. A reader of one flow takes the flow (`state` or `loaded`), and a caller of one change of the flags takes the function, such as `trashMissing` or `csvMissing`; every change of the flags suspends and runs one at a time under a `Mutex`.

<!-- kk:related:start -->
# Related

- Related: [practice-check-capabilities-not-server-version](../../api-and-security/practice-check-capabilities-not-server-version.md)
- Related: [map-timer-state-acceptance-and-persistence](../timer-state-and-sync/map-timer-state-acceptance-and-persistence.md)
- Related: [map-timer-event-stream-and-service-lifetime](../timer-state-and-sync/map-timer-event-stream-and-service-lifetime.md)
- Related: [map-trash-capability-and-server-operations](../../screens/session-and-navigation/map-trash-capability-and-server-operations.md)
- Related: [map-account-refresh-steps-and-preference-readers](map-account-refresh-steps-and-preference-readers.md)
<!-- kk:related:end -->

<!-- kk:citations:start -->
# Citations

[1] 10bbbf6f-c8dc-4617-8119-44c0a28505ca:map:13
<!-- kk:citations:end -->
