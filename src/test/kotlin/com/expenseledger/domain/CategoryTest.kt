package com.expenseledger.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class CategoryTest {
    @Test
    fun `parsing ignores case and surrounding whitespace`() {
        assertEquals(Category.FOOD, Category.parse(" food "))
    }

    @Test
    fun `unknown category lists valid choices`() {
        val exception = assertFailsWith<InputException> { Category.parse("gifts") }
        assertTrue(exception.message.orEmpty().contains("Food"))
        assertTrue(exception.message.orEmpty().contains("Other"))
    }
}
