package com.basic.diary.db.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.basic.diary.db.entity.DiaryEntry
import kotlinx.coroutines.flow.Flow

@Dao
interface DiaryEntryDao {

    @Insert
    suspend fun addToDiary(diaryEntry: DiaryEntry)

    @Insert
    suspend fun insertAll(diaryEntries: List<DiaryEntry>)

    @Update
    suspend fun updateDiaryEntry(diaryEntry: DiaryEntry)

    @Query("SELECT * FROM diary_entries")
    fun getAllEntries(): Flow<List<DiaryEntry>>

    @Query("SELECT * FROM diary_entries WHERE id == :id")
    fun getEntryById(id: Int): Flow<DiaryEntry?>
}