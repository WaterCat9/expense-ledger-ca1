package com.expenseledger.cli

import com.expenseledger.analytics.MonthlyReport
import com.expenseledger.domain.Expense
import java.io.PrintWriter

class ConsoleRenderer(private val output: PrintWriter) {
    fun renderExpenses(expenses: List<Expense>) {
        if (expenses.isEmpty()) {
            output.println("No expenses found.")
            return
        }

        output.printf("%-5s %-10s %-14s %-12s %s%n", "ID", "Date", "Category", "Amount", "Note")
        expenses.forEach { expense ->
            output.printf(
                "%-5d %-10s %-14s %-12s %s%n",
                expense.id,
                expense.date,
                expense.category.displayName,
                expense.amount.format(),
                singleLine(expense.note),
            )
        }
    }

    fun renderAdded(expense: Expense) {
        output.println(
            "Added expense #${expense.id}: ${expense.amount.format()} " +
                "${expense.category.displayName} on ${expense.date}",
        )
    }

    fun renderDeleted(expense: Expense) {
        output.println("Deleted expense #${expense.id}: ${expense.amount.format()}")
    }

    fun renderReports(reports: List<MonthlyReport>) {
        if (reports.isEmpty()) {
            output.println("No expenses found.")
            return
        }

        reports.forEachIndexed { index, report ->
            if (index > 0) {
                output.println()
            }
            output.println(
                "${report.month} total: ${report.total.format()} " +
                    "(${report.entryCount} ${if (report.entryCount == 1) "entry" else "entries"})",
            )
            report.categories.forEach { category ->
                output.printf("  %-14s %12s%n", category.category.displayName, category.amount.format())
            }
        }
    }

    fun renderHelp() {
        output.print(
            """
            Expense Ledger - a persistent command-line expense tracker

            Usage:
              expense-ledger add --amount AMOUNT --category CATEGORY --date YYYY-MM-DD [--note TEXT]
              expense-ledger list [--month YYYY-MM] [--category CATEGORY]
              expense-ledger report [--month YYYY-MM]
              expense-ledger delete --id ID
              expense-ledger --help

            Categories:
              Food, Transport, Housing, Utilities, Health, Entertainment, Education, Other
            """.trimIndent(),
        )
        output.println()
    }

    private fun singleLine(text: String): String =
        text.replace('\r', ' ').replace('\n', ' ').trim()
}
