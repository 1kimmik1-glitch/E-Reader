package com.yourname.ibooksclone.ui.reader

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.drawable.GradientDrawable
import android.view.ActionMode
import android.view.Menu
import android.view.MenuItem
import androidx.compose.ui.graphics.toArgb
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.readium.r2.navigator.SelectableNavigator
import org.readium.r2.shared.publication.Locator

class ReaderSelectionActionMode(
    private val context: Context,
    private val navigator: SelectableNavigator,
    private val scope: CoroutineScope,
    private val onSaveHighlight: (locator: Locator, text: String, colorHex: String) -> Unit,
    private val onDefineWord: (word: String) -> Unit
) : ActionMode.Callback {

    override fun onCreateActionMode(mode: ActionMode, menu: Menu): Boolean {
        // Add the 5 Highlighter Color Swatches
        HighlightColor.entries.forEachIndexed { index, color ->
            val item = menu.add(Menu.NONE, index + 100, index, color.label)
            item.setShowAsAction(MenuItem.SHOW_AS_ACTION_ALWAYS)
            item.icon = createColorDotDrawable(color.composeColor.toArgb())
        }

        // Add Dictionary Lookup ("Define")
        menu.add(Menu.NONE, 201, 10, "Define")
            .setShowAsAction(MenuItem.SHOW_AS_ACTION_IF_ROOM)

        // Add Copy
        menu.add(Menu.NONE, 202, 11, "Copy")
            .setShowAsAction(MenuItem.SHOW_AS_ACTION_IF_ROOM)

        return true
    }

    override fun onPrepareActionMode(mode: ActionMode, menu: Menu): Boolean = false

    override fun onActionItemClicked(mode: ActionMode, item: MenuItem): Boolean {
        scope.launch {
            val selection = navigator.currentSelection() ?: return@launch
            val selectedText = selection.locator.text.highlight ?: ""

            when (item.itemId) {
                in 100..104 -> {
                    val chosenColor = HighlightColor.entries[item.itemId - 100]
                    onSaveHighlight(selection.locator, selectedText, chosenColor.hex)
                    navigator.clearSelection()
                    mode.finish()
                }
                201 -> {
                    onDefineWord(selectedText.trim())
                    navigator.clearSelection()
                    mode.finish()
                }
                202 -> {
                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    clipboard.setPrimaryClip(ClipData.newPlainText("Book Quote", selectedText))
                    navigator.clearSelection()
                    mode.finish()
                }
            }
        }
        return true
    }

    override fun onDestroyActionMode(mode: ActionMode) {}

    private fun createColorDotDrawable(argbColor: Int): GradientDrawable {
        return GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(argbColor)
            setStroke(3, android.graphics.Color.DKGRAY)
            setSize(56, 56)
        }
    }
}
