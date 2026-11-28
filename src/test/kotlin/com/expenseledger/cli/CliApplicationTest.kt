package com.expenseledger.cli

import org.junit.jupiter.api.io.TempDir
import java.io.ByteArrayOutputStream
import java.io.PrintWriter
import java.nio.file.Path
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CliApplicationTest {
    @TempDir
    lateinit var tempDirectory: Path

    private val clock = Clock.fixed(Instant.parse("2026-11-20T08:00:00Z"), ZoneOffset.UTC)

    @Test
    fun `help works without opening a database`() {
        val result = invoke(listOf("--help"))

        assertEquals(0, result.exitCode)
        assertTrue(result.output.contains("Usage:"))
    }

    @Test
    fun `adds lists and deletes a record across separate invocations`() {
        val add = invoke(
            listOf(
                "add",
                "--amount",
                "12.50",
                "--category",
                "Food",
                "--date",
                "2026-11-19",
                "--note",
                "Lunch",
            ),
        )
        val list = invoke(listOf("list", "--month", "2026-11"))
        val report = invoke(listOf("report", "--month", "2026-11"))
        val delete = invoke(listOf("delete", "--id", "1"))
        val emptyList = invoke(listOf("list"))

        assertEquals(0, add.exitCode)
        assertTrue(add.output.contains("Added expense #1"))
        assertTrue(list.output.contains("Lunch"))
        assertTrue(report.output.contains("2026-11 total: CNY 12.50 (1 entry)"))
        assertTrue(report.output.contains("Food"))
        assertTrue(delete.output.contains("Deleted expense #1"))
        assertTrue(emptyList.output.contains("No expenses found."))
    }

    @Test
    fun `returns usage error for invalid input`() {
        val result = invoke(
            listOf("add", "--amount", "-2", "--category", "Food", "--date", "2026-11-19"),
        )

        assertEquals(2, result.exitCode)
        assertTrue(result.error.contains("Amount must be positive"))
    }

    @Test
    fun `returns not found for a missing expense`() {
        val result = invoke(listOf("delete", "--id", "42"))

        assertEquals(3, result.exitCode)
        assertTrue(result.error.contains("not found"))
    }

    private fun invoke(arguments: List<String>): Result {
        val outputBuffer = ByteArrayOutputStream()
        val errorBuffer = ByteArrayOutputStream()
        val exitCode = CliApplication(
            databasePath = tempDirectory.resolve("expenses.db"),
            output = PrintWriter(outputBuffer, true),
            error = PrintWriter(errorBuffer, true),
            clock = clock,
        ).run(arguments)
        return Result(exitCode, outputBuffer.toString(), errorBuffer.toString())
    }

    private data class Result(val exitCode: Int, val output: String, val error: String)
}
