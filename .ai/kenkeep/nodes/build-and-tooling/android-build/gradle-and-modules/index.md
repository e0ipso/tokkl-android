# kenkeep Index: build-and-tooling / android-build / gradle-and-modules

↑ Parent: [android-build](../index.md)

> kenkeep navigation: the injected body above is the root index node, the top-level catalog of branches and root-level leaves. Do not expect the whole knowledge base here; descend on demand. Read the root index node, pick one or more branches whose intent and tags match your task (several branches can be relevant), and read those branch `index.md` nodes. Descend further only where the task needs it, opening only the leaves you have confirmed are relevant. Follow each leaf's `relates_to` and `depends_on` cross edges to reach related leaves in other branches. You decide how deep to go per branch.

> This index only orients you; leaves hold the durable guidance. Open at least one relevant leaf before acting.

## Subfolders
- Load [`module-boundaries/`](module-boundaries/index.md) for more information on the layered core modules, what each exposes, and the feature modules with their page registration; read before adding a module, moving code between modules or changing a build file dependency.

## Conventions (how we build)
_None yet._

## Components (what exists)
- Open [**Build conventions resources and Android API compatibility**](map-build-conventions-resources-and-android-api-compatibility.md) to learn about: Convention plugins configure modules; Animal Sniffer checks pure JVM code against Android 12 APIs. #android #build #gradle
- Open [**Android SDK Kotlin Room and Gradle wrapper settings**](map-android-sdk-kotlin-room-and-gradle-wrapper-settings.md) to learn about: SDK levels, catalog Kotlin, generated Room schemas and wrapper checksums have explicit owners. #android #build #gradle
- Open [**App composition and lifecycle hooks**](map-app-composition-and-lifecycle-hooks.md) to learn about: Feature-owned Koin definitions, ordered AppHooks and injected dispatchers keep app wiring small. #architecture #android #build
- Open [**Gradle memory caches and checkout-local lint**](map-gradle-memory-caches-and-checkout-local-lint.md) to learn about: Bounded heap, in-process Kotlin, shared build cache and checkout-specific lint analysis govern host builds. #build #gradle #memory
- Open [**Shared test fixtures and module move verification**](map-shared-test-fixtures-and-module-move-verification.md) to learn about: Test placement preserves internal visibility and checks moved code without incremental compilation. #testing #architecture #gradle

## By topic

### #build
- Open [**Build conventions resources and Android API compatibility**](map-build-conventions-resources-and-android-api-compatibility.md) — Convention plugins configure modules; Animal Sniffer checks pure JVM code against Android 12 APIs.
- Open [**Android SDK Kotlin Room and Gradle wrapper settings**](map-android-sdk-kotlin-room-and-gradle-wrapper-settings.md) — SDK levels, catalog Kotlin, generated Room schemas and wrapper checksums have explicit owners.
- Open [**Gradle memory caches and checkout-local lint**](map-gradle-memory-caches-and-checkout-local-lint.md) — Bounded heap, in-process Kotlin, shared build cache and checkout-specific lint analysis govern host builds.
### #gradle
- Open [**Build conventions resources and Android API compatibility**](map-build-conventions-resources-and-android-api-compatibility.md) — Convention plugins configure modules; Animal Sniffer checks pure JVM code against Android 12 APIs.
- Open [**Android SDK Kotlin Room and Gradle wrapper settings**](map-android-sdk-kotlin-room-and-gradle-wrapper-settings.md) — SDK levels, catalog Kotlin, generated Room schemas and wrapper checksums have explicit owners.
- Open [**Core module layers and exposed dependencies**](module-boundaries/map-core-module-layers-and-exposed-dependencies.md) — Core modules stand in layers checked by ModuleLayersTest; each exposes with api only the modules its contracts carry.
### #android
- Open [**Wait on the app's own handlers, never on a latch in production code**](../../../testing/instrumented-test-authoring/practice-wait-on-the-apps-handlers-not-production-latches.md) — Device tests wait for receiver and service work by wrapping the handler in the Koin graph, or on an effect the app already shows. Production has no test latches or test-only branches.
- Open [**Match production windows and real touch hit testing**](../../../testing/instrumented-test-authoring/practice-match-production-windows-and-real-touch-hit-testing.md) — Edge-to-edge, keyboard insets, stable controls and visible press points prevent false UI results.
- Open [**Let the runner own emulator boot and settings**](../../../testing/emulator-runtime/practice-let-the-runner-own-emulator-boot-and-settings.md) — The runner owns adb startup, emulator readiness and temporary device settings.
### #architecture
- Open [**Core module layers and exposed dependencies**](module-boundaries/map-core-module-layers-and-exposed-dependencies.md) — Core modules stand in layers checked by ModuleLayersTest; each exposes with api only the modules its contracts carry.
- Open [**Feature modules, their Koin modules and top-level pages**](module-boundaries/map-feature-modules-their-koin-modules-and-top-level-pages.md) — Features depend on core only, bind their own Koin module and name their top-level pages and manifest components.
- Open [**Navigation host feature contracts: badges, frame contributions and TimerFrame**](../../../screens/session-and-navigation/signed-in-frame/map-navigation-host-feature-contracts-badges-frame-contributions-and-timerframe.md) — navhost names no feature; features hand it PageBadge, FrameContributions, SignInRoutes and TimerFrame through core:navigation.
### #memory
- Open [**An OOM kill inside an agent session's scope ends the whole session**](../../host-runtime/map-oom-kill-ends-agent-session.md) — Agent sessions run in t3code-claude-*.scope with OOMPolicy=stop. Run Gradle and the test script in a scope of their own with choom 1000.
- Open [**Respect emulator slots and resource ownership**](../../../testing/emulator-runtime/practice-respect-emulator-slots-and-resource-ownership.md) — Scopes, global locks, slot locks and read-only AVDs isolate concurrent runtime work.
- Open [**Run drain Gradle and device jobs in the OOM-safe scope, not behind a sitting cap**](../../host-runtime/practice-drain-sittings-gate-on-memory-not-a-sitting-cap.md) — Drain Gradle and device runs start directly in the OOM-safe scope, one heavy job at a time; no fixed cap on sittings. T3 checkpoint refs are not reviewer writes.
### #testing
- Open [**Let the runner own emulator boot and settings**](../../../testing/emulator-runtime/practice-let-the-runner-own-emulator-boot-and-settings.md) — The runner owns adb startup, emulator readiness and temporary device settings.
- Open [**Choose plain AOSP images and compatible renderers**](../../../testing/emulator-runtime/practice-choose-plain-aosp-images-and-compatible-renderers.md) — API 36 references and API 31 compatibility use launcher-capable AOSP images and bounded renderers.
- Open [**Account for emulator recording and screenshot quirks**](../../../testing/emulator-runtime/practice-account-for-emulator-recording-and-screenshot-quirks.md) — Hold the final video frame and distinguish framebuffer captures from launch splash failures.