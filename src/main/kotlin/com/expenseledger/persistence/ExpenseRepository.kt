package com.expenseledger.persistence

import com.expenseledger.domain.Category
import com.expenseledger.domain.Expense
import com.expenseledger.domain.NewExpense
import java.time.YearMonth

interface ExpenseRepository {
    fun add(expense: NewExpense): Expense

    fun list(month: YearMonth? = null, category: Category? = null): List<Expense>

    fun findById(id: Long): Expense?

    fun deleteById(id: Long): Boolean
}
