# Expense Ledger

[![CA1 Quality Gate](https://github.com/WaterCat9/expense-ledger-ca1/actions/workflows/ci.yml/badge.svg)](https://github.com/WaterCat9/expense-ledger-ca1/actions/workflows/ci.yml)

Expense Ledger is a persistent Kotlin command-line expense tracker. It records
dated expenses, filters them by month and category, calculates monthly totals,
ranks spending by category, and deletes records by identifier.

The project is intentionally small enough to demonstrate clearly, while its
build, persistence, tests, analysis and release process are structured as a
professional toolchain.

## Features

- Add expenses with exact two-decimal monetary amounts.
- Validate dates, categories, identifiers and note length.
- Store data in SQLite through a repository abstraction.
- List expenses in reverse chronological order with optional filters.
- Report monthly totals and category rankings.
- Return stable exit codes for usage, missing-record and database errors.
- Run unit and command-line integration tests as part of the Gradle build.
- Enforce at least 80% line coverage and zero Detekt findings.
- Produce a runnable fat JAR for release.

## Requirements

- JDK 21
- No global Gradle installation is required; the Gradle Wrapper is committed.
- Windows, macOS or Linux

## Build and test

```text
./gradlew clean build
```

On Windows PowerShell:

```powershell
.\gradlew.bat clean build
```

The quality gate runs:

- Kotlin compilation
- JUnit 5 tests
- JaCoCo coverage verification
- Detekt static analysis
- executable fat-JAR assembly

Reports are generated under:

- `build/reports/tests/test/index.html`
- `build/reports/jacoco/test/html/index.html`
- `build/reports/detekt/detekt.html`

The release artifact is `build/libs/expense-ledger-1.0.1-all.jar`.

## Run

The default database is `data/expenses.db`. Override it with the `EXPENSE_DB`
environment variable.

```text
java -jar build/libs/expense-ledger-1.0.1-all.jar --help
```

Example session:

```text
java -jar build/libs/expense-ledger-1.0.1-all.jar add --amount 28.50 --category Food --date 2026-11-19 --note "Lunch with project group"
java -jar build/libs/expense-ledger-1.0.1-all.jar add --amount 4.00 --category Transport --date 2026-11-19 --note "Metro"
java -jar build/libs/expense-ledger-1.0.1-all.jar list --month 2026-11
java -jar build/libs/expense-ledger-1.0.1-all.jar report --month 2026-11
java -jar build/libs/expense-ledger-1.0.1-all.jar delete --id 2
```

On PowerShell, quote a note that contains spaces:

```powershell
java -jar .\build\libs\expense-ledger-1.0.1-all.jar add --amount 28.50 --category Food --date 2026-11-19 --note "Lunch with project group"
```

Categories are `Food`, `Transport`, `Housing`, `Utilities`, `Health`,
`Entertainment`, `Education` and `Other`. Category names are accepted without
case sensitivity.

## Commands

```text
expense-ledger add --amount AMOUNT --category CATEGORY --date YYYY-MM-DD [--note TEXT]
expense-ledger list [--month YYYY-MM] [--category CATEGORY]
expense-ledger report [--month YYYY-MM]
expense-ledger delete --id ID
expense-ledger --help
```

Exit codes:

- `0`: success
- `2`: invalid command or invalid user input
- `3`: requested expense does not exist
- `4`: database operation failed

## Architecture

The code is split so that domain rules do not depend on SQLite or the terminal:

```text
CLI parsing and rendering
          |
          v
ExpenseService and ExpenseAnalytics
          |
          v
ExpenseRepository interface
          |
          v
JdbcExpenseRepository -> AppDatabase -> SQLite
```

`ExpenseService` validates semantic input and coordinates use cases.
`ExpenseAnalytics` contains pure aggregation logic. `JdbcExpenseRepository`
implements SQL persistence, which makes the service independently testable.

### Money representation

Amounts are parsed from decimal text into integer cents. They are stored as
`amount_cents` in SQLite and formatted back to two decimal places only when
rendered. This avoids floating-point rounding errors in financial totals.

### Purposeful data structures

The analytics layer uses two non-trivial structures for real behavior:

1. `TreeMap<YearMonth, Map<Category, Money>>` groups expenses and returns
   monthly reports in chronological order without a second sorting pass.
2. `PriorityQueue<CategoryTotal>` ranks category totals by descending amount,
   with category name as a deterministic tie-breaker.

These structures affect command output and are directly covered by unit tests.

### Persistence

SQLite provides transactional storage with no external database server. The
schema is versioned through `PRAGMA user_version`, creates an index for date and
category filtering, and uses prepared statements for all user-controlled data.

## Development process

The repository uses a documented feature-branch model. See
[docs/BRANCHING.md](docs/BRANCHING.md). Four completed feature branches cover:

1. Domain and persistence foundation
2. Add, list and delete command workflow
3. Monthly aggregation and category ranking
4. Quality gate, continuous integration and release documentation

Toolchain decisions and their reasons are recorded in
[docs/DECISIONS.md](docs/DECISIONS.md). The ten-minute presentation sequence is
in [docs/DEMO.md](docs/DEMO.md).

## Static analysis and suppressions

Detekt runs with the default rule set plus a small project configuration:

- maximum line length is 120 characters;
- long-parameter thresholds are adjusted for explicit data classes;
- the magic-number rule is disabled because integer cents, HTTP-like exit
  codes and test fixtures are more readable as named values.

No `@Suppress` annotation or Detekt baseline is used. All current findings have
been resolved, rather than hidden.

## Continuous integration

GitHub Actions runs `./gradlew clean build --no-daemon` for every push to
`main` and every pull request targeting `main`. The workflow uploads test,
coverage, analysis and release artifacts and fails when any quality gate fails.

## Dependency reproducibility

The Gradle Wrapper is committed. Kotlin, plugin, library and test dependency
versions are pinned, and resolved dependencies are locked in `gradle.lockfile`.
Archive tasks use reproducible ordering and omit source timestamps, so rebuilding
the same commit produces the same JAR bytes.

## Windows path note

Gradle 8.10 on Windows has a JDK argument-file limitation when the project or
Gradle home contains non-ASCII characters. The test task detects a non-ASCII
project path and places only test class JARs in the system temporary directory.
The application, compiler and normal build outputs remain in the repository.
See [docs/WINDOWS_PATH.md](docs/WINDOWS_PATH.md).

## Development assistance disclosure

AI-assisted development was used during this project for architecture
discussion, implementation drafting, test design, documentation review and
build troubleshooting. The project owner remains responsible for understanding,
reviewing, demonstrating and submitting the work. This disclosure follows the
course requirement that generated code must not be presented as wholly
unassisted work.

## Academic references

- Kotlin documentation: language syntax, collections and JVM interoperability
- Gradle documentation: wrapper, Kotlin DSL, dependency locking and tasks
- SQLite documentation: schema, prepared statements and `user_version`
- JUnit 5, JaCoCo and Detekt official documentation
