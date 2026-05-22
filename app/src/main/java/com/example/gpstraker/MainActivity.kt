package com.example.gpstraker

import android.Manifest
import android.content.Context
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.gpstraker.main_screen.bottom_nav_bar.data.BottomMenuItem
import com.example.gpstraker.main_screen.bottom_nav_bar.ui.BottomMenu
import com.example.gpstraker.main_screen.home.data.HomeNavData
import com.example.gpstraker.main_screen.home.ui.HomeScreen2
import com.example.gpstraker.main_screen.settings.data.SettingsNavData
import com.example.gpstraker.main_screen.settings.ui.SettingsScreen
import com.example.gpstraker.main_screen.track.data.TrackNavData
import com.example.gpstraker.main_screen.track.ui.TrackScreen
import com.example.gpstraker.main_screen.track_viewer.data.TrackViewerNavData
import com.example.gpstraker.main_screen.track_viewer.ui.TrackerViewerScreen2
import com.example.gpstraker.ui.theme.GpsTrakerTheme
import com.example.gpstraker.utils.PermissionManager
import dagger.hilt.android.AndroidEntryPoint
import org.osmdroid.config.Configuration

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private lateinit var fineLocationPermission: ActivityResultLauncher<String>
    private lateinit var bgLocationPermission: ActivityResultLauncher<String>
    private var isPermissionGranted = mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setUpOSM(this)

        fineLocationPermission = registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { isGranted ->
            isPermissionGranted.value = isGranted
            if (isGranted) {
                PermissionManager.checkBackgroundLocation(
                    this,
                    onPermissionGranted = {

                    },
                    onPermissionDenied = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                            bgLocationPermission.launch(
                                Manifest.permission.ACCESS_BACKGROUND_LOCATION
                            )
                        }
                    }
                )
            }
        }

        bgLocationPermission = registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { isGranted ->
                if (isGranted){
                    Toast.makeText(this, "Background permission granted" , Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "Background permission not granted" , Toast.LENGTH_SHORT).show()

                }
        }

        PermissionManager.checkFineLocation(
            this,
            onPermissionGranted = {
                isPermissionGranted.value = true
                Toast.makeText(this, "Fine permission granted" , Toast.LENGTH_SHORT).show()
                PermissionManager.checkBackgroundLocation(
                    this,
                    onPermissionGranted = {
                        Toast.makeText(this, "Background permission granted" , Toast.LENGTH_SHORT).show()
                    },
                    onPermissionDenied = {
                        Toast.makeText(this, "Background permission denied" , Toast.LENGTH_SHORT).show()

                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                            bgLocationPermission.launch(
                                Manifest.permission.ACCESS_BACKGROUND_LOCATION
                            )
                        }
                    }
                )
            },
            onPermissionDenied = {
                Toast.makeText(this, "Fine permission denied" , Toast.LENGTH_SHORT).show()
                fineLocationPermission.launch(
                    android.Manifest.permission.ACCESS_FINE_LOCATION
                )
            }
        )


        setContent {
            val navController = rememberNavController()
            val selectedItemState = remember {
                mutableStateOf(BottomMenuItem.Home.title)
            }

            var showBottomMenu by remember {
                mutableStateOf(true)
            }

            GpsTrakerTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        if (showBottomMenu)
                            BottomMenu(selectedItemState.value) { selectedItemTitle ->
                                selectedItemState.value = selectedItemTitle
                                when (selectedItemTitle) {
                                    BottomMenuItem.Home.title -> navController.navigate(HomeNavData)
                                    BottomMenuItem.Track.title -> navController.navigate(
                                        TrackNavData
                                    )

                                    BottomMenuItem.Settings.title -> navController.navigate(
                                        SettingsNavData
                                    )
                                }
                            }
                    }
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = HomeNavData,
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable<HomeNavData> {
                            HomeScreen2(
                                isPermissionGranted.value,
                                onRequestPermission = {
                                    fineLocationPermission.launch(
                                        Manifest.permission.ACCESS_FINE_LOCATION
                                    )
                                }
                            )
                        }
                        composable<TrackNavData> {
                            showBottomMenu = true
                            TrackScreen(
                                onTrackClick = { trackData ->
                                    navController.navigate(
                                        TrackViewerNavData(
                                            name = trackData.name,
                                            date = trackData.date,
                                            distance = trackData.distance,
                                            time = trackData.time,
                                            averageSpeed = trackData.averageSpeed,
                                            geoPoint = trackData.geoPoint,
                                        )
                                    )
                                }
                            )
                        }
                        composable<SettingsNavData> {
                            SettingsScreen()
                        }
                        composable<TrackViewerNavData> { navBackStackEntry ->
                            val navData = navBackStackEntry.toRoute<TrackViewerNavData>()
                            showBottomMenu = false
                            TrackerViewerScreen2(navData)
                        }
                    }
                }
            }
        }
    }
}

private fun setUpOSM(context: Context) {
    val config = Configuration.getInstance()
    config.load(context, context.getSharedPreferences("osmdroid", Context.MODE_PRIVATE))
    config.userAgentValue = context.packageName
}
