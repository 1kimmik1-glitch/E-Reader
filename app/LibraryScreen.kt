package com.yourname.ibooksclone.ui.library

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.yourname.ibooksclone.data.BookEntity
import com.yourname.ibooksclone.data.CollectionType

enum class SortOption { NAME, DATE_READ, MODIFIED_TIME }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryScreen(
    books: List<BookEntity>,
    onImportBookClick: () -> Unit,
    onOpenBook: (BookEntity) -> Unit
) {
    var selectedCollection by remember { mutableStateOf(CollectionType.ALL) }
    var sortBy by remember { mutableStateOf(SortOption.DATE_READ) }
    var showSortMenu by remember { mutableStateOf(false) }

    val filteredAndSortedBooks = remember(books, selectedCollection, sortBy) {
        books.filter { book ->
            when (selectedCollection) {
                CollectionType.ALL -> true
                CollectionType.FAVORITES -> book.isFavorite
                CollectionType.TO_READ -> book.readingStatus == "TO_READ"
                CollectionType.HAVE_READ -> book.readingStatus == "HAVE_READ"
            }
        }.sortedWith(
            when (sortBy) {
                SortOption.NAME -> compareBy { it.title.lowercase() }
                SortOption.DATE_READ -> compareByDescending { it.lastReadTimestamp }
                SortOption.MODIFIED_TIME -> compareByDescending { it.modifiedTimestamp }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Library") },
                actions = {
                    IconButton(onClick = { showSortMenu = true }) {
                        Icon(Icons.Default.Sort, contentDescription = "Sort")
                    }
                    DropdownMenu(expanded = showSortMenu, onDismissRequest = { showSortMenu = false }) {
                        DropdownMenuItem(text = { Text("Name") }, onClick = { sortBy = SortOption.NAME; showSortMenu = false })
                        DropdownMenuItem(text = { Text("Date Read") }, onClick = { sortBy = SortOption.DATE_READ; showSortMenu = false })
                        DropdownMenuItem(text = { Text("Modified Time") }, onClick = { sortBy = SortOption.MODIFIED_TIME; showSortMenu = false })
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onImportBookClick) {
                Icon(Icons.Default.Add, contentDescription = "Import Book")
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            // Collections Bar (All, Favorites, To Read, Have Read)
            ScrollableTabRow(selectedTabIndex = selectedCollection.ordinal, edgePadding = 16.dp) {
                CollectionType.entries.forEach { collection ->
                    Tab(
                        selected = selectedCollection == collection,
                        onClick = { selectedCollection = collection },
                        text = { Text(collection.name.replace("_", " ")) }
                    )
                }
            }

            // Bookshelves Grid
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(filteredAndSortedBooks) { book ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .clickable { onOpenBook(book) }
                    ) {
                        Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.SpaceBetween) {
                            Text(book.title, style = MaterialTheme.typography.titleSmall, maxLines = 3)
                            Text("${(book.progressPercent * 100).toInt()}%", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }
    }
}
