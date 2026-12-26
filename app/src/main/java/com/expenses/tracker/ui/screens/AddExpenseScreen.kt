package com.expenses.tracker.ui.screens

import android.app.DatePickerDialog
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.expenses.tracker.model.Expense
import com.expenses.tracker.model.ExpenseCategory
import com.expenses.tracker.ui.components.CategoryPixelIcon
import com.expenses.tracker.ui.components.PixelBackChevron
import com.expenses.tracker.ui.components.PixelBackspaceIcon
import com.expenses.tracker.ui.components.PixelEuroIcon
import com.expenses.tracker.ui.theme.AppColors
import com.expenses.tracker.ui.theme.LocalAppFonts
import com.expenses.tracker.util.Formatters
import java.time.LocalDate

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AddExpenseScreen(
    today: LocalDate,
    editingExpense: Expense?,
    onBack: () -> Unit,
    onSave: (amountCents: Long, category: ExpenseCategory, note: String, date: LocalDate) -> Unit
) {
    val fonts = LocalAppFonts.current
    val context = LocalContext.current

    var amountInput by remember(editingExpense) {
        mutableStateOf(
            if (editingExpense != null) Formatters.centsToEditableString(editingExpense.amountCents)
            else ""
        )
    }
    var selectedCategory by remember(editingExpense) {
        mutableStateOf(editingExpense?.category ?: ExpenseCategory.FOOD)
    }
    var note by remember(editingExpense) {
        mutableStateOf(editingExpense?.note ?: "")
    }
    var selectedDate by remember(editingExpense) {
        mutableStateOf(editingExpense?.date ?: today)
    }

    val amountCents = remember(amountInput) { Formatters.parseInputToCents(amountInput) }
    val canSave = amountCents > 0L

    fun onKeyPress(key: String) {
        when (key) {
            "DEL" -> {
                if (amountInput.isNotEmpty()) {
                    amountInput = amountInput.dropLast(1)
                }
            }
            "," -> {
                if (!amountInput.contains(',')) {
                    amountInput = if (amountInput.isEmpty()) "0," else "$amountInput,"
                }
            }
            else -> {
                if (amountInput.contains(',')) {
                    val decimals = amountInput.substringAfter(',')
                    if (decimals.length < 2) {
                        amountInput += key
                    }
                } else {
                    if (amountInput == "0") {
                        amountInput = key
                    } else if (amountInput.length < 6) {
                        amountInput += key
                    }
                }
            }
        }
    }

    fun openDatePicker() {
        DatePickerDialog(
            context,
            { _, year, monthZeroBased, dayOfMonth ->
                selectedDate = LocalDate.of(year, monthZeroBased + 1, dayOfMonth)
            },
            selectedDate.year,
            selectedDate.monthValue - 1,
            selectedDate.dayOfMonth
        ).show()
    }

    val yesterday = today.minusDays(1)
    val isToday = selectedDate == today
    val isYesterday = selectedDate == yesterday
    val isCustomDate = !isToday && !isYesterday

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Background)
            .imePadding()
            .padding(horizontal = 20.dp)
    ) {
        Spacer(modifier = Modifier.height(14.dp))

        // Top bar: < Add (or < Edit)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onBack() }
                .padding(vertical = 8.dp)
        ) {
            PixelBackChevron(color = AppColors.TextPrimary, size = 18.dp)
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = if (editingExpense != null) "Edit" else "Add",
                color = AppColors.TextPrimary,
                fontFamily = fonts.mono,
                fontSize = 26.sp,
                fontWeight = FontWeight.Normal
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Amount Display Box
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(84.dp)
                .border(1.5.dp, AppColors.BorderBright)
                .padding(horizontal = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            PixelEuroIcon(
                color = AppColors.TextSecondary,
                size = 13.dp
            )
            Text(
                text = amountInput.ifEmpty { "0" },
                color = AppColors.TextPrimary,
                fontFamily = fonts.pixel,
                fontSize = 36.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        // WHAT FOR
        Text(
            text = "WHAT FOR",
            color = AppColors.TextSecondary,
            fontFamily = fonts.pixel,
            fontSize = 11.sp,
            letterSpacing = 1.sp
        )

        Spacer(modifier = Modifier.height(10.dp))

        // 6 Category Tiles Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            ExpenseCategory.entries.forEach { category ->
                val isSelected = selectedCategory == category
                val bgColor = if (isSelected) AppColors.SolidButtonBg else AppColors.Background
                val fgColor = if (isSelected) AppColors.SolidButtonText else AppColors.TextPrimary

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .aspectRatio(0.86f)
                        .background(bgColor)
                        .border(1.5.dp, AppColors.BorderBright)
                        .clickable { selectedCategory = category }
                        .padding(vertical = 6.dp, horizontal = 2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    CategoryPixelIcon(
                        category = category,
                        color = fgColor,
                        size = 16.dp
                    )
                    Spacer(modifier = Modifier.height(7.dp))
                    Text(
                        text = category.upperLabel,
                        color = fgColor,
                        fontFamily = fonts.pixel,
                        fontSize = 8.sp,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Note Input Field
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp)
        ) {
            if (note.isEmpty()) {
                Text(
                    text = "Note, optional",
                    color = AppColors.TextMuted,
                    fontFamily = fonts.mono,
                    fontSize = 18.sp
                )
            }
            BasicTextField(
                value = note,
                onValueChange = { note = it },
                singleLine = true,
                cursorBrush = SolidColor(AppColors.TextPrimary),
                textStyle = TextStyle(
                    color = AppColors.TextPrimary,
                    fontFamily = fonts.mono,
                    fontSize = 18.sp
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(AppColors.BorderMuted)
        )

        Spacer(modifier = Modifier.height(18.dp))

        // Date Toggle: TODAY | YESTERDAY (long-press YESTERDAY for custom date)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .border(1.5.dp, AppColors.BorderBright)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .background(if (isToday) AppColors.SolidButtonBg else AppColors.Background)
                    .clickable { selectedDate = today },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "TODAY",
                    color = if (isToday) AppColors.SolidButtonText else AppColors.TextPrimary,
                    fontFamily = fonts.pixel,
                    fontSize = 11.sp,
                    letterSpacing = 1.sp
                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .background(if (isYesterday || isCustomDate) AppColors.SolidButtonBg else AppColors.Background)
                    .combinedClickable(
                        onClick = { selectedDate = yesterday },
                        onLongClick = { openDatePicker() }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (isCustomDate) Formatters.formatDayHeader(selectedDate) else "YESTERDAY",
                    color = if (isYesterday || isCustomDate) AppColors.SolidButtonText else AppColors.TextPrimary,
                    fontFamily = fonts.pixel,
                    fontSize = 11.sp,
                    letterSpacing = 1.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Numeric Keypad (4x3 grid)
        val keyRows = listOf(
            listOf("1", "2", "3"),
            listOf("4", "5", "6"),
            listOf("7", "8", "9"),
            listOf(",", "0", "DEL")
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            keyRows.forEach { row ->
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    row.forEach { key ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .border(1.5.dp, AppColors.BorderBright)
                                .clickable { onKeyPress(key) },
                            contentAlignment = Alignment.Center
                        ) {
                            if (key == "DEL") {
                                PixelBackspaceIcon(
                                    color = AppColors.TextPrimary,
                                    size = 24.dp
                                )
                            } else {
                                Text(
                                    text = key,
                                    color = AppColors.TextPrimary,
                                    fontFamily = fonts.pixel,
                                    fontSize = 20.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Bottom Submit Button
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .background(if (canSave) AppColors.SolidButtonBg else AppColors.Background)
                .border(1.5.dp, AppColors.BorderBright)
                .clickable(enabled = canSave) {
                    onSave(amountCents, selectedCategory, note, selectedDate)
                },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = when {
                    !canSave -> "TYPE THE AMOUNT"
                    editingExpense != null -> "SAVE CHANGES"
                    else -> "ADD ${Formatters.formatCents(amountCents)}"
                },
                color = if (canSave) AppColors.SolidButtonText else AppColors.TextPrimary,
                fontFamily = fonts.pixel,
                fontSize = 13.sp,
                letterSpacing = 1.sp
            )
        }

        Spacer(modifier = Modifier.height(18.dp))
    }
}
