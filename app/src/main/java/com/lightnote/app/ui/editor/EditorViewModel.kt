package com.lightnote.app.ui.editor

import androidx.lifecycle.*
import com.lightnote.app.data.local.entity.Note
import com.lightnote.app.data.local.entity.Tag
import com.lightnote.app.data.repository.NoteRepository
import com.lightnote.app.data.repository.TagRepository
import kotlinx.coroutines.launch
import org.json.JSONArray

class EditorViewModel(
    private val noteRepository: NoteRepository,
    private val tagRepository: TagRepository
) : ViewModel() {

    private val _currentNoteId = MutableLiveData<Long>(-1L)

    val currentNote: LiveData<Note?> = _currentNoteId.switchMap { id ->
        if (id == -1L) MutableLiveData(null)
        else noteRepository.getByIdLive(id)
    }

    val allTags: LiveData<List<Tag>> = tagRepository.allTags

    private val _noteTags = MutableLiveData<List<Tag>>(emptyList())
    val noteTags: LiveData<List<Tag>> = _noteTags

    fun loadNote(id: Long) {
        _currentNoteId.value = id
    }

    suspend fun insertNote(note: Note): Long {
        return noteRepository.insert(note)
    }

    fun updateNote(note: Note) {
        viewModelScope.launch {
            noteRepository.update(note)
        }
    }

    fun toggleFavorite(id: Long, isFavorite: Boolean) {
        viewModelScope.launch {
            noteRepository.toggleFavorite(id, isFavorite)
        }
    }

    fun togglePin(id: Long, isPinned: Boolean) {
        viewModelScope.launch {
            noteRepository.togglePin(id, isPinned)
        }
    }

    fun toggleLock(id: Long, isLocked: Boolean) {
        viewModelScope.launch {
            noteRepository.toggleLock(id, isLocked)
        }
    }

    fun moveToTrash(id: Long) {
        viewModelScope.launch {
            noteRepository.moveToTrash(id)
        }
    }

    fun updateColor(id: Long, colorIndex: Int) {
        viewModelScope.launch {
            noteRepository.updateColor(id, colorIndex)
        }
    }

    fun loadNoteTags(tagIdsJson: String) {
        viewModelScope.launch {
            val tagIds = parseTagIds(tagIdsJson)
            val tags = tagIds.mapNotNull { id -> tagRepository.getById(id) }
            _noteTags.value = tags
        }
    }

    fun addTagToCurrentNote(tagId: Long) {
        val note = currentNote.value ?: return
        val currentTagIds = parseTagIds(note.tagIds).toMutableList()
        if (!currentTagIds.contains(tagId)) {
            currentTagIds.add(tagId)
            viewModelScope.launch {
                noteRepository.update(note.copy(tagIds = JSONArray(currentTagIds).toString()))
            }
        }
    }

    fun removeTagFromCurrentNote(tagId: Long) {
        val note = currentNote.value ?: return
        val currentTagIds = parseTagIds(note.tagIds).toMutableList()
        if (currentTagIds.remove(tagId)) {
            viewModelScope.launch {
                noteRepository.update(note.copy(tagIds = JSONArray(currentTagIds).toString()))
            }
        }
    }

    fun createTag(name: String, colorIndex: Int) {
        viewModelScope.launch {
            val tagId = tagRepository.insert(Tag(name = name, colorIndex = colorIndex))
            addTagToCurrentNote(tagId)
        }
    }

    private fun parseTagIds(json: String): List<Long> {
        if (json.isBlank()) return emptyList()
        return try {
            val array = JSONArray(json)
            (0 until array.length()).map { array.getLong(it) }
        } catch (e: Exception) {
            emptyList()
        }
    }
}

class EditorViewModelFactory(
    private val noteRepository: NoteRepository,
    private val tagRepository: TagRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(EditorViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return EditorViewModel(noteRepository, tagRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
