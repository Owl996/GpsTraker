package com.example.gpstraker.main_screen.track.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gpstraker.db.MainDb
import com.example.gpstraker.main_screen.track.data.TrackData
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@HiltViewModel
class TrackViewModel @Inject constructor(
    private val mainDb: MainDb
) : ViewModel() {
    var trackToDelete : TrackData? = null
    val trackList = mainDb.trackDao.getAllTracks()

    fun deleteTrack() = viewModelScope.launch(Dispatchers.IO) {
        trackToDelete?.let { mainDb.trackDao.deleteTrack(it) }
    }
}