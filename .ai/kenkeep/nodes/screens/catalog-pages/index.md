# kenkeep Index: screens / catalog-pages

↑ Parent: [screens](../index.md)

> kenkeep navigation: the injected body above is the root index node, the top-level catalog of branches and root-level leaves. Do not expect the whole knowledge base here; descend on demand. Read the root index node, pick one or more branches whose intent and tags match your task (several branches can be relevant), and read those branch `index.md` nodes. Descend further only where the task needs it, opening only the leaves you have confirmed are relevant. Follow each leaf's `relates_to` and `depends_on` cross edges to reach related leaves in other branches. You decide how deep to go per branch.

> This index only orients you; leaves hold the durable guidance. Open at least one relevant leaf before acting.

## Subfolders
- Load [`server-mutations/`](server-mutations/index.md) for more information on how the catalog pages read and change server data and how they word failures; read before changing a catalog repository, a server change or the catalog page frame.

## Conventions (how we build)
_None yet._

## Components (what exists)
- Open [**Catalog page loading and lifecycle**](map-catalog-page-loading-and-lifecycle.md) to learn about: PageLoads refreshes open catalog pages while retaining rows and forms, and avoids rotation requests. #ui #catalog #lifecycle
- Open [**Catalog form restoration and project tasks**](map-catalog-form-restoration-and-project-tasks.md) to learn about: SavedStateHandle restores catalog drafts, and the project form owns its task list and online task actions. #ui #catalog #navigation

## By topic

### #catalog
- Open [**ServerProblem wording, CatalogPage and ConfirmDialog**](server-mutations/map-serverproblem-wording-catalogpage-and-confirmdialog.md) — ServerProblem turns an ApiError into the words pages and timer notices show; CatalogPage and ConfirmDialog frame the catalog pages.
- Open [**Catalog page loading and lifecycle**](map-catalog-page-loading-and-lifecycle.md) — PageLoads refreshes open catalog pages while retaining rows and forms, and avoids rotation requests.
- Open [**Catalog form restoration and project tasks**](map-catalog-form-restoration-and-project-tasks.md) — SavedStateHandle restores catalog drafts, and the project form owns its task list and online task actions.
### #ui
- Open [**Timer page layout and scroll-away header**](../timer-history-calendar/map-timer-page-layout-and-scroll-away-header.md) — Bounded Timer content and the shared scroll-away header adapt to short and wide windows.
- Open [**Navigation route serialization and feature registration**](../session-and-navigation/navigation-state/map-navigation-route-serialization-and-feature-registration.md) — Feature serializers preserve route identities and numeric IDs, while navigation contracts isolate feature screens and entries.
- Open [**Top-level pages, the bottom bar and back behaviour**](../session-and-navigation/signed-in-frame/map-top-level-pages-the-bottom-bar-and-back-behaviour.md) — TopLevelPages from each feature fill the bar, rail and More sheet in position order; pages open above Timer.
### #lifecycle
- Open [**Catalog page loading and lifecycle**](map-catalog-page-loading-and-lifecycle.md) — PageLoads refreshes open catalog pages while retaining rows and forms, and avoids rotation requests.
- Open [**Split process restart acceptance into orchestrated steps**](../../testing/instrumented-test-authoring/practice-split-process-restart-acceptance-into-orchestrated-steps.md) — Instrumentation cannot survive killing its own process, so restart assertions span isolated steps.
### #navigation
- Open [**Navigation route serialization and feature registration**](../session-and-navigation/navigation-state/map-navigation-route-serialization-and-feature-registration.md) — Feature serializers preserve route identities and numeric IDs, while navigation contracts isolate feature screens and entries.
- Open [**Top-level pages, the bottom bar and back behaviour**](../session-and-navigation/signed-in-frame/map-top-level-pages-the-bottom-bar-and-back-behaviour.md) — TopLevelPages from each feature fill the bar, rail and More sheet in position order; pages open above Timer.
- Open [**External navigation requests and intent consumption**](../session-and-navigation/navigation-state/map-external-navigation-requests-and-intent-consumption.md) — Features decode serializable taps, consume intent extras once, and retain pending requests through configuration changes and process death.