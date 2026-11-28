package com.expenseledger.persistence

import com.expenseledger.domain.Category
import com.expenseledger.domain.Expense
import com.expenseledger.domain.Money
import com.expenseledger.domain.NewExpense
import java.sql.ResultSet
import java.time.LocalDate
import java.time.YearMonth

class JdbcExpenseRepository(private val database: AppDatabase) : ExpenseRepository {
    override fun add(expense: NewExpense): Expense {
        val sql = """
            INSERT INTO expenses(amount_cents, category, occurred_on, note)
            VALUES (?, ?, ?, ?)
        """.trimIndent()

        val id = database.connection.prepareStatement(sql).use { statement ->
            statement.setLong(1, expense.amount.cents)
            statement.setString(2, expense.category.name)
            statement.setString(3, expense.date.toString())
            statement.setString(4, expense.note)
            statement.executeUpdate()
            statement.generatedKeys.use { keys ->
                check(keys.next()) { "Database did not return an expense id" }
                keys.getLong(1)
            }
        }
        return expense.toExpense(id)
    }

    override fun list(month: YearMonth?, category: Category?): List<Expense> {
        val conditions = mutableListOf<String>()
        val parameters = mutableListOf<Any>()

        if (month != null) {
            conditions += "occurred_on BETWEEN ? AND ?"
            parameters += month.atDay(1).toString()
            parameters += month.atEndOfMonth().toString()
        }
        if (category != null) {
            conditions += "category = ?"
            parameters += category.name
        }

        val whereClause = conditions.takeIf { it.isNotEmpty() }
            ?.joinToString(prefix = " WHERE ", separator = " AND ")
            .orEmpty()
        val sql = "SELECT * FROM expenses$whereClause ORDER BY occurred_on DESC, id DESC"

        return database.connection.prepareStatement(sql).use { statement ->
            parameters.forEachIndexed { index, value ->
                when (value) {
                    is String -> statement.setString(index + 1, value)
                    else -> error("Unsupported SQL parameter: $value")
                }
            }
            statement.executeQuery().use { results ->
                buildList {
                    while (results.next()) {
                        add(results.toExpense())
                    }
                }
            }
        }
    }

    override fun findById(id: Long): Expense? =
        database.connection.prepareStatement("SELECT * FROM expenses WHERE id = ?").use { statement ->
            statement.setLong(1, id)
            statement.executeQuery().use { results ->
                if (results.next()) results.toExpense() else null
            }
        }

    override fun deleteById(id: Long): Boolean =
        database.connection.prepareStatement("DELETE FROM expenses WHERE id = ?").use { statement ->
            statement.setLong(1, id)
            statement.executeUpdate() > 0
        }

    private fun ResultSet.toExpense(): Expense = Expense(
        id = getLong("id"),
        amount = Money.fromCents(getLong("amount_cents")),
        category = Category.valueOf(getString("category")),
        date = LocalDate.parse(getString("occurred_on")),
        note = getString("note"),
    )

    private fun NewExpense.toExpense(id: Long): Expense = Expense(
        id = id,
        amount = amount,
        category = category,
        date = date,
        note = note,
    )
}
