---
type: map
title: 'Top-level pages, the bottom bar and back behaviour'
description: >-
  TopLevelPages from each feature fill the bar, rail and More sheet in position
  order; pages open above Timer.
tags:
  - navigation
  - ui
  - android
kk_schema_version: 3
kk_id: map-top-level-pages-the-bottom-bar-and-back-behaviour
kk_derived_from:
  - '10bbbf6f-c8dc-4617-8119-44c0a28505ca:map:44'
  - '65e0cc00-946d-42ad-9ab3-2ea4609bc4cb:map:16'
kk_relates_to:
  - map-tokkl-colour-tokens-and-font
  - map-report-state-lifetimes-and-widget-navigation
  - map-feature-modules-their-koin-modules-and-top-level-pages
kk_depends_on: []
kk_confidence: high
---
Every signed-in screen sits in `SignedInFrame` with the bottom bar of `navhost/AppNavigation.kt` in the app on a compact window, as on Tokkl's web app on a phone (`docs/PRD.md` 5.11, B1 to B3). The bar, the rail and the More sheet show `TopLevelPages`, which `di/NavigationModule.kt` builds from the `TopLevelDestination`s each feature names in its `FeatureRoutes.pages`: the page's route, label, icon, section hue, position, whether it sits on the More sheet, and `isAvailable`, what it needs of the server's `Capabilities` (Trash the trash API, Timer templates the favorites key, Pomodoro the timer API). `TopLevelPages.unavailable` gives the pages the server lacks, which show nowhere and open Timer in their place. The pages stand in the order of their positions, which follow NAV in App.tsx in steps of ten. Each page's value, such as `tagsPage`, sits in the feature's `XEntries.kt`, not in the file of its Koin module: a top-level value declared below `module {}` in the same file is still null when the module's lambda runs, which on 2026-11-08 failed every unit test that loaded `appModules`. Opening a page from the bar or the sheet puts it right above Timer, so Back goes to Timer and Back from Timer leaves the app. A screen opened from a page, such as Licences from Settings, stacks above that page, and the bar keeps marking the page. Every signed-in page draws `TokklTopBar` with its title as its `Scaffold`'s top bar. The pages in the bar have no back arrow there. Licences, the project and client forms and the entry form pass `onBack` for one.

<!-- kk:related:start -->
# Related

- Related: [map-tokkl-colour-tokens-and-font](../../../design/map-tokkl-colour-tokens-and-font.md)
- Related: [map-report-state-lifetimes-and-widget-navigation](../../reports/map-report-state-lifetimes-and-widget-navigation.md)
- Related: [map-feature-modules-their-koin-modules-and-top-level-pages](../../../build-and-tooling/android-build/gradle-and-modules/module-boundaries/map-feature-modules-their-koin-modules-and-top-level-pages.md)
<!-- kk:related:end -->

<!-- kk:citations:start -->
# Citations

[1] 10bbbf6f-c8dc-4617-8119-44c0a28505ca:map:44
[2] 65e0cc00-946d-42ad-9ab3-2ea4609bc4cb:map:16
<!-- kk:citations:end -->
