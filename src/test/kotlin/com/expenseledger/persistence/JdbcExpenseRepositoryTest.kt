package com.expenseledger.persistence

import com.expenseledger.domain.Category
import com.expenseledger.domain.Money
import com.expenseledger.domain.NewExpense
import java.time.LocalDate
import java.time.YearMonth
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class JdbcExpenseRepositoryTest {
    private lateinit var database: AppDatabase
    private lateinit var repository: JdbcExpenseRepository

    @BeforeTest
    fun setUp() {
        database = AppDatabase.inMemory()
        repository = JdbcExpenseRepository(database)
    }

    @AfterTest
    fun tearDown() {
        database.close()
    }

    @Test
    fun `stores and retrieves an expense`() {
        val saved = repository.add(expense("12.50", Category.FOOD, "2026-11-03", "Lunch"))

        assertTrue(saved.id > 0)
        assertEquals(saved, repository.findById(saved.id))
    }

    @Test
    fun `lists newest expenses first`() {
        repository.add(expense("5.00", Category.TRANSPORT, "2026-11-01", "Bus"))
        repository.add(expense("9.00", Category.FOOD, "2026-11-05", "Dinner"))

        val results = repository.list()

        assertEquals(listOf("Dinner", "Bus"), results.map { it.note })
    }

    @Test
    fun `filters by month and category`() {
        repository.add(expense("5.00", Category.FOOD, "2026-10-31", "October snack"))
        repository.add(expense("8.00", Category.FOOD, "2026-11-02", "November lunch"))
        repository.add(expense("3.00", Category.TRANSPORT, "2026-11-03", "Metro"))

        val results = repository.list(YearMonth.of(2026, 11), Category.FOOD)

        assertEquals(listOf("November lunch"), results.map { it.note })
    }

    @Test
    fun `deletes an existing expense`() {
        val saved = repository.add(expense("4.20", Category.OTHER, "2026-11-04"))

        assertTrue(repository.deleteById(saved.id))
        assertFalse(repository.deleteById(saved.id))
        assertNull(repository.findById(saved.id))
    }

    private fun expense(
        amount: String,
        category: Category,
        date: String,
        note: String = "",
    ): NewExpense = NewExpense(
        amount = Money.parse(amount),
        category = category,
        date = LocalDate.parse(date),
        note = note,
    )
}
