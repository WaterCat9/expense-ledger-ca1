package com.expenseledger.service

import com.expenseledger.analytics.ExpenseAnalytics
import com.expenseledger.analytics.MonthlyReport
import com.expenseledger.domain.Category
import com.expenseledger.domain.Expense
import com.expenseledger.domain.InputException
import com.expenseledger.domain.Money
import com.expenseledger.domain.NewExpense
import com.expenseledger.persistence.ExpenseRepository
import java.time.Clock
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeParseException

class ExpenseService(
    private val repository: ExpenseRepository,
    private val clock: Clock = Clock.systemDefaultZone(),
    private val analytics: ExpenseAnalytics = ExpenseAnalytics(),
) {
    fun add(amount: String, category: String, date: String, note: String): Expense {
        val occurredOn = parseDate(date)
        val today = LocalDate.now(clock)
        if (occurredOn.isAfter(today)) {
            throw InputException("Expense date cannot be after $today")
        }

        val normalizedNote = note.trim()
        if (normalizedNote.length > MAX_NOTE_LENGTH) {
            throw InputException("Note must be at most $MAX_NOTE_LENGTH characters")
        }

        return repository.add(
            NewExpense(
                amount = Money.parse(amount),
                category = Category.parse(category),
                date = occurredOn,
                note = normalizedNote,
            ),
        )
    }

    fun list(month: String?, category: String?): List<Expense> = repository.list(
        month = month?.let(::parseMonth),
        category = category?.let(Category::parse),
    )

    fun report(month: String?): List<MonthlyReport> {
        val parsedMonth = month?.let(::parseMonth)
        return analytics.summarize(repository.list(month = parsedMonth))
    }

    fun delete(id: String): Expense {
        val parsedId = parseId(id)
        val expense = repository.findById(parsedId)
            ?: throw ExpenseNotFoundException(parsedId)
        check(repository.deleteById(parsedId)) { "Expense disappeared during deletion" }
        return expense
    }

    private fun parseDate(raw: String): LocalDate =
        try {
            LocalDate.parse(raw.trim())
        } catch (_: DateTimeParseException) {
            throw InputException("Date must use YYYY-MM-DD format")
        }

    private fun parseMonth(raw: String): YearMonth =
        try {
            YearMonth.parse(raw.trim())
        } catch (_: DateTimeParseException) {
            throw InputException("Month must use YYYY-MM format")
        }

    private fun parseId(raw: String): Long {
        val id = raw.trim().toLongOrNull()
        if (id == null || id <= 0) {
            throw InputException("Expense id must be a positive integer")
        }
        return id
    }

    private companion object {
        const val MAX_NOTE_LENGTH = 200
    }
}

class ExpenseNotFoundException(id: Long) : Exception("Expense #$id was not found")
