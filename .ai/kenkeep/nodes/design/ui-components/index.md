# kenkeep Index: design / ui-components

↑ Parent: [design](../index.md)

> kenkeep navigation: the injected body above is the root index node, the top-level catalog of branches and root-level leaves. Do not expect the whole knowledge base here; descend on demand. Read the root index node, pick one or more branches whose intent and tags match your task (several branches can be relevant), and read those branch `index.md` nodes. Descend further only where the task needs it, opening only the leaves you have confirmed are relevant. Follow each leaf's `relates_to` and `depends_on` cross edges to reach related leaves in other branches. You decide how deep to go per branch.

> This index only orients you; leaves hold the durable guidance. Open at least one relevant leaf before acting.

## Subfolders
_None._

## Conventions (how we build)
_None yet._

## Components (what exists)
- Open [**Shared UI components: TopBar, ErrorBanner, Scene and ScrollAwayColumn**](map-shared-ui-components-topbar-errorbanner-scene-and-scrollawaycolumn.md) to learn about: TokklTopBar, ErrorBanner, the sign-in Scene and ScrollAwayColumn with its compact-height rule. #ui #android #accessibility #compose
- Open [**Compose layout gotchas: keyboard, full-width dialogs, sheets and labels**](map-compose-layout-gotchas-keyboard-full-width-dialogs-sheets-and-labels.md) to learn about: Fixes for a field under the keyboard, a full-width dialog that never settles, the sheet navigation bar band and shared label sizes. #ui #android #accessibility #compose

## By topic

### #accessibility
- Open [**Shared UI components: TopBar, ErrorBanner, Scene and ScrollAwayColumn**](map-shared-ui-components-topbar-errorbanner-scene-and-scrollawaycolumn.md) — TokklTopBar, ErrorBanner, the sign-in Scene and ScrollAwayColumn with its compact-height rule.
- Open [**Compose layout gotchas: keyboard, full-width dialogs, sheets and labels**](map-compose-layout-gotchas-keyboard-full-width-dialogs-sheets-and-labels.md) — Fixes for a field under the keyboard, a full-width dialog that never settles, the sheet navigation bar band and shared label sizes.
- Open [**Design foundation: spacing, shapes, type roles, option rows, brand and insets**](../map-design-foundation-spacing-shapes-type-brand.md) — ui/theme and ui/ hold Tokkl's spacing, screen margin, corners, type roles, option rows and Brand, plus the edge-to-edge and keyboard setup.
### #android
- Open [**Wait on the app's own handlers, never on a latch in production code**](../../testing/instrumented-test-authoring/practice-wait-on-the-apps-handlers-not-production-latches.md) — Device tests wait for receiver and service work by wrapping the handler in the Koin graph, or on an effect the app already shows. Production has no test latches or test-only branches.
- Open [**Match production windows and real touch hit testing**](../../testing/instrumented-test-authoring/practice-match-production-windows-and-real-touch-hit-testing.md) — Edge-to-edge, keyboard insets, stable controls and visible press points prevent false UI results.
- Open [**Let the runner own emulator boot and settings**](../../testing/emulator-runtime/practice-let-the-runner-own-emulator-boot-and-settings.md) — The runner owns adb startup, emulator readiness and temporary device settings.
### #compose
- Open [**Shared UI components: TopBar, ErrorBanner, Scene and ScrollAwayColumn**](map-shared-ui-components-topbar-errorbanner-scene-and-scrollawaycolumn.md) — TokklTopBar, ErrorBanner, the sign-in Scene and ScrollAwayColumn with its compact-height rule.
- Open [**Compose layout gotchas: keyboard, full-width dialogs, sheets and labels**](map-compose-layout-gotchas-keyboard-full-width-dialogs-sheets-and-labels.md) — Fixes for a field under the keyboard, a full-width dialog that never settles, the sheet navigation bar band and shared label sizes.
- Open [**Give composables plain state from view models**](../practice-composables-take-plain-state-from-view-models.md) — Screens read one immutable state from their view model; leaf composables get plain values and callbacks, never the cache or Koin.
### #ui
- Open [**Timer page layout and scroll-away header**](../../screens/timer-history-calendar/map-timer-page-layout-and-scroll-away-header.md) — Bounded Timer content and the shared scroll-away header adapt to short and wide windows.
- Open [**Navigation route serialization and feature registration**](../../screens/session-and-navigation/navigation-state/map-navigation-route-serialization-and-feature-registration.md) — Feature serializers preserve route identities and numeric IDs, while navigation contracts isolate feature screens and entries.
- Open [**Top-level pages, the bottom bar and back behaviour**](../../screens/session-and-navigation/signed-in-frame/map-top-level-pages-the-bottom-bar-and-back-behaviour.md) — TopLevelPages from each feature fill the bar, rail and More sheet in position order; pages open above Timer.