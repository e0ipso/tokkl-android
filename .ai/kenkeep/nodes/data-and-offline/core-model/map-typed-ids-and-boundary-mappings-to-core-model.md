---
type: map
title: 'Typed ids and boundary mappings to core:model'
description: >-
  Ids are value classes; Room rows, API wire types and saved state map to and
  from the model at fixed boundaries.
tags:
  - cache
  - room
  - ui
  - api
kk_schema_version: 3
kk_id: map-typed-ids-and-boundary-mappings-to-core-model
kk_derived_from:
  - '10bbbf6f-c8dc-4617-8119-44c0a28505ca:map:14'
  - '65e0cc00-946d-42ad-9ab3-2ea4609bc4cb:map:11'
kk_relates_to:
  - map-catalog-form-restoration-and-project-tasks
  - map-navigation-route-serialization-and-feature-registration
  - map-offline-entry-mutations-and-local-id-mapping
  - map-catalog-server-repositories-and-the-refresh-after-a-change
  - map-core-module-layers-and-exposed-dependencies
kk_depends_on: []
kk_confidence: high
---
The ids are value classes: `EntryId`, `WorkspaceId`, `ProjectId`, `ClientId`, `TaskId` and `TagId`, so a project id cannot go where a task id belongs. Each is `@Serializable` and serializes as its number, so routes and core:api's request and answer types hold one. Its `toString` is the number, so text keys and logs built from an id read as before. `LocalEntryId` is the negative id of an entry the phone created, and only `EntryId.local` makes one (see the change queue node).

Where each boundary maps:

- `:core:cache` maps its Room rows to the model in `CacheModels.kt`, and `ServerTimeEntry.toTimeEntry()` reads a server entry. The rows keep `Long` columns. Room 2.8 binds value class columns (on 2026-11-08 KSP generated `entity.id.value` for a `TagId` column and the exported schema stayed the same), but typed rows would retype the queue, the sender and their tests with no change outside the module.
- core:api reads each catalog answer into a type of its own in `WorkspaceItems.kt`, such as `WorkspaceTag`, `WorkspaceClient`, `WorkspaceProject` and `ProjectTask`, with typed ids, and the feature's server repository (`ServerTagsRepository`, `ServerClientsRepository`, `ServerProjectsRepository`, `ServerTasksRepository`) maps it to the model or a page type. `ServerReportsRepository` maps `ReportSearchRow`, `ReportSearchEntry` and `WeeklyReportRow` the same way. Reports keep their filter ids as numbers, the shape of their requests.
- The server's timer state (`TimerState` and its parts) stays core:api's wire type, which core:timerstate stores as the server sent it. Above it the screens read `HeldTimerState`, whose pause chain, Pomodoro session and discarded pomodoro are the model's `PauseChain` (sealed: `Paused`, or `Resumed` with its clone's id, as the server derives paused from the clone), `PomodoroSession`, `PomodoroPhase` and `DiscardedPomodoro`, mapped once by `TimerState.held` in `timerstate/TimerStateMapping.kt`. `PhaseKind` and `PhaseTransition` live in core:model, and the wire types use them too. The trash's `TrashEntry`, whose `id` is an `EntryId`, stays core:api's type: `ServerTrashRepository` maps each row to the trash page's own `DeletedEntry`, with its start and deletion time as `Instant`s, its duration as a `Duration`, null while it ran, and a `ProjectId`. A timestamp that does not read leaves that field null and the row in the list, as the page showed it before (`DeletedEntryTest`).

`PackageLayersTest` checks these boundaries beside its package layer rules: no main source outside `:core:cache` names a Room row, Room or the cache's database, no other module's build file takes Room, and no feature file that declares a view model or a composable imports a `@Serializable` class of `:core:api`.

A `LazyColumn` key or a `rememberSaveable` value goes into a Bundle, which cannot hold a value class, so it takes `id.value`, as the tags list does. A form's saved state goes through kotlinx.serialization instead, which writes an id as its number (`SavedEntryForm`, `SavedClientsOverlay`, `SavedProjectForm`). Intent extras and Glance action parameters hold the number too, with 0 for no entry where the target is `TimerTarget.Paused`. JUnit's `assertEquals(Object, Object)` compiles with an `EntryId` on one side and a `Long` on the other, then fails at run time: wrap the expected number in its id type, or compare `id.value`.

<!-- kk:related:start -->
# Related

- Related: [map-catalog-form-restoration-and-project-tasks](../../screens/catalog-pages/map-catalog-form-restoration-and-project-tasks.md)
- Related: [map-navigation-route-serialization-and-feature-registration](../../screens/session-and-navigation/navigation-state/map-navigation-route-serialization-and-feature-registration.md)
- Related: [map-offline-entry-mutations-and-local-id-mapping](../change-queue/map-offline-entry-mutations-and-local-id-mapping.md)
- Related: [map-catalog-server-repositories-and-the-refresh-after-a-change](../../screens/catalog-pages/server-mutations/map-catalog-server-repositories-and-the-refresh-after-a-change.md)
- Related: [map-core-module-layers-and-exposed-dependencies](../../build-and-tooling/android-build/gradle-and-modules/module-boundaries/map-core-module-layers-and-exposed-dependencies.md)
<!-- kk:related:end -->

<!-- kk:citations:start -->
# Citations

[1] 10bbbf6f-c8dc-4617-8119-44c0a28505ca:map:14
[2] 65e0cc00-946d-42ad-9ab3-2ea4609bc4cb:map:11
<!-- kk:citations:end -->
