---
type: map
title: Catalog server repositories and the refresh after a change
description: >-
  Catalog pages change the server directly, never queued; ServerChanges
  refreshes the cache after each accepted change.
tags:
  - api
  - cache
  - catalog
kk_schema_version: 3
kk_id: map-catalog-server-repositories-and-the-refresh-after-a-change
kk_derived_from:
  - '10bbbf6f-c8dc-4617-8119-44c0a28505ca:map:37'
kk_relates_to:
  - map-api-execution-retries-and-errors
  - map-typed-api-resources-and-request-contracts
  - map-api-test-fixtures
  - map-account-cache-storage-and-history-window
  - map-account-refresh-steps-and-preference-readers
  - map-catalog-page-loading-and-lifecycle
  - map-catalog-form-restoration-and-project-tasks
  - map-cached-entity-picker-and-offline-creation
kk_depends_on: []
kk_confidence: high
---
Nothing is queued: offline, or with the server out of reach, nothing changes and the page says why. After each change the server accepts, `ServerChanges`, which `CatalogModel` takes beside the `AccountSettingsSource`, calls `refreshAfterChange()` on the `CacheRefresh`, so the offline cache catches up and the picker, the history and the reports show the change. `managedWorkspace` takes the workspace from the stored account settings, which `CatalogModel` reads through `AccountSettingsSource.defaultWorkspaceId()`, or from `GET /api/v9/me` when the stored settings predate that field. `CatalogModel` reads through a `CatalogRepository`, which finds the workspace and loads the list. Each page's view model gets its repository from Koin as a class: `ServerClientsRepository`, `ServerProjectsRepository`, `ServerTasksRepository` and `ServerTagsRepository`, and for the trash and the reports `ServerTrashRepository` and `ServerReportsRepository`. The view models' and `TasksModel`'s tests run them against a MockWebServer. The HTTP contract stays in the repository and server tests, which use a MockWebServer: `ClientsRequestsTest`, `ProjectsRequestsTest`, `TasksRequestsTest`, `TagsRequestsTest`, `ReportsServerTest` and `AppSummaryServerTest`. A server repository calls the API resources itself through core:session's `signedIn`, an extension on `ApiClientProvider` that fails a signed-out call with `AuthFailed` before any request; `ApiClientProvider.managedWorkspace`, in core:catalog's `CatalogModel.kt`, finds the catalog pages' workspace with it. `CatalogModel.send` and the trash page send each change through core:session's `ServerChanges`. It runs the change in the application scope and, once the server accepts it, starts `refreshAfterChange()`, so the change and the refresh after it land when the page goes meanwhile. The model awaits the answer and shows it only while its list is open. A load that started before a change the server accepted drops its answer and loads again, so a reload cannot put back the list from before the change. The model counts the lists it opens, and `close()` moves the count on, so a late answer for project A's task list that arrives after the form moved to project B changes nothing in B's list; the refresh after it still runs. `TasksModelTest` pins that.

`projects/`, `clients/` and `tags/` each hold a page's screen, model, view model, repository and server calls. Projects and clients are created, edited, archived and restored. Tags are created, renamed and deleted. core:api reads each answer into its own type, such as `WorkspaceTag` or `WorkspaceClient`, and each server repository maps it to the model's types, the same the cache gives for its offline rows: `ServerTagsRepository` gives `Tag`, `ServerClientsRepository` gives `Client` with its notes, which the cache leaves null, and `ServerTasksRepository` gives `Task`. The projects page keeps its own `ProjectDetails` (in `ProjectDetails.kt`), a project with its client's name, rate, currency and estimate, which the model's `Project` lacks. The pages' workspace is a `WorkspaceId`, and their ids are the model's typed ids.

<!-- kk:related:start -->
# Related

- Related: [map-api-execution-retries-and-errors](../../../api-and-security/api-client/map-api-execution-retries-and-errors.md)
- Related: [map-typed-api-resources-and-request-contracts](../../../api-and-security/api-client/map-typed-api-resources-and-request-contracts.md)
- Related: [map-api-test-fixtures](../../../api-and-security/api-client/map-api-test-fixtures.md)
- Related: [map-account-cache-storage-and-history-window](../../../data-and-offline/account-cache/map-account-cache-storage-and-history-window.md)
- Related: [map-account-refresh-steps-and-preference-readers](../../../data-and-offline/account-cache/map-account-refresh-steps-and-preference-readers.md)
- Related: [map-catalog-page-loading-and-lifecycle](../map-catalog-page-loading-and-lifecycle.md)
- Related: [map-catalog-form-restoration-and-project-tasks](../map-catalog-form-restoration-and-project-tasks.md)
- Related: [map-cached-entity-picker-and-offline-creation](../../../data-and-offline/change-queue/map-cached-entity-picker-and-offline-creation.md)
<!-- kk:related:end -->

<!-- kk:citations:start -->
# Citations

[1] 10bbbf6f-c8dc-4617-8119-44c0a28505ca:map:37
<!-- kk:citations:end -->
