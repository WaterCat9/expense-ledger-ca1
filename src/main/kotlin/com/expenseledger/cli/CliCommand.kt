package com.expenseledger.cli

sealed interface CliCommand {
    data object Help : CliCommand

    data class Add(
        val amount: String,
        val category: String,
        val date: String,
        val note: String,
    ) : CliCommand

    data class ListExpenses(
        val month: String?,
        val category: String?,
    ) : CliCommand

    data class Report(val month: String?) : CliCommand

    data class Delete(val id: String) : CliCommand
}

class CliParseException(message: String) : IllegalArgumentException(message)
