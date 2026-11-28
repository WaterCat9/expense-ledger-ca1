package com.expenseledger.analytics

import com.expenseledger.domain.Category
import com.expenseledger.domain.Expense
import com.expenseledger.domain.Money
import java.time.LocalDate
import java.time.YearMonth
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ExpenseAnalyticsTest {
    private val analytics = ExpenseAnalytics()

    @Test
    fun `groups totals by month in chronological order`() {
        val reports = analytics.summarize(
            listOf(
                expense(1, "20.00", Category.FOOD, "2026-11-02"),
                expense(2, "10.00", Category.TRANSPORT, "2026-10-10"),
                expense(3, "5.50", Category.FOOD, "2026-11-15"),
            ),
        )

        assertEquals(
            listOf(YearMonth.of(2026, 10), YearMonth.of(2026, 11)),
            reports.map { it.month },
        )
        assertEquals(Money.parse("25.50"), reports.last().total)
        assertEquals(2, reports.last().entryCount)
    }

    @Test
    fun `orders categories by amount and then name`() {
        val report = analytics.summarize(
            listOf(
                expense(1, "10.00", Category.TRANSPORT, "2026-11-01"),
                expense(2, "10.00", Category.FOOD, "2026-11-02"),
                expense(3, "20.00", Category.HOUSING, "2026-11-03"),
            ),
        ).single()

        assertEquals(
            listOf(Category.HOUSING, Category.FOOD, Category.TRANSPORT),
            report.categories.map { it.category },
        )
    }

    @Test
    fun `combines repeated categories`() {
        val report = analytics.summarize(
            listOf(
                expense(1, "8.00", Category.FOOD, "2026-11-01"),
                expense(2, "2.25", Category.FOOD, "2026-11-02"),
            ),
        ).single()

        assertEquals(Money.parse("10.25"), report.categories.single().amount)
    }

    @Test
    fun `returns no reports for no expenses`() {
        assertTrue(analytics.summarize(emptyList()).isEmpty())
    }

    private fun expense(id: Long, amount: String, category: Category, date: String) = Expense(
        id = id,
        amount = Money.parse(amount),
        category = category,
        date = LocalDate.parse(date),
        note = "",
    )
}
