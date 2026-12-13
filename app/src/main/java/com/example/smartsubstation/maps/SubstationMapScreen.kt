package com.example.smartsubstation.maps

import android.Manifest
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay
import androidx.compose.ui.unit.dp

@Composable
fun SubstationMapScreen() {
    val context = LocalContext.current
    Configuration.getInstance().userAgentValue =
        "SmartSubstation/1.0 (andrusha2349@gmail.com)"
    var mapView by remember { mutableStateOf<MapView?>(null) }
    var locationOverlay by remember {
        mutableStateOf<MyLocationNewOverlay?>(null)
    }
    var hasLocationPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED ||
                    ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val locationPermissionLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { permissions ->
            hasLocationPermission =
                permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                        permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true

            if (hasLocationPermission) {
                mapView?.let { map ->
                    val overlay = MyLocationNewOverlay(
                        GpsMyLocationProvider(context),
                        map
                    )
                    overlay.enableMyLocation()
                    map.overlays.add(overlay)
                    locationOverlay = overlay
                }
            } else {
                Toast.makeText(
                    context,
                    "Доступ до геолокації не надано",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }



    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = "Карта енергетичних об'єктів",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(16.dp)
        )

        AndroidView(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            factory = { ctx ->
                MapView(ctx).apply {
                    setTileSource(TileSourceFactory.MAPNIK)
                    setMultiTouchControls(true)

                    controller.setZoom(12.0)
                    controller.setCenter(
                        GeoPoint(50.4501, 30.5234)
                    )

                    val objects = listOf(
                        Triple(
                            "Підстанція ПС-110",
                            GeoPoint(50.4501, 30.5234),
                            "Автоматизована електрична підстанція"
                        ),
                        Triple(
                            "Трансформатор Т-1",
                            GeoPoint(50.4580, 30.5350),
                            "Силовий трансформатор, потужність 2500 кВт"
                        ),
                        Triple(
                            "Вимикач Q1",
                            GeoPoint(50.4420, 30.5100),
                            "Ввідний вимикач підстанції"
                        ),
                        Triple(
                            "Релейний захист",
                            GeoPoint(50.4630, 30.5150),
                            "Система контролю та захисту обладнання"
                        )
                    )

                    objects.forEach { (name, position, description) ->
                        val marker = Marker(this).apply {
                            title = name
                            snippet = description
                            this.position = position
                            setAnchor(
                                Marker.ANCHOR_CENTER,
                                Marker.ANCHOR_BOTTOM
                            )
                        }
                        overlays.add(marker)
                    }

                    mapView = this
                }
            }
        )

        Button(
            onClick = {
                if (hasLocationPermission) {
                    mapView?.let { map ->
                        if (locationOverlay == null) {
                            val overlay = MyLocationNewOverlay(
                                GpsMyLocationProvider(context),
                                map
                            )
                            overlay.enableMyLocation()
                            map.overlays.add(overlay)
                            locationOverlay = overlay
                        } else {
                            locationOverlay?.enableMyLocation()
                        }
                        map.invalidate()
                    }
                    Toast.makeText(
                        context,
                        "Геолокацію увімкнено",
                        Toast.LENGTH_SHORT
                    ).show()
                } else {
                    locationPermissionLauncher.launch(
                        arrayOf(
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                        )
                    )
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Text("Увімкнути моє місцезнаходження")
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            mapView?.onPause()
            mapView?.onDetach()
        }
    }
}