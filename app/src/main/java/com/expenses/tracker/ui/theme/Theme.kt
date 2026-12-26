package com.expenses.tracker.ui.theme

import android.content.Context
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.Typeface

object AppColors {
    val Background = Color(0xFF0F0F12)
    val Surface = Color(0xFF141418)
    val TextPrimary = Color(0xFFECECF0)
    val TextSecondary = Color(0xFF9A9AA3)
    val TextMuted = Color(0xFF7C7C86)
    val BorderBright = Color(0xFFE5E5EA)
    val BorderMuted = Color(0xFF52525C)
    val DottedDivider = Color(0xFF7B7B85)
    val SolidButtonBg = Color(0xFFE5E5E9)
    val SolidButtonText = Color(0xFF101014)
    val BarFill = Color(0xFFE4E4E9)
    val TickPast = Color(0xFFD2D2DA)
    val TickFuture = Color(0xFF45454E)
    val Danger = Color(0xFFE06C75)
}

data class AppFonts(
    val pixel: FontFamily,
    val mono: FontFamily
)

val LocalAppFonts = staticCompositionLocalOf {
    AppFonts(
        pixel = FontFamily.Monospace,
        mono = FontFamily.Monospace
    )
}

private fun loadAssetFont(context: Context, assetPath: String): FontFamily {
    return runCatching {
        val dir = assetPath.substringBeforeLast('/', "")
        val name = assetPath.substringAfterLast('/')
        val files = context.assets.list(dir)
        if (files != null && files.contains(name)) {
            val nativeTypeface = android.graphics.Typeface.createFromAsset(context.assets, assetPath)
            FontFamily(Typeface(nativeTypeface))
        } else {
            FontFamily.Monospace
        }
    }.getOrElse { FontFamily.Monospace }
}

private val DarkScheme = darkColorScheme(
    background = AppColors.Background,
    surface = AppColors.Surface,
    primary = AppColors.SolidButtonBg,
    onPrimary = AppColors.SolidButtonText,
    onBackground = AppColors.TextPrimary,
    onSurface = AppColors.TextPrimary
)

@Composable
fun ExpensesTheme(content: @Composable () -> Unit) {
    val context = LocalContext.current
    val fonts = remember(context) {
        AppFonts(
            pixel = loadAssetFont(context, "fonts/pixel.ttf"),
            mono = loadAssetFont(context, "fonts/mono.ttf")
        )
    }

    CompositionLocalProvider(LocalAppFonts provides fonts) {
        MaterialTheme(
            colorScheme = DarkScheme,
            content = content
        )
    }
}
