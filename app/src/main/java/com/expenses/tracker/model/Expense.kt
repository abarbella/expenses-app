package com.expenses.tracker.model

import java.time.LocalDate

enum class ExpenseCategory(val label: String, val upperLabel: String) {
    FOOD("Food", "FOOD"),
    SHOP("Shop", "SHOP"),
    TRAVEL("Travel", "TRAVEL"),
    BILLS("Bills", "BILLS"),
    FUN("Fun", "FUN"),
    OTHER("Other", "OTHER");

    companion object {
        fun fromName(name: String): ExpenseCategory {
            return entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: OTHER
        }
    }
}

data class Expense(
    val id: Long = 0L,
    val amountCents: Long,
    val category: ExpenseCategory,
    val note: String,
    val date: LocalDate,
    val createdAt: Long = System.currentTimeMillis()
)
