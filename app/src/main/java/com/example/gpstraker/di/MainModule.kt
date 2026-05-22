package com.example.gpstraker.di

import android.app.Application
import androidx.room.Room
import com.example.gpstraker.db.MainDb
import com.example.gpstraker.location.LocationDataSharer
import com.example.gpstraker.utils.SettingsPreferenceManager
import com.example.gpstraker.utils.TimerManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object MainModule {

    @Provides
    @Singleton
    fun provideMainDb(app: Application) : MainDb {
        return Room.databaseBuilder(
            app,
            MainDb::class.java,
            "gps_tracker"
        ).build()
    }

    @Provides
    @Singleton
    fun provideTimeManager(): TimerManager {
        return TimerManager()
    }

    @Provides
    @Singleton
    fun provideLocationFlow(): LocationDataSharer {
        return LocationDataSharer()
    }

    @Provides
    @Singleton
    fun providesSettingsPreferenceManager(application: Application): SettingsPreferenceManager {
        return SettingsPreferenceManager(application)
    }
}