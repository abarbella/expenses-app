package com.expenses.tracker.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.expenses.tracker.model.Expense
import com.expenses.tracker.model.ExpenseCategory
import com.expenses.tracker.ui.components.CategoryPixelIcon
import com.expenses.tracker.ui.components.PixelBackChevron
import com.expenses.tracker.ui.components.PixelForwardChevron
import com.expenses.tracker.ui.theme.AppColors
import com.expenses.tracker.ui.theme.LocalAppFonts
import com.expenses.tracker.util.Formatters
import java.time.LocalDate
import java.time.YearMonth

@Composable
fun MonthScreen(
    yearMonth: YearMonth,
    today: LocalDate,
    allExpenses: List<Expense>,
    monthlyBudgetCents: Long?,
    onBack: () -> Unit,
    onChangeMonth: (YearMonth) -> Unit,
    onSetBudget: (YearMonth, Long?) -> Unit,
    onExportCsv: (YearMonth, List<Expense>) -> Unit
) {
    val fonts = LocalAppFonts.current
    val currentMonth = YearMonth.from(today)
    val canGoNext = yearMonth.isBefore(currentMonth)

    val monthExpenses = remember(allExpenses, yearMonth) {
        allExpenses.filter { YearMonth.from(it.date) == yearMonth }
    }
    val totalSpent = remember(monthExpenses) {
        monthExpenses.sumOf { it.amountCents }
    }

    val daysInMonth = yearMonth.lengthOfMonth()
    val dailyTotals = remember(monthExpenses, daysInMonth) {
        LongArray(daysInMonth).also { arr ->
            monthExpenses.forEach { exp ->
                val idx = exp.date.dayOfMonth - 1
                if (idx in arr.indices) {
                    arr[idx] += exp.amountCents
                }
            }
        }
    }

    val byCategory = remember(monthExpenses) {
        monthExpenses
            .groupBy { it.category }
            .map { (cat, list) -> cat to list.sumOf { it.amountCents } }
            .filter { it.second > 0L }
            .sortedByDescending { it.second }
    }
    val maxCategoryCents = byCategory.firstOrNull()?.second ?: 1L

    var selectedDayIndex by remember(yearMonth) { mutableStateOf<Int?>(null) }
    var showBudgetDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        Spacer(modifier = Modifier.height(14.dp))

        // Top Bar: < dicembre    <  >
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable { onBack() }
            ) {
                PixelBackChevron(color = AppColors.TextPrimary, size = 18.dp)
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = Formatters.formatMonthTitle(yearMonth, today.year),
                    color = AppColors.TextPrimary,
                    fontFamily = fonts.mono,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Normal
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clickable { onChangeMonth(yearMonth.minusMonths(1)) }
                        .padding(6.dp)
                ) {
                    PixelBackChevron(
                        color = AppColors.TextSecondary,
                        size = 16.dp
                    )
                }
                Box(
                    modifier = Modifier
                        .clickable(enabled = canGoNext) { onChangeMonth(yearMonth.plusMonths(1)) }
                        .padding(6.dp)
                ) {
                    PixelForwardChevron(
                        color = if (canGoNext) AppColors.TextSecondary else AppColors.TickFuture,
                        size = 16.dp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // SPENT
        Text(
            text = "SPENT",
            color = AppColors.TextSecondary,
            fontFamily = fonts.pixel,
            fontSize = 11.sp,
            letterSpacing = 1.sp
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = Formatters.formatCents(totalSpent),
            color = AppColors.TextPrimary,
            fontFamily = fonts.pixel,
            fontSize = 42.sp,
            lineHeight = 44.sp
        )

        // Optional Budget Status indicator if budget is configured
        if (monthlyBudgetCents != null && monthlyBudgetCents > 0L) {
            Spacer(modifier = Modifier.height(10.dp))
            val remaining = monthlyBudgetCents - totalSpent
            val isOver = remaining < 0L
            val ratio = (totalSpent.toFloat() / monthlyBudgetCents.toFloat()).coerceIn(0f, 1f)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "BUDGET ${Formatters.formatCents(monthlyBudgetCents)}",
                    color = AppColors.TextSecondary,
                    fontFamily = fonts.pixel,
                    fontSize = 10.sp
                )
                Text(
                    text = if (isOver) {
                        "OVER ${Formatters.formatCents(-remaining)}"
                    } else {
                        "LEFT ${Formatters.formatCents(remaining)}"
                    },
                    color = if (isOver) AppColors.Danger else AppColors.TextPrimary,
                    fontFamily = fonts.pixel,
                    fontSize = 10.sp
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .background(AppColors.TickFuture)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(ratio)
                        .fillMaxHeight()
                        .background(if (isOver) AppColors.Danger else AppColors.BarFill)
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // EACH DAY + optional tap tooltip
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "EACH DAY",
                color = AppColors.TextSecondary,
                fontFamily = fonts.pixel,
                fontSize = 11.sp,
                letterSpacing = 1.sp
            )
            selectedDayIndex?.let { idx ->
                val dayNum = idx + 1
                val amt = dailyTotals.getOrElse(idx) { 0L }
                Text(
                    text = "$dayNum ${Formatters.italianMonthShortUpper(yearMonth.month)}: ${Formatters.formatCents(amt)}",
                    color = AppColors.TextPrimary,
                    fontFamily = fonts.pixel,
                    fontSize = 11.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Daily Bar Chart (days 1..daysInMonth)
        DailyBarChart(
            yearMonth = yearMonth,
            today = today,
            dailyTotals = dailyTotals,
            selectedDayIndex = selectedDayIndex,
            onSelectDay = { idx ->
                selectedDayIndex = if (selectedDayIndex == idx) null else idx
            }
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Chart X-axis labels: 1 | 15 | lastDay
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "1",
                color = AppColors.TextSecondary,
                fontFamily = fonts.pixel,
                fontSize = 11.sp
            )
            Text(
                text = "15",
                color = AppColors.TextSecondary,
                fontFamily = fonts.pixel,
                fontSize = 11.sp
            )
            Text(
                text = daysInMonth.toString(),
                color = AppColors.TextSecondary,
                fontFamily = fonts.pixel,
                fontSize = 11.sp
            )
        }

        Spacer(modifier = Modifier.height(26.dp))

        // BY KIND
        Text(
            text = "BY KIND",
            color = AppColors.TextSecondary,
            fontFamily = fonts.pixel,
            fontSize = 11.sp,
            letterSpacing = 1.sp
        )

        Spacer(modifier = Modifier.height(14.dp))

        if (byCategory.isEmpty()) {
            Text(
                text = "No expenses in ${Formatters.italianMonthLower(yearMonth.month)}.",
                color = AppColors.TextMuted,
                fontFamily = fonts.mono,
                fontSize = 14.sp,
                modifier = Modifier.padding(vertical = 12.dp)
            )
        } else {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                byCategory.forEach { (category, cents) ->
                    CategoryBreakdownRow(
                        category = category,
                        amountCents = cents,
                        fraction = (cents.toFloat() / maxCategoryCents.toFloat()).coerceIn(0.03f, 1f)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // SET A MONTHLY BUDGET button
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .border(1.5.dp, AppColors.BorderBright)
                .clickable { showBudgetDialog = true },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (monthlyBudgetCents != null && monthlyBudgetCents > 0L) {
                    "MONTHLY BUDGET: ${Formatters.formatCents(monthlyBudgetCents)}"
                } else {
                    "SET A MONTHLY BUDGET"
                },
                color = AppColors.TextPrimary,
                fontFamily = fonts.pixel,
                fontSize = 12.sp,
                letterSpacing = 1.sp
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // EXPORT TO A SPREADSHEET button
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .border(1.5.dp, AppColors.BorderBright)
                .clickable { onExportCsv(yearMonth, monthExpenses) },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "EXPORT TO A SPREADSHEET",
                color = AppColors.TextPrimary,
                fontFamily = fonts.pixel,
                fontSize = 12.sp,
                letterSpacing = 1.sp
            )
        }

        Spacer(modifier = Modifier.height(22.dp))

        Text(
            text = "Kept on this phone only.",
            color = AppColors.TextSecondary,
            fontFamily = fonts.mono,
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(28.dp))
    }

    if (showBudgetDialog) {
        BudgetDialog(
            currentBudgetCents = monthlyBudgetCents,
            onDismiss = { showBudgetDialog = false },
            onSave = { newBudget ->
                showBudgetDialog = false
                onSetBudget(yearMonth, newBudget)
            }
        )
    }
}

@Composable
private fun DailyBarChart(
    yearMonth: YearMonth,
    today: LocalDate,
    dailyTotals: LongArray,
    selectedDayIndex: Int?,
    onSelectDay: (Int) -> Unit
) {
    val count = dailyTotals.size
    val maxVal = dailyTotals.maxOrNull()?.coerceAtLeast(1L) ?: 1L
    val currentMonth = YearMonth.from(today)

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(92.dp)
            .pointerInput(count) {
                detectTapGestures { offset ->
                    val slotWidth = size.width.toFloat() / count.toFloat()
                    val index = (offset.x / slotWidth).toInt().coerceIn(0, count - 1)
                    onSelectDay(index)
                }
            }
    ) {
        val gap = 2.dp.toPx()
        val totalGaps = gap * (count - 1)
        val barWidth = ((size.width - totalGaps) / count.toFloat()).coerceAtLeast(1f)
        val minTickHeight = 2.dp.toPx()
        val maxBarHeight = size.height

        for (i in 0 until count) {
            val value = dailyTotals[i]
            val dayDate = yearMonth.atDay(i + 1)
            val isFuture = yearMonth == currentMonth && dayDate.isAfter(today)
            val x = i * (barWidth + gap)

            if (value > 0L) {
                val h = ((value.toFloat() / maxVal.toFloat()) * maxBarHeight)
                    .coerceAtLeast(6.dp.toPx())
                val color = if (selectedDayIndex == i) AppColors.TextPrimary else AppColors.BarFill
                drawRect(
                    color = color,
                    topLeft = Offset(x, size.height - h),
                    size = Size(barWidth, h)
                )
            } else {
                val tickColor = when {
                    selectedDayIndex == i -> AppColors.TextPrimary
                    isFuture -> AppColors.TickFuture
                    else -> AppColors.TickPast
                }
                drawRect(
                    color = tickColor,
                    topLeft = Offset(x, size.height - minTickHeight),
                    size = Size(barWidth, minTickHeight)
                )
            }
        }
    }
}

@Composable
private fun CategoryBreakdownRow(
    category: ExpenseCategory,
    amountCents: Long,
    fraction: Float
) {
    val fonts = LocalAppFonts.current

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CategoryPixelIcon(
            category = category,
            color = AppColors.TextPrimary,
            size = 15.dp
        )
        Spacer(modifier = Modifier.width(14.dp))
        Text(
            text = category.label,
            color = AppColors.TextPrimary,
            fontFamily = fonts.mono,
            fontSize = 15.sp,
            modifier = Modifier.width(66.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Box(
            modifier = Modifier
                .weight(1f)
                .height(13.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction)
                    .fillMaxHeight()
                    .background(AppColors.BarFill)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = Formatters.formatCents(amountCents),
            color = AppColors.TextPrimary,
            fontFamily = fonts.pixel,
            fontSize = 13.sp,
            textAlign = TextAlign.End,
            modifier = Modifier.width(68.dp)
        )
    }
}

@Composable
private fun BudgetDialog(
    currentBudgetCents: Long?,
    onDismiss: () -> Unit,
    onSave: (Long?) -> Unit
) {
    val fonts = LocalAppFonts.current
    var input by remember {
        mutableStateOf(
            if (currentBudgetCents != null && currentBudgetCents > 0L) {
                Formatters.centsToEditableString(currentBudgetCents)
            } else {
                ""
            }
        )
    }

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(AppColors.Background)
                .border(1.5.dp, AppColors.BorderBright)
                .padding(20.dp)
        ) {
            Text(
                text = "MONTHLY BUDGET",
                color = AppColors.TextPrimary,
                fontFamily = fonts.pixel,
                fontSize = 13.sp,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(14.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.5.dp, AppColors.BorderBright)
                    .padding(horizontal = 14.dp, vertical = 12.dp)
            ) {
                if (input.isEmpty()) {
                    Text(
                        text = "e.g. 300,00",
                        color = AppColors.TextMuted,
                        fontFamily = fonts.mono,
                        fontSize = 16.sp
                    )
                }
                BasicTextField(
                    value = input,
                    onValueChange = { raw ->
                        val cleaned = raw.filter { it.isDigit() || it == ',' || it == '.' }
                        input = cleaned
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    cursorBrush = SolidColor(AppColors.TextPrimary),
                    textStyle = TextStyle(
                        color = AppColors.TextPrimary,
                        fontFamily = fonts.pixel,
                        fontSize = 18.sp
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .border(1.5.dp, AppColors.BorderMuted)
                        .clickable { onSave(null) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "CLEAR",
                        color = AppColors.TextSecondary,
                        fontFamily = fonts.pixel,
                        fontSize = 11.sp
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .background(AppColors.SolidButtonBg)
                        .clickable {
                            val cents = Formatters.parseInputToCents(input)
                            onSave(if (cents > 0L) cents else null)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "SAVE",
                        color = AppColors.SolidButtonText,
                        fontFamily = fonts.pixel,
                        fontSize = 11.sp
                    )
                }
            }
        }
    }
}
