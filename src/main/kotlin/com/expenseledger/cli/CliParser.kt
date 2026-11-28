package com.expenseledger.cli

object CliParser {
    fun parse(arguments: List<String>): CliCommand {
        if (arguments.isEmpty() || arguments == listOf("--help")) {
            return CliCommand.Help
        }

        val commandName = arguments.first().lowercase()
        if (commandName == "help") {
            requireNoOptions(arguments, commandName)
            return CliCommand.Help
        }

        val options = parseOptions(arguments.drop(1))
        return when (commandName) {
            "add" -> parseAdd(options)
            "list" -> parseList(options)
            "delete" -> parseDelete(options)
            else -> throw CliParseException(
                "Unknown command '$commandName'. Run with --help to see available commands.",
            )
        }
    }

    private fun parseAdd(options: Map<String, String>): CliCommand.Add {
        rejectUnknown(options, setOf("amount", "category", "date", "note"))
        return CliCommand.Add(
            amount = required(options, "amount"),
            category = required(options, "category"),
            date = required(options, "date"),
            note = options["note"].orEmpty(),
        )
    }

    private fun parseList(options: Map<String, String>): CliCommand.ListExpenses {
        rejectUnknown(options, setOf("month", "category"))
        return CliCommand.ListExpenses(
            month = options["month"]?.nonBlank("month"),
            category = options["category"]?.nonBlank("category"),
        )
    }

    private fun parseDelete(options: Map<String, String>): CliCommand.Delete {
        rejectUnknown(options, setOf("id"))
        return CliCommand.Delete(id = required(options, "id"))
    }

    private fun parseOptions(arguments: List<String>): Map<String, String> {
        val options = linkedMapOf<String, String>()
        var index = 0
        while (index < arguments.size) {
            val argument = arguments[index]
            if (!argument.startsWith("--") || argument.length == 2) {
                throw CliParseException("Expected an option such as --amount, but found '$argument'")
            }

            val name = argument.removePrefix("--")
            if (index + 1 >= arguments.size) {
                throw CliParseException("Option --$name requires a value")
            }
            val value = arguments[index + 1]
            if (options.putIfAbsent(name, value) != null) {
                throw CliParseException("Option --$name was supplied more than once")
            }
            index += 2
        }
        return options
    }

    private fun rejectUnknown(options: Map<String, String>, allowed: Set<String>) {
        val unknown = options.keys - allowed
        if (unknown.isNotEmpty()) {
            throw CliParseException("Unknown option --${unknown.first()}")
        }
    }

    private fun required(options: Map<String, String>, name: String): String =
        options[name]?.nonBlank(name) ?: throw CliParseException("Missing required option --$name")

    private fun String.nonBlank(name: String): String {
        val normalized = trim()
        if (normalized.isEmpty()) {
            throw CliParseException("Option --$name cannot be empty")
        }
        return normalized
    }

    private fun requireNoOptions(arguments: List<String>, commandName: String) {
        if (arguments.size > 1) {
            throw CliParseException("Command '$commandName' does not accept options")
        }
    }
}
