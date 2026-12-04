---
type: map
title: Timer controls and cached start suggestions
description: >-
  Optimistic timer actions settle input and use cached history and favorites to
  start entries.
tags:
  - ui
  - timer
  - offline
  - queue
kk_schema_version: 3
kk_id: map-timer-controls-and-cached-start-suggestions
kk_derived_from: []
kk_relates_to:
  - map-timer-page-layout-and-scroll-away-header
  - map-offline-entry-mutations-and-local-id-mapping
  - practice-never-wait-for-server-on-start-stop
kk_depends_on: []
kk_confidence: high
---
`timer/TimerViewModel` runs the timer on the Timer page (`docs/PRD.md` T1), and `TimerBar` draws it as the web app's `TimerBar.tsx` does. Its commands live in `TimerCommands`, a plain class that `TimerCommandsTest` tests without the view model: Start, Continue, a favorite, Stop, Pause and Resume, in the order they may go, with the trace and the starts the notification permission's question waits for. It is the one owner of `TimerTaps`, what the taps did that the cache or the server may not show yet, and changes it only by dispatching a `TapEvent` through the pure `TimerTaps.reduce` in `timer/TimerTaps.kt`; each tap decides from `now()`, dispatches its event and launches its effect, which dispatches the event that ends it. Its `edits`, a `RunningFieldEdits`, hold the idle timer's draft and the running entry's field edits, their writes and settlement, and the running editor's opening (`runningForEdit`); they read and change the taps through the `TimerCommands` they take, with the same events. Each write goes through core:cache's `RunningEntryEdits`, which the Pomodoro page's `PomodoroSessionEdits` uses too: it queues the edit, waits up to 5 s for the cache's running entry to show it, and says whether the storage refused it, and `PendingEdit.afterWrite` says what the edit on show becomes. Pause queues any unsent typed edit and waits for that write. If the running entry or its edit must be sent, `TimerRevisions.forPause` sends the queue and rereads the timer before choosing the revision. What the screens show is the projection `timerState` of the taps over the cached controls. The trace sections are `TapSections`, the failed actions and the too-short pomodoro notice `TimerNoticeBoard`, and the `frame` a `TimerFrameSource`, what the signed-in frame reads of the timer. Start, Continue, favorites, ordinary Stop and running edits use the local queue through `RunningEntryChanges`. Pause, Resume and Stop while paused use the server's pause-chain actions. They keep the displayed controls until the server's state arrives. The timer shows the cache's running entry, and from a tap until the cache shows it, what the tap did. Start and Stop taps in between are ignored, so a double tap starts one entry. A cache that never shows the tap is given up on after `SETTLE_MS`, 5 s. Start, ordinary Stop and the field edits write through `localWrite`, and a write the storage refuses gives the timer back as the entry form gives its form back, with no message: Start brings its draft and typed edit back, Stop leaves the entry running with the edit it took, and an edit stays on the timer as typed, not sent (`TapEvent.EditWritten` with `refused`), for the next send to take. Start launches undispatched, so the queue reads the tap time inside the tap's handler. Until the first account settings bring the default workspace, the fields and Start are disabled.

Picks of project, task, tags and billable go to the queue at once. A description goes when typing ends, on `descriptionDone` or Stop, so the queue does not get a change for every letter. Until the cache has the edit, the timer shows it over the cache's entry, so a refresh cannot take letters back. After Start or Stop comes the button that adds a past entry by hand (M1), whether an entry runs or not.

Continue on a history entry (T2) goes through `TimerViewModel.continueEntry`, and a favorite through `startFrom`, which hand them to `TimerCommands`; both share its private `startWith` with Start, so a running entry stops at the new start and a double tap starts one entry. Three screens suggest descriptions while the description field has focus: the Timer bar, the entry screen (edit, add by hand and No times) and the Pomodoro page (the start form and the running session). They share one helper in `:core:entryfields`, `entryfields/DescriptionSuggestion.kt`. It lists cached entries as the web app's `suggestionsFrom` in `useEntryFields.ts` ranks them (at most 8). Two rules apply on every screen. Suggestions come only from cached entries in the workspace of the form or timer. Entries with an empty or blank description are skipped. On the Timer bar, `DescriptionSuggestions` joins the entries with their projects and clients once per cache change in `TimerPageViewModel`, and the field only filters it for the text typed. A pick fills description, project, task, tags and billable through `TimerViewModel.fill`, as `pickSuggestion` does. Two focus gotchas hold here. Clearing a text field's focus right after setting its text makes it hand back the text it held before, so a suggestion pick keeps focus. A tap on a favorite or Continue leaves focus in the description field, which would later hand the old text to the new entry, so the caller clears focus after the model call with `settleDescription` in `timer/TimerBar.kt`, never before.

<!-- kk:related:start -->
# Related

- Related: [map-timer-page-layout-and-scroll-away-header](../timer-history-calendar/map-timer-page-layout-and-scroll-away-header.md)
- Related: [map-offline-entry-mutations-and-local-id-mapping](../../data-and-offline/change-queue/map-offline-entry-mutations-and-local-id-mapping.md)
- Related: [practice-never-wait-for-server-on-start-stop](../../data-and-offline/practice-never-wait-for-server-on-start-stop.md)
<!-- kk:related:end -->
