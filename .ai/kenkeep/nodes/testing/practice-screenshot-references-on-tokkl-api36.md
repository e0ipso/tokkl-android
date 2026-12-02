---
type: practice
title: >-
  Record screenshot references on tokkl-api36, in the commit that changes the
  look
description: >-
  Four classes compare every screen with PNGs in androidTest/assets/screenshots.
  Only tokkl-api36 renders them, and captures carry no ripple.
tags:
  - testing
  - android
  - emulator
  - ui
kk_schema_version: 3
kk_id: practice-screenshot-references-on-tokkl-api36
kk_derived_from:
  - '10bbbf6f-c8dc-4617-8119-44c0a28505ca:practice:6'
kk_relates_to:
  - practice-use-the-instrumented-runner-and-its-device-selection
  - practice-use-the-pinned-test-server-and-tls-proxies
  - practice-choose-plain-aosp-images-and-compatible-renderers
  - practice-account-for-emulator-recording-and-screenshot-quirks
  - map-design-foundation-spacing-shapes-type-brand
kk_depends_on: []
kk_confidence: high
---
`app/src/androidTest/java/com/github/e0ipso/tokkl/ui/screenshot/ScreenshotTest.kt` holds the abstract `ScreenshotTest` and one subclass per theme and font scale: `LightScreenshotTest`, `DarkScreenshotTest`, `LightLargestFontScreenshotTest` and `DarkLargestFontScreenshotTest`. Each class captures 28 cases, so there are 112 references: sign-in with each method, the Timer page's List view with the idle timer, its Calendar view on one day under the week's strip with a running entry, both views' totals header, Settings, Licences, the Summary, Detailed and Weekly report tabs, Projects, Clients, Tags, the More sheet, the http warning, the certificate prompt, the Pomodoro start form, overtime and alarm (each also scrolled to its actions; they draw the server's state through `PomodoroPageState` and `PomodoroAlarmContent`, with a fixed held state), the start form with a Work length over its limit, the Work default's dialog in Settings, and three captures in a window forced with `DeviceConfigurationOverride.WindowSize`: the List view beside the navigation rail on a medium window, the entry form beside the history on an expanded one, and the Pomodoro start form in a 320 dp window, with its cards in one column. `ReferenceImages` shrinks each capture to a third in each direction, averaging 3x3 blocks, and compares it with its PNG in `app/src/androidTest/assets/screenshots/`. A pixel counts as different when any channel differs by more than 8, and up to 20 such pixels pass. Run the four classes with:

```sh
TOKKL_TEST_AVD=tokkl-api36 scripts/instrumented-tests.sh \
  -Pandroid.testInstrumentationRunnerArguments.package=com.github.e0ipso.tokkl.ui.screenshot
```

The Timer and Pomodoro widget screenshot classes in the `widget` package compare their captures through the same `ReferenceImages`, also only on API 36.

A capture that differs from its reference, or has none, fails its test. The capture and a diff, with the differing pixels in magenta, land in `actual/` and `diff/` under `app/build/outputs/connected_android_test_additional_output/debugAndroidTest/connected/<device>/screenshots/`. Look at every capture and diff, copy only the reviewed captures from `actual/` into `app/src/androidTest/assets/screenshots/`, and run the classes again.

Record and compare the references only on the AVD `tokkl-api36` (medium_phone, 420 dpi, the android-36 `default` x86_64 image at revision 2), because density and system fonts change the pixels. Two runs on freshly booted tokkl-api36 emulators matched pixel for pixel. Each class carries `@SdkSuppress` with `REFERENCE_SDK`, API 36 (`BAKLAVA`), as both its minimum and maximum, so tokkl-api31 skips them. CI runs the same screenshot comparisons on API 36. A change to how a screen looks updates its references in the same commit, after a look at every diff and capture.

Keep the captures deterministic. The reports capture uses a fixed week and a fixed `Clock`, the trust prompts a fixed URL and certificate, and no capture includes the status bar. Click with `performSemanticsAction(SemanticsActions.OnClick)` before capturing the same screen, because `performClick` is a touch and its ripple shows in the capture. Signed-in pages draw inside `SignedInFrame` with fixed data, so the bottom bar is part of their captures.

`captureToImage` copies a node from the activity's window, or from its dialog. Anything in a window of its own, such as the More sheet's `ModalBottomSheet`, is missing from a capture of the compose root. The More sheet test copies the sheet's window with `PixelCopy` instead, which can copy a window from Android 14 on.

<!-- kk:related:start -->
# Related

- Related: [practice-use-the-instrumented-runner-and-its-device-selection](instrumented-runner/practice-use-the-instrumented-runner-and-its-device-selection.md)
- Related: [practice-use-the-pinned-test-server-and-tls-proxies](instrumented-runner/practice-use-the-pinned-test-server-and-tls-proxies.md)
- Related: [practice-choose-plain-aosp-images-and-compatible-renderers](emulator-runtime/practice-choose-plain-aosp-images-and-compatible-renderers.md)
- Related: [practice-account-for-emulator-recording-and-screenshot-quirks](emulator-runtime/practice-account-for-emulator-recording-and-screenshot-quirks.md)
- Related: [map-design-foundation-spacing-shapes-type-brand](../design/map-design-foundation-spacing-shapes-type-brand.md)
<!-- kk:related:end -->

<!-- kk:citations:start -->
# Citations

[1] 10bbbf6f-c8dc-4617-8119-44c0a28505ca:practice:6
<!-- kk:citations:end -->
