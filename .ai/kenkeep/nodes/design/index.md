# kenkeep Index: design

↑ Parent: [kenkeep](../index.md)

> kenkeep navigation: the injected body above is the root index node, the top-level catalog of branches and root-level leaves. Do not expect the whole knowledge base here; descend on demand. Read the root index node, pick one or more branches whose intent and tags match your task (several branches can be relevant), and read those branch `index.md` nodes. Descend further only where the task needs it, opening only the leaves you have confirmed are relevant. Follow each leaf's `relates_to` and `depends_on` cross edges to reach related leaves in other branches. You decide how deep to go per branch.

> This index only orients you; leaves hold the durable guidance. Open at least one relevant leaf before acting.

## Subfolders
- Load [`ui-components/`](ui-components/index.md) for more information on the shared ui/ components beyond the theme and the Compose layout fixes they carry; read before changing the top bar, an error banner, a scroll-away layout, a dialog, a sheet or a form near the keyboard.

## Conventions (how we build)
- Open [**Use Tokkl's palette, WCAG AA contrast and English string resources**](practice-tokkl-palette-wcag-english-strings.md) to learn about: Always Tokkl's palette, with wallpaper dynamic colour only as an opt-in. WCAG AA contrast, colour never the only signal, text in resources. #ui #accessibility #i18n
- Open [**Give composables plain state from view models**](practice-composables-take-plain-state-from-view-models.md) to learn about: Screens read one immutable state from their view model; leaf composables get plain values and callbacks, never the cache or Koin. #ui #compose #architecture
- Open [**Show the wordmark only on sign-in and the launch splash, never in a header**](practice-wordmark-only-on-sign-in-and-splash.md) to learn about: Owner rule of 2026-10-19, now in the PRD: no wordmark in page headers or top bars. The logo is the launcher icon and sits before each page title. #ui #brand #design

## Components (what exists)
- Open [**Design foundation: spacing, shapes, type roles, option rows, brand and insets**](map-design-foundation-spacing-shapes-type-brand.md) to learn about: ui/theme and ui/ hold Tokkl's spacing, screen margin, corners, type roles, option rows and Brand, plus the edge-to-edge and keyboard setup. #ui #theme #accessibility #android
- Open [**Tokkl colour tokens and Anybody font in ../tokkl**](map-tokkl-colour-tokens-and-font.md) to learn about: The colour tokens in ../tokkl/packages/web/src/styles.css are the palette's source of truth. Tokkl ships Anybody under the SIL OFL 1.1. #ui #tokkl

## By topic

### #ui
- Open [**Timer page layout and scroll-away header**](../screens/timer-history-calendar/map-timer-page-layout-and-scroll-away-header.md) — Bounded Timer content and the shared scroll-away header adapt to short and wide windows.
- Open [**Navigation route serialization and feature registration**](../screens/session-and-navigation/navigation-state/map-navigation-route-serialization-and-feature-registration.md) — Feature serializers preserve route identities and numeric IDs, while navigation contracts isolate feature screens and entries.
- Open [**Top-level pages, the bottom bar and back behaviour**](../screens/session-and-navigation/signed-in-frame/map-top-level-pages-the-bottom-bar-and-back-behaviour.md) — TopLevelPages from each feature fill the bar, rail and More sheet in position order; pages open above Timer.
### #accessibility
- Open [**Shared UI components: TopBar, ErrorBanner, Scene and ScrollAwayColumn**](ui-components/map-shared-ui-components-topbar-errorbanner-scene-and-scrollawaycolumn.md) — TokklTopBar, ErrorBanner, the sign-in Scene and ScrollAwayColumn with its compact-height rule.
- Open [**Compose layout gotchas: keyboard, full-width dialogs, sheets and labels**](ui-components/map-compose-layout-gotchas-keyboard-full-width-dialogs-sheets-and-labels.md) — Fixes for a field under the keyboard, a full-width dialog that never settles, the sheet navigation bar band and shared label sizes.
- Open [**Design foundation: spacing, shapes, type roles, option rows, brand and insets**](map-design-foundation-spacing-shapes-type-brand.md) — ui/theme and ui/ hold Tokkl's spacing, screen margin, corners, type roles, option rows and Brand, plus the edge-to-edge and keyboard setup.
### #android
- Open [**Wait on the app's own handlers, never on a latch in production code**](../testing/instrumented-test-authoring/practice-wait-on-the-apps-handlers-not-production-latches.md) — Device tests wait for receiver and service work by wrapping the handler in the Koin graph, or on an effect the app already shows. Production has no test latches or test-only branches.
- Open [**Match production windows and real touch hit testing**](../testing/instrumented-test-authoring/practice-match-production-windows-and-real-touch-hit-testing.md) — Edge-to-edge, keyboard insets, stable controls and visible press points prevent false UI results.
- Open [**Let the runner own emulator boot and settings**](../testing/emulator-runtime/practice-let-the-runner-own-emulator-boot-and-settings.md) — The runner owns adb startup, emulator readiness and temporary device settings.
### #architecture
- Open [**Core module layers and exposed dependencies**](../build-and-tooling/android-build/gradle-and-modules/module-boundaries/map-core-module-layers-and-exposed-dependencies.md) — Core modules stand in layers checked by ModuleLayersTest; each exposes with api only the modules its contracts carry.
- Open [**Feature modules, their Koin modules and top-level pages**](../build-and-tooling/android-build/gradle-and-modules/module-boundaries/map-feature-modules-their-koin-modules-and-top-level-pages.md) — Features depend on core only, bind their own Koin module and name their top-level pages and manifest components.
- Open [**Navigation host feature contracts: badges, frame contributions and TimerFrame**](../screens/session-and-navigation/signed-in-frame/map-navigation-host-feature-contracts-badges-frame-contributions-and-timerframe.md) — navhost names no feature; features hand it PageBadge, FrameContributions, SignInRoutes and TimerFrame through core:navigation.
### #brand
- Open [**Show the wordmark only on sign-in and the launch splash, never in a header**](practice-wordmark-only-on-sign-in-and-splash.md) — Owner rule of 2026-10-19, now in the PRD: no wordmark in page headers or top bars. The logo is the launcher icon and sits before each page title.
### #compose
- Open [**Shared UI components: TopBar, ErrorBanner, Scene and ScrollAwayColumn**](ui-components/map-shared-ui-components-topbar-errorbanner-scene-and-scrollawaycolumn.md) — TokklTopBar, ErrorBanner, the sign-in Scene and ScrollAwayColumn with its compact-height rule.
- Open [**Compose layout gotchas: keyboard, full-width dialogs, sheets and labels**](ui-components/map-compose-layout-gotchas-keyboard-full-width-dialogs-sheets-and-labels.md) — Fixes for a field under the keyboard, a full-width dialog that never settles, the sheet navigation bar band and shared label sizes.
- Open [**Give composables plain state from view models**](practice-composables-take-plain-state-from-view-models.md) — Screens read one immutable state from their view model; leaf composables get plain values and callbacks, never the cache or Koin.
### #design
- Open [**Show the wordmark only on sign-in and the launch splash, never in a header**](practice-wordmark-only-on-sign-in-and-splash.md) — Owner rule of 2026-10-19, now in the PRD: no wordmark in page headers or top bars. The logo is the launcher icon and sits before each page title.
### #i18n
- Open [**Use Tokkl's palette, WCAG AA contrast and English string resources**](practice-tokkl-palette-wcag-english-strings.md) — Always Tokkl's palette, with wallpaper dynamic colour only as an opt-in. WCAG AA contrast, colour never the only signal, text in resources.
### #theme
- Open [**Design foundation: spacing, shapes, type roles, option rows, brand and insets**](map-design-foundation-spacing-shapes-type-brand.md) — ui/theme and ui/ hold Tokkl's spacing, screen margin, corners, type roles, option rows and Brand, plus the edge-to-edge and keyboard setup.
### #tokkl
- Open [**Honor account clock formatting in time ports**](../data-and-offline/typescript-time-ports/practice-honor-account-clock-formatting-in-time-ports.md) — formatTime matches the account 12-hour or 24-hour preference and server value semantics.
- Open [**Match JavaScript decimal and percentage formatting**](../data-and-offline/typescript-time-ports/practice-match-javascript-decimal-and-percentage-formatting.md) — Binary toFixed and shortest-decimal Intl formatting require separate helpers.
- Open [**Preserve JavaScript parsing and numeric boundaries**](../data-and-offline/typescript-time-ports/practice-preserve-javascript-parsing-and-numeric-boundaries.md) — Match JavaScript whitespace and rounding while representing invalid numeric results safely.