package com.expenseledger.domain

import java.time.LocalDate

data class NewExpense(
    val amount: Money,
    val category: Category,
    val date: LocalDate,
    val note: String,
)

data class Expense(
    val id: Long,
    val amount: Money,
    val category: Category,
    val date: LocalDate,
    val note: String,
)
