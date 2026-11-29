# Branching Model

## Repository rule

`main` is the integration branch and must remain buildable. Work is completed
on short-lived feature branches and integrated through pull requests. Pull
request review must confirm the change, tests, static analysis and documentation
before merge. Merge commits are retained so that individual development steps
remain visible in history.

## Branch naming

- `feature/<number>-<short-name>` for product changes
- `fix/<issue>-<short-name>` for corrections
- `docs/<short-name>` for documentation-only changes

## Required workflow

1. Create or select a project-board task with an owner.
2. Create the feature branch from the current `main`.
3. Commit buildable increments with messages that state the reason for change.
4. Run `./gradlew clean build` locally.
5. Open a pull request into `main` and complete the repository template.
6. Review test evidence, analysis output and design impact.
7. Merge with a merge commit; do not squash the complete feature into one
   opaque final commit.
8. Delete the merged feature branch and update the project record.

## CA1 feature units

| Branch | Scope | Main evidence |
|---|---|---|
| `feature/01-domain-persistence` | Domain values, SQLite schema and repository | Money tests, repository tests |
| `feature/02-add-and-list` | CLI parser, add/list/delete commands and validation | Parser, service and integration tests |
| `feature/03-monthly-analytics` | Monthly totals and category ranking | Analytics tests, end-to-end report test |
| `feature/04-quality-docs-release` | Quality gate, CI, documentation and release | Full build, reports, tag |
| `fix/reproducible-release-1.0.1` | Deterministic archives and corrected release evidence | Repeated JAR hash check, v1.0.1 release |
| `docs/submission-final` | Submission-ready report and direct hand-in package | Named PDF, repository and release links |

## Pull request checklist

- The change has one clear purpose.
- Validation and failure behavior are documented.
- Tests cover the new branch and boundary conditions.
- `./gradlew build` passes without a baseline or suppression.
- Coverage, analysis and user documentation are updated when behavior changes.
- No database file, build output, credential or generated binary is committed.

## History standard

A reviewer should be able to follow the work from foundation, through command
behavior and analytics, to quality automation and release. Commit messages use:

```text
build: ...
feat: ...
fix: ...
test: ...
docs: ...
ci: ...
```
