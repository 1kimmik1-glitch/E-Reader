package com.yourname.ibooksclone.ui.reader

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp

data class TxtHighlightRange(
    val start: Int,
    val end: Int,
    val colorHex: String
)

@Composable
fun TxtHighlightReader(
    rawText: String,
    highlights: List<TxtHighlightRange>,
    textColor: Color,
    fontSize: TextUnit,
    lineHeight: TextUnit,
    onAddHighlight: (start: Int, end: Int, colorHex: String) -> Unit,
    onDefineWord: (String) -> Unit
) {
    var selectedRange by remember { mutableStateOf<IntRange?>(null) }

    // Apply all saved highlight spans onto the raw .txt string
    val annotatedText: AnnotatedString = remember(rawText, highlights, textColor) {
        buildAnnotatedString {
            append(rawText)
            highlights.forEach { h ->
                if (h.start in 0..rawText.length && h.end in h.start..rawText.length) {
                    addStyle(
                        style = SpanStyle(
                            background = Color(android.graphics.Color.parseColor(h.colorHex)).copy(alpha = 0.55f),
                            color = textColor
                        ),
                        start = h.start,
                        end = h.end
                    )
                }
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        SelectionContainer {
            Text(
                text = annotatedText,
                color = textColor,
                fontSize = fontSize,
                lineHeight = lineHeight,
                modifier = Modifier.fillMaxSize()
            )
        }

        // Floating Apple Books-style Color Picker Bar when text is selected
        selectedRange?.let { range ->
            Surface(
                shape = RoundedCornerShape(24.dp),
                shadowElevation = 6.dp,
                tonalElevation = 4.dp,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 72.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HighlightColor.entries.forEach { swatch ->
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .clip(CircleShape)
                                .background(swatch.composeColor)
                                .border(1.dp, Color.Gray, CircleShape)
                                .clickable {
                                    onAddHighlight(range.first, range.last, swatch.hex)
                                    selectedRange = null
                                }
                        )
                    }
                    VerticalDivider(modifier = Modifier.height(20.dp))
                    TextButton(onClick = {
                        val word = rawText.substring(range.first, range.last).trim()
                        onDefineWord(word)
                        selectedRange = null
                    }) {
                        Text("Define")
                    }
                }
            }
        }
    }
}
