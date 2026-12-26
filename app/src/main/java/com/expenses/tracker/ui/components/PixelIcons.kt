package com.expenses.tracker.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.expenses.tracker.model.ExpenseCategory
import com.expenses.tracker.ui.theme.AppColors

@Composable
fun PixelMatrixIcon(
    grid: List<String>,
    color: Color,
    modifier: Modifier = Modifier,
    size: Dp = 16.dp
) {
    val rows = grid.size
    val cols = grid.maxOfOrNull { it.length } ?: 1
    Canvas(modifier = modifier.size(size)) {
        val cellW = this.size.width / cols.toFloat()
        val cellH = this.size.height / rows.toFloat()
        val cell = minOf(cellW, cellH)
        val offsetX = (this.size.width - cell * cols) / 2f
        val offsetY = (this.size.height - cell * rows) / 2f

        for (r in 0 until rows) {
            val rowStr = grid[r]
            for (c in rowStr.indices) {
                if (rowStr[c] == '#') {
                    drawRect(
                        color = color,
                        topLeft = Offset(offsetX + c * cell, offsetY + r * cell),
                        size = Size(cell + 0.4f, cell + 0.4f)
                    )
                }
            }
        }
    }
}

@Composable
fun CategoryPixelIcon(
    category: ExpenseCategory,
    color: Color,
    size: Dp = 16.dp,
    modifier: Modifier = Modifier
) {
    val grid = when (category) {
        ExpenseCategory.FOOD -> listOf(
            "..#.#.#..",
            "..#.#.#..",
            "..#.#.#..",
            "..#####..",
            "....#....",
            "....#....",
            "....#....",
            "....#....",
            "....#...."
        )
        ExpenseCategory.SHOP -> listOf(
            "...###...",
            "..#...#..",
            ".#######.",
            ".#.....#.",
            ".#.....#.",
            ".#.....#.",
            ".#.....#.",
            ".#######.",
            "........."
        )
        ExpenseCategory.TRAVEL -> listOf(
            "..#####..",
            ".#.....#.",
            ".#.###.#.",
            ".#.###.#.",
            ".#######.",
            ".#.#.#.#.",
            ".#######.",
            "..#...#..",
            "........."
        )
        ExpenseCategory.BILLS -> listOf(
            ".#######.",
            ".#.....#.",
            ".#.###.#.",
            ".#.....#.",
            ".#.###.#.",
            ".#.....#.",
            ".#.##..#.",
            ".#.....#.",
            ".#######."
        )
        ExpenseCategory.FUN -> listOf(
            "....#....",
            "....#....",
            "...###...",
            "#########",
            "..#####..",
            "..#####..",
            ".##...##.",
            ".#.....#.",
            "........."
        )
        ExpenseCategory.OTHER -> listOf(
            ".........",
            ".........",
            ".........",
            ".........",
            ".#.#.#.#.",
            ".........",
            ".........",
            ".........",
            "........."
        )
    }
    PixelMatrixIcon(grid = grid, color = color, size = size, modifier = modifier)
}

@Composable
fun PixelBackChevron(color: Color, size: Dp = 14.dp, modifier: Modifier = Modifier) {
    val grid = listOf(
        ".....#.",
        "....#..",
        "...#...",
        "..#....",
        "...#...",
        "....#..",
        ".....#."
    )
    PixelMatrixIcon(grid = grid, color = color, size = size, modifier = modifier)
}

@Composable
fun PixelForwardChevron(color: Color, size: Dp = 14.dp, modifier: Modifier = Modifier) {
    val grid = listOf(
        ".#.....",
        "..#....",
        "...#...",
        "....#..",
        "...#...",
        "..#....",
        ".#....."
    )
    PixelMatrixIcon(grid = grid, color = color, size = size, modifier = modifier)
}

@Composable
fun PixelEuroIcon(color: Color, size: Dp = 14.dp, modifier: Modifier = Modifier) {
    val grid = listOf(
        "...####..",
        "..#....#.",
        ".#####...",
        "..#......",
        ".#####...",
        "..#....#.",
        "...####.."
    )
    PixelMatrixIcon(grid = grid, color = color, size = size, modifier = modifier)
}

@Composable
fun PixelBackspaceIcon(color: Color, size: Dp = 22.dp, modifier: Modifier = Modifier) {
    val grid = listOf(
        "....#########",
        "...#........#",
        "..#..#...#..#",
        ".#....#.#...#",
        "#......#....#",
        ".#....#.#...#",
        "..#..#...#..#",
        "...#........#",
        "....#########"
    )
    PixelMatrixIcon(grid = grid, color = color, size = size, modifier = modifier)
}

@Composable
fun DottedDivider(
    color: Color = AppColors.DottedDivider,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(2.dp)
    ) {
        val dotSize = 1.6.dp.toPx()
        val gap = 3.2.dp.toPx()
        var x = 0f
        val y = (size.height - dotSize) / 2f
        while (x < size.width) {
            drawRect(
                color = color,
                topLeft = Offset(x, y),
                size = Size(dotSize, dotSize)
            )
            x += dotSize + gap
        }
    }
}
