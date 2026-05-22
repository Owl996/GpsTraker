package com.example.gpstraker.main_screen.bottom_nav_bar.data

import com.example.gpstraker.R

sealed class BottomMenuItem(val title: String , val iconId:Int) {
    data object Home: BottomMenuItem("Home" , R.drawable.ic_home)
    data object Track: BottomMenuItem("Track" , R.drawable.ic_track)
    data object Settings: BottomMenuItem("Settings" , R.drawable.ic_settings)
}