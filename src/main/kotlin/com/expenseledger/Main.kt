package com.expenseledger

import com.expenseledger.cli.CliApplication
import java.nio.file.Path
import kotlin.system.exitProcess

fun main(arguments: Array<String>) {
    val databasePath = System.getenv("EXPENSE_DB")
        ?.takeIf { it.isNotBlank() }
        ?.let(Path::of)
        ?: Path.of("data", "expenses.db")

    val exitCode = CliApplication(databasePath).run(arguments.toList())
    if (exitCode != 0) {
        exitProcess(exitCode)
    }
}
