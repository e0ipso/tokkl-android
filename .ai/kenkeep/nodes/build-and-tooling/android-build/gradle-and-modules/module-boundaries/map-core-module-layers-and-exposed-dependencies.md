---
type: map
title: Core module layers and exposed dependencies
description: >-
  Core modules stand in layers checked by ModuleLayersTest; each exposes with
  api only the modules its contracts carry.
tags:
  - architecture
  - android
  - gradle
kk_schema_version: 3
kk_id: map-core-module-layers-and-exposed-dependencies
kk_derived_from:
  - '10bbbf6f-c8dc-4617-8119-44c0a28505ca:map:2'
kk_relates_to:
  - map-planned-android-stack
  - map-build-conventions-resources-and-android-api-compatibility
kk_depends_on: []
kk_confidence: high
---
The core libraries stand in layers, each depending only on lower ones, as `ModuleLayersTest`'s `CORE_LAYERS` lists them. At the bottom, alone, `:core:model` (what the screens show and change, with typed ids, and the server's `Capabilities` flags). Above it, `:core:api` (the HTTP client and the API's types, whose calls take the model's ids), `:core:time` (account time and durations), `:core:ui` (the design system) and `:core:platform` (dispatchers, Koin helpers, the default network, WorkManager, receivers and the disk store interfaces). Above them `:core:session` (the token, the server and its trust, the capabilities' refresh, the account settings and their refresh, sign-out, the synced preferences, and `ServerProblem` with its words for a failed request), then `:core:cache` (the Room cache and the change queue), then `:core:timerstate` (the timer state engine, its actions and the controls, with no WorkManager and nothing a surface shows). The Pomodoro widget stays in `:feature:widget`: its receiver's class name, `com.github.e0ipso.tokkl.widget.PomodoroWidgetReceiver`, is the widget's identity on the launcher, so moving it to another package would drop every placed widget, and a package lives in one module. Then `:core:timersync` (the timer event stream, `TimerSyncService` that holds it in the background, declared in the module's own manifest, and `TimerSyncFollower`, which starts and stops both; and the timer state's Android delivery: in its `timernotice` package the expedited worker of the notification's and the widget's actions, what the timer's surfaces say when an action does not go through, `TimerFailureNotice`, which feature:notification implements with a toast, and `TimerFrame`, and in its `timersync` package the Pomodoro alarm, ring and widget redraw contracts, `PomodoroAlarmScheduler`, `PomodoroRingingPhase` and `PomodoroWidgetRedraw`, which the Pomodoro and widget features share), the parts several features show, `:core:catalog` (the catalog pages' frame), `:core:entryfields` (the entry fields editor and its picker) and `:core:trust` (the trust prompts), and `:core:navigation`, which holds the `Route` interface with Timer's and the entry form's routes, the `Navigator`, the contracts through which the features hand the host their parts, each bound only by the features that give it (`FeatureRoutes`, with which a feature declares its routes, adds its screens and names its top-level pages, `FeatureRequests`, with which it reads and opens its taps from outside the app, and `FrameContributions`, with which it adds its parts to the signed-in frame, gathered in `FeatureNavigation`), `PageBadge`, `SignInRoutes` and `TopLevelPages`. `:core:navigation` depends on `:core:model`, `:core:ui` and Navigation 3 only, with no Koin. Each module exposes with `api` only the modules whose types its consumers get through its contracts, and `ModuleLayersTest.EXPOSED` lists each such dependency with why. `:core:api` exposes `:core:model`, and of its libraries only kotlinx-serialization-core and the coroutines: OkHttp and kotlinx-serialization-json are implementation details, so no module above compiles against OkHttp, and a module that writes JSON of its own names the JSON library. `:core:session` exposes `:core:api`, `:core:model` and `:core:time`, since `Session` is the API client provider and the account settings give the account's time. `:core:cache` and `:core:timerstate` expose only `:core:model`, `:core:timersync` and `:core:trust` nothing, and `:core:entryfields` only `:core:model` and `:core:time`, so a picker brings no Room or OkHttp to its users. Every module names in its build file each module its sources use, so a module that uses `:core:timerstate` compiles against `:core:model` with it. What only a module's own Koin module builds, such as `TimerSync`'s constructor and connections and the queue's delivery wiring, is internal. `:core:entryfields` and `:core:catalog` draw with `:core:ui` as an implementation detail, since none of their signatures name its types. No module outside `:core:cache` names Room, its database or a table: they read what changed through the cache's flows, such as `AccountCache.entriesOrQueueChanged`, and `PackageLayersTest.roomStaysInTheCache` checks it.

<!-- kk:related:start -->
# Related

- Related: [map-planned-android-stack](../../map-planned-android-stack.md)
- Related: [map-build-conventions-resources-and-android-api-compatibility](../map-build-conventions-resources-and-android-api-compatibility.md)
<!-- kk:related:end -->

<!-- kk:citations:start -->
# Citations

[1] 10bbbf6f-c8dc-4617-8119-44c0a28505ca:map:2
<!-- kk:citations:end -->
