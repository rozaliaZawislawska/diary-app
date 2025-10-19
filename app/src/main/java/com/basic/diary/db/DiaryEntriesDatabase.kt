package com.basic.diary.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.basic.diary.db.dao.DiaryEntryDao
import com.basic.diary.db.entity.DiaryEntry

@Database(entities = [DiaryEntry::class], version = 1)
abstract class DiaryEntriesDatabase : RoomDatabase(){
    abstract fun diaryEntryDao(): DiaryEntryDao
    companion object{
        @Volatile
        private var INSTANCE: DiaryEntriesDatabase? = null

        fun getDatabase(context: Context): DiaryEntriesDatabase{
            return INSTANCE ?: synchronized(this){
                val instance = Room.databaseBuilder(
                                context.applicationContext,
                                DiaryEntriesDatabase::class.java,
                                "diary_database"
                            ).fallbackToDestructiveMigration(false).build()
                INSTANCE = instance
                instance
            }
        }
    }
}