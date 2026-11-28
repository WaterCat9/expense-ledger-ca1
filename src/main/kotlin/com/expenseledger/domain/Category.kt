package com.expenseledger.domain

enum class Category(val displayName: String) {
    FOOD("Food"),
    TRANSPORT("Transport"),
    HOUSING("Housing"),
    UTILITIES("Utilities"),
    HEALTH("Health"),
    ENTERTAINMENT("Entertainment"),
    EDUCATION("Education"),
    OTHER("Other"),
    ;

    companion object {
        fun parse(raw: String): Category {
            val normalized = raw.trim().uppercase()
            return entries.firstOrNull { it.name == normalized }
                ?: throw InputException(
                    "Unknown category '$raw'. Choose one of: ${entries.joinToString { it.displayName }}",
                )
        }
    }
}
