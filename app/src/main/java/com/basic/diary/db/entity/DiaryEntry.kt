package com.basic.diary.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "diary_entries")
data class DiaryEntry(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val content: String,
    val imageUri: String?,
    val audioUri: String?,
    val longitude: Double,
    val latitude: Double,
    val date: Long = Date().time
)
