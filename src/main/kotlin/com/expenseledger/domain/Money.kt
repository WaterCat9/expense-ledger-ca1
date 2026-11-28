package com.expenseledger.domain

import java.math.BigDecimal
import java.math.RoundingMode

@JvmInline
value class Money private constructor(val cents: Long) : Comparable<Money> {
    init {
        require(cents > 0) { "Money must be positive" }
    }

    operator fun plus(other: Money): Money = Money(Math.addExact(cents, other.cents))

    override fun compareTo(other: Money): Int = cents.compareTo(other.cents)

    fun format(): String = "CNY ${BigDecimal.valueOf(cents, 2).setScale(2).toPlainString()}"

    companion object {
        private val amountPattern = Regex("^(0|[1-9]\\d{0,11})(\\.\\d{1,2})?$")

        fun parse(raw: String): Money {
            val text = raw.trim()
            if (!amountPattern.matches(text)) {
                throw InputException("Amount must be positive and have at most two decimal places")
            }

            val amount = BigDecimal(text).setScale(2, RoundingMode.UNNECESSARY)
            val cents = amount.movePointRight(2).longValueExact()
            if (cents <= 0) {
                throw InputException("Amount must be greater than zero")
            }
            return Money(cents)
        }

        fun fromCents(cents: Long): Money {
            if (cents <= 0) {
                throw InputException("Amount must be greater than zero")
            }
            return Money(cents)
        }
    }
}
