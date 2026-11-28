package com.expenseledger.persistence

import java.nio.file.Files
import java.nio.file.Path
import java.sql.Connection
import java.sql.DriverManager

class AppDatabase private constructor(internal val connection: Connection) : AutoCloseable {
    init {
        connection.createStatement().use { statement ->
            statement.execute("PRAGMA foreign_keys = ON")
            statement.execute("PRAGMA busy_timeout = 5000")
        }
        migrate()
    }

    override fun close() {
        connection.close()
    }

    private fun migrate() {
        val version = connection.createStatement().use { statement ->
            statement.executeQuery("PRAGMA user_version").use { result ->
                if (result.next()) result.getInt(1) else 0
            }
        }

        when (version) {
            0 -> {
                createSchema()
                connection.createStatement().use { statement ->
                    statement.execute("PRAGMA user_version = 1")
                }
            }
            1 -> Unit
            else -> error("Unsupported database schema version: $version")
        }
    }

    private fun createSchema() {
        connection.createStatement().use { statement ->
            statement.execute(
                """
                CREATE TABLE expenses (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    amount_cents INTEGER NOT NULL CHECK (amount_cents > 0),
                    category TEXT NOT NULL,
                    occurred_on TEXT NOT NULL,
                    note TEXT NOT NULL DEFAULT '',
                    created_at TEXT NOT NULL DEFAULT (strftime('%Y-%m-%dT%H:%M:%fZ', 'now'))
                )
                """.trimIndent(),
            )
            statement.execute(
                "CREATE INDEX idx_expenses_date_category ON expenses(occurred_on, category)",
            )
        }
    }

    companion object {
        fun open(path: Path): AppDatabase {
            val absolutePath = path.toAbsolutePath().normalize()
            Files.createDirectories(absolutePath.parent)
            return AppDatabase(DriverManager.getConnection("jdbc:sqlite:$absolutePath"))
        }

        fun inMemory(): AppDatabase = AppDatabase(DriverManager.getConnection("jdbc:sqlite::memory:"))
    }
}
