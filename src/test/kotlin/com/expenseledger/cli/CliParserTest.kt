package com.expenseledger.cli

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class CliParserTest {
    @Test
    fun `empty arguments display help`() {
        assertEquals(CliCommand.Help, CliParser.parse(emptyList()))
        assertEquals(CliCommand.Help, CliParser.parse(listOf("--help")))
    }

    @Test
    fun `parses add options`() {
        val command = CliParser.parse(
            listOf(
                "add",
                "--amount",
                "12.50",
                "--category",
                "Food",
                "--date",
                "2026-11-20",
                "--note",
                "Lunch",
            ),
        )

        assertEquals(
            CliCommand.Add("12.50", "Food", "2026-11-20", "Lunch"),
            command,
        )
    }

    @Test
    fun `add note is optional`() {
        val command = CliParser.parse(
            listOf("add", "--amount", "1", "--category", "Food", "--date", "2026-11-20"),
        )

        assertEquals("", (command as CliCommand.Add).note)
    }

    @Test
    fun `parses list filters`() {
        val command = CliParser.parse(
            listOf("list", "--month", "2026-11", "--category", "transport"),
        )

        assertEquals(CliCommand.ListExpenses("2026-11", "transport"), command)
    }

    @Test
    fun `parses delete command`() {
        assertEquals(CliCommand.Delete("7"), CliParser.parse(listOf("delete", "--id", "7")))
    }

    @Test
    fun `parses optional report month`() {
        assertEquals(CliCommand.Report(null), CliParser.parse(listOf("report")))
        assertEquals(
            CliCommand.Report("2026-11"),
            CliParser.parse(listOf("report", "--month", "2026-11")),
        )
    }

    @Test
    fun `rejects unknown commands and options`() {
        assertFailsWith<CliParseException> { CliParser.parse(listOf("remove")) }
        assertFailsWith<CliParseException> {
            CliParser.parse(listOf("list", "--bogus", "value"))
        }
    }

    @Test
    fun `rejects missing values duplicate options and blank values`() {
        assertFailsWith<CliParseException> { CliParser.parse(listOf("delete", "--id")) }
        assertFailsWith<CliParseException> {
            CliParser.parse(listOf("list", "--month", "2026-11", "--month", "2026-12"))
        }
        assertFailsWith<CliParseException> {
            CliParser.parse(listOf("list", "--category", " "))
        }
    }

    @Test
    fun `requires all add options`() {
        assertFailsWith<CliParseException> {
            CliParser.parse(listOf("add", "--amount", "1", "--category", "Food"))
        }
    }
}
