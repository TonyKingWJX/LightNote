package com.lightnote.app.data.repository

import androidx.lifecycle.LiveData
import com.lightnote.app.data.local.dao.TagDao
import com.lightnote.app.data.local.entity.Tag

class TagRepository(private val tagDao: TagDao) {

    val allTags: LiveData<List<Tag>> = tagDao.getAllTags()
    val tagCount: LiveData<Int> = tagDao.getTagCount()

    suspend fun getAllTagsList(): List<Tag> {
        return tagDao.getAllTagsList()
    }

    suspend fun getById(id: Long): Tag? {
        return tagDao.getTagById(id)
    }

    suspend fun insert(tag: Tag): Long {
        return tagDao.insertTag(tag.copy(createdAt = System.currentTimeMillis()))
    }

    suspend fun update(tag: Tag) {
        tagDao.updateTag(tag)
    }

    suspend fun delete(tag: Tag) {
        tagDao.deleteTag(tag)
    }

    suspend fun deleteById(id: Long) {
        tagDao.deleteById(id)
    }

    fun searchTags(query: String): LiveData<List<Tag>> {
        return tagDao.searchTags(query)
    }
}
