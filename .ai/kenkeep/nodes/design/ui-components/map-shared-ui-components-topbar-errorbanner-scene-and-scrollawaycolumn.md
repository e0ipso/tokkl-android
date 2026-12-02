---
type: map
title: 'Shared UI components: TopBar, ErrorBanner, Scene and ScrollAwayColumn'
description: >-
  TokklTopBar, ErrorBanner, the sign-in Scene and ScrollAwayColumn with its
  compact-height rule.
tags:
  - ui
  - android
  - accessibility
  - compose
kk_schema_version: 3
kk_id: map-shared-ui-components-topbar-errorbanner-scene-and-scrollawaycolumn
kk_derived_from:
  - '10bbbf6f-c8dc-4617-8119-44c0a28505ca:map:35'
  - '65e0cc00-946d-42ad-9ab3-2ea4609bc4cb:map:14'
kk_relates_to:
  - map-design-foundation-spacing-shapes-type-brand
  - map-trash-capability-and-server-operations
  - map-window-size-classes-and-adaptive-layouts
  - map-top-level-pages-the-bottom-bar-and-back-behaviour
kk_depends_on: []
kk_confidence: high
---
`ui/TopBar.kt` has `TokklTopBar`, the bar at the top of every signed-in page, as a `Scaffold`'s `topBar`. It shows the logo, then the page's title through `PageTitle`, which TalkBack reads as a heading, on surface, `TopBarHeight` tall or taller at large font scales, with a 4dp strip in the wordmark's gradient (`TokklSpectrum`) and a 1dp border along its bottom. The logo is decorative, so TalkBack reads only the title. A page opened from another, such as Licences, a project or client form or the entry form, passes `onBack` for a 48dp back button whose icon lines up with the screen margin. The pages of the bottom bar have none. The bar never shows the wordmark and does not change as the page scrolls, so it has no motion for reduced motion to stop. `TopBarStatusBand` draws the bar's surface under the status bar alone, for a page whose bar scrolls away inside its content, as the Timer page's does on a window of compact height.

`ui/ErrorBanner.kt` shows an error as a banner: the warning icon `ic_warning.xml` beside danger text on the danger-soft surface, in the card shape with a 2dp frame in danger. The icon and the frame mark the error along with the colour, and the message is a polite live region, so TalkBack announces a new one. Sign-in, the catalog pages and their dialogs show server problems in it.

`ui/Scene.kt` draws the scene that Tokkl's `styles.css` puts behind its auth page, from the scene tokens: a sunset glow from the top left corner, the swell from the bottom right, and diagonal stripes on the background. Only the brand sits on the scene. Sign-in puts its form on a surface card above it, because the PRD keeps texture away from inputs and data.

`ui/ScrollAwayColumn.kt` puts a top part over a body that takes the rest of the height. On a window of compact height the top scrolls away as soon as the body scrolls on and comes back once the body is back at its start. `compactHeightWindow()` decides that: the window's height divided by the font scale is under 480dp, Material's start of medium heights. So a phone held sideways counts, and so does a phone held upright at the largest font scale, where text takes twice the room. The Timer page's top bar, timer and view switch use the column, and so does the week calendar inside the Calendar view. Nesting order matters: a `ScrollAwayColumn` inside the body goes after the outer top and comes back before it. With `startScrolledAway` the top starts scrolled away the first time the column shows, and a column in the body that first shows then starts with its own top scrolled away too.

<!-- kk:related:start -->
# Related

- Related: [map-design-foundation-spacing-shapes-type-brand](../map-design-foundation-spacing-shapes-type-brand.md)
- Related: [map-trash-capability-and-server-operations](../../screens/session-and-navigation/map-trash-capability-and-server-operations.md)
- Related: [map-window-size-classes-and-adaptive-layouts](../../screens/session-and-navigation/signed-in-frame/map-window-size-classes-and-adaptive-layouts.md)
- Related: [map-top-level-pages-the-bottom-bar-and-back-behaviour](../../screens/session-and-navigation/signed-in-frame/map-top-level-pages-the-bottom-bar-and-back-behaviour.md)
<!-- kk:related:end -->

<!-- kk:citations:start -->
# Citations

[1] 10bbbf6f-c8dc-4617-8119-44c0a28505ca:map:35
[2] 65e0cc00-946d-42ad-9ab3-2ea4609bc4cb:map:14
<!-- kk:citations:end -->
