package com.example.gpstraker.main_screen.home.ui

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gpstraker.db.MainDb
import com.example.gpstraker.location.LocationDataSharer
import com.example.gpstraker.main_screen.track.data.TrackData
import com.example.gpstraker.utils.LOCATION_UPDATE_INTERVAL
import com.example.gpstraker.utils.PRIORITY
import com.example.gpstraker.utils.SettingsPreferenceManager
import com.example.gpstraker.utils.TRACK_COLOR
import com.example.gpstraker.utils.TRACK_LINE_WIDTH
import com.example.gpstraker.utils.TimeUtils
import com.example.gpstraker.utils.TimerManager
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.TimerTask

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val timeManager: TimerManager,
    private val locationDataSharer: LocationDataSharer,
    private val settingsPreference : SettingsPreferenceManager,
    private val mainDb: MainDb
) : ViewModel() {
    val timerState = mutableStateOf("00:00:00:00")
    val locationDataFlow = locationDataSharer.locationDataFlow

    fun startTimer(startTimeInMillis: Long) {
        timeManager.startTimer(object : TimerTask(){
            override fun run() {
                timerState.value = TimeUtils.getTimerTime(startTimeInMillis)
            }
        })
    }

    fun insertTrack(trackData: TrackData) = viewModelScope.launch(Dispatchers.IO) {
        mainDb.trackDao.insert(trackData.copy(
            time = timerState.value
        ))
    }


    fun stopTimer() {
        timeManager.stopTimer()
    }

    fun getLocationUpdateInterval(): String {
        return settingsPreference.getString(
            LOCATION_UPDATE_INTERVAL,"5000"
        )
    }

    fun getTrackLineWidth(): String {
        return settingsPreference.getString(
            TRACK_LINE_WIDTH,"5"
        )
    }

    fun getTrackColor(): String {
        return settingsPreference.getString(
            TRACK_COLOR, Color.Red.value.toString()
        )
    }
    fun getPriority() : String {
        return settingsPreference.getString(
            PRIORITY,"PRIORITY_HIGH_ACCURACY"
        )
    }
}