package com.example.gpstraker.main_screen.home.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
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
import com.example.gpstraker.custom_ui.RoundedCornerText
import com.example.gpstraker.custom_ui.TrackDialog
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
fun HomeScreen(
    viewModel: HomeViewModel = hiltViewModel()
) {
    val context = LocalContext.current

    val mapView = remember {
        MapView(context).apply {
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(true)
            controller.setZoom(20.0)
        }
    }

    var showSaveTrackDialog by remember {
        mutableStateOf(false)
    }

    var myLocationNewOverlay by remember {
        mutableStateOf<MyLocationNewOverlay?>(null)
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


    var distance by remember {
        mutableStateOf("0.0")
    }

    var speed by remember {
        mutableStateOf("0.0")
    }

    var averageSpeed by remember {
        mutableStateOf("0.0")
    }

    var myPolyline by remember {
        mutableStateOf<Polyline?>(null)
    }

    LaunchedEffect(Unit) {
        myPolyline = Polyline().apply {
            outlinePaint.color = Color(viewModel.getTrackColor().toULong()).toArgb()
            outlinePaint.strokeWidth = viewModel.getTrackLineWidth().toFloat()
        }
        myLocationNewOverlay = initMyLocationOverlay(mapView)
        mapView.overlays.add(myPolyline)
        mapView.overlays.add(myLocationNewOverlay)
        isLocationServiceRunning = isServiceRunning(context)
        viewModel.locationDataFlow.collect { locationData ->
            distance = String.format("%.1f", locationData.distance / 1000f)
            speed = String.format("%.1f", (3.6f * locationData.speed))
            averageSpeed = getAverageSpeed(locationData.distance, locationData.startServiceTime)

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

    Box(modifier = Modifier.fillMaxSize()) {
        AndroidView(
            factory = {
                mapView
            },
            modifier = Modifier.fillMaxSize()
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column() {
                RoundedCornerText(text = "Time: ${viewModel.timerState.value}")
                Spacer(modifier = Modifier.height(3.dp))
                RoundedCornerText(text = "Average Speed $averageSpeed km/h")
                Spacer(modifier = Modifier.height(3.dp))
                RoundedCornerText(text = "Speed: $speed km/h")
                Spacer(modifier = Modifier.height(3.dp))
                RoundedCornerText(
                    text = "Distance: $distance km",
                    fontSize = 22,
                    fontWeight = FontWeight.Bold
                )
            }
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.End
            ) {
                FloatingActionButton(
                    onClick = {
                        myLocationNewOverlay?.enableFollowLocation()
                    },
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_followlocation),
                        contentDescription = null
                    )
                }
                Spacer(modifier = Modifier.height(5.dp))
                FloatingActionButton(
                    onClick = {
                        mapView.controller.animateTo(myLocationNewOverlay?.myLocation)
                    },
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_location),
                        contentDescription = null
                    )
                }
                Spacer(modifier = Modifier.height(5.dp))
                FloatingActionButton(
                    onClick = {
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
                    }
                ) {
                    Icon(
                        painter = painterResource(
                            if (isLocationServiceRunning) R.drawable.ic_stop
                            else R.drawable.ic_play
                        ),
                        contentDescription = null
                    )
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
                val trackData = TrackData (
                    name = trackName,
                    date = TimeUtils.getDateAndTime(),
                    distance = distance,
                    averageSpeed = averageSpeed,
                    geoPoint = geoPointToString(myPolyline?.actualPoints),
                )
                viewModel.insertTrack(trackData)
            }
        )
    }
}