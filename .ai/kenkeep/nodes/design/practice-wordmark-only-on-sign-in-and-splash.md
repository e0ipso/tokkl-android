---
type: practice
title: 'Show the wordmark only on sign-in and the launch splash, never in a header'
description: >-
  Owner rule of 2026-10-19, now in the PRD: no wordmark in page headers or top
  bars. The logo is the launcher icon and sits before each page title.
tags:
  - ui
  - brand
  - design
kk_schema_version: 3
kk_id: practice-wordmark-only-on-sign-in-and-splash
kk_derived_from:
  - docs/PRD.md
  - '10bbbf6f-c8dc-4617-8119-44c0a28505ca:practice:22'
  - '65e0cc00-946d-42ad-9ab3-2ea4609bc4cb:practice:1'
kk_relates_to:
  - map-design-foundation-spacing-shapes-type-brand
  - map-tokkl-colour-tokens-and-font
  - map-timer-page-layout-and-scroll-away-header
  - map-timer-today-and-this-week-totals
  - map-timer-list-and-calendar-preference-sync
  - map-cached-history-days-and-grouping
  - map-week-calendar-layout-and-queued-dragging
  - map-shared-ui-components-topbar-errorbanner-scene-and-scrollawaycolumn
kk_depends_on: []
kk_confidence: high
---
The wordmark appears only on the sign-in screen and on the launch splash, never in a page header or a top bar. The logo appears as the launcher icon and before every page title, never beside the wordmark. The owner set the wordmark rule on 2026-10-19, and the Wordmark item of the Visual direction in `docs/PRD.md` carries it.

The live tree keeps the rule. Sign-in is the only screen that calls `Brand`, with `BrandSize.LARGE`. Every signed-in page, the Timer page included, shows its title in the page-title role in `TokklTopBar`, which never draws the wordmark. `BrandSize` has only `LARGE`; the sm and md sizes were removed, so do not add a smaller wordmark for a header.

The launch splash comes from the window theme, not from a screen. `Theme.Tokkl` in core:ui's `res/values` and `res/values-night`, which the app and the Pomodoro alarm activity use, sets the platform's `android:windowSplashScreenAnimatedIcon` to `@drawable/splash_wordmark` and the splash background to `@color/window_background`, with no icon background and no branding image. The app runs on Android 12 and later only, so it needs no core-splashscreen. MainActivity holds its first frame, and with it the splash, until the stores that load at process start have loaded, with a pre-draw listener (`platform/holdDrawingUntil`), as the platform's splash screen guide does; in a process that runs already they have, and the frame draws at once. Android draws the icon on a 288dp square and shows the 192dp circle in its middle, so `splash_wordmark.xml` places the wordmark by fractions of that square, 178dp wide. `drawable-night/splash_wordmark.xml` bakes in the 1dp halo in `@color/wordmark_halo` the way `ui/Brand.kt` draws it at run time, because the artwork's navy outline matches the dark background. `LaunchSplashTest` checks those resources, since no test can capture the splash itself.

<!-- kk:related:start -->
# Related

- Related: [map-design-foundation-spacing-shapes-type-brand](map-design-foundation-spacing-shapes-type-brand.md)
- Related: [map-tokkl-colour-tokens-and-font](map-tokkl-colour-tokens-and-font.md)
- Related: [map-timer-page-layout-and-scroll-away-header](../screens/timer-history-calendar/map-timer-page-layout-and-scroll-away-header.md)
- Related: [map-timer-today-and-this-week-totals](../screens/timer-history-calendar/map-timer-today-and-this-week-totals.md)
- Related: [map-timer-list-and-calendar-preference-sync](../screens/timer-history-calendar/map-timer-list-and-calendar-preference-sync.md)
- Related: [map-cached-history-days-and-grouping](../screens/timer-history-calendar/map-cached-history-days-and-grouping.md)
- Related: [map-week-calendar-layout-and-queued-dragging](../screens/timer-history-calendar/map-week-calendar-layout-and-queued-dragging.md)
- Related: [map-shared-ui-components-topbar-errorbanner-scene-and-scrollawaycolumn](ui-components/map-shared-ui-components-topbar-errorbanner-scene-and-scrollawaycolumn.md)
<!-- kk:related:end -->

<!-- kk:citations:start -->
# Citations

[1] [docs/PRD.md](../../../../docs/PRD.md)
[2] 10bbbf6f-c8dc-4617-8119-44c0a28505ca:practice:22
[3] 65e0cc00-946d-42ad-9ab3-2ea4609bc4cb:practice:1
<!-- kk:citations:end -->
