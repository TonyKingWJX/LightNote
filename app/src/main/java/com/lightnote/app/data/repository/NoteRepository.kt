package com.lightnote.app.data.repository

import androidx.lifecycle.LiveData
import com.lightnote.app.data.local.dao.NoteDao
import com.lightnote.app.data.local.entity.Note

class NoteRepository(private val noteDao: NoteDao) {

    // ========== All Notes ==========

    val allNotes: LiveData<List<Note>> = noteDao.getAllNotes()
    val favoriteNotes: LiveData<List<Note>> = noteDao.getFavoriteNotes()
    val trashedNotes: LiveData<List<Note>> = noteDao.getTrashedNotes()
    val activeNoteCount: LiveData<Int> = noteDao.getActiveNoteCount()
    val favoriteNoteCount: LiveData<Int> = noteDao.getFavoriteNoteCount()
    val totalWordCount: LiveData<Int?> = noteDao.getTotalWordCount()

    // ========== CRUD ==========

    suspend fun insert(note: Note): Long {
        val now = System.currentTimeMillis()
        val wordCount = countWords(note.title + " " + note.content)
        val noteWithMeta = note.copy(
            createdAt = if (note.createdAt == 0L) now else note.createdAt,
            updatedAt = now,
            wordCount = wordCount
        )
        return noteDao.insertNote(noteWithMeta)
    }

    suspend fun update(note: Note) {
        val wordCount = countWords(note.title + " " + note.content)
        noteDao.updateNote(note.copy(updatedAt = System.currentTimeMillis(), wordCount = wordCount))
    }

    suspend fun delete(note: Note) {
        noteDao.deleteNote(note)
    }

    suspend fun deleteById(id: Long) {
        noteDao.deleteById(id)
    }

    suspend fun getById(id: Long): Note? {
        return noteDao.getNoteById(id)
    }

    fun getByIdLive(id: Long): LiveData<Note?> {
        return noteDao.getNoteByIdLive(id)
    }

    // ========== Search ==========

    fun searchNotes(query: String): LiveData<List<Note>> {
        return noteDao.searchNotes(query)
    }

    fun getNotesByTag(tagId: Long): LiveData<List<Note>> {
        return noteDao.getNotesByTag(tagId.toString())
    }

    // ========== Favorites ==========

    suspend fun toggleFavorite(id: Long, isFavorite: Boolean) {
        noteDao.updateFavorite(id, isFavorite)
    }

    // ========== Lock ==========

    suspend fun toggleLock(id: Long, isLocked: Boolean) {
        noteDao.updateLocked(id, isLocked)
    }

    // ========== Pin ==========

    suspend fun togglePin(id: Long, isPinned: Boolean) {
        noteDao.updatePinned(id, isPinned)
    }

    // ========== Color ==========

    suspend fun updateColor(id: Long, colorIndex: Int) {
        noteDao.updateColor(id, colorIndex)
    }

    // ========== Trash ==========

    suspend fun moveToTrash(id: Long) {
        noteDao.moveToTrash(id)
    }

    suspend fun restoreFromTrash(id: Long) {
        noteDao.restoreFromTrash(id)
    }

    suspend fun emptyTrash() {
        noteDao.emptyTrash()
    }

    suspend fun deleteExpiredTrash(days: Int = 30) {
        val beforeTimestamp = System.currentTimeMillis() - (days * 24 * 60 * 60 * 1000L)
        noteDao.deleteExpiredTrash(beforeTimestamp)
    }

    // ========== Widget ==========

    suspend fun getWidgetNote(): Note? {
        return noteDao.getPinnedNoteForWidget() ?: noteDao.getLatestNoteForWidget()
    }

    // ========== Recent ==========

    suspend fun getRecentNotes(limit: Int = 5): List<Note> {
        return noteDao.getRecentNotes(limit)
    }

    // ========== Sorting ==========

    fun getAllNotesSortedByTitle(): LiveData<List<Note>> {
        return noteDao.getAllNotesSortedByTitle()
    }

    fun getAllNotesSortedByCreated(): LiveData<List<Note>> {
        return noteDao.getAllNotesSortedByCreated()
    }

    // ========== Helpers ==========

    private fun countWords(text: String): Int {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return 0
        // Handle Chinese characters (count each as one word)
        val chineseCharCount = trimmed.count { it in '一'..'鿿' }
        // English words
        val englishText = trimmed.replace(Regex("[一-鿿]"), " ")
        val englishWordCount = englishText.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }.size
        return chineseCharCount + englishWordCount
    }
}
