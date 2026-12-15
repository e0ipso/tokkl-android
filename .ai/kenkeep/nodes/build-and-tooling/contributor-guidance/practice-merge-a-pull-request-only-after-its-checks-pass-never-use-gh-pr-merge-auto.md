---
type: practice
title: Merge a pull request only after its checks pass; never use gh pr merge --auto
description: >-
  Auto-merge is off and main has no required checks, so gh pr merge --auto
  merges at once. Wait for green checks, then merge with --body, so GitHub
  adds no co-author trailer.
tags:
  - github
  - ci
  - release
  - git
kk_schema_version: 3
kk_id: >-
  practice-merge-a-pull-request-only-after-its-checks-pass-never-use-gh-pr-merge-auto
kk_derived_from:
  - 'a59258bc-17c5-41f3-85f1-3502d69abdf4:practice:0'
kk_relates_to:
  - practice-pin-ci-actions-and-run-the-android-matrix
  - practice-own-version-from-v0-1-0-tag
  - practice-run-npm-install-in-every-clone-and-worktree
kk_depends_on: []
kk_confidence: high
---
The repository has auto-merge turned off (`allow_auto_merge: false`) and `main` has no required status checks: the `Default branch` ruleset is disabled and only blocks deletion and non-fast-forward pushes. `gh pr merge --auto` merges "after necessary requirements are met", and with no requirements it merges at once, before any CI job runs.

A push to `main` runs CI, and its `release` job (after `gradle`, `reproducible-release`, `instrumented-tests` and `commitlint`) can publish a release. An early merge puts untested code on `main`.

So "merge on green" means: watch the pull request's checks, confirm that every check passed, then merge with `gh pr merge <N> --squash --match-head-commit <sha> --body '<one plain line>'`. Never pass `--auto`. `--match-head-commit` makes the merge fail if someone pushed after the checks you saw.

Always pass `--body`. Without it, GitHub fills the squash body with the pull request's commit messages and adds a `Co-authored-by:` trailer for each commit author who is not the merger. For a Dependabot pull request that is `Co-authored-by: dependabot[bot] ...`. The `commitlint` job lints every commit pushed to `main` and rejects any co-author trailer, so `main` goes red. This happened with #70 and #74; #67, merged with its own body, passed. The bad commit cannot be removed without a force push. The next push to `main` lints only its own commits, so the next clean merge makes `main` green again.

<!-- kk:related:start -->
# Related

- Related: [practice-pin-ci-actions-and-run-the-android-matrix](../../release/reproducible-builds/practice-pin-ci-actions-and-run-the-android-matrix.md)
- Related: [practice-own-version-from-v0-1-0-tag](../../release/practice-own-version-from-v0-1-0-tag.md)
- Related: [practice-run-npm-install-in-every-clone-and-worktree](practice-run-npm-install-in-every-clone-and-worktree.md)
<!-- kk:related:end -->

<!-- kk:citations:start -->
# Citations

[1] a59258bc-17c5-41f3-85f1-3502d69abdf4:practice:0
<!-- kk:citations:end -->
