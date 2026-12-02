# kenkeep Index: build-and-tooling / android-build

↑ Parent: [build-and-tooling](../index.md)

> kenkeep navigation: the injected body above is the root index node, the top-level catalog of branches and root-level leaves. Do not expect the whole knowledge base here; descend on demand. Read the root index node, pick one or more branches whose intent and tags match your task (several branches can be relevant), and read those branch `index.md` nodes. Descend further only where the task needs it, opening only the leaves you have confirmed are relevant. Follow each leaf's `relates_to` and `depends_on` cross edges to reach related leaves in other branches. You decide how deep to go per branch.

> This index only orients you; leaves hold the durable guidance. Open at least one relevant leaf before acting.

## Subfolders
- Load [`gradle-and-modules/`](gradle-and-modules/index.md) for more information on module boundaries, Koin composition, build conventions, Android compatibility and Gradle caches; read before changing dependencies, wiring or build settings.

## Conventions (how we build)
- Open [**Fix detekt findings in code, and baseline only a fix that changes behaviour**](practice-fix-detekt-findings-in-code.md) to learn about: check runs detekt 2 with ktlint's intellij_idea rules and the Compose rules on every module. Fix findings in code; a baseline entry needs a behaviour change as its reason. #build #gradle #kotlin

## Components (what exists)
- Open [**Android stack: shipped UI, cache and native timer surfaces**](map-planned-android-stack.md) to learn about: Compose, Room, WorkManager, OkHttp, Glance, the Quick Settings tile and favorite shortcuts are built. #architecture #android #offline

## By topic

### #android
- Open [**Wait on the app's own handlers, never on a latch in production code**](../../testing/instrumented-test-authoring/practice-wait-on-the-apps-handlers-not-production-latches.md) — Device tests wait for receiver and service work by wrapping the handler in the Koin graph, or on an effect the app already shows. Production has no test latches or test-only branches.
- Open [**Match production windows and real touch hit testing**](../../testing/instrumented-test-authoring/practice-match-production-windows-and-real-touch-hit-testing.md) — Edge-to-edge, keyboard insets, stable controls and visible press points prevent false UI results.
- Open [**Let the runner own emulator boot and settings**](../../testing/emulator-runtime/practice-let-the-runner-own-emulator-boot-and-settings.md) — The runner owns adb startup, emulator readiness and temporary device settings.
### #architecture
- Open [**Core module layers and exposed dependencies**](gradle-and-modules/module-boundaries/map-core-module-layers-and-exposed-dependencies.md) — Core modules stand in layers checked by ModuleLayersTest; each exposes with api only the modules its contracts carry.
- Open [**Feature modules, their Koin modules and top-level pages**](gradle-and-modules/module-boundaries/map-feature-modules-their-koin-modules-and-top-level-pages.md) — Features depend on core only, bind their own Koin module and name their top-level pages and manifest components.
- Open [**Navigation host feature contracts: badges, frame contributions and TimerFrame**](../../screens/session-and-navigation/signed-in-frame/map-navigation-host-feature-contracts-badges-frame-contributions-and-timerframe.md) — navhost names no feature; features hand it PageBadge, FrameContributions, SignInRoutes and TimerFrame through core:navigation.
### #build
- Open [**Build conventions resources and Android API compatibility**](gradle-and-modules/map-build-conventions-resources-and-android-api-compatibility.md) — Convention plugins configure modules; Animal Sniffer checks pure JVM code against Android 12 APIs.
- Open [**Android SDK Kotlin Room and Gradle wrapper settings**](gradle-and-modules/map-android-sdk-kotlin-room-and-gradle-wrapper-settings.md) — SDK levels, catalog Kotlin, generated Room schemas and wrapper checksums have explicit owners.
- Open [**Gradle memory caches and checkout-local lint**](gradle-and-modules/map-gradle-memory-caches-and-checkout-local-lint.md) — Bounded heap, in-process Kotlin, shared build cache and checkout-specific lint analysis govern host builds.
### #gradle
- Open [**Build conventions resources and Android API compatibility**](gradle-and-modules/map-build-conventions-resources-and-android-api-compatibility.md) — Convention plugins configure modules; Animal Sniffer checks pure JVM code against Android 12 APIs.
- Open [**Android SDK Kotlin Room and Gradle wrapper settings**](gradle-and-modules/map-android-sdk-kotlin-room-and-gradle-wrapper-settings.md) — SDK levels, catalog Kotlin, generated Room schemas and wrapper checksums have explicit owners.
- Open [**Core module layers and exposed dependencies**](gradle-and-modules/module-boundaries/map-core-module-layers-and-exposed-dependencies.md) — Core modules stand in layers checked by ModuleLayersTest; each exposes with api only the modules its contracts carry.
### #kotlin
- Open [**Fix detekt findings in code, and baseline only a fix that changes behaviour**](practice-fix-detekt-findings-in-code.md) — check runs detekt 2 with ktlint's intellij_idea rules and the Compose rules on every module. Fix findings in code; a baseline entry needs a behaviour change as its reason.
- Open [**Run JVM coroutine tests in virtual time, and never sleep**](../../testing/practice-run-coroutine-tests-in-virtual-time.md) — JVM tests use runTest and MainDispatcherRule from core:platform's test fixtures. Time passes by advancing the test scheduler, not by Thread.sleep; real waits stay only for a real server or thread.
### #offline
- Open [**Background queue work and empty-queue cancellation**](../../data-and-offline/change-queue/map-background-queue-work-and-empty-queue-cancellation.md) — Connected WorkManager delivery and serialized cancellation when the queue empties.
- Open [**Ordered entry sending and refusals**](../../data-and-offline/change-queue/map-ordered-entry-sending-and-refusals.md) — Oldest-first HTTP delivery, retry boundaries, held refusals and reauthentication.
- Open [**Remote running conflicts and lost create responses**](../../data-and-offline/change-queue/map-remote-running-conflicts-and-lost-create-responses.md) — Captured start conflict handling and duplicate prevention after uncertain POST delivery.