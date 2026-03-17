package com.example.mynotes.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.mynotes.utils.DATABASE_NAME


@Database(
    entities = [NoteEntity::class, TaskEntity::class],
    version = 1,
    exportSchema = false
)
abstract class NoteAppDatabase : RoomDatabase() {

    abstract fun noteAppDao(): NoteAppDao

    companion object {

        @Volatile
        private var Instance: NoteAppDatabase? = null

        fun getInstance(context: Context): NoteAppDatabase {
            return Instance ?: synchronized(this) {
                Room.databaseBuilder(context, NoteAppDatabase::class.java, DATABASE_NAME)
                    .build()
                    .also { Instance = it }
            }
        }
    }

}