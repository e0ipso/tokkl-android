# kenkeep Index: screens / catalog-pages / server-mutations

↑ Parent: [catalog-pages](../index.md)

> kenkeep navigation: the injected body above is the root index node, the top-level catalog of branches and root-level leaves. Do not expect the whole knowledge base here; descend on demand. Read the root index node, pick one or more branches whose intent and tags match your task (several branches can be relevant), and read those branch `index.md` nodes. Descend further only where the task needs it, opening only the leaves you have confirmed are relevant. Follow each leaf's `relates_to` and `depends_on` cross edges to reach related leaves in other branches. You decide how deep to go per branch.

> This index only orients you; leaves hold the durable guidance. Open at least one relevant leaf before acting.

## Subfolders
_None._

## Conventions (how we build)
_None yet._

## Components (what exists)
- Open [**Catalog server repositories and the refresh after a change**](map-catalog-server-repositories-and-the-refresh-after-a-change.md) to learn about: Catalog pages change the server directly, never queued; ServerChanges refreshes the cache after each accepted change. #api #cache #catalog
- Open [**ServerProblem wording, CatalogPage and ConfirmDialog**](map-serverproblem-wording-catalogpage-and-confirmdialog.md) to learn about: ServerProblem turns an ApiError into the words pages and timer notices show; CatalogPage and ConfirmDialog frame the catalog pages. #api #ui #catalog #accessibility

## By topic

### #api
- Open [**Never make Start or Stop wait for the server**](../../../data-and-offline/practice-never-wait-for-server-on-start-stop.md) — Start and Stop change state on the phone at once and queue the change. Pause, Resume and session actions wait for the server. No sync engine.
- Open [**Typed API resources and request contracts**](../../../api-and-security/api-client/map-typed-api-resources-and-request-contracts.md) — TokklApi resource groups fix request shapes, typed answers and module boundaries.
- Open [**Account settings loading and refresh**](../../../data-and-offline/account-settings-and-time/map-account-settings-loading-and-refresh.md) — Process-wide settings loading and account refresh preserve local changes made during server reads.
### #catalog
- Open [**ServerProblem wording, CatalogPage and ConfirmDialog**](map-serverproblem-wording-catalogpage-and-confirmdialog.md) — ServerProblem turns an ApiError into the words pages and timer notices show; CatalogPage and ConfirmDialog frame the catalog pages.
- Open [**Catalog page loading and lifecycle**](../map-catalog-page-loading-and-lifecycle.md) — PageLoads refreshes open catalog pages while retaining rows and forms, and avoids rotation requests.
- Open [**Catalog form restoration and project tasks**](../map-catalog-form-restoration-and-project-tasks.md) — SavedStateHandle restores catalog drafts, and the project form owns its task list and online task actions.
### #accessibility
- Open [**Shared UI components: TopBar, ErrorBanner, Scene and ScrollAwayColumn**](../../../design/ui-components/map-shared-ui-components-topbar-errorbanner-scene-and-scrollawaycolumn.md) — TokklTopBar, ErrorBanner, the sign-in Scene and ScrollAwayColumn with its compact-height rule.
- Open [**Compose layout gotchas: keyboard, full-width dialogs, sheets and labels**](../../../design/ui-components/map-compose-layout-gotchas-keyboard-full-width-dialogs-sheets-and-labels.md) — Fixes for a field under the keyboard, a full-width dialog that never settles, the sheet navigation bar band and shared label sizes.
- Open [**Design foundation: spacing, shapes, type roles, option rows, brand and insets**](../../../design/map-design-foundation-spacing-shapes-type-brand.md) — ui/theme and ui/ hold Tokkl's spacing, screen margin, corners, type roles, option rows and Brand, plus the edge-to-edge and keyboard setup.
### #cache
- Open [**Cached entity picker and offline creation**](../../../data-and-offline/change-queue/map-cached-entity-picker-and-offline-creation.md) — Shared project, task and tag selection uses cached data and explicit offline creation limits.
- Open [**core:model types and entry timing**](../../../data-and-offline/core-model/map-core-model-types-and-entry-timing.md) — core:model holds what the screens show; a TimeEntry timing is a sealed EntryTiming, read from flat shapes with EntryTiming.of.
- Open [**Typed ids and boundary mappings to core:model**](../../../data-and-offline/core-model/map-typed-ids-and-boundary-mappings-to-core-model.md) — Ids are value classes; Room rows, API wire types and saved state map to and from the model at fixed boundaries.
### #ui
- Open [**Timer page layout and scroll-away header**](../../timer-history-calendar/map-timer-page-layout-and-scroll-away-header.md) — Bounded Timer content and the shared scroll-away header adapt to short and wide windows.
- Open [**Navigation route serialization and feature registration**](../../session-and-navigation/navigation-state/map-navigation-route-serialization-and-feature-registration.md) — Feature serializers preserve route identities and numeric IDs, while navigation contracts isolate feature screens and entries.
- Open [**Top-level pages, the bottom bar and back behaviour**](../../session-and-navigation/signed-in-frame/map-top-level-pages-the-bottom-bar-and-back-behaviour.md) — TopLevelPages from each feature fill the bar, rail and More sheet in position order; pages open above Timer.