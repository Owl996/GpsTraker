package com.example.gpstraker.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.gpstraker.main_screen.track.data.TrackData

@Database(
    entities = [TrackData::class],
    version = 1,
)
abstract class MainDb: RoomDatabase() {
    abstract val trackDao: TrackDao
}