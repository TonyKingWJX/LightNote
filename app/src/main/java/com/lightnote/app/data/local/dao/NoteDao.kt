package com.lightnote.app.data.local.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.lightnote.app.data.local.entity.Note

@Dao
interface NoteDao {

    // ========== Query Operations ==========

    @Query("SELECT * FROM notes WHERE is_in_trash = 0 ORDER BY is_pinned DESC, updated_at DESC")
    fun getAllNotes(): LiveData<List<Note>>

    @Query("SELECT * FROM notes WHERE is_in_trash = 0 AND is_favorite = 1 ORDER BY is_pinned DESC, updated_at DESC")
    fun getFavoriteNotes(): LiveData<List<Note>>

    @Query("SELECT * FROM notes WHERE is_in_trash = 1 ORDER BY updated_at DESC")
    fun getTrashedNotes(): LiveData<List<Note>>

    @Query("SELECT * FROM notes WHERE id = :id")
    suspend fun getNoteById(id: Long): Note?

    @Query("SELECT * FROM notes WHERE id = :id")
    fun getNoteByIdLive(id: Long): LiveData<Note?>

    @Query("""
        SELECT * FROM notes 
        WHERE is_in_trash = 0 
        AND (title LIKE '%' || :query || '%' OR content LIKE '%' || :query || '%')
        ORDER BY is_pinned DESC, updated_at DESC
    """)
    fun searchNotes(query: String): LiveData<List<Note>>

    @Query("""
        SELECT * FROM notes 
        WHERE is_in_trash = 0 
        AND tag_ids LIKE '%' || :tagId || '%'
        ORDER BY is_pinned DESC, updated_at DESC
    """)
    fun getNotesByTag(tagId: String): LiveData<List<Note>>

    @Query("SELECT * FROM notes WHERE is_in_trash = 0 ORDER BY is_pinned DESC, title ASC")
    fun getAllNotesSortedByTitle(): LiveData<List<Note>>

    @Query("SELECT * FROM notes WHERE is_in_trash = 0 ORDER BY is_pinned DESC, created_at DESC")
    fun getAllNotesSortedByCreated(): LiveData<List<Note>>

    // ========== Insert Operations ==========

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: Note): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotes(notes: List<Note>)

    // ========== Update Operations ==========

    @Update
    suspend fun updateNote(note: Note)

    @Query("UPDATE notes SET is_favorite = :isFavorite WHERE id = :id")
    suspend fun updateFavorite(id: Long, isFavorite: Boolean)

    @Query("UPDATE notes SET is_locked = :isLocked WHERE id = :id")
    suspend fun updateLocked(id: Long, isLocked: Boolean)

    @Query("UPDATE notes SET is_pinned = :isPinned WHERE id = :id")
    suspend fun updatePinned(id: Long, isPinned: Boolean)

    @Query("UPDATE notes SET color_index = :colorIndex WHERE id = :id")
    suspend fun updateColor(id: Long, colorIndex: Int)

    // ========== Delete Operations ==========

    @Delete
    suspend fun deleteNote(note: Note)

    @Query("DELETE FROM notes WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("UPDATE notes SET is_in_trash = 1, deleted_at = :timestamp WHERE id = :id")
    suspend fun moveToTrash(id: Long, timestamp: Long = System.currentTimeMillis())

    @Query("UPDATE notes SET is_in_trash = 0, deleted_at = NULL WHERE id = :id")
    suspend fun restoreFromTrash(id: Long)

    @Query("DELETE FROM notes WHERE is_in_trash = 1 AND deleted_at < :beforeTimestamp")
    suspend fun deleteExpiredTrash(beforeTimestamp: Long)

    @Query("DELETE FROM notes WHERE is_in_trash = 1")
    suspend fun emptyTrash()

    // ========== Widget ==========

    @Query("SELECT * FROM notes WHERE is_in_trash = 0 AND is_pinned = 1 ORDER BY updated_at DESC LIMIT 1")
    suspend fun getPinnedNoteForWidget(): Note?

    @Query("SELECT * FROM notes WHERE is_in_trash = 0 ORDER BY updated_at DESC LIMIT 1")
    suspend fun getLatestNoteForWidget(): Note?

    // ========== Stats ==========

    @Query("SELECT COUNT(*) FROM notes WHERE is_in_trash = 0")
    fun getActiveNoteCount(): LiveData<Int>

    @Query("SELECT COUNT(*) FROM notes WHERE is_in_trash = 0 AND is_favorite = 1")
    fun getFavoriteNoteCount(): LiveData<Int>

    @Query("SELECT SUM(word_count) FROM notes WHERE is_in_trash = 0")
    fun getTotalWordCount(): LiveData<Int?>

    @Query("SELECT * FROM notes WHERE is_in_trash = 0 ORDER BY updated_at DESC LIMIT :limit")
    suspend fun getRecentNotes(limit: Int = 5): List<Note>
}
