package com.basic.diary.util

import android.content.Context
import com.basic.diary.db.DiaryEntriesDatabase
import com.basic.diary.db.entity.DiaryEntry
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

object AppInitializer {

    fun initializeDatabase(context: Context) {
        val database = DiaryEntriesDatabase.getDatabase(context)
        val diaryEntryDao = database.diaryEntryDao()


        CoroutineScope(Dispatchers.IO).launch {


            val initialEntries = listOf(
                DiaryEntry(
                    title = "Warszawa",
                    content = "Stolica",
                    imageUri = "",
                    audioUri = "",
                    latitude = 52.237049,
                    longitude = 21.017532
                ),
                DiaryEntry(
                    title = "Nowy York",
                    content = "W Ameryce",
                    imageUri = "",
                    audioUri = "",
                    latitude = 40.758896,
                    longitude = -73.985130
                )
            )
            diaryEntryDao.insertAll(initialEntries)
        }
    }
}