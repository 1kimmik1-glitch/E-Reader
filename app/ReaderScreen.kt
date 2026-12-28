package com.yourname.ibooksclone.ui.reader

import android.app.Activity
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.yourname.ibooksclone.ui.theme.ReadingThemeType
import com.yourname.ibooksclone.ui.theme.getReaderTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReaderScreen(
    bookTitle: String,
    bookContent: String, // Feed Readium Navigator composable here for EPUB/PDF, or Text for TXT
    progress: Float,
    isBookmarked: Boolean,
    onToggleBookmark: () -> Unit,
    onProgressChange: (Float) -> Unit,
    onToggleTts: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenAnnotationsSheet: () -> Unit,
    onBack: () -> Unit
) {
    var isFullScreen by remember { mutableStateOf(false) }
    var selectedTheme by remember { mutableStateOf(ReadingThemeType.ORIGINAL) }
    var fontSizeSp by remember { mutableFloatStateOf(18f) }
    var showAppearanceSheet by remember { mutableStateOf(false) }

    val isDark = isSystemInDarkTheme()
    val themeStyle = getReaderTheme(selectedTheme, isDark)

    // Hide/Show Android System Status & Navigation Bars in Full Screen Mode
    val view = LocalView.current
    LaunchedEffect(isFullScreen) {
        val window = (view.context as? Activity)?.window ?: return@LaunchedEffect
        val controller = WindowCompat.getInsetsController(window, view)
        if (isFullScreen) {
            controller.hide(WindowInsetsCompat.Type.systemBars())
            controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        } else {
            controller.show(WindowInsetsCompat.Type.systemBars())
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(themeStyle.backgroundColor)
            .clickable { isFullScreen = !isFullScreen } // Tap center to toggle full-screen
    ) {
        // Main Reading Surface
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = if (isFullScreen) 24.dp else 64.dp)
        ) {
            Text(
                text = bookContent,
                color = themeStyle.textColor,
                fontFamily = themeStyle.fontFamily,
                fontSize = fontSizeSp.sp,
                lineHeight = (fontSizeSp * themeStyle.lineHeightMultiplier).sp
            )
        }

        // Invisible Top-Right Tap Zone for Quick Bookmarking
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .size(80.dp)
                .clickable { onToggleBookmark() },
            contentAlignment = Alignment.Center
        ) {
            if (isBookmarked || !isFullScreen) {
                Icon(
                    imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                    contentDescription = "Bookmark",
                    tint = if (isBookmarked) Color(0xFFFF3B30) else themeStyle.textColor.copy(alpha = 0.5f)
                )
            }
        }

        // Top Navigation Bar (Hidden in Full Screen)
        AnimatedVisibility(visible = !isFullScreen, modifier = Modifier.align(Alignment.TopCenter)) {
            TopAppBar(
                title = { Text(bookTitle, maxLines = 1) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back") }
                },
                actions = {
                    IconButton(onClick = onOpenAnnotationsSheet) { Icon(Icons.Default.Bookmarks, "Saved Notes") }
                    IconButton(onClick = onOpenSearch) { Icon(Icons.Default.Search, "Search") }
                    IconButton(onClick = onToggleTts) { Icon(Icons.Default.RecordVoiceOver, "Read Aloud") }
                    IconButton(onClick = { showAppearanceSheet = true }) { Icon(Icons.Default.TextFields, "Themes & Font") }
                }
            )
        }

        // Bottom Progress Bar (Hidden in Full Screen)
        AnimatedVisibility(visible = !isFullScreen, modifier = Modifier.align(Alignment.BottomCenter)) {
            Surface(tonalElevation = 3.dp, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                    Slider(value = progress, onValueChange = onProgressChange)
                    Text(
                        text = "${(progress * 100).toInt()}% read",
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                }
            }
        }

        // Themes & Typography Modal Sheet (Apple Books Style)
        if (showAppearanceSheet) {
            ModalBottomSheet(onDismissRequest = { showAppearanceSheet = false }) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text("Themes & Settings", style = MaterialTheme.typography.titleMedium)

                    // Font Size Adjuster
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Letter Size: ${fontSizeSp.toInt()}pt", modifier = Modifier.weight(1f))
                        OutlinedButton(onClick = { if (fontSizeSp > 12f) fontSizeSp -= 2f }) { Text("A-") }
                        Spacer(Modifier.width(8.dp))
                        OutlinedButton(onClick = { if (fontSizeSp < 36f) fontSizeSp += 2f }) { Text("A+") }
                    }

                    // 6 Apple Books Themes Grid
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ReadingThemeType.entries.take(3).forEach { theme ->
                            FilterChip(
                                selected = selectedTheme == theme,
                                onClick = { selectedTheme = theme },
                                label = { Text(theme.displayName) }
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ReadingThemeType.entries.drop(3).forEach { theme ->
                            FilterChip(
                                selected = selectedTheme == theme,
                                onClick = { selectedTheme = theme },
                                label = { Text(theme.displayName) }
                            )
                        }
                    }
                }
            }
        }
    }
}
