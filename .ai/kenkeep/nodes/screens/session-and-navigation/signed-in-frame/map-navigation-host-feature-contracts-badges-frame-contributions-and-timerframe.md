---
type: map
title: 'Navigation host feature contracts: badges, frame contributions and TimerFrame'
description: >-
  navhost names no feature; features hand it PageBadge, FrameContributions,
  SignInRoutes and TimerFrame through core:navigation.
tags:
  - navigation
  - architecture
  - android
kk_schema_version: 3
kk_id: >-
  map-navigation-host-feature-contracts-badges-frame-contributions-and-timerframe
kk_derived_from:
  - '10bbbf6f-c8dc-4617-8119-44c0a28505ca:map:44'
  - '65e0cc00-946d-42ad-9ab3-2ea4609bc4cb:map:15'
kk_relates_to:
  - map-navigation-route-serialization-and-feature-registration
  - map-feature-modules-their-koin-modules-and-top-level-pages
kk_depends_on: []
kk_confidence: high
---
The app's `navhost` package names no feature, by package or R class, and `PackageLayersTest.theNavigationHostNamesNoFeature` fails when it does. Each feature hands the host its parts through core:navigation. `PageBadge` is an open class; a feature declares its own subclass, `TimerBadge` or `PomodoroBadge`, which takes the one flow it shows (the cache's running entry, or the held timer state), and binds it to `PageBadge` in Koin. Each puts a running dot on its page's item with the label TalkBack reads as its state: Timer's while an entry runs ("Timer running"), Pomodoro's while the server's session runs; `SignedInViewModel` turns them into the frame's `badges` (`runningPages`). A route that shows the timer says so with `Route.showsTimerNotices` (Timer, the fullscreen timer and Pomodoro), and there the short Stop's Undo and the timer's notices share one snackbar host. A focused route, the fullscreen timer, shows alone. A feature that shows something in the frame binds `FrameContributions`: `frameBand` gives the band right above the bar (or at the bottom beside the rail) and `frameNotice` a notice over the page. Only the sync feature binds one, `SyncFrameContributions`: the sync feature's `SyncStatusBand`, from `LastAnswer`, the time of the last 2xx, and its discarded changes' notice, both from `SyncFrameViewModel` in the session's store. A feature's notice sits below the timer's snackbars and the notification permission's prompt. The band's sign-in opens `SignInRoutes.again()`, which the sign-in feature binds. `navhost/SignedInViewModel`, in the signed-in session's store, gives `SignedInHost` the dots, the short Stop's Undo and the trust prompt. `TokklNavHost`, in `navhost`, takes the features' `FeatureNavigation`, the top-level pages, the sign-out count, the capabilities, the `SignInRoutes`, a function that gives the timer's `TimerFrame` and the notification permission's prompt as plain parameters, which MainActivity injects (`by inject()`) and hands over; MainActivity is where the app names the Timer feature's view model, whose `frame` it passes, and the notification feature's prompt. No composable of the host calls `koinInject` or `getKoin`. The frame reads the timer only through `TimerFrame`, in the `timernotice` package of core:timersync, which `TimerViewModel.frame`, a `TimerFrameSource`, implements: whether the timer settled idle, which closes the fullscreen timer and the entry form above it, whether the Timer page shows its List view, the starts that may ask for the notification permission, and the notices the frame shows. Its More icon and the snackbars' Undo come from core:ui, and the bar's item styling, `navhost/NavigationBarItems.kt`, is the app's. The Pomodoro page hands its starts and retries to the permission prompt through `NotificationPrompts`, which `NavigationHost` lends every screen; it stays in core:navigation because the frame and the Pomodoro feature both use it.

<!-- kk:related:start -->
# Related

- Related: [map-navigation-route-serialization-and-feature-registration](../navigation-state/map-navigation-route-serialization-and-feature-registration.md)
- Related: [map-feature-modules-their-koin-modules-and-top-level-pages](../../../build-and-tooling/android-build/gradle-and-modules/module-boundaries/map-feature-modules-their-koin-modules-and-top-level-pages.md)
<!-- kk:related:end -->

<!-- kk:citations:start -->
# Citations

[1] 10bbbf6f-c8dc-4617-8119-44c0a28505ca:map:44
[2] 65e0cc00-946d-42ad-9ab3-2ea4609bc4cb:map:15
<!-- kk:citations:end -->
