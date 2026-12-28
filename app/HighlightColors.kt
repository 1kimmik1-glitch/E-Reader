package com.yourname.ibooksclone.ui.reader

import androidx.compose.ui.graphics.Color

enum class HighlightColor(val label: String, val hex: String, val composeColor: Color) {
    YELLOW("Yellow", "#FFF59D", Color(0xFFFFF59D)),
    GREEN("Green", "#A5D6A7", Color(0xFFA5D6A7)),
    BLUE("Blue", "#90CAF9", Color(0xFF90CAF9)),
    PINK("Pink", "#F48FB1", Color(0xFFF48FB1)),
    PURPLE("Purple", "#CE93D8", Color(0xFFCE93D8))
}
