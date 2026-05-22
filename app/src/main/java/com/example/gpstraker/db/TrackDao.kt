package com.example.gpstraker.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.gpstraker.main_screen.track.data.TrackData
import kotlinx.coroutines.flow.Flow

@Dao
interface TrackDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(trackData: TrackData)

    @Delete
    suspend fun deleteTrack(trackData: TrackData)

    @Query("SELECT * FROM tracks")
    fun getAllTracks() : Flow<List<TrackData>>
}