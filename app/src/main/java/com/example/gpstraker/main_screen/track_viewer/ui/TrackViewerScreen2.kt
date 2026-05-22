package com.example.gpstraker.main_screen.track_viewer.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontWeight
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.gpstraker.R
import com.example.gpstraker.custom_ui.Map
import com.example.gpstraker.custom_ui.RoundedCornerText
import com.example.gpstraker.main_screen.home.map_utils.MapData
import com.example.gpstraker.main_screen.home.map_utils.getGeoPointsFromString
import com.example.gpstraker.main_screen.track_viewer.data.TrackViewerNavData

@Composable
fun TrackerViewerScreen2(
    navData: TrackViewerNavData,
    viewModel: TrackViewViewModel = hiltViewModel()
) {
    val geoPoints = remember {
        getGeoPointsFromString(navData.geoPoint)
    }

    Map(
        lineColor = Color(viewModel.getTrackColor().toULong()).toArgb(),
        lineWidth = viewModel.getTrackLineWidth().toFloat(),
        timerText = navData.time,
        topTextPanel = {
            RoundedCornerText(
                text = navData.name,
                fontWeight = FontWeight.Bold
            )
        },
        mapData = MapData(navData.averageSpeed, "0.0", navData.averageSpeed),
        geoPointsList = geoPoints,
        topButtonIconId = R.drawable.ic_location,
        middleButtonIconId = R.drawable.ic_followlocation,
        bottomButtonIconId = R.drawable.ic_followlocation,
        onTopBottonClick = { mapView, myLocationOverplay ->
            myLocationOverplay.enableMyLocation()
            mapView.controller.animateTo(myLocationOverplay.myLocation)
        },
        onMiddleBottonClick = { mapView, myLocationOverlay ->
            mapView.controller.animateTo(null)
            mapView.controller.animateTo(geoPoints.first())
        },
        onBottomBottonClick = { _, _ ->

        },
    )
}