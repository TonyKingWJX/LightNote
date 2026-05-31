package com.lightnote.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notes")
data class Note(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @ColumnInfo(name = "title")
    val title: String = "",

    @ColumnInfo(name = "content")
    val content: String = "",

    @ColumnInfo(name = "html_content")
    val htmlContent: String = "",

    @ColumnInfo(name = "is_favorite")
    val isFavorite: Boolean = false,

    @ColumnInfo(name = "is_locked")
    val isLocked: Boolean = false,

    @ColumnInfo(name = "is_pinned")
    val isPinned: Boolean = false,

    @ColumnInfo(name = "color_index")
    val colorIndex: Int = 0,

    @ColumnInfo(name = "image_paths")
    val imagePaths: String = "",  // JSON array of image paths

    @ColumnInfo(name = "tag_ids")
    val tagIds: String = "",  // JSON array of tag IDs

    @ColumnInfo(name = "word_count")
    val wordCount: Int = 0,

    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "updated_at")
    val updatedAt: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "deleted_at")
    val deletedAt: Long? = null,  // Soft delete

    @ColumnInfo(name = "is_in_trash")
    val isInTrash: Boolean = false
) {
    val isEmpty: Boolean
        get() = title.isBlank() && content.isBlank() && imagePaths.isBlank()

    val displayTitle: String
        get() = title.ifBlank { "无标题笔记" }

    val previewText: String
        get() {
            val cleanContent = content.replace(Regex("[#*_`~>\\[\\]()!-]"), "").trim()
            return if (cleanContent.length > 120) {
                cleanContent.take(120) + "..."
            } else {
                cleanContent
            }
        }

    companion object {
        // Note color palette indices
        val NOTE_COLORS = listOf(
            0, 1, 2, 3, 4, 5, 6, 7
        )
    }
}
