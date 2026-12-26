package com.expenses.tracker.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.expenses.tracker.model.Expense
import com.expenses.tracker.ui.components.CategoryPixelIcon
import com.expenses.tracker.ui.components.DottedDivider
import com.expenses.tracker.ui.components.PixelBackChevron
import com.expenses.tracker.ui.theme.AppColors
import com.expenses.tracker.ui.theme.LocalAppFonts
import com.expenses.tracker.util.Formatters
import java.time.LocalDate
import java.time.YearMonth

@Composable
fun ExpensesScreen(
    expenses: List<Expense>,
    today: LocalDate,
    onOpenMonth: (YearMonth) -> Unit,
    onOpenAdd: () -> Unit,
    onEditExpense: (Expense) -> Unit,
    onDeleteExpense: (Expense) -> Unit,
    onBackClick: () -> Unit
) {
    val fonts = LocalAppFonts.current
    val currentMonth = YearMonth.from(today)

    val todayTotal = remember(expenses, today) {
        expenses.filter { it.date == today }.sumOf { it.amountCents }
    }
    val monthTotal = remember(expenses, currentMonth) {
        expenses.filter { YearMonth.from(it.date) == currentMonth }.sumOf { it.amountCents }
    }

    val groupedByDate = remember(expenses) {
        expenses
            .groupBy { it.date }
            .toList()
            .sortedByDescending { it.first }
    }

    var selectedExpense by remember { mutableStateOf<Expense?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Background)
            .padding(horizontal = 20.dp)
    ) {
        Spacer(modifier = Modifier.height(14.dp))

        // Top Bar: < Expenses
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onBackClick() }
                .padding(vertical = 8.dp)
        ) {
            PixelBackChevron(color = AppColors.TextPrimary, size = 18.dp)
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = "Expenses",
                color = AppColors.TextPrimary,
                fontFamily = fonts.mono,
                fontSize = 26.sp,
                fontWeight = FontWeight.Normal
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Summary Header: TODAY (left) & MONTH (right)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Column {
                Text(
                    text = "TODAY",
                    color = AppColors.TextSecondary,
                    fontFamily = fonts.pixel,
                    fontSize = 11.sp,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = Formatters.formatCents(todayTotal),
                    color = AppColors.TextPrimary,
                    fontFamily = fonts.pixel,
                    fontSize = 40.sp,
                    lineHeight = 42.sp
                )
            }

            Column(
                horizontalAlignment = Alignment.End,
                modifier = Modifier.clickable { onOpenMonth(currentMonth) }
            ) {
                Text(
                    text = Formatters.italianMonthUpper(currentMonth.month),
                    color = AppColors.TextSecondary,
                    fontFamily = fonts.pixel,
                    fontSize = 11.sp,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = Formatters.formatCents(monthTotal),
                    color = AppColors.TextPrimary,
                    fontFamily = fonts.pixel,
                    fontSize = 22.sp,
                    lineHeight = 26.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Scrollable Expense List grouped by date
        if (groupedByDate.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No expenses yet.",
                    color = AppColors.TextMuted,
                    fontFamily = fonts.mono,
                    fontSize = 14.sp
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                groupedByDate.forEach { (date, dayExpenses) ->
                    val dayTotal = dayExpenses.sumOf { it.amountCents }

                    item(key = "header_$date") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 18.dp, bottom = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = Formatters.formatDayHeader(date),
                                color = AppColors.TextSecondary,
                                fontFamily = fonts.pixel,
                                fontSize = 11.sp,
                                letterSpacing = 0.8.sp
                            )
                            Text(
                                text = Formatters.formatCents(dayTotal),
                                color = AppColors.TextSecondary,
                                fontFamily = fonts.pixel,
                                fontSize = 11.sp
                            )
                        }
                    }

                    items(dayExpenses, key = { it.id }) { expense ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedExpense = expense }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CategoryPixelIcon(
                                    category = expense.category,
                                    color = AppColors.TextPrimary,
                                    size = 15.dp
                                )
                                Spacer(modifier = Modifier.width(18.dp))
                                Text(
                                    text = expense.note.ifBlank { expense.category.label },
                                    color = AppColors.TextPrimary,
                                    fontFamily = fonts.mono,
                                    fontSize = 17.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = Formatters.formatCents(expense.amountCents),
                                    color = AppColors.TextPrimary,
                                    fontFamily = fonts.pixel,
                                    fontSize = 15.sp
                                )
                            }
                            DottedDivider()
                        }
                    }
                }
            }
        }

        // Bottom Pinned Action Bar: MONTH | ADD
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp, bottom = 18.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(0.35f)
                    .height(54.dp)
                    .border(1.5.dp, AppColors.BorderBright)
                    .clickable { onOpenMonth(currentMonth) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "MONTH",
                    color = AppColors.TextPrimary,
                    fontFamily = fonts.pixel,
                    fontSize = 13.sp,
                    letterSpacing = 1.sp
                )
            }

            Box(
                modifier = Modifier
                    .weight(0.65f)
                    .height(54.dp)
                    .background(AppColors.SolidButtonBg)
                    .clickable { onOpenAdd() },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "ADD",
                    color = AppColors.SolidButtonText,
                    fontFamily = fonts.pixel,
                    fontSize = 13.sp,
                    letterSpacing = 1.sp
                )
            }
        }
    }

    // Monochrome Edit/Delete Dialog when tapping an item
    selectedExpense?.let { expense ->
        ExpenseActionDialog(
            expense = expense,
            onDismiss = { selectedExpense = null },
            onEdit = {
                selectedExpense = null
                onEditExpense(expense)
            },
            onDelete = {
                selectedExpense = null
                onDeleteExpense(expense)
            }
        )
    }
}

@Composable
private fun ExpenseActionDialog(
    expense: Expense,
    onDismiss: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val fonts = LocalAppFonts.current

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(AppColors.Background)
                .border(1.5.dp, AppColors.BorderBright)
                .padding(20.dp)
        ) {
            Text(
                text = Formatters.formatDayHeader(expense.date),
                color = AppColors.TextSecondary,
                fontFamily = fonts.pixel,
                fontSize = 11.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = expense.note.ifBlank { expense.category.label },
                    color = AppColors.TextPrimary,
                    fontFamily = fonts.mono,
                    fontSize = 16.sp,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = Formatters.formatCents(expense.amountCents),
                    color = AppColors.TextPrimary,
                    fontFamily = fonts.pixel,
                    fontSize = 16.sp
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = expense.category.upperLabel,
                color = AppColors.TextMuted,
                fontFamily = fonts.pixel,
                fontSize = 10.sp
            )

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .border(1.5.dp, AppColors.BorderBright)
                        .clickable { onEdit() },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "EDIT",
                        color = AppColors.TextPrimary,
                        fontFamily = fonts.pixel,
                        fontSize = 12.sp
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .border(1.5.dp, AppColors.Danger)
                        .clickable { onDelete() },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "DELETE",
                        color = AppColors.Danger,
                        fontFamily = fonts.pixel,
                        fontSize = 12.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp)
                    .clickable { onDismiss() },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "CANCEL",
                    color = AppColors.TextSecondary,
                    fontFamily = fonts.pixel,
                    fontSize = 11.sp
                )
            }
        }
    }
}
