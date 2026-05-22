package com.example.gpstraker.custom_ui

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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.gpstraker.R
import com.example.gpstraker.main_screen.home.map_utils.MapData
import com.example.gpstraker.main_screen.home.map_utils.createMarker
import com.example.gpstraker.main_screen.home.map_utils.initMyLocationOverlay
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Polyline
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay

@Composable
fun Map(
    lineColor: Int,
    lineWidth: Float,
    mapData: MapData?,
    timerText: String,
    geoPointsList: List<GeoPoint> = emptyList(),
    buttonsPanel: @Composable () -> Unit = {},
    topTextPanel: @Composable () -> Unit = {},
    topButtonIconId: Int,
    middleButtonIconId: Int,
    bottomButtonIconId: Int,
    onTopBottonClick: (MapView, MyLocationNewOverlay) -> Unit,
    onMiddleBottonClick: (MapView, MyLocationNewOverlay) -> Unit,
    onBottomBottonClick: (MapView, MyLocationNewOverlay) -> Unit,
    onPolylineInit: (Polyline) -> Unit = {}
) {
    val context = LocalContext.current

    val mapView = remember {
        MapView(context).apply {
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(true)
            controller.setZoom(20.0)
        }
    }

    val myLocationNewOverlay = remember {
        (initMyLocationOverlay(mapView))
    }

    LaunchedEffect(Unit) {
        val polyline = Polyline().apply {
            outlinePaint.color = lineColor
            outlinePaint.strokeWidth = lineWidth
        }
        onPolylineInit(polyline)
        geoPointsList.forEach { geoPoint ->
            polyline.addPoint(geoPoint)
        }
        mapView.overlays.add(polyline)
        mapView.overlays.add(myLocationNewOverlay)
        if (geoPointsList.isNotEmpty()){
        val markers = listOf(
            createMarker(geoPointsList.first(), R.drawable.it_start, mapView),
            createMarker(geoPointsList.last(), R.drawable.ic_mylock, mapView)
        )
        mapView.overlays.addAll(markers)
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
                topTextPanel()
                RoundedCornerText(text = "Time: $timerText")
                Spacer(modifier = Modifier.height(3.dp))
                RoundedCornerText(text = "Average Speed ${mapData?.averageSpeed ?: 0.0} km/h")
                Spacer(modifier = Modifier.height(3.dp))
                RoundedCornerText(text = "Speed: ${mapData?.speed ?: 0.0} km/h")
                Spacer(modifier = Modifier.height(3.dp))
                RoundedCornerText(
                    text = "Distance: ${mapData?.distance ?: 0.0} km",
                    fontSize = 22,
                    fontWeight = FontWeight.Bold
                )
            }
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.End
            ) {
                buttonsPanel()
                FloatingActionButton(
                    onClick = {
                        onTopBottonClick(mapView, myLocationNewOverlay!!)
                    },
                ) {
                    Icon(
                        painter = painterResource(topButtonIconId),
                        contentDescription = "top btn"
                    )
                }
                Spacer(modifier = Modifier.height(5.dp))
                FloatingActionButton(
                    onClick = {
                        onMiddleBottonClick(mapView, myLocationNewOverlay!!)
                    },
                ) {
                    Icon(
                        painter = painterResource(middleButtonIconId),
                        contentDescription = "middle btn"
                    )
                }
                Spacer(modifier = Modifier.height(5.dp))
                FloatingActionButton(
                    onClick = {
                        onBottomBottonClick(mapView, myLocationNewOverlay!!)
                    }
                ) {
                    Icon(
                        painter = painterResource(bottomButtonIconId),
                        contentDescription = "b btb"
                    )
                }
            }
        }
    }

}
