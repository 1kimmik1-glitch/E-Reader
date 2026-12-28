package com.yourname.ibooksclone.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class CollectionType { ALL, FAVORITES, TO_READ, HAVE_READ }

@Entity(tableName = "books")
data class BookEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val author: String,
    val fileUri: String,
    val fileType: String, // "EPUB", "PDF", "TXT"
    val coverPath: String?,
    val shelfName: String = "General",
    val isFavorite: Boolean = false,
    val readingStatus: String = "TO_READ", // "TO_READ", "READING", "HAVE_READ"
    val lastReadTimestamp: Long = 0L,
    val modifiedTimestamp: Long = System.currentTimeMillis(),
    val progressPercent: Float = 0f,
    val lastLocatorJson: String? = null
)

@Entity(tableName = "annotations")
data class AnnotationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val bookId: Long,
    val type: String, // "BOOKMARK" or "HIGHLIGHT"
    val locatorJson: String,
    val highlightedText: String? = null,
    val colorHex: String? = null, // e.g. "#FFF59D" (Yellow), "#A5D6A7" (Green), "#F48FB1" (Pink), "#90CAF9" (Blue)
    val createdAt: Long = System.currentTimeMillis()
)
