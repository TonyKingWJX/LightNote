package com.lightnote.app.ui.main

import androidx.lifecycle.*
import com.lightnote.app.data.local.entity.Note
import com.lightnote.app.data.repository.NoteRepository
import com.lightnote.app.data.repository.TagRepository
import kotlinx.coroutines.launch

class MainViewModel(
    private val noteRepository: NoteRepository,
    private val tagRepository: TagRepository
) : ViewModel() {

    private val _currentFilter = MutableLiveData(MainActivity.Filter.ALL)
    private val _searchQuery = MutableLiveData("")
    private val _sortMode = MutableLiveData(0)

    // Transform notes based on filter and search
    val notes: LiveData<List<Note>> = MediatorLiveData<List<Note>>().apply {
        fun update() {
            val filter = _currentFilter.value ?: MainActivity.Filter.ALL
            val query = _searchQuery.value ?: ""
            val sort = _sortMode.value ?: 0

            val source = when {
                query.isNotEmpty() -> noteRepository.searchNotes(query)
                filter == MainActivity.Filter.FAVORITES -> noteRepository.favoriteNotes
                sort == 2 -> noteRepository.getAllNotesSortedByTitle()
                sort == 3 -> noteRepository.getAllNotesSortedByTitle() // Will reverse in observer
                sort == 1 -> noteRepository.getAllNotesSortedByCreated() // asc
                else -> noteRepository.allNotes
            }

            addSource(source) { noteList ->
                value = when (sort) {
                    3 -> noteList?.reversed() ?: emptyList()
                    else -> noteList ?: emptyList()
                }
            }
        }
        update()
    }

    val noteCount: LiveData<Int> = noteRepository.activeNoteCount
    val favoriteNoteCount: LiveData<Int> = noteRepository.favoriteNoteCount
    val totalWordCount: LiveData<Int?> = noteRepository.totalWordCount

    fun setFilter(filter: MainActivity.Filter) {
        _currentFilter.value = filter
    }

    fun searchNotes(query: String) {
        _searchQuery.value = query
    }

    fun setSortMode(mode: Int) {
        _sortMode.value = mode
    }

    fun toggleFavorite(id: Long, isFavorite: Boolean) {
        viewModelScope.launch {
            noteRepository.toggleFavorite(id, isFavorite)
        }
    }

    fun moveToTrash(id: Long) {
        viewModelScope.launch {
            noteRepository.moveToTrash(id)
        }
    }

    fun restoreFromTrash(id: Long) {
        viewModelScope.launch {
            noteRepository.restoreFromTrash(id)
        }
    }

    fun refreshNotes() {
        // Trigger re-observation by re-setting filter
        _currentFilter.value = _currentFilter.value
    }
}

class MainViewModelFactory(
    private val noteRepository: NoteRepository,
    private val tagRepository: TagRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MainViewModel(noteRepository, tagRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
