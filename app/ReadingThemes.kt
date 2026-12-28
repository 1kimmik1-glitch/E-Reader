package com.yourname.ibooksclone.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily

enum class ReadingThemeType(val displayName: String) {
    ORIGINAL("Original"),
    QUIET("Quiet"),
    PAPER("Paper"),
    BOLD("Bold"),
    CALM("Calm"),
    FOCUS("Focus")
}

data class ReaderStyleConfig(
    val backgroundColor: Color,
    val textColor: Color,
    val fontFamily: FontFamily,
    val lineHeightMultiplier: Float,
    val fontWeightBold: Boolean = false
)

fun getReaderTheme(theme: ReadingThemeType, isDarkMode: Boolean): ReaderStyleConfig {
    return when (theme) {
        ReadingThemeType.ORIGINAL -> if (isDarkMode) {
            ReaderStyleConfig(Color(0xFF000000), Color(0xFFE5E5EA), FontFamily.Serif, 1.4f)
        } else {
            ReaderStyleConfig(Color(0xFFFFFFFF), Color(0xFF1C1C1E), FontFamily.Serif, 1.4f)
        }
        ReadingThemeType.QUIET -> if (isDarkMode) {
            ReaderStyleConfig(Color(0xFF1C1C1E), Color(0xFFAEAEB2), FontFamily.Serif, 1.45f)
        } else {
            ReaderStyleConfig(Color(0xFFF2F2F7), Color(0xFF3A3A3C), FontFamily.Serif, 1.45f)
        }
        ReadingThemeType.PAPER -> if (isDarkMode) {
            ReaderStyleConfig(Color(0xFF24211D), Color(0xFFD6CEC2), FontFamily.Serif, 1.5f)
        } else {
            ReaderStyleConfig(Color(0xFFF7F2E7), Color(0xFF2C2721), FontFamily.Serif, 1.5f)
        }
        ReadingThemeType.BOLD -> if (isDarkMode) {
            ReaderStyleConfig(Color(0xFF121212), Color(0xFFFFFFFF), FontFamily.SansSerif, 1.4f, fontWeightBold = true)
        } else {
            ReaderStyleConfig(Color(0xFFFFFFFF), Color(0xFF000000), FontFamily.SansSerif, 1.4f, fontWeightBold = true)
        }
        ReadingThemeType.CALM -> if (isDarkMode) {
            ReaderStyleConfig(Color(0xFF262019), Color(0xFFE3D5C1), FontFamily.Serif, 1.55f)
        } else {
            ReaderStyleConfig(Color(0xFFF4ECD8), Color(0xFF3D3224), FontFamily.Serif, 1.55f)
        }
        ReadingThemeType.FOCUS -> if (isDarkMode) {
            ReaderStyleConfig(Color(0xFF0D0D0D), Color(0xFFD1D1D6), FontFamily.SansSerif, 1.65f)
        } else {
            ReaderStyleConfig(Color(0xFFFAFAFA), Color(0xFF1D1D1F), FontFamily.SansSerif, 1.65f)
        }
    }
}
