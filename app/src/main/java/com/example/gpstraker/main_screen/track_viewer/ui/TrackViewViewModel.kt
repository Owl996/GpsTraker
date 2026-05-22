package com.example.gpstraker.main_screen.track_viewer.ui

import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import com.example.gpstraker.utils.SettingsPreferenceManager
import com.example.gpstraker.utils.TRACK_COLOR
import com.example.gpstraker.utils.TRACK_LINE_WIDTH
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject

@HiltViewModel
class TrackViewViewModel @Inject constructor(
    private val settingsPreference: SettingsPreferenceManager,
) : ViewModel() {

    fun getTrackColor(): String {
        return settingsPreference.getString(
            TRACK_COLOR, Color.Red.value.toString()
        )
    }

    fun getTrackLineWidth(): String {
        return settingsPreference.getString(
            TRACK_LINE_WIDTH,"5"
        )
    }
}