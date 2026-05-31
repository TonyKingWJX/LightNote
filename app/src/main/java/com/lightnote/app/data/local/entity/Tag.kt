package com.lightnote.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tags")
data class Tag(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @ColumnInfo(name = "name")
    val name: String = "",

    @ColumnInfo(name = "color_index")
    val colorIndex: Int = 0,

    @ColumnInfo(name = "note_count")
    val noteCount: Int = 0,

    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis()
) {
    companion object {
        // Tag color palette
        val TAG_COLORS = listOf(
            "#EF4444",  // Red
            "#F97316",  // Orange
            "#F59E0B",  // Amber
            "#22C55E",  // Green
            "#14B8A6",  // Teal
            "#3B82F6",  // Blue
            "#6366F1",  // Indigo
            "#A855F7",  // Purple
            "#EC4899"   // Pink
        )

        fun getColor(colorIndex: Int): String {
            return TAG_COLORS.getOrElse(colorIndex) { TAG_COLORS[0] }
        }
    }
}
