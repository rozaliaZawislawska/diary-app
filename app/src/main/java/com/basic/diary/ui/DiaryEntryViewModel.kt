package com.basic.diary.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.basic.diary.db.dao.DiaryEntryDao
import com.basic.diary.db.entity.DiaryEntry
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DiaryEntryViewModel @Inject constructor(
    private val diaryEntryDao: DiaryEntryDao
) : ViewModel() {

    private val _diaryEntries = MutableLiveData<List<DiaryEntry>>()
    val diaryEntries: LiveData<List<DiaryEntry>> get() = _diaryEntries
    val diaryEntry = diaryEntryDao.getAllEntries()

    init {
        viewModelScope.launch {
            diaryEntryDao.getAllEntries().collect { entries ->
                _diaryEntries.value = entries
            }
        }
    }

    fun addDiaryEntry(diaryEntry: DiaryEntry) {
        viewModelScope.launch {
            diaryEntryDao.addToDiary(diaryEntry)
        }
    }

    fun updateDiaryEntry(diaryEntry: DiaryEntry) {
        viewModelScope.launch {
            diaryEntryDao.updateDiaryEntry(diaryEntry)
        }
    }

    fun getEntryById(id: Int): Flow<DiaryEntry?> {
        return diaryEntryDao.getEntryById(id)
    }
}