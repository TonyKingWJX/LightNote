package com.lightnote.app.ui.tags

import androidx.lifecycle.*
import com.lightnote.app.data.local.entity.Tag
import com.lightnote.app.data.repository.TagRepository
import kotlinx.coroutines.launch

class TagsViewModel(private val tagRepository: TagRepository) : ViewModel() {

    val allTags: LiveData<List<Tag>> = tagRepository.allTags

    fun createTag(name: String, colorIndex: Int) {
        viewModelScope.launch {
            tagRepository.insert(Tag(name = name, colorIndex = colorIndex))
        }
    }

    fun deleteTag(tag: Tag) {
        viewModelScope.launch {
            tagRepository.delete(tag)
        }
    }
}

class TagsViewModelFactory(
    private val tagRepository: TagRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TagsViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return TagsViewModel(tagRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
