package com.expenses.tracker.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.expenses.tracker.model.Expense
import com.expenses.tracker.model.ExpenseCategory
import java.time.LocalDate
import java.time.YearMonth

class ExpenseDatabase(context: Context) :
    SQLiteOpenHelper(context, DB_NAME, null, DB_VERSION) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE expenses (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                amount_cents INTEGER NOT NULL,
                category TEXT NOT NULL,
                note TEXT NOT NULL,
                date TEXT NOT NULL,
                created_at INTEGER NOT NULL
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE budgets (
                year_month TEXT PRIMARY KEY,
                amount_cents INTEGER NOT NULL
            )
            """.trimIndent()
        )

        seedInitialExpenses(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // Future schema migrations go here
    }

    private fun seedInitialExpenses(db: SQLiteDatabase) {
        // Inserted from oldest to newest so DESC ordering matches the exact original list order
        val initialData = listOf(
            // VEN 18 DIC (16,00)
            SeedItem("2026-12-18", ExpenseCategory.FOOD, "kebab&co sophia isybank", 1600L, 1766080001000L),

            // SAB 19 DIC (99,49)
            SeedItem("2026-12-19", ExpenseCategory.SHOP, "primark isybank", 1800L, 1766160001000L),
            SeedItem("2026-12-19", ExpenseCategory.SHOP, "scarpe champion isybank", 5019L, 1766160002000L),
            SeedItem("2026-12-19", ExpenseCategory.FOOD, "panificio cont", 380L, 1766160003000L),
            SeedItem("2026-12-19", ExpenseCategory.SHOP, "maglia intima cont", 1000L, 1766160004000L),
            SeedItem("2026-12-19", ExpenseCategory.FOOD, "kfc isybank", 1750L, 1766160005000L),

            // DOM 20 DIC (27,79)
            SeedItem("2026-12-20", ExpenseCategory.FOOD, "dippiu isybank", 690L, 1766246401000L),
            SeedItem("2026-12-20", ExpenseCategory.FOOD, "caffè Salerno cont", 140L, 1766246402000L),
            SeedItem("2026-12-20", ExpenseCategory.SHOP, "cinese isybank", 1100L, 1766246403000L),
            SeedItem("2026-12-20", ExpenseCategory.TRAVEL, "sal-angri buddy", 300L, 1766246404000L),
            SeedItem("2026-12-20", ExpenseCategory.BILLS, "goggle pro buddy", 549L, 1766246405000L),

            // LUN 21 DIC (22,30)
            SeedItem("2026-12-21", ExpenseCategory.FOOD, "bar amore cont", 1480L, 1766332801000L),
            SeedItem("2026-12-21", ExpenseCategory.FOOD, "kebab & co isybank", 750L, 1766332802000L)
        )

        db.beginTransaction()
        try {
            for (item in initialData) {
                val values = ContentValues().apply {
                    put("amount_cents", item.amountCents)
                    put("category", item.category.name)
                    put("note", item.note)
                    put("date", item.dateIso)
                    put("created_at", item.createdAt)
                }
                db.insert("expenses", null, values)
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    fun getAllExpenses(): List<Expense> {
        val result = mutableListOf<Expense>()
        val db = readableDatabase
        db.rawQuery(
            "SELECT id, amount_cents, category, note, date, created_at FROM expenses ORDER BY date DESC, created_at DESC, id DESC",
            null
        ).use { cursor ->
            while (cursor.moveToNext()) {
                result.add(
                    Expense(
                        id = cursor.getLong(0),
                        amountCents = cursor.getLong(1),
                        category = ExpenseCategory.fromName(cursor.getString(2)),
                        note = cursor.getString(3),
                        date = LocalDate.parse(cursor.getString(4)),
                        createdAt = cursor.getLong(5)
                    )
                )
            }
        }
        return result
    }

    fun insertExpense(expense: Expense): Long {
        val values = ContentValues().apply {
            put("amount_cents", expense.amountCents)
            put("category", expense.category.name)
            put("note", expense.note.trim())
            put("date", expense.date.toString())
            put("created_at", expense.createdAt)
        }
        return writableDatabase.insert("expenses", null, values)
    }

    fun updateExpense(expense: Expense) {
        val values = ContentValues().apply {
            put("amount_cents", expense.amountCents)
            put("category", expense.category.name)
            put("note", expense.note.trim())
            put("date", expense.date.toString())
        }
        writableDatabase.update("expenses", values, "id = ?", arrayOf(expense.id.toString()))
    }

    fun deleteExpense(id: Long) {
        writableDatabase.delete("expenses", "id = ?", arrayOf(id.toString()))
    }

    fun getMonthlyBudget(yearMonth: YearMonth): Long? {
        val key = yearMonth.toString()
        readableDatabase.rawQuery(
            "SELECT amount_cents FROM budgets WHERE year_month = ?",
            arrayOf(key)
        ).use { cursor ->
            if (cursor.moveToFirst()) {
                return cursor.getLong(0)
            }
        }
        // Fallback to global default budget if saved
        readableDatabase.rawQuery(
            "SELECT amount_cents FROM budgets WHERE year_month = ?",
            arrayOf("DEFAULT")
        ).use { cursor ->
            if (cursor.moveToFirst()) {
                return cursor.getLong(0)
            }
        }
        return null
    }

    fun setMonthlyBudget(yearMonth: YearMonth, amountCents: Long?) {
        val db = writableDatabase
        val key = yearMonth.toString()
        if (amountCents == null || amountCents <= 0L) {
            db.delete("budgets", "year_month = ?", arrayOf(key))
            db.delete("budgets", "year_month = ?", arrayOf("DEFAULT"))
        } else {
            val values = ContentValues().apply {
                put("year_month", key)
                put("amount_cents", amountCents)
            }
            db.insertWithOnConflict("budgets", null, values, SQLiteDatabase.CONFLICT_REPLACE)
        }
    }

    private data class SeedItem(
        val dateIso: String,
        val category: ExpenseCategory,
        val note: String,
        val amountCents: Long,
        val createdAt: Long
    )

    companion object {
        private const val DB_NAME = "expenses_local.db"
        private const val DB_VERSION = 1
    }
}
