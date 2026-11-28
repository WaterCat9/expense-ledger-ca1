package com.expenseledger.cli

import com.expenseledger.domain.InputException
import com.expenseledger.persistence.AppDatabase
import com.expenseledger.persistence.JdbcExpenseRepository
import com.expenseledger.service.ExpenseNotFoundException
import com.expenseledger.service.ExpenseService
import java.io.PrintWriter
import java.nio.file.Path
import java.time.Clock
import java.sql.SQLException

class CliApplication(
    private val databasePath: Path,
    private val output: PrintWriter = PrintWriter(System.out, true),
    private val error: PrintWriter = PrintWriter(System.err, true),
    private val clock: Clock = Clock.systemDefaultZone(),
) {
    fun run(arguments: List<String>): Int {
        val command = try {
            CliParser.parse(arguments)
        } catch (exception: CliParseException) {
            return fail(exception.message.orEmpty(), EXIT_USAGE)
        }

        if (command == CliCommand.Help) {
            ConsoleRenderer(output).renderHelp()
            return EXIT_SUCCESS
        }

        return try {
            AppDatabase.open(databasePath).use { database ->
                val service = ExpenseService(JdbcExpenseRepository(database), clock)
                execute(command, service, ConsoleRenderer(output))
            }
            EXIT_SUCCESS
        } catch (exception: InputException) {
            fail(exception.message.orEmpty(), EXIT_USAGE)
        } catch (exception: ExpenseNotFoundException) {
            fail(exception.message.orEmpty(), EXIT_NOT_FOUND)
        } catch (exception: SQLException) {
            fail("Database error: ${exception.message}", EXIT_DATABASE)
        }
    }

    private fun execute(command: CliCommand, service: ExpenseService, renderer: ConsoleRenderer) {
        when (command) {
            CliCommand.Help -> renderer.renderHelp()
            is CliCommand.Add -> renderer.renderAdded(
                service.add(command.amount, command.category, command.date, command.note),
            )
            is CliCommand.ListExpenses -> renderer.renderExpenses(
                service.list(command.month, command.category),
            )
            is CliCommand.Delete -> renderer.renderDeleted(service.delete(command.id))
        }
    }

    private fun fail(message: String, exitCode: Int): Int {
        error.println("Error: $message")
        return exitCode
    }

    private companion object {
        const val EXIT_SUCCESS = 0
        const val EXIT_USAGE = 2
        const val EXIT_NOT_FOUND = 3
        const val EXIT_DATABASE = 4
    }
}
