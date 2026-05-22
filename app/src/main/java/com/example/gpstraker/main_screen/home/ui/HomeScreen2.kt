package com.example.gpstraker.main_screen.home.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.gpstraker.R
import com.example.gpstraker.custom_ui.Map
import com.example.gpstraker.custom_ui.RoundedCornerText
import com.example.gpstraker.custom_ui.TrackDialog
import com.example.gpstraker.main_screen.home.map_utils.MapData
import com.example.gpstraker.main_screen.home.map_utils.geoPointToString
import com.example.gpstraker.main_screen.home.map_utils.getAverageSpeed
import com.example.gpstraker.main_screen.home.map_utils.initMyLocationOverlay
import com.example.gpstraker.main_screen.home.map_utils.isServiceRunning
import com.example.gpstraker.main_screen.home.map_utils.startLocationService
import com.example.gpstraker.main_screen.home.map_utils.stopLocationService
import com.example.gpstraker.main_screen.track.data.TrackData
import com.example.gpstraker.utils.TimeUtils
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Polyline
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay


@Composable
fun HomeScreen2(
    isPermissionGranted : Boolean,
    onRequestPermission:() -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {

    val context = LocalContext.current

    var showSaveTrackDialog by remember {
        mutableStateOf(false)
    }

    var mapDataState by remember {
        mutableStateOf<MapData?>(null)
    }

    var isLocationServiceRunning by remember {
        mutableStateOf(false)
    }

    var isStartTime by remember {
        mutableStateOf(false)
    }

    var isResumePolyline by remember {
        mutableStateOf(false)
    }


    var myPolyline by remember {
        mutableStateOf<Polyline?>(null)
    }

    LaunchedEffect(Unit) {

        isLocationServiceRunning = isServiceRunning(context)
        viewModel.locationDataFlow.collect { locationData ->
            val distance = String.format("%.1f", locationData.distance / 1000f)
            val speed = String.format("%.1f", (3.6f * locationData.speed))
            val averageSpeed = getAverageSpeed(locationData.distance, locationData.startServiceTime)

            mapDataState = MapData(averageSpeed, speed, distance)

            if (isLocationServiceRunning) {
                if (!isResumePolyline)
                    isResumePolyline = true
                locationData.geoPoints.forEach { geoPoint ->
                    myPolyline?.addPoint(geoPoint)
                }
            } else {
                myPolyline?.addPoint(locationData.geoPoints.last())
            }

            if (isLocationServiceRunning && !isStartTime) {
                isStartTime = true
                viewModel.startTimer(locationData.startServiceTime)
            }
        }
    }

    if(isPermissionGranted) {
        Map(
            lineColor = Color(viewModel.getTrackColor().toULong()).toArgb(),
            lineWidth = viewModel.getTrackLineWidth().toFloat(),
            timerText = viewModel.timerState.value,
            mapData = mapDataState,
            topButtonIconId = R.drawable.ic_location,
            middleButtonIconId = R.drawable.ic_followlocation,
            bottomButtonIconId = if (isLocationServiceRunning) {
                R.drawable.ic_stop
            } else {
                R.drawable.ic_play
            },
            onTopBottonClick = { _, myLocationOverlay ->
                myLocationOverlay.enableMyLocation()
            },
            onMiddleBottonClick = { mapView, myLocationOverplay ->
                mapView.controller.animateTo(myLocationOverplay.myLocation)
            },
            onBottomBottonClick = { _, _ ->
                if (isLocationServiceRunning) {
                    stopLocationService(context)
                    isLocationServiceRunning = false
                    viewModel.stopTimer()
                    showSaveTrackDialog = true
                } else {
                    isLocationServiceRunning = true
                    val startTimeInMillis = System.currentTimeMillis()
                    viewModel.startTimer(startTimeInMillis)
                    startLocationService(
                        context,
                        startTimeInMillis,
                        viewModel.getLocationUpdateInterval().toLong(),
                        viewModel.getPriority()
                    )
                }
            },
            onPolylineInit = { polyline ->
                myPolyline = polyline
            }
        )
    }else {
        Box(modifier = Modifier.fillMaxSize() , contentAlignment = Alignment.Center){
            Button(
                onClick = {
                onRequestPermission()
                }
            ) {
                Text(text = "Request permission")
            }
        }
    }

    TrackDialog(
        title = stringResource(R.string.save_track),
        showDialog = showSaveTrackDialog,
        onDismiss = {
            showSaveTrackDialog = false
        },
        onConfirm = { trackName ->
            showSaveTrackDialog = false
            if (mapDataState == null) return@TrackDialog
            val trackData = TrackData(
                name = trackName,
                date = TimeUtils.getDateAndTime(),
                distance = mapDataState?.distance!!,
                averageSpeed = mapDataState?.averageSpeed!!,
                geoPoint = geoPointToString(myPolyline?.actualPoints),
            )
            viewModel.insertTrack(trackData)
        }
    )
}