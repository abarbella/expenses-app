package com.expenses.tracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.expenses.tracker.data.ExpenseDatabase
import com.expenses.tracker.model.Expense
import com.expenses.tracker.ui.screens.AddExpenseScreen
import com.expenses.tracker.ui.screens.ExpensesScreen
import com.expenses.tracker.ui.screens.MonthScreen
import com.expenses.tracker.ui.theme.ExpensesTheme
import com.expenses.tracker.util.CsvExporter
import java.time.LocalDate
import java.time.YearMonth

private sealed interface Screen {
    data object Expenses : Screen
    data class Add(val editing: Expense? = null) : Screen
    data class Month(val yearMonth: YearMonth) : Screen
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val database = ExpenseDatabase(applicationContext)

        setContent {
            ExpensesTheme {
                ExpensesApp(
                    database = database,
                    onExitApp = { finish() }
                )
            }
        }
    }
}

@Composable
private fun ExpensesApp(
    database: ExpenseDatabase,
    onExitApp: () -> Unit
) {
    val context = LocalContext.current
    val today = remember { LocalDate.now() }

    var expenses by remember { mutableStateOf(database.getAllExpenses()) }
    var currentScreen by remember { mutableStateOf<Screen>(Screen.Expenses) }
    var budgetRevision by remember { mutableStateOf(0) }

    fun refreshExpenses() {
        expenses = database.getAllExpenses()
    }

    BackHandler(enabled = currentScreen != Screen.Expenses) {
        currentScreen = Screen.Expenses
    }

    when (val screen = currentScreen) {
        Screen.Expenses -> {
            ExpensesScreen(
                expenses = expenses,
                today = today,
                onOpenMonth = { ym -> currentScreen = Screen.Month(ym) },
                onOpenAdd = { currentScreen = Screen.Add(null) },
                onEditExpense = { expense -> currentScreen = Screen.Add(expense) },
                onDeleteExpense = { expense ->
                    database.deleteExpense(expense.id)
                    refreshExpenses()
                },
                onBackClick = onExitApp
            )
        }

        is Screen.Add -> {
            AddExpenseScreen(
                today = today,
                editingExpense = screen.editing,
                onBack = { currentScreen = Screen.Expenses },
                onSave = { amountCents, category, note, date ->
                    val editing = screen.editing
                    if (editing != null) {
                        database.updateExpense(
                            editing.copy(
                                amountCents = amountCents,
                                category = category,
                                note = note,
                                date = date
                            )
                        )
                    } else {
                        database.insertExpense(
                            Expense(
                                amountCents = amountCents,
                                category = category,
                                note = note,
                                date = date
                            )
                        )
                    }
                    refreshExpenses()
                    currentScreen = Screen.Expenses
                }
            )
        }

        is Screen.Month -> {
            val budget = remember(screen.yearMonth, budgetRevision) {
                database.getMonthlyBudget(screen.yearMonth)
            }
            MonthScreen(
                yearMonth = screen.yearMonth,
                today = today,
                allExpenses = expenses,
                monthlyBudgetCents = budget,
                onBack = { currentScreen = Screen.Expenses },
                onChangeMonth = { nextYm -> currentScreen = Screen.Month(nextYm) },
                onSetBudget = { ym, cents ->
                    database.setMonthlyBudget(ym, cents)
                    budgetRevision++
                },
                onExportCsv = { ym, monthExpenses ->
                    CsvExporter.exportMonthCsv(context, ym, monthExpenses)
                }
            )
        }
    }
}
