package com.basic.diary

import android.app.Application
import android.util.Log
import com.basic.diary.db.DiaryEntriesDatabase
import com.basic.diary.util.AppInitializer
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch

@HiltAndroidApp
class DiaryApp : Application(){
    val database : DiaryEntriesDatabase by lazy { DiaryEntriesDatabase.getDatabase(this) }
    override fun onCreate() {
        super.onCreate()
        AppInitializer.initializeDatabase(this)
        CoroutineScope(Dispatchers.IO).launch {
            val entries = database.diaryEntryDao().getAllEntries()
                .firstOrNull() // Pobierz pierwszy emitowany zestaw danych
            Log.d("MyDB_OnInit", "Initial entries: ${entries?.joinToString { it.title }}")
        }
    }


}