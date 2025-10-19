package com.basic.diary.di

import android.content.Context
import com.basic.diary.db.DiaryEntriesDatabase
import com.basic.diary.db.dao.DiaryEntryDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
class AppModule {
    @Provides
    @Singleton
    fun provideDiaryEntryDatabase(
        @ApplicationContext appContext: Context
    ): DiaryEntriesDatabase{
        return DiaryEntriesDatabase.getDatabase(appContext)
    }


    @Provides
    @Singleton
    fun provideDiaryEntryDao( database: DiaryEntriesDatabase): DiaryEntryDao{
        return database.diaryEntryDao()
    }
}