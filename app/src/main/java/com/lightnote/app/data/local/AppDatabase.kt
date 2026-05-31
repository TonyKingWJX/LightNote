package com.lightnote.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.lightnote.app.data.local.converter.Converters
import com.lightnote.app.data.local.dao.NoteDao
import com.lightnote.app.data.local.dao.TagDao
import com.lightnote.app.data.local.entity.Note
import com.lightnote.app.data.local.entity.Tag
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [Note::class, Tag::class],
    version = 1,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun noteDao(): NoteDao
    abstract fun tagDao(): TagDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "beautiful_memo.db"
                )
                .addCallback(DatabaseCallback())
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }

        // Future migrations
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Add migration logic here when schema changes
            }
        }
    }

    private class DatabaseCallback : Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                CoroutineScope(Dispatchers.IO).launch {
                    // Pre-populate with default tags
                    val tagDao = database.tagDao()
                    val defaultTags = listOf(
                        Tag(name = "工作", colorIndex = 5),
                        Tag(name = "生活", colorIndex = 3),
                        Tag(name = "学习", colorIndex = 1),
                        Tag(name = "灵感", colorIndex = 7),
                        Tag(name = "待办", colorIndex = 0)
                    )
                    tagDao.insertTags(defaultTags)
                }
            }
        }
    }
}
