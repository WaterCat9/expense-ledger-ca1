package com.expenseledger.cli

object CliParser {
    fun parse(arguments: List<String>): CliCommand {
        val commandName = arguments.firstOrNull()?.lowercase()
        return when {
            commandName == null || arguments == listOf("--help") -> CliCommand.Help
            commandName == "help" -> {
                requireNoOptions(arguments, commandName)
                CliCommand.Help
            }
            else -> {
                val options = OptionParser.parse(arguments.drop(1))
                when (commandName) {
                    "add" -> parseAdd(options)
                    "list" -> parseList(options)
                    "report" -> parseReport(options)
                    "delete" -> parseDelete(options)
                    else -> throw CliParseException(
                        "Unknown command '$commandName'. Run with --help to see available commands.",
                    )
                }
            }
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

    private fun parseReport(options: Map<String, String>): CliCommand.Report {
        rejectUnknown(options, setOf("month"))
        return CliCommand.Report(month = options["month"]?.nonBlank("month"))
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

private object OptionParser {
    fun parse(arguments: List<String>): Map<String, String> {
        val options = linkedMapOf<String, String>()
        var index = 0
        while (index < arguments.size) {
            val argument = arguments[index]
            val name = optionName(argument)
            val value = optionValue(arguments, index, name)
            if (options.putIfAbsent(name, value) != null) {
                throw CliParseException("Option --$name was supplied more than once")
            }
            index += 2
        }
        return options
    }

    private fun optionName(argument: String): String {
        if (!argument.startsWith("--") || argument.length == 2) {
            throw CliParseException("Expected an option such as --amount, but found '$argument'")
        }
        return argument.removePrefix("--")
    }

    private fun optionValue(arguments: List<String>, index: Int, name: String): String {
        if (index + 1 >= arguments.size) {
            throw CliParseException("Option --$name requires a value")
        }
        return arguments[index + 1]
    }
}
