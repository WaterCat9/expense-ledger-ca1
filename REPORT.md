# Expense Ledger

## A Kotlin Command-Line Application Delivered Through a Professional Toolchain

**Student:** Wang Boyi  
**Student ID:** 202583930023  
**Module:** Software Development Tools  
**Assessment:** CA1 - Individual Major Assignment  
**Date:** 29 November 2026

<!-- pagebreak -->

## Abstract

Expense Ledger is a persistent Kotlin command-line application for recording and
analysing personal expenses. The project provides validated expense creation,
monthly and category filtering, chronological listing, deletion, monthly totals
and category ranking. It uses SQLite for durable storage, exact integer-cent
arithmetic for money and a layered architecture that separates command parsing,
business rules, analytics and persistence. The delivery toolchain combines the
Gradle Wrapper, dependency locking, JUnit 5, JaCoCo, Detekt, a quality-gated
GitHub Actions workflow and a runnable release JAR. The completed suite contains
36 passing tests and reaches 93.0% line coverage. The project demonstrates that
a modest application can still provide reproducible builds, meaningful tests,
measurable analysis and an auditable development process.

## Submission Information

| Item | Value |
|---|---|
| GitHub repository | [WaterCat9/expense-ledger-ca1](https://github.com/WaterCat9/expense-ledger-ca1) |
| Final Git tag | `v1.0.2` |
| Release | [v1.0.2 Release](https://github.com/WaterCat9/expense-ledger-ca1/releases/tag/v1.0.2) |
| CI evidence | [CA1 Quality Gate](https://github.com/WaterCat9/expense-ledger-ca1/actions/workflows/ci.yml) |

## 1. Introduction

The assignment required more than a program that accepts commands. It required
evidence that the application was designed, built, tested and analysed through
a professional workflow. The selected domain was an expense tracker with
categories and monthly totals. This domain is small enough to explain in a live
demonstration, but it still creates real requirements for validation, durable
storage, filtering, aggregation and failure handling.

The central design objective was to keep the terminal, business rules and SQL
independent. In tests, this separation permits fast validation of the analytics
and command parser without a database. At runtime, it allows the same service
to operate through a persistent SQLite file. The build adds another layer of
protection by failing when tests, coverage or static analysis do not meet the
configured quality gate.

## 2. Scope and Functional Requirements

The application supports five user operations:

1. Add an expense with amount, category, ISO date and optional note.
2. List expenses in reverse chronological order, optionally filtered by month
   and category.
3. Produce monthly totals and a descending category ranking.
4. Delete an expense by identifier.
5. Display command usage from a help command.

The command surface is:

```text
expense-ledger add --amount AMOUNT --category CATEGORY --date YYYY-MM-DD [--note TEXT]
expense-ledger list [--month YYYY-MM] [--category CATEGORY]
expense-ledger report [--month YYYY-MM]
expense-ledger delete --id ID
expense-ledger --help
```

Validation rejects negative or zero amounts, more than two decimal places,
unknown categories, malformed dates and months, future expense dates, empty
required options, duplicate options, non-positive identifiers and notes longer
than 200 characters. Expected failures are reported without a stack trace and
use stable exit codes:

| Code | Meaning |
|---:|---|
| 0 | Successful operation |
| 2 | Invalid command or user input |
| 3 | Expense not found |
| 4 | Database failure |

## 3. Architecture

The application follows a small layered design:

```text
CliApplication and ConsoleRenderer
                 |
                 v
ExpenseService and ExpenseAnalytics
                 |
                 v
ExpenseRepository interface
                 |
                 v
JdbcExpenseRepository / AppDatabase / SQLite
```

`CliParser` converts raw arguments into a sealed command type. `CliApplication`
maps commands to use cases and exit codes. `ExpenseService` enforces domain
validation and coordinates persistence. `ExpenseAnalytics` is a pure aggregation
component. `JdbcExpenseRepository` owns SQL, while `AppDatabase` owns schema
creation and migrations.

This structure has two practical benefits. First, domain and analytics tests do
not require command execution. Second, storage can be replaced without changing
the report rules or presentation.

## 4. Implementation Decisions

### 4.1 Exact money representation

Input such as `12.50` is parsed with `BigDecimal`, converted to 1,250 integer
cents and stored as `amount_cents`. Aggregation uses `Long` arithmetic and
formatting occurs only at the presentation boundary. This avoids the rounding
errors that can occur when decimal monetary values are represented by binary
floating-point numbers.

### 4.2 Two purposeful data structures

The analytics layer uses `TreeMap<YearMonth, Map<Category, Money>>` to group
expenses. Its natural key ordering produces chronological monthly reports
without a separate month sort. Within each month, category totals are inserted
into a `PriorityQueue<CategoryTotal>`. The comparator orders by descending
amount and then by category name, producing a deterministic ranking even when
two categories have equal totals.

These structures perform user-visible work. Unit tests verify month order,
category order, tie-breaking and repeated-category aggregation.

### 4.3 SQLite persistence

SQLite was selected because it provides transactions, indexes and schema
versioning without requiring a database server. The schema uses an integer
primary key, a positive amount constraint, an indexed date/category pair and a
`PRAGMA user_version` migration. Every user-controlled value is supplied to a
prepared statement rather than concatenated into SQL.

### 4.4 Testable command parser

The command set is intentionally narrow, so a purpose-built parser keeps the
runtime small and makes syntax rules explicit. Parsing tests cover required
options, optional values, unknown commands, unknown options, duplicate options,
blank values and missing values. The parser creates a typed command rather than
passing a string map into business logic.

## 5. Toolchain

| Concern | Selected tool | Reason |
|---|---|---|
| Language | Kotlin 2.0.21 | Concise domain model and JVM interoperability |
| Runtime | JDK 21 | Current LTS runtime used by the build |
| Build | Gradle 8.10.2 Wrapper | Reproducible build without global Gradle |
| Dependencies | Gradle dependency locking | Stable resolved dependency set |
| Persistence | SQLite JDBC 3.47.2.0 | Durable, serverless storage |
| Testing | JUnit 5.11.4 and Kotlin Test | Unit and CLI integration tests |
| Coverage | JaCoCo 0.8.12 | HTML/XML reports and minimum threshold |
| Analysis | Detekt 1.23.8 | Static analysis integrated into the build |
| Packaging | Shadow 8.3.5 | Self-contained executable JAR |
| CI | GitHub Actions | Every push and pull request runs the same gate |

The `application` plugin supplies standard launch scripts, while Shadow creates
the release artifact. Tests run with `useJUnitPlatform()`. The `check` task
depends on Detekt and JaCoCo verification, and `build` depends on those checks
and fat-JAR assembly. This means a successful build is evidence, rather than a
compile-only event.

## 6. Development Process

The repository uses a short-lived feature-branch model. Each unit is built from
`main`, merged with a visible merge commit and retained for review. The branch
names and scopes are recorded in `docs/BRANCHING.md`.

| Feature branch | Delivered increment |
|---|---|
| `feature/01-domain-persistence` | Money, categories, domain model, schema and repository |
| `feature/02-add-and-list` | Parser, service, add/list/delete workflow and tests |
| `feature/03-monthly-analytics` | TreeMap aggregation and PriorityQueue ranking |
| `feature/04-quality-docs-release` | Quality gate, CI, documentation and release |

Commits are buildable increments rather than a single final upload. The
repository also includes a pull request template so review evidence records
test commands, analysis results and design impact.

## 7. Results

### 7.1 Clean-clone verification

After the four feature merges, the repository was cloned into a new directory
and built with `.\gradlew.bat clean build --no-daemon --rerun-tasks`. All tasks
ran from source rather than the build cache, and the build completed
successfully. The same verifier task passes in the current Chinese path using
the documented Windows classpath workaround.

### 7.2 Automated tests

The final quality run produced:

| Metric | Result |
|---|---:|
| Test suites | 7 |
| Tests | 36 |
| Failures | 0 |
| Errors | 0 |
| Skipped | 0 |

Tests cover the monetary value object, category parsing, SQLite repository,
service validation, analytics, command parser and complete CLI workflow across
separate application invocations.

### 7.3 Coverage and static analysis

| JaCoCo counter | Coverage |
|---|---:|
| Instructions | 88.6% |
| Branches | 75.3% |
| Lines | 93.0% |
| Methods | 93.4% |
| Classes | 93.1% |

Detekt completes with zero findings. No baseline or `@Suppress` annotation is
used. The only configuration changes are a 120-character line limit, adjusted
long-parameter thresholds for explicit data classes and disabled magic-number
reporting for readable cents, exit codes and test fixtures.

### 7.4 Packaged release

The fat JAR is 16,156,554 bytes and includes the SQLite runtime dependency. A
second forced Shadow rebuild produced the same SHA-256 value.

```text
SHA-256: C7D57105CBBC9222AB739AD53B178060C9DB8717E6839BC9FDB5AD42205FC546
```

The application produces the following verified result:

```text
ID    Date       Category       Amount       Note
3     2026-11-20 Food           CNY 45.00    Groceries
2     2026-11-19 Transport      CNY 4.00     Metro
1     2026-11-19 Food           CNY 28.50    Lunch
2026-11 total: CNY 77.50 (3 entries)
  Food              CNY 73.50
  Transport          CNY 4.00
```

## 8. Reflection

The most important change was to treat validation and evidence as build
artifacts. Earlier experiments used testing and analysis as separate actions;
this project makes them prerequisites for packaging. A developer can no longer
produce a green build while ignoring failed tests, insufficient coverage or
analysis findings.

Integer-cent storage also changed the implementation at several layers. The
database field, parser, aggregation and formatter all agree on one representation
of money. That consistency is more reliable than converting decimal values in
multiple places. Finally, the TreeMap and PriorityQueue implementation connected
data-structure theory to an output the user can inspect immediately: month order
and category rank.

## 9. Limitations and Future Work

The current application is single-user and uses a local SQLite file. It does
not support concurrent edits, custom categories, budgets or imports. A future
version could add bounded monthly budgets, a backup/restore command and optional
JSON export. Those changes would require new use-case tests and a schema
migration rather than edits to the renderer alone.

The Windows non-ASCII path workaround is isolated to test execution. It exists
because Gradle 8.10 passes worker classpaths through a JDK argument file whose
native Windows encoding cannot represent the current Chinese project path. An
ASCII path uses the standard classpath directly.

## 10. Development Assistance Disclosure

AI-assisted development was used for architecture discussion, implementation
drafting, test design, documentation review and build troubleshooting. The
project owner is responsible for reviewing, understanding, demonstrating and
explaining all submitted code and decisions. This disclosure is included to
meet the course requirement that generated code not be presented as wholly
unassisted work.

## 11. References

Kotlin documentation: language, collections and JVM interoperability. Gradle
documentation: Wrapper, dependency locking and task dependencies. SQLite
documentation: schema, prepared statements and `PRAGMA user_version`. JUnit 5
user guide: test lifecycle and assertions. JaCoCo documentation: coverage
counters and verification rules. Detekt documentation: Gradle integration and
rule configuration.

## Appendix A. Verification Commands

```powershell
.\gradlew.bat clean build
.\scripts\demo.ps1
python .\scripts\render_report.py
```

The verified artifacts are:

| Artifact | Location |
|---|---|
| Tests | `build/reports/tests/test/index.html` |
| Coverage | `build/reports/jacoco/test/html/index.html` |
| Static analysis | `build/reports/detekt/detekt.html` |
| Executable JAR | `build/libs/expense-ledger-1.0.2-all.jar` |
| Report source | `REPORT.md` |
| Report PDF | `output/pdf/WangBoyi202583930023.pdf` |
