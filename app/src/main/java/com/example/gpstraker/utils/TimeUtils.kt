package com.example.gpstraker.utils

import android.icu.util.TimeZone
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

object TimeUtils {
    private val timerFormator = SimpleDateFormat("HH:mm:ss:SS").apply {
        timeZone = java.util.TimeZone.getTimeZone("UTC")
    }
    private val trackNameFormator = SimpleDateFormat("dd/MM/yyyy HH:mm:ss:SS", Locale.getDefault())

    fun getTimerTime(startTimeInMillis:Long): String {
        val elapsedTimeInMillis = System.currentTimeMillis() - startTimeInMillis
        val cv = Calendar.getInstance()
        cv.timeInMillis = elapsedTimeInMillis
        return timerFormator.format(cv.time)
    }

    fun getDateAndTime(): String {
        val cv = Calendar.getInstance()
        return trackNameFormator.format(cv.time)
    }
}