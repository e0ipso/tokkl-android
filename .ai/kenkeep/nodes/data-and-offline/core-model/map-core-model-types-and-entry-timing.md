---
type: map
title: 'core:model types and entry timing'
description: >-
  core:model holds what the screens show; a TimeEntry timing is a sealed
  EntryTiming, read from flat shapes with EntryTiming.of.
tags:
  - cache
  - ui
  - api
  - time
kk_schema_version: 3
kk_id: map-core-model-types-and-entry-timing
kk_derived_from:
  - '10bbbf6f-c8dc-4617-8119-44c0a28505ca:map:14'
  - '65e0cc00-946d-42ad-9ab3-2ea4609bc4cb:map:12'
kk_relates_to:
  - map-account-cache-storage-and-history-window
  - map-offline-entry-mutations-and-local-id-mapping
  - map-core-module-layers-and-exposed-dependencies
kk_depends_on: []
kk_confidence: high
---
`:core:model`, package `model`, holds what the screens show and change: `TimeEntry`, `EntryTiming`, `Project`, `Client`, `Task`, `Tag`, `Favorite`, `EntryFields`, `EntryWithSendState` and `RunningEntryIdentity`, with `fields()`.

A `TimeEntry`'s `timing` is a sealed `EntryTiming`: `Running(start)`, `Stopped(start, stop)` or `AllDay(day, start, duration)`, a no-time entry. `Stopped` and `AllDay` are both `EntryTiming.Ended`, which has a `stop`, so a running no-time entry or a timed entry with a day cannot be made. `AllDay.day` is null for an entry from the server, whose midnight `start` names the day, and `dayIn(zone)` reads it. `TimeEntry.start` and `TimeEntry.stop` read the timing, the stop null while it runs. The flat shapes keep a start, a stop, a no-time flag and a day: the cache's rows, the queue's `PendingChange`, the server's `ServerTimeEntry` and the entry form's `SavedEntry`. Each reads them with `EntryTiming.of`, where a row without a stop runs whatever its flag says, and writes them back field by field. `EntryChanges.create` and `updateOlder` take an `EntryTiming.Ended`, `update` any timing, and core:entryfields' `AccountTime.noTimeEntry(day, seconds)` makes a no-time entry's timing from its day's midnight and the snapped duration. The calendar's `CalendarEntry` and the history's `HistoryEntry` carry the timing too, the history's as an `Ended` one. `EntryTimingTest` pins the flat reading. It is a Kotlin/JVM module, alone in the bottom layer, and needs no other app module, only kotlinx-serialization-core for the ids. `:core:api` depends on it and exposes it, because its calls take these ids and its answers carry them.

<!-- kk:related:start -->
# Related

- Related: [map-account-cache-storage-and-history-window](../account-cache/map-account-cache-storage-and-history-window.md)
- Related: [map-offline-entry-mutations-and-local-id-mapping](../change-queue/map-offline-entry-mutations-and-local-id-mapping.md)
- Related: [map-core-module-layers-and-exposed-dependencies](../../build-and-tooling/android-build/gradle-and-modules/module-boundaries/map-core-module-layers-and-exposed-dependencies.md)
<!-- kk:related:end -->

<!-- kk:citations:start -->
# Citations

[1] 10bbbf6f-c8dc-4617-8119-44c0a28505ca:map:14
[2] 65e0cc00-946d-42ad-9ab3-2ea4609bc4cb:map:12
<!-- kk:citations:end -->
