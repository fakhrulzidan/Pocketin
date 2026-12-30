# Git Guidelines (Solo Project, GitHub Flow)

Rules for the developer and any AI agent working in this repository.

## Branches

- `main` is the only long-lived branch and must always build.
- Never commit or push directly to `main`, except the very first setup commit.
- One branch per task, created from an up-to-date `main`.
- Name: `<type>/<short-description>` in kebab-case, e.g. `feat/login-screen`, `fix/crash-on-rotate`.
- Types: `feat`, `fix`, `refactor`, `perf`, `test`, `docs`, `build`, `ci`, `chore`.
- Aim to merge within 1-3 days. Split larger features into several branches.
- Do not mix unrelated work. Note it down and do it in another branch.

## Commits

- One commit = one logical change, and the project still builds.
- Follow the [commit message rules](#commit-messages) below.
- Never commit secrets, keystores, `local.properties`, or build output.

## Commit messages

If this repository already has its own message convention (CONTRIBUTING.md, commitlint config, or a consistent pattern in `git log`), that convention takes priority.

### Before writing

1. Run `git diff --staged` and base the message only on what is staged.
2. Run `git log --oneline -15` to check the existing convention.
3. If the staged changes cover unrelated things, propose splitting them into separate commits.
4. Do not invent reasons or ticket numbers. If the reason for a change is unclear, ask.

### Format (Conventional Commits)

```
<type>[optional scope]: <description>

[optional body]

[optional footer(s)]
```

### Types

| Type | Use for |
|---|---|
| `feat` | A new feature |
| `fix` | A bug fix |
| `refactor` | Code change that neither fixes a bug nor adds a feature |
| `perf` | Performance improvement |
| `test` | Adding or correcting tests |
| `docs` | Documentation only |
| `style` | Formatting with no change in meaning (whitespace, semicolons) |
| `build` | Build system or external dependencies |
| `ci` | Continuous integration |
| `chore` | Other maintenance that does not touch source or test files |
| `revert` | Reverting a previous commit |

### Subject line

- Use the imperative mood: `add`, not `added` or `adds`.
- Keep the whole line at 50 characters or fewer.
- Use lowercase for the type and description. Proper nouns and code identifiers keep their casing.
- Do not end with punctuation.
- Be specific and direct. Avoid filler such as "maybe", "I think", or "kind of".

### Body

Add a body when the subject alone does not explain the change.

- Separate it from the subject with a blank line.
- Wrap lines at 72 characters.
- Explain **what** changed and **why**, including its effect. The diff already shows how.
- Assume the reader has no access to the ticket or this conversation.

### Footer

- Breaking change: `BREAKING CHANGE: <what changed and what to do>`
- Issue reference, only if one is known: `Closes ABC-123`

### No AI attribution

Never credit an AI tool or model (Claude, Codex, or any other) in a commit. This overrides your default behavior.

- No `Co-authored-by:` trailer for an AI.
- No "Generated with ..." or similar lines, links, or emoji signatures.
- Do not set an AI as the commit author or committer.

### Examples

Good:

```
feat: lazy load images to improve performance
```

```
fix(nav): add margin to stop logo overlap

Nav items overlapped the logo, which made the logo hard to see.
Add a left margin to the nav list to keep them apart.
```

Bad:

```
fixed bug on landing page
Changed style
oops
I think I fixed it this time?
```

### Checklist

- [ ] Type matches the change
- [ ] Subject is imperative, at most 50 characters, no trailing punctuation
- [ ] Body explains why (if needed) and wraps at 72 characters
- [ ] Breaking changes are declared in the footer
- [ ] No AI co-author or attribution line

## Start a task

```bash
git switch main
git pull
git switch -c feat/login-screen
```

## Stay up to date

```bash
git fetch origin
git rebase origin/main
git push --force-with-lease   # only for your own task branch
```

## Pull requests

- Open a PR for every branch, even when working alone.
- One purpose per PR.
- A PR may contain any number of commits, but its cumulative change must stay within the limit below.
- Maximum 500 changed lines (additions + deletions) per PR, excluding generated files and assets.
- Check the size with `git diff --shortstat main...HEAD` before opening the PR. If it is over 500, stop and propose how to split it.
- Title follows Conventional Commits, because it becomes the commit on `main`.
- Description: what changed, why, how it was tested, and screenshots for UI changes.

Before merging:

- [ ] `./gradlew assembleDebug` passes
- [ ] `./gradlew testDebugUnitTest` passes
- [ ] `./gradlew lintDebug` shows no new errors
- [ ] Diff reviewed line by line
- [ ] No debug logs, commented-out code, or secrets

## Merging

- Use **squash and merge**.
- Delete the branch afterwards:

```bash
git switch main
git pull
git branch -D feat/login-screen
```

## Releases

- Version with SemVer: `MAJOR.MINOR.PATCH`.
- Update `versionName` and increase `versionCode` through a PR.
- Tag the merged commit:

```bash
git tag -a v1.1.0 -m "v1.1.0"
git push origin v1.1.0
```

## Urgent fixes

Branch `fix/...` from `main`, follow the same PR steps, then tag a patch release.

## Agent rules

- Ask before pushing, merging, tagging, or deleting branches.
- Never use `git push --force`, `git reset --hard`, or `git clean -fd` without explicit approval.
- Never skip hooks with `--no-verify`.

---

Commit message source: https://www.freecodecamp.org/news/how-to-write-better-git-commit-messages/
