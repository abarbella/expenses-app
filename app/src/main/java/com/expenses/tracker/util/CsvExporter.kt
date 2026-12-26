package com.expenses.tracker.util

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.expenses.tracker.model.Expense
import java.io.File
import java.time.YearMonth

object CsvExporter {

    fun exportMonthCsv(context: Context, yearMonth: YearMonth, expenses: List<Expense>) {
        val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val fileName = "expenses_${yearMonth.year}_${yearMonth.monthValue.toString().padStart(2, '0')}.csv"
        val file = File(exportDir, fileName)

        val sb = StringBuilder()
        // UTF-8 BOM for Excel compatibility
        sb.append('\uFEFF')
        sb.appendLine("Data;Categoria;Nota;Importo (EUR)")

        val sorted = expenses.sortedWith(compareBy<Expense> { it.date }.thenBy { it.createdAt })
        var totalCents = 0L
        for (expense in sorted) {
            totalCents += expense.amountCents
            val safeNote = expense.note.replace("\"", "\"\"")
            val amountStr = Formatters.formatCents(expense.amountCents)
            sb.appendLine("${expense.date};${expense.category.label};\"$safeNote\";$amountStr")
        }
        sb.appendLine("TOTALE;;;${Formatters.formatCents(totalCents)}")

        file.writeText(sb.toString(), Charsets.UTF_8)

        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )

        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "Expenses ${Formatters.italianMonthLower(yearMonth.month)} ${yearMonth.year}")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        context.startActivity(
            Intent.createChooser(shareIntent, "Export spreadsheet")
        )
    }
}
