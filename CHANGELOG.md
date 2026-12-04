## [0.11.0](https://github.com/e0ipso/tokkl-android/compare/v0.10.0...v0.11.0) (2026-12-04)

### Features

* chime every N minutes while a timer runs ([#62](https://github.com/e0ipso/tokkl-android/issues/62)) ([b5a252a](https://github.com/e0ipso/tokkl-android/commit/b5a252a76ca20227f7ad99192528426c5aab8963))

### Bug Fixes

* stale timer event and entry form Save in CI ([#63](https://github.com/e0ipso/tokkl-android/issues/63)) ([b5ac4e3](https://github.com/e0ipso/tokkl-android/commit/b5ac4e3b5f24f463d276f9d3317dade790fe2478))

## [0.10.0](https://github.com/e0ipso/tokkl-android/compare/v0.9.1...v0.10.0) (2026-11-25)

### Features

* send the timer revision on Pause and Pomodoro Start ([#60](https://github.com/e0ipso/tokkl-android/issues/60)) ([1bf13d2](https://github.com/e0ipso/tokkl-android/commit/1bf13d2381d807f04cf82d9060385fe90073c326)), references [#55](https://github.com/e0ipso/tokkl-android/issues/55)

## [0.9.1](https://github.com/e0ipso/tokkl-android/compare/v0.9.0...v0.9.1) (2026-11-25)

### Bug Fixes

* read the time resolution from /me/preferences ([#56](https://github.com/e0ipso/tokkl-android/issues/56)) ([81429bc](https://github.com/e0ipso/tokkl-android/commit/81429bcac823d70663342745499a46ccda17c780)), references [#54](https://github.com/e0ipso/tokkl-android/issues/54)

## [0.9.0](https://github.com/e0ipso/tokkl-android/compare/v0.8.3...v0.9.0) (2026-11-21)

### Features

* suggest descriptions on the entry screen and Pomodoro page ([#49](https://github.com/e0ipso/tokkl-android/issues/49)) ([e0d4e37](https://github.com/e0ipso/tokkl-android/commit/e0d4e375022b7159becf422fbb029a8ef99962b2)), references [#48](https://github.com/e0ipso/tokkl-android/issues/48)

## [0.8.3](https://github.com/e0ipso/tokkl-android/compare/v0.8.2...v0.8.3) (2026-11-13)

## [0.8.2](https://github.com/e0ipso/tokkl-android/compare/v0.8.1...v0.8.2) (2026-11-10)

### Bug Fixes

* preserve preferences after offline retries ([05ffbe6](https://github.com/e0ipso/tokkl-android/commit/05ffbe663b985be91ec1cabd236b1faf73d54b85))
* publish curated kenkeep knowledge ([#40](https://github.com/e0ipso/tokkl-android/issues/40)) ([b2c316e](https://github.com/e0ipso/tokkl-android/commit/b2c316e4b05243a507ceaa678dde715affcd3b4d))

## [0.8.1](https://github.com/e0ipso/tokkl-android/compare/v0.8.0...v0.8.1) (2026-11-10)

### Bug Fixes

* flaky device tests and lint PR titles ([#37](https://github.com/e0ipso/tokkl-android/issues/37)) ([2e7c0ea](https://github.com/e0ipso/tokkl-android/commit/2e7c0ea8f58f5eccfa174460a865021c20a374f0))
* make release builds reproducible and settle four flaky device tests ([#36](https://github.com/e0ipso/tokkl-android/issues/36)) ([07450e4](https://github.com/e0ipso/tokkl-android/commit/07450e40a419949fd30c31786a8bd4344e62855c))

## [0.8.0](https://github.com/e0ipso/tokkl-android/compare/v0.7.1...v0.8.0) (2026-11-06)

### Features

* add all-day entries to the calendar, entry form and Timer list ([#30](https://github.com/e0ipso/tokkl-android/issues/30)) ([17682a2](https://github.com/e0ipso/tokkl-android/commit/17682a22d0dc4bc9b077f418ee3da32997f0bd07)), closes [#28](https://github.com/e0ipso/tokkl-android/issues/28)
* show Pomodoro lengths as stepper cards ([#29](https://github.com/e0ipso/tokkl-android/issues/29)) ([31d74bc](https://github.com/e0ipso/tokkl-android/commit/31d74bc6335b7de5ab892c8fa8112b6a52640243)), references [#27](https://github.com/e0ipso/tokkl-android/issues/27)

## [0.7.1](https://github.com/e0ipso/tokkl-android/compare/v0.7.0...v0.7.1) (2026-10-31)

### Bug Fixes

* prevent stale stream starts and UI races ([#20](https://github.com/e0ipso/tokkl-android/issues/20)) ([fb0694b](https://github.com/e0ipso/tokkl-android/commit/fb0694bc382e93e10f7dea5ac205902940fed042))
* stabilize CI and calendar recovery ([#23](https://github.com/e0ipso/tokkl-android/issues/23)) ([362c1d4](https://github.com/e0ipso/tokkl-android/commit/362c1d4d9225e17d918cda07d76a61392e720133))

### Performance Improvements

* optimize release APKs with R8 ([#24](https://github.com/e0ipso/tokkl-android/issues/24)) ([7e00589](https://github.com/e0ipso/tokkl-android/commit/7e005891569df5ab719836abc10b82d0f6c927a8)), references [#22](https://github.com/e0ipso/tokkl-android/issues/22)

## [0.7.0](https://github.com/e0ipso/tokkl-android/compare/v0.6.0...v0.7.0) (2026-10-30)

### Features

* **widget:** add Timer and Pomodoro widgets ([#19](https://github.com/e0ipso/tokkl-android/issues/19)) ([9a2b564](https://github.com/e0ipso/tokkl-android/commit/9a2b5646b26b751e3f8782f733bae0acff77c366))

## [0.6.0](https://github.com/e0ipso/tokkl-android/compare/v0.5.1...v0.6.0) (2026-10-29)

### Features

* hold the timer event stream in a foreground service ([cf98af2](https://github.com/e0ipso/tokkl-android/commit/cf98af28a0ffa79b9b9f77ec3d7b3a89837c7557))
* keep the server's timer state on the phone ([c620ec1](https://github.com/e0ipso/tokkl-android/commit/c620ec1432a036a404ff7ae0bf05b2dbc5aef6cb))
* pause and resume the timer on the server ([3db56bf](https://github.com/e0ipso/tokkl-android/commit/3db56bf0626059187a38d0817a51da003a4b37dc)), references [#14](https://github.com/e0ipso/tokkl-android/issues/14) [#14](https://github.com/e0ipso/tokkl-android/issues/14)
* pause from native surfaces through the server ([0169d78](https://github.com/e0ipso/tokkl-android/commit/0169d78111dee82d238579badc22af09f4e0beee))
* ring and notify from the server's Pomodoro phases ([4149b1b](https://github.com/e0ipso/tokkl-android/commit/4149b1bd5f78a71da3b9d62ac8e4670bfbb3534b))
* send timer actions and probe the timer API ([d9a439c](https://github.com/e0ipso/tokkl-android/commit/d9a439c911db428be34e2950d61d01f508e18dc0))
* show Pomodoro sessions from the server's state ([70e14eb](https://github.com/e0ipso/tokkl-android/commit/70e14eb334e18af09a49dd946c58d3ff0b5c421b))

### Bug Fixes

* drop idle connections before the server closes them ([2383df8](https://github.com/e0ipso/tokkl-android/commit/2383df878ad158265c9a24ecfe3239159aaee39d))
* filter repeated network capability reports ([31d9bdb](https://github.com/e0ipso/tokkl-android/commit/31d9bdbb1b3530bd393c37793927c6f2fca9e808))
* retry older history after network updates ([089a644](https://github.com/e0ipso/tokkl-android/commit/089a64439b963238dcaa9760570282ac08bb878c))
* use icons for secondary actions ([78e8f5b](https://github.com/e0ipso/tokkl-android/commit/78e8f5bb37011f63229dea947a4493729d0af1ff))

## [0.5.1](https://github.com/e0ipso/tokkl-android/compare/v0.5.0...v0.5.1) (2026-10-27)

### Bug Fixes

* preserve sent entries during refresh ([#17](https://github.com/e0ipso/tokkl-android/issues/17)) ([9d5ccb4](https://github.com/e0ipso/tokkl-android/commit/9d5ccb4d6018c73b84c2a9f69a2af867b18a1aaf)), references [#14](https://github.com/e0ipso/tokkl-android/issues/14)

## [0.5.0](https://github.com/e0ipso/tokkl-android/compare/v0.4.0...v0.5.0) (2026-10-26)

### Features

* add the logo before page titles ([1da4c98](https://github.com/e0ipso/tokkl-android/commit/1da4c981c51c29827ec51ea3f9c1deeae90bf2f0)), references [#15](https://github.com/e0ipso/tokkl-android/issues/15)
* **brand:** use the new icon pack for the launcher and store icons ([17f918b](https://github.com/e0ipso/tokkl-android/commit/17f918b3bfff1f11fdb2a205155bf3d21796a96c)), closes [#10](https://github.com/e0ipso/tokkl-android/issues/10)

## [0.4.0](https://github.com/e0ipso/tokkl-android/compare/v0.3.0...v0.4.0) (2026-10-26)

### Features

* publish the app as com.canpicasoft.tokkl ([b58fa73](https://github.com/e0ipso/tokkl-android/commit/b58fa739d13a9dc0a240c03fdd229af65f37580f))

## [0.3.0](https://github.com/e0ipso/tokkl-android/compare/v0.2.0...v0.3.0) (2026-10-26)

### Features

* add exact final verification profiles ([267476f](https://github.com/e0ipso/tokkl-android/commit/267476f42419252906ae3dc5db30d69e146cbf2d))
* add the Pomodoro session page ([fb336b5](https://github.com/e0ipso/tokkl-android/commit/fb336b575541247c629c0eb7a8ee67442118d5d9))
* admit the exact standalone assembleDebug check job ([fdd0572](https://github.com/e0ipso/tokkl-android/commit/fdd0572e13c491204583fd14cb550595d7c41ad3))
* allow finite nine-GiB cache budgets ([420243f](https://github.com/e0ipso/tokkl-android/commit/420243f05f841e1af34e018d9eac0bd8e900323e))
* arm alarms at Pomodoro phase ends ([7102808](https://github.com/e0ipso/tokkl-android/commit/710280871c069aef1727553be7d2b25f3bad569e))
* bind owned device build metadata ([7f149bb](https://github.com/e0ipso/tokkl-android/commit/7f149bbf2b72d153d7aa3f96957bb16dc70b6571))
* bundle Pomodoro transition sounds ([55688fe](https://github.com/e0ipso/tokkl-android/commit/55688fe4712751680ef4e2b4995ecdabbb7642d6))
* clear Pomodoro sessions on sign-out ([d6d8aaf](https://github.com/e0ipso/tokkl-android/commit/d6d8aaf637ef4560197bf1bb153630ae342ab7f3))
* delete entries from the shared editor ([fef4fa4](https://github.com/e0ipso/tokkl-android/commit/fef4fa4cc72a6f39900ca5d29e855210d18379e7))
* edit Pomodoro defaults in Settings ([975a088](https://github.com/e0ipso/tokkl-android/commit/975a088861b86c42d3efb33bab998b4c3158bafc))
* edit the running entry start time ([3e488f6](https://github.com/e0ipso/tokkl-android/commit/3e488f6d6bf784e0481abfbbb8ee8b49b695c464))
* make timer and Pomodoro handoffs atomic ([71269d1](https://github.com/e0ipso/tokkl-android/commit/71269d1754e94f72ecc32b77313112c60fc203c9))
* manage timer templates from More and the timer panel ([ab41610](https://github.com/e0ipso/tokkl-android/commit/ab41610e3d530b187bedb14fe5886780427809db))
* mirror server Summary report data ([9a3cc36](https://github.com/e0ipso/tokkl-android/commit/9a3cc366817fe89001c63d184c081a8f12793f56))
* open a focused fullscreen timer ([0b243f4](https://github.com/e0ipso/tokkl-android/commit/0b243f4f8773af2df2675d5ba01b6d3fd461d88a))
* open compact timer controls from the Quick Settings tile ([9237987](https://github.com/e0ipso/tokkl-android/commit/92379879612f4cb1593a39e7e6db75c3669ac250))
* pause and resume the timer wherever it stops ([921061f](https://github.com/e0ipso/tokkl-android/commit/921061fecb24c71c953ea3a05b267672f94635be))
* port clock-free Pomodoro rules ([b9fb537](https://github.com/e0ipso/tokkl-android/commit/b9fb537e18800aa344a0d8cf3bb6f5397d5d0c9c))
* put Pomodoro in app navigation ([1d496f4](https://github.com/e0ipso/tokkl-android/commit/1d496f4e93edd01e12f7813076a5bd0600e4b933))
* record declared Gradle index drift after a scoped build ([fa0bd7e](https://github.com/e0ipso/tokkl-android/commit/fa0bd7efe55420d5ca5137a27c26d5998f1588e9))
* refresh the shade tile once a minute ([70231be](https://github.com/e0ipso/tokkl-android/commit/70231bea244f3d606a52a6f416a11a4113b5a277))
* request Pomodoro notification access ([ea6b463](https://github.com/e0ipso/tokkl-android/commit/ea6b463d0a29b919ca4c5ceb196ecc2c39ec5ae6))
* ring at Pomodoro phase ends ([74c1f9a](https://github.com/e0ipso/tokkl-android/commit/74c1f9ad77ad60c92e25d8a04b072b39e97baeb6))
* share server-generated report CSV ([b2e4882](https://github.com/e0ipso/tokkl-android/commit/b2e4882f97d933686c3ca77fcbf824bd610b84fd))
* show full-screen Pomodoro alarms ([30ece65](https://github.com/e0ipso/tokkl-android/commit/30ece65b0e123a6f1c70016aceaf618658b8c658))
* show Pomodoro session notifications ([b35ebe1](https://github.com/e0ipso/tokkl-android/commit/b35ebe1ad44209af806d30000fbf862ba0d714a2))
* show today and week timer totals ([db3a40d](https://github.com/e0ipso/tokkl-android/commit/db3a40d0399470845068165fe3deebe98029e180))
* store a pomodoro session and queue each one on the grid ([c91c8a5](https://github.com/e0ipso/tokkl-android/commit/c91c8a576627a6265219fb5bf3cbdba589ed9bb6))
* support finite check and reproducibility jobs ([6c88bcd](https://github.com/e0ipso/tokkl-android/commit/6c88bcd3bb67370fc20201b7660d29927d563c3b))
* validate benchmark and API results ([d4965ef](https://github.com/e0ipso/tokkl-android/commit/d4965efd6cc6ad3c88cbdd06a008d326b85cb79e))
* validate guarded benchmark APK bootstrap ([14e1935](https://github.com/e0ipso/tokkl-android/commit/14e193522057895d4ff43bbfb3a9f9992ca6b718))
* validate historical Catalog frame evidence ([619686d](https://github.com/e0ipso/tokkl-android/commit/619686d4b5952d76f31ccbf9819ce76e5c7ee0f5))

### Bug Fixes

* account for discarded pause segments ([ca65733](https://github.com/e0ipso/tokkl-android/commit/ca657330ba1b65b558a4a5a025a50fe6bce4907a))
* admit an explicit finite 32 GiB budget ([555a6ad](https://github.com/e0ipso/tokkl-android/commit/555a6ad82309423bfcfad5bf87d31035a0578ba0))
* align tests with Pomodoro navigation ([9bcd9d4](https://github.com/e0ipso/tokkl-android/commit/9bcd9d4d4977aa81ed46a00d0a9203f36a5f3c08))
* avoid file cache growth during input hashing ([6998a55](https://github.com/e0ipso/tokkl-android/commit/6998a5526b33c7e339b1b8839f294c918cdf3197))
* bound benchmark APK hashing allocations ([40a9b40](https://github.com/e0ipso/tokkl-android/commit/40a9b40cde1860d6d843cb18bea0e1f5b93173ff))
* compile Pomodoro host and transactions ([58e8d23](https://github.com/e0ipso/tokkl-android/commit/58e8d236b8c22960edb9c5ad05e1102b80cdfd57))
* drop kept connections when the network goes ([4be5b57](https://github.com/e0ipso/tokkl-android/commit/4be5b579dbce97c2b498efe2fa29e19537c97f00))
* fit bar labels on the largest display ([9ad59ab](https://github.com/e0ipso/tokkl-android/commit/9ad59ab2ad13acd483f0a17e042531793a062e9d))
* fit large text and clean up test accounts ([4d7aff4](https://github.com/e0ipso/tokkl-android/commit/4d7aff4c7ed89fb2a2fa4eda15c226fcd7c6c02f))
* format unknown currencies and settings audit ([6ec0de9](https://github.com/e0ipso/tokkl-android/commit/6ec0de92427deb60fc392e7001ca8246c48e5f25))
* give a sign-in error room at the largest sizes ([d554212](https://github.com/e0ipso/tokkl-android/commit/d5542128138d8640bf535f452ce7aa78025daa46))
* guard Pomodoro page phase actions ([5999ef1](https://github.com/e0ipso/tokkl-android/commit/5999ef16f0681e4ddf2a15db6cca4816049d2dbf))
* inset dialog labels into the scroll ([803c01b](https://github.com/e0ipso/tokkl-android/commit/803c01bfdc94b97e5a68058938cb6b9dc2fa426c))
* keep dialog labels inside the scroll ([bcb1bb1](https://github.com/e0ipso/tokkl-android/commit/bcb1bb14a75eb84d7da677c7ccdf13b1a70dcd33))
* keep the activity's intent when taking a Pomodoro tap ([4e92d51](https://github.com/e0ipso/tokkl-android/commit/4e92d519c0a71fac939da14b6eb21a0b9117b372))
* keep the trust notice clear of the page ([2e7ee6f](https://github.com/e0ipso/tokkl-android/commit/2e7ee6fffa208da26bc62809e6ece5b607b17434))
* match API 31 navigation and display checks ([74cc60a](https://github.com/e0ipso/tokkl-android/commit/74cc60a2fc5dfa5d894c1a88125c5a3c249e974a))
* open the custom range on its date fields where the grid cannot fit ([bf2d3b9](https://github.com/e0ipso/tokkl-android/commit/bf2d3b986a6e9ceb6f16521410bde45d452e9480))
* open the large-font calendar on the grid ([fc1987b](https://github.com/e0ipso/tokkl-android/commit/fc1987be7f6a2f1fe84350d43dbb90e7015eefa9))
* patch fast-uri audit advisories ([ab8b3c3](https://github.com/e0ipso/tokkl-android/commit/ab8b3c300629f5689536c5d668771145e65d86d7))
* place dialog labels above the outline ([c3a5fd6](https://github.com/e0ipso/tokkl-android/commit/c3a5fd6c57c864d699a6d98bb1031f6cf34c9cd7))
* scroll the week strip where seven days do not fit ([86a7186](https://github.com/e0ipso/tokkl-android/commit/86a7186288ba6a6c0370a73285f13e7cb064d15b))
* support the finite cumulative cache allowance ([559dc9a](https://github.com/e0ipso/tokkl-android/commit/559dc9aec5b71c0cfff4dd21297fdec41ef4a605))
* support the finite diagnostic cache allowance ([7216da3](https://github.com/e0ipso/tokkl-android/commit/7216da3963384f8933d1c0319ac9db1434bacec6))

## [0.2.0](https://github.com/e0ipso/tokkl-android/compare/v0.1.0...v0.2.0) (2026-10-22)

### Features

* publish signed Android releases ([a117ba9](https://github.com/e0ipso/tokkl-android/commit/a117ba9f66b71d86befdf15abfb252c8c1c53c8a))
* retain bounded failed capture evidence ([85e7a19](https://github.com/e0ipso/tokkl-android/commit/85e7a197f8429aa397d3c90ce9058b92f8a63705))

### Bug Fixes

* derive preparation bound from phase budget ([78698ab](https://github.com/e0ipso/tokkl-android/commit/78698aba156326913f6024f6557ba22d121c9dfa))
* keep queue drains active through cleanup ([9995034](https://github.com/e0ipso/tokkl-android/commit/9995034f170ae90922482681e37a21d5b6b9c3cd))
* read Stop timestamps on Android 12 ([24a2965](https://github.com/e0ipso/tokkl-android/commit/24a29654add570f5c347430475310c286f72d581))
* stream verification input fingerprints ([661fe80](https://github.com/e0ipso/tokkl-android/commit/661fe8023c21eb2d6c90ebcd0ac3a81617f9d277))
