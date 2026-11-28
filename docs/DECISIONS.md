# Toolchain Decisions

## ADR-001: Kotlin with Gradle Wrapper

**Decision.** Use Kotlin on JDK 21 with Gradle and the committed Wrapper.

**Reason.** Kotlin supports a concise domain model while remaining fully
interoperable with the JVM. The Wrapper removes dependency on a globally
installed Gradle and gives a reviewer the exact build runtime.

**Consequence.** A clean clone can run `./gradlew build` without installing
Gradle separately.

## ADR-002: SQLite behind a repository interface

**Decision.** Store expenses in SQLite and expose persistence through
`ExpenseRepository`.

**Reason.** The application needs durable data, filtering and schema
maintenance without requiring a database service. The interface keeps business
logic independent of SQL and permits fast in-memory tests.

**Consequence.** The release remains a single JAR and database file, which is
appropriate for a command-line tool.

## ADR-003: Money stored as integer cents

**Decision.** Parse input into `Long` cents and store `amount_cents` in SQLite.

**Reason.** Binary floating-point values cannot represent every decimal amount
exactly. Integer arithmetic makes totals deterministic and prevents rounding
drift.

**Consequence.** Parsing enforces at most two decimal places and formatting is
performed only at the boundary.

## ADR-004: Small purpose-built CLI parser

**Decision.** Implement a focused parser rather than introducing a full CLI
framework.

**Reason.** The application has one command level and a small option set.
Explicit parsing keeps startup and dependencies small, while the parser can be
tested directly for duplicates, missing values, blanks and unknown options.

**Consequence.** New option syntax requires a deliberate parser change and test.

## ADR-005: TreeMap and PriorityQueue for analytics

**Decision.** Aggregate with a `TreeMap` and rank categories with a
`PriorityQueue`.

**Reason.** Chronological month output and deterministic category ranking are
domain requirements. The data structures perform that work directly and
connect course theory to a visible command.

**Consequence.** Category ranking is `O(n log n)` and month iteration is already
ordered.

## ADR-006: Quality gate in the build

**Decision.** Make tests, 80% line coverage and Detekt part of `./gradlew build`.

**Reason.** A report that can be skipped is easy to leave out of sync. The build
must fail before packaging when tests, coverage or static analysis fail.

**Consequence.** Local build time is slightly higher, but a green build is
meaningful evidence.

## ADR-007: No static-analysis suppressions

**Decision.** Resolve Detekt findings in code rather than maintaining a
baseline.

**Reason.** A baseline can hide new defects. Current code passes the configured
quality gate without `@Suppress` or a baseline file.

**Consequence.** Any future suppression must be documented with the affected
rule and a technical justification.
