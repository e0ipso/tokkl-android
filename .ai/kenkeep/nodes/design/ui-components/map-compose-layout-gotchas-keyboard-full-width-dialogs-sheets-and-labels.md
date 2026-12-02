---
type: map
title: 'Compose layout gotchas: keyboard, full-width dialogs, sheets and labels'
description: >-
  Fixes for a field under the keyboard, a full-width dialog that never settles,
  the sheet navigation bar band and shared label sizes.
tags:
  - ui
  - android
  - accessibility
  - compose
kk_schema_version: 3
kk_id: map-compose-layout-gotchas-keyboard-full-width-dialogs-sheets-and-labels
kk_derived_from:
  - '10bbbf6f-c8dc-4617-8119-44c0a28505ca:map:35'
  - '65e0cc00-946d-42ad-9ab3-2ea4609bc4cb:map:13'
kk_relates_to:
  - map-sign-in-request-and-credential-admission
  - map-session-stores-and-pre-frame-preferences
  - map-top-level-pages-the-bottom-bar-and-back-behaviour
kk_depends_on: []
kk_confidence: high
---
On sign-in, each field's `SupportingLine` always takes the height of the tallest of its hint and every error the field can show, at the current width and font scale. Showing or clearing an error then never moves the fields below. The lines not shown are laid out invisible and left out of semantics.

Compose keeps a focused field in view when the keyboard opens only if the field was wholly inside the scroll area before and no other scroll was running. On tokkl-api36 at font scale 2.0, a password field that ended within 1dp of the bottom edge stayed under the keyboard. `keptAboveKeyboard()` in `signin/SignInCredentials.kt` brings the focused field and its supporting line into view one frame after each change of the keyboard's height. A form low on a scrolling screen needs the same.

A Compose `Dialog` with `usePlatformDefaultWidth = false` keeps its window at WRAP_CONTENT height. Android 11 measured it twice in every pass, at 1079 and at 1080 px on a 1080 px screen, and with the date range picker inside the dialog laid itself out on every frame and the main thread never went idle. Android 12 still never went idle there. `FillScreenWindow()` in `ui/FillScreenWindow.kt` sets the window to MATCH_PARENT, which ends it. Call it first inside any full-width dialog, as the reports' range and filter dialogs, the entry form's date dialog and the picker dialog of `EntryFieldsEditor` do.

`ModalBottomSheet` opens in a window of its own, and that window keeps Android's navigation bar contrast enforcement, which paints a translucent band over a three-button navigation bar. `SheetWindowEdgeToEdge()` in `navhost/AppNavigation.kt` turns it off for the More sheet, so the sheet's own colour shows behind the navigation bar, as every screen's does. Any other sheet needs the same.

The bottom bar's labels share one font size through `SharedLabelSize` in the app's `navhost/NavigationBarItems.kt`, the bar's only user. `TextAutoSizeLayoutScope` lays out only the item's own text, so `SharedLabelSize` measures the other labels with a `TextMeasurer`.

<!-- kk:related:start -->
# Related

- Related: [map-sign-in-request-and-credential-admission](../../screens/session-and-navigation/map-sign-in-request-and-credential-admission.md)
- Related: [map-session-stores-and-pre-frame-preferences](../../screens/session-and-navigation/map-session-stores-and-pre-frame-preferences.md)
- Related: [map-top-level-pages-the-bottom-bar-and-back-behaviour](../../screens/session-and-navigation/signed-in-frame/map-top-level-pages-the-bottom-bar-and-back-behaviour.md)
<!-- kk:related:end -->

<!-- kk:citations:start -->
# Citations

[1] 10bbbf6f-c8dc-4617-8119-44c0a28505ca:map:35
[2] 65e0cc00-946d-42ad-9ab3-2ea4609bc4cb:map:13
<!-- kk:citations:end -->
