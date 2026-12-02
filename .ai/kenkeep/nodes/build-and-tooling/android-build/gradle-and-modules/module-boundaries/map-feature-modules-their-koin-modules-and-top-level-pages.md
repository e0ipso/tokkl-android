---
type: map
title: 'Feature modules, their Koin modules and top-level pages'
description: >-
  Features depend on core only, bind their own Koin module and name their
  top-level pages and manifest components.
tags:
  - architecture
  - android
  - gradle
  - navigation
kk_schema_version: 3
kk_id: map-feature-modules-their-koin-modules-and-top-level-pages
kk_derived_from:
  - '10bbbf6f-c8dc-4617-8119-44c0a28505ca:map:2'
kk_relates_to:
  - map-app-composition-and-lifecycle-hooks
  - map-planned-android-stack
kk_depends_on: []
kk_confidence: high
---
The features are `:feature:signin`, `:feature:timer` (the Timer page with history, calendar, entry form and timer templates), `:feature:pomodoro`, `:feature:reports`, `:feature:projects`, `:feature:clients`, `:feature:tags`, `:feature:trash`, `:feature:settings` (with Licences), `:feature:sync`, `:feature:notification` (with the reminder and the chime), `:feature:shortcuts`, `:feature:tile` and `:feature:widget`. A feature depends on core modules only, never on another feature, names in its build file each core module its main sources use, and binds its own `xFeatureModule` Koin module, which `di/AppModules.kt` lists. A feature with a top-level page names its `TopLevelDestination` in its `FeatureRoutes.pages`: its route, label, icon, section hue, position and whether it sits on the More sheet. The app's navigation module puts every feature's pages into `TopLevelPages`, ordered by position (Timer 0, Pomodoro 10, Reports 20, Projects 30, Timer templates 40, Clients 50, Tags 60, Trash 70, Settings 80), so a new page needs no change in core or the app's bar. Each feature declares its manifest components under their full class names in its own manifest.

<!-- kk:related:start -->
# Related

- Related: [map-app-composition-and-lifecycle-hooks](../map-app-composition-and-lifecycle-hooks.md)
- Related: [map-planned-android-stack](../../map-planned-android-stack.md)
<!-- kk:related:end -->

<!-- kk:citations:start -->
# Citations

[1] 10bbbf6f-c8dc-4617-8119-44c0a28505ca:map:2
<!-- kk:citations:end -->
