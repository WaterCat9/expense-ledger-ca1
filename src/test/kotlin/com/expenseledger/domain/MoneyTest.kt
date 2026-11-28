package com.expenseledger.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class MoneyTest {
    @Test
    fun `parses whole and decimal amounts without floating point loss`() {
        assertEquals(1200, Money.parse("12").cents)
        assertEquals(1250, Money.parse("12.5").cents)
        assertEquals(1255, Money.parse("12.55").cents)
    }

    @Test
    fun `formats cents as a two-decimal amount`() {
        assertEquals("CNY 12.50", Money.fromCents(1250).format())
    }

    @Test
    fun `adds money using exact integer cents`() {
        assertEquals(Money.fromCents(1300), Money.parse("12.50") + Money.parse("0.50"))
    }

    @Test
    fun `rejects zero negative and excessive precision`() {
        assertFailsWith<InputException> { Money.parse("0") }
        assertFailsWith<InputException> { Money.parse("-1") }
        assertFailsWith<InputException> { Money.parse("1.001") }
    }

    @Test
    fun `rejects malformed text`() {
        assertFailsWith<InputException> { Money.parse("") }
        assertFailsWith<InputException> { Money.parse("12,50") }
        assertFailsWith<InputException> { Money.parse("1e2") }
    }
}
