---
type: map
title: Window size classes and adaptive layouts
description: >-
  windowWidth maps to COMPACT, MEDIUM or EXPANDED; wider windows get the rail
  and the entry form beside the history.
tags:
  - navigation
  - ui
  - android
  - adaptive
kk_schema_version: 3
kk_id: map-window-size-classes-and-adaptive-layouts
kk_derived_from:
  - '10bbbf6f-c8dc-4617-8119-44c0a28505ca:map:44'
  - '65e0cc00-946d-42ad-9ab3-2ea4609bc4cb:map:10'
kk_relates_to:
  - map-top-level-pages-the-bottom-bar-and-back-behaviour
  - map-shared-ui-components-topbar-errorbanner-scene-and-scrollawaycolumn
  - map-timer-page-layout-and-scroll-away-header
kk_depends_on: []
kk_confidence: high
---
`ui/WindowWidth.kt`'s `windowWidth()` maps the Material 3 adaptive library's window size class to `COMPACT` (under 600dp), `MEDIUM` (from 600dp) or `EXPANDED` (from 840dp); a phone held sideways counts as expanded. Every class shows the same screens. Medium and expanded windows get `AppNavigationRail` with the same items in place of the bottom bar. On an expanded window in the Timer page's List view, the entry form opens beside the history (`showsEntryBeside`), and `SignedInPanes` keeps the Timer page and the form each in one place in the composition, so a rotation or a fold that changes the layout keeps their saved state. The Calendar view keeps the whole width, and wide content caps at `TokklSpacing.wideContentMaxWidth`, 1100dp, as the web app's `.page` does. `AdaptiveLayoutTest` forces a window with `DeviceConfigurationOverride.WindowSize`, which scales the density down when the window is larger than the device's, so those tests compare positions, not sizes.

<!-- kk:related:start -->
# Related

- Related: [map-top-level-pages-the-bottom-bar-and-back-behaviour](map-top-level-pages-the-bottom-bar-and-back-behaviour.md)
- Related: [map-shared-ui-components-topbar-errorbanner-scene-and-scrollawaycolumn](../../../design/ui-components/map-shared-ui-components-topbar-errorbanner-scene-and-scrollawaycolumn.md)
- Related: [map-timer-page-layout-and-scroll-away-header](../../timer-history-calendar/map-timer-page-layout-and-scroll-away-header.md)
<!-- kk:related:end -->

<!-- kk:citations:start -->
# Citations

[1] 10bbbf6f-c8dc-4617-8119-44c0a28505ca:map:44
[2] 65e0cc00-946d-42ad-9ab3-2ea4609bc4cb:map:10
<!-- kk:citations:end -->
