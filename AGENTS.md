# Tokkl for Android

Native Android client for Tokkl and Toggl Track, built with Gradle for Android 12 (API 31) and later.

[Android PRD](docs/PRD.md) governs scope and decisions. Check §5 for screen behavior and navigation, §5.8 for notifications and widgets, and §5.12 for Pomodoro alarms and permissions. Keep each page title in the top bar.

<!-- >>> kenkeep:kk-index >>> -->
You are required to load [.ai/kenkeep/ENTRY.md](.ai/kenkeep/ENTRY.md), the small curated entry catalog for this repo. Enter there and descend using progressive disclosure principles.

> kenkeep navigation: the injected body above is the root index node, the top-level catalog of branches and root-level leaves. Do not expect the whole knowledge base here; descend on demand. Read the root index node, pick one or more branches whose intent and tags match your task (several branches can be relevant), and read those branch `index.md` nodes. Descend further only where the task needs it, opening only the leaves you have confirmed are relevant. Follow each leaf's `relates_to` and `depends_on` cross edges to reach related leaves in other branches. You decide how deep to go per branch.
<!-- <<< kenkeep:kk-index <<< -->

Evaluate my claims on their merits. Push back when the evidence warrants it, and explain why.

## Backend and offline behavior

- Gate features by capability (PRD §8.3). Hide Pomodoro and pause controls on Toggl Track and Tokkl without the timer API. Check support separately for No times, Trash and timer templates.
- Tokkl owns Pomodoro sessions and pause state across devices. The foreground sync service follows the timer API event stream.
- On every surface, Pause, Resume, Stop while paused, Start session, Next phase and End session require a connection. Never queue them.
- Ordinary Start and Stop work offline, including Start from a cached template. Queue these and other time entry changes. Send them in order, even in the background when connectivity returns. Editing templates requires a connection.
- Cache account data for offline use. On sign-out, warn if changes are pending, then clear local account data, including the queue.

For the [Tokkl server](https://github.com/e0ipso/tokkl) (usually `../tokkl`), see its `docs/PRD.md` §6 for supported Toggl API v9 and Reports v3 endpoints and §4 for visual direction.

## Commits and credentials

- Use Conventional Commits. Put ticket IDs in a `Refs:` trailer, never in the subject. Sift tracks `TKA-NNNN` tickets in `.ai/sift`.
- Omit AI and co-author credits.
- The git-ignored `.env` supplies `GITHUB_TOKEN` for pushes and `gh` when available. Never print or commit the file or token.
