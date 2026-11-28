# Ten-Minute Demonstration

## Preparation

Use a clean terminal in the repository root and a temporary database:

```powershell
$env:EXPENSE_DB = "$PWD\demo-expenses.db"
Remove-Item -LiteralPath $env:EXPENSE_DB -ErrorAction SilentlyContinue
```

Do not run the clean-up command against a real data file.

## 0:00-1:30: Problem and architecture

Explain the three layers:

1. CLI parser and renderer
2. validation and analytics service
3. repository backed by SQLite

State that money is stored as integer cents and that `TreeMap` and
`PriorityQueue` are used by the report feature.

## 1:30-3:30: Clean build and tests

```powershell
.\gradlew.bat clean build
```

Point out:

- tests execute;
- coverage meets the enforced 80% line threshold;
- Detekt reports no findings;
- the fat JAR is produced.

Open:

- `build/reports/tests/test/index.html`
- `build/reports/jacoco/test/html/index.html`
- `build/reports/detekt/detekt.html`

## 3:30-6:00: Live application workflow

```powershell
java -jar .\build\libs\expense-ledger-1.0.1-all.jar add --amount 28.50 --category Food --date 2026-11-19 --note "Lunch"
java -jar .\build\libs\expense-ledger-1.0.1-all.jar add --amount 4.00 --category Transport --date 2026-11-19 --note "Metro"
java -jar .\build\libs\expense-ledger-1.0.1-all.jar add --amount 45.00 --category Food --date 2026-11-20 --note "Groceries"
java -jar .\build\libs\expense-ledger-1.0.1-all.jar list --month 2026-11
java -jar .\build\libs\expense-ledger-1.0.1-all.jar report --month 2026-11
```

Explain:

- records persist across separate JVM invocations;
- filtering uses SQL and prepared statements;
- Food is ranked first in the category report.

## 6:00-7:30: Validation and failure behavior

```powershell
java -jar .\build\libs\expense-ledger-1.0.1-all.jar add --amount -3 --category Food --date 2026-11-19
java -jar .\build\libs\expense-ledger-1.0.1-all.jar add --amount 3.001 --category Food --date 2026-11-19
java -jar .\build\libs\expense-ledger-1.0.1-all.jar add --amount 3 --category Unknown --date 2026-11-19
java -jar .\build\libs\expense-ledger-1.0.1-all.jar delete --id 999
```

Show that errors are deliberate, concise and use stable exit codes rather than
printing a stack trace.

## 7:30-9:00: Git and quality evidence

```powershell
git log --graph --oneline --decorate
git status
```

Show the four feature merges, protected `main` configuration on GitHub, pull
request review, and the latest green Actions run. Explain the contribution of
tests, coverage and Detekt before the artifact is packaged.

## 9:00-10:00: Questions

Be prepared to explain:

- why SQLite was chosen over a database server;
- why integer cents avoid a real defect;
- why each non-trivial data structure is used;
- what happens on corrupted input or an unavailable database;
- which design decision would change if this became a multi-user service.
