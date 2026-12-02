# kenkeep Index: screens / session-and-navigation / signed-in-frame

↑ Parent: [session-and-navigation](../index.md)

> kenkeep navigation: the injected body above is the root index node, the top-level catalog of branches and root-level leaves. Do not expect the whole knowledge base here; descend on demand. Read the root index node, pick one or more branches whose intent and tags match your task (several branches can be relevant), and read those branch `index.md` nodes. Descend further only where the task needs it, opening only the leaves you have confirmed are relevant. Follow each leaf's `relates_to` and `depends_on` cross edges to reach related leaves in other branches. You decide how deep to go per branch.

> This index only orients you; leaves hold the durable guidance. Open at least one relevant leaf before acting.

## Subfolders
_None._

## Conventions (how we build)
_None yet._

## Components (what exists)
- Open [**Top-level pages, the bottom bar and back behaviour**](map-top-level-pages-the-bottom-bar-and-back-behaviour.md) to learn about: TopLevelPages from each feature fill the bar, rail and More sheet in position order; pages open above Timer. #navigation #ui #android
- Open [**Window size classes and adaptive layouts**](map-window-size-classes-and-adaptive-layouts.md) to learn about: windowWidth maps to COMPACT, MEDIUM or EXPANDED; wider windows get the rail and the entry form beside the history. #navigation #ui #android #adaptive
- Open [**Navigation host feature contracts: badges, frame contributions and TimerFrame**](map-navigation-host-feature-contracts-badges-frame-contributions-and-timerframe.md) to learn about: navhost names no feature; features hand it PageBadge, FrameContributions, SignInRoutes and TimerFrame through core:navigation. #navigation #architecture #android

## By topic

### #android
- Open [**Wait on the app's own handlers, never on a latch in production code**](../../../testing/instrumented-test-authoring/practice-wait-on-the-apps-handlers-not-production-latches.md) — Device tests wait for receiver and service work by wrapping the handler in the Koin graph, or on an effect the app already shows. Production has no test latches or test-only branches.
- Open [**Match production windows and real touch hit testing**](../../../testing/instrumented-test-authoring/practice-match-production-windows-and-real-touch-hit-testing.md) — Edge-to-edge, keyboard insets, stable controls and visible press points prevent false UI results.
- Open [**Let the runner own emulator boot and settings**](../../../testing/emulator-runtime/practice-let-the-runner-own-emulator-boot-and-settings.md) — The runner owns adb startup, emulator readiness and temporary device settings.
### #navigation
- Open [**Navigation route serialization and feature registration**](../navigation-state/map-navigation-route-serialization-and-feature-registration.md) — Feature serializers preserve route identities and numeric IDs, while navigation contracts isolate feature screens and entries.
- Open [**Top-level pages, the bottom bar and back behaviour**](map-top-level-pages-the-bottom-bar-and-back-behaviour.md) — TopLevelPages from each feature fill the bar, rail and More sheet in position order; pages open above Timer.
- Open [**External navigation requests and intent consumption**](../navigation-state/map-external-navigation-requests-and-intent-consumption.md) — Features decode serializable taps, consume intent extras once, and retain pending requests through configuration changes and process death.
### #ui
- Open [**Timer page layout and scroll-away header**](../../timer-history-calendar/map-timer-page-layout-and-scroll-away-header.md) — Bounded Timer content and the shared scroll-away header adapt to short and wide windows.
- Open [**Navigation route serialization and feature registration**](../navigation-state/map-navigation-route-serialization-and-feature-registration.md) — Feature serializers preserve route identities and numeric IDs, while navigation contracts isolate feature screens and entries.
- Open [**Top-level pages, the bottom bar and back behaviour**](map-top-level-pages-the-bottom-bar-and-back-behaviour.md) — TopLevelPages from each feature fill the bar, rail and More sheet in position order; pages open above Timer.
### #adaptive
- Open [**Window size classes and adaptive layouts**](map-window-size-classes-and-adaptive-layouts.md) — windowWidth maps to COMPACT, MEDIUM or EXPANDED; wider windows get the rail and the entry form beside the history.
### #architecture
- Open [**Core module layers and exposed dependencies**](../../../build-and-tooling/android-build/gradle-and-modules/module-boundaries/map-core-module-layers-and-exposed-dependencies.md) — Core modules stand in layers checked by ModuleLayersTest; each exposes with api only the modules its contracts carry.
- Open [**Feature modules, their Koin modules and top-level pages**](../../../build-and-tooling/android-build/gradle-and-modules/module-boundaries/map-feature-modules-their-koin-modules-and-top-level-pages.md) — Features depend on core only, bind their own Koin module and name their top-level pages and manifest components.
- Open [**Navigation host feature contracts: badges, frame contributions and TimerFrame**](map-navigation-host-feature-contracts-badges-frame-contributions-and-timerframe.md) — navhost names no feature; features hand it PageBadge, FrameContributions, SignInRoutes and TimerFrame through core:navigation.