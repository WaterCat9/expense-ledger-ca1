$ErrorActionPreference = "Stop"

$projectRoot = Split-Path -Parent $PSScriptRoot
$databasePath = Join-Path $projectRoot "demo-expenses.db"
$jarPath = Join-Path $projectRoot "build\libs\expense-ledger-1.0.2-all.jar"

if (Test-Path -LiteralPath $databasePath) {
    Remove-Item -LiteralPath $databasePath -Force
}

$env:EXPENSE_DB = $databasePath

Push-Location $projectRoot
try {
    & ".\gradlew.bat" clean build
    if ($LASTEXITCODE -ne 0) {
        throw "Gradle build failed"
    }

    & java -jar $jarPath add --amount 28.50 --category Food --date 2026-11-19 --note "Lunch"
    & java -jar $jarPath add --amount 4.00 --category Transport --date 2026-11-19 --note "Metro"
    & java -jar $jarPath add --amount 45.00 --category Food --date 2026-11-20 --note "Groceries"
    & java -jar $jarPath list --month 2026-11
    & java -jar $jarPath report --month 2026-11
} finally {
    Pop-Location
}
