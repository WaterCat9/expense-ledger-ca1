package com.expenseledger.service

import com.expenseledger.domain.Category
import com.expenseledger.domain.Expense
import com.expenseledger.domain.InputException
import com.expenseledger.domain.Money
import com.expenseledger.domain.NewExpense
import com.expenseledger.persistence.ExpenseRepository
import java.time.Clock
import java.time.Instant
import java.time.YearMonth
import java.time.ZoneOffset
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class ExpenseServiceTest {
    private val clock = Clock.fixed(Instant.parse("2026-11-20T08:00:00Z"), ZoneOffset.UTC)

    @Test
    fun `adds a valid expense and trims the note`() {
        val repository = InMemoryExpenseRepository()
        val service = ExpenseService(repository, clock)

        val saved = service.add("12.50", "Food", "2026-11-19", "  Lunch  ")

        assertEquals("Lunch", saved.note)
        assertEquals(Money.parse("12.50"), saved.amount)
        assertEquals(Category.FOOD, saved.category)
    }

    @Test
    fun `rejects a future date`() {
        val service = ExpenseService(InMemoryExpenseRepository(), clock)

        assertFailsWith<InputException> {
            service.add("5.00", "Food", "2026-11-21", "")
        }
    }

    @Test
    fun `rejects an overlong note`() {
        val service = ExpenseService(InMemoryExpenseRepository(), clock)

        assertFailsWith<InputException> {
            service.add("5.00", "Food", "2026-11-19", "x".repeat(201))
        }
    }

    @Test
    fun `passes parsed filters to the repository`() {
        val repository = InMemoryExpenseRepository()
        val service = ExpenseService(repository, clock)

        service.list("2026-10", "transport")

        assertEquals(YearMonth.of(2026, 10), repository.requestedMonth)
        assertEquals(Category.TRANSPORT, repository.requestedCategory)
    }

    @Test
    fun `passes parsed month to report`() {
        val repository = InMemoryExpenseRepository()
        val service = ExpenseService(repository, clock)

        assertTrue(service.report("2026-11").isEmpty())
        assertEquals(YearMonth.of(2026, 11), repository.requestedMonth)
    }

    @Test
    fun `rejects an invalid date and month format`() {
        val service = ExpenseService(InMemoryExpenseRepository(), clock)

        assertFailsWith<InputException> { service.add("1.00", "Food", "20-11-2026", "") }
        assertFailsWith<InputException> { service.list("November", null) }
    }

    @Test
    fun `deletes an expense by id`() {
        val repository = InMemoryExpenseRepository()
        val saved = repository.add(
            NewExpense(Money.parse("8.00"), Category.OTHER, java.time.LocalDate.parse("2026-11-01"), ""),
        )
        val service = ExpenseService(repository, clock)

        assertEquals(saved, service.delete(saved.id.toString()))
    }

    @Test
    fun `reports a missing expense during deletion`() {
        val service = ExpenseService(InMemoryExpenseRepository(), clock)

        assertFailsWith<ExpenseNotFoundException> { service.delete("99") }
        assertFailsWith<InputException> { service.delete("0") }
    }

    private class InMemoryExpenseRepository : ExpenseRepository {
        private val expenses = mutableListOf<Expense>()
        var requestedMonth: YearMonth? = null
        var requestedCategory: Category? = null

        override fun add(expense: NewExpense): Expense {
            val saved = Expense(
                id = (expenses.maxOfOrNull { it.id } ?: 0) + 1,
                amount = expense.amount,
                category = expense.category,
                date = expense.date,
                note = expense.note,
            )
            expenses += saved
            return saved
        }

        override fun list(month: YearMonth?, category: Category?): List<Expense> {
            requestedMonth = month
            requestedCategory = category
            return expenses.toList()
        }

        override fun findById(id: Long): Expense? = expenses.firstOrNull { it.id == id }

        override fun deleteById(id: Long): Boolean = expenses.removeIf { it.id == id }
    }
}
