---
type: practice
title: Run npm install in every new clone or worktree to turn on the commit hook
description: >-
  The commit-msg hook lives in git-ignored .husky/_, so a clone or worktree that
  skipped npm install commits with no checks.
tags:
  - git
  - commits
  - tooling
kk_schema_version: 3
kk_id: practice-run-npm-install-in-every-clone-and-worktree
kk_derived_from:
  - '10bbbf6f-c8dc-4617-8119-44c0a28505ca:practice:9'
kk_relates_to: []
kk_depends_on: []
kk_confidence: high
---
A husky commit-msg hook runs commitlint with `commitlint.config.js`, but only in a tree where `npm install` or `npm ci` has run. The `prepare` script in `package.json` runs `husky`, which generates `.husky/_` and sets `core.hooksPath=.husky/_` in `.git/config`. git ignores `.husky/_` through the `.gitignore` that husky writes inside it, so a fresh clone has no hook. A new worktree inherits `core.hooksPath` from the shared `.git/config` but has no `.husky/_` of its own. Both commit with no check at all, and nothing warns about it. Run `npm install` in each new clone or worktree before the first commit. commitlint 21 needs Node 22.12 or later.

Drain worktrees get this from `.ai/sift/config/worktree-setup`, which the sift-drain skill runs once in each new worktree. git ignores all of `.ai/sift`, so the hook exists only in the main checkout. When the worktree's `package-lock.json` matches the main checkout's and that install is current, it copies the main checkout's `node_modules` and runs `husky`. Otherwise it runs `npm ci`. It fails when `.husky/_/commit-msg` is still missing. It also copies the git-ignored `.ai/kenkeep/hooks`, without which `kenkeep doctor` fails, and it copies no `.env`.

T3 Code worktrees run the same script. The T3 project `tokkl-android` has a script named "Worktree setup" with `runOnWorktreeCreate` set, so T3 runs it in each new worktree with the worktree as the working directory. The command sets `SIFT_ROOT` to the main checkout, calls the script by its absolute path in the main checkout, and exits with an error when it runs in the main checkout itself. Without that check, `cp -a node_modules node_modules` would copy the install into itself. This configuration lives in T3's project settings, not in the repository, and it holds the main checkout's absolute path. Update it if the checkout moves. A worktree made with plain `git worktree add` still needs `npm install` by hand.

Each new clone, and each worktree that the setup script did not prepare, also needs `npx kenkeep init --harnesses claude` to restore the ignored scripts under `.ai/kenkeep/hooks/`. The tracked settings register Claude, Cursor and Codex and run the hooks when their scripts exist. `init` discovers those registrations and restores missing scripts for all three harnesses. The tracked `.ai/kenkeep/.state/installed-version` records the package version. Use `init --upgrade` to refresh the registered harness templates and the version record.

On top of the Conventional Commits rules, two custom rules reject a `TKA-` or `TT-` ticket ID in the header (it belongs in a `Refs:` trailer) and any `Co-authored-by:` line or AI tool credit, such as `Generated with Claude Code` or `Assisted-by: <tool>`.

commitlint's own default ignores would skip every rule for `Revert ...`, `fixup!` and `squash!` subjects and for merges, so those messages could carry a ticket ID or a credit line. `commitlint.config.js` sets `defaultIgnores: false` and supplies an `ignores` function that skips a message only when `@commitlint/is-ignored` (a declared dependency in `package.json`) matches its first line and the message passes both custom rules. A revert or fixup with a ticket ID in the header or a credit line goes through the full rule set and is rejected. Because only the header goes to `isIgnored`, a body line such as `Merge branch y` does not let a non-Conventional message skip the format rules.

The hook never sees the message that `git revert` or `git cherry-pick` writes (checked on git 2.43.0 with `GIT_TRACE`), a commit made with `--no-verify`, or one from a tree without `npm install`. The `commitlint` job in `.github/workflows/ci.yml` catches those. It lints the pull request's commits, or the pushed range on `main`, and falls back to `commitlint --last` when a force push removed the old tip. Then it runs `npm test`.

The `PR title` workflow checks the PR title with GitHub's ` (#N)` suffix. For a one-commit PR it also checks that commit's subject with the suffix, covering both `PR_TITLE` and `COMMIT_OR_PR_TITLE` squash-subject settings. GitHub adds a co-author footer when squashing Dependabot PRs, which this repository rejects. Merge those with Rebase and merge to retain their original, valid commit message.

<!-- kk:citations:start -->
# Citations

[1] 10bbbf6f-c8dc-4617-8119-44c0a28505ca:practice:9
<!-- kk:citations:end -->
