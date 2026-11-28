package com.expenseledger.analytics

import com.expenseledger.domain.Category
import com.expenseledger.domain.Expense
import com.expenseledger.domain.Money
import java.time.YearMonth
import java.util.PriorityQueue
import java.util.TreeMap

data class CategoryTotal(
    val category: Category,
    val amount: Money,
)

data class MonthlyReport(
    val month: YearMonth,
    val total: Money,
    val entryCount: Int,
    val categories: List<CategoryTotal>,
)

class ExpenseAnalytics {
    fun summarize(expenses: List<Expense>): List<MonthlyReport> {
        val monthlyIndex = TreeMap<YearMonth, MutableMap<Category, Money>>()
        val entryCounts = mutableMapOf<YearMonth, Int>()

        expenses.forEach { expense ->
            val month = YearMonth.from(expense.date)
            val categoryTotals = monthlyIndex.getOrPut(month) { mutableMapOf() }
            categoryTotals.merge(expense.category, expense.amount, Money::plus)
            entryCounts.merge(month, 1, Int::plus)
        }

        return monthlyIndex.entries.map { (month, categoryTotals) ->
            val ranking = PriorityQueue(CATEGORY_ORDER)
            categoryTotals.forEach { (category, amount) ->
                ranking.add(CategoryTotal(category, amount))
            }

            val orderedCategories = buildList {
                while (ranking.isNotEmpty()) {
                    add(ranking.remove())
                }
            }
            val totalCents = orderedCategories.sumOf { it.amount.cents }

            MonthlyReport(
                month = month,
                total = Money.fromCents(totalCents),
                entryCount = entryCounts.getValue(month),
                categories = orderedCategories,
            )
        }
    }

    private companion object {
        val CATEGORY_ORDER = compareByDescending<CategoryTotal> { it.amount.cents }
            .thenBy { it.category.displayName }
    }
}
