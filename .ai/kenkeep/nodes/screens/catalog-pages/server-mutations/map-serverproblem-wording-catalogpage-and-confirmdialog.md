---
type: map
title: 'ServerProblem wording, CatalogPage and ConfirmDialog'
description: >-
  ServerProblem turns an ApiError into the words pages and timer notices show;
  CatalogPage and ConfirmDialog frame the catalog pages.
tags:
  - api
  - ui
  - catalog
  - accessibility
kk_schema_version: 3
kk_id: map-serverproblem-wording-catalogpage-and-confirmdialog
kk_derived_from:
  - '10bbbf6f-c8dc-4617-8119-44c0a28505ca:map:37'
kk_relates_to:
  - map-api-execution-retries-and-errors
  - map-catalog-page-loading-and-lifecycle
  - map-ordered-entry-sending-and-refusals
kk_depends_on: []
kk_confidence: high
---
`ServerProblem` in core:session turns an `ApiError` into what a page shows, and `problemText` words it with core:session's strings, so the timer's notices in core:timerstate say a failure in the same words. A 502, 503 or 504 counts as the server being out of reach, because a reverse proxy answers those while Tokkl is down. A 4xx whose body is a JSON string becomes `Refused` with the server's own reason, such as "Name has already been taken". `CatalogPage` is the scrolling frame with a snackbar that names the accepted change in the web app's words, such as "Created Website". `ConfirmDialog` asks before a change that touches more than the item, as the web app's `ConfirmModal` does. Its Cancel and confirm buttons stack at full width, because `AlertDialog`'s own button row put one over the other at 200% font scale.

<!-- kk:related:start -->
# Related

- Related: [map-api-execution-retries-and-errors](../../../api-and-security/api-client/map-api-execution-retries-and-errors.md)
- Related: [map-catalog-page-loading-and-lifecycle](../map-catalog-page-loading-and-lifecycle.md)
- Related: [map-ordered-entry-sending-and-refusals](../../../data-and-offline/change-queue/map-ordered-entry-sending-and-refusals.md)
<!-- kk:related:end -->

<!-- kk:citations:start -->
# Citations

[1] 10bbbf6f-c8dc-4617-8119-44c0a28505ca:map:37
<!-- kk:citations:end -->
