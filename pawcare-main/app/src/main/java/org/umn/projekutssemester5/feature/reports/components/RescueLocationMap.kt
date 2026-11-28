package org.umn.projekutssemester5.feature.reports.components

import android.content.Context
import android.location.Geocoder
import android.view.MotionEvent
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.osmdroid.config.Configuration
import org.osmdroid.events.MapListener
import org.osmdroid.events.ScrollEvent
import org.osmdroid.events.ZoomEvent
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.CustomZoomButtonsController
import org.osmdroid.views.MapView
import org.umn.projekutssemester5.ui.theme.PawCareCoral
import java.util.Locale

@Composable
fun RescueLocationMap(
    latitude: Double,
    longitude: Double,
    locationTitle: String,
    locationSubtitle: String,
    locationAccuracy: String,
    onLocationChanged: ((Double, Double, String?, String?) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val coroutineScope = rememberCoroutineScope()

    var mapViewRef by remember { mutableStateOf<MapView?>(null) }
    var isMapMoving by remember { mutableStateOf(false) }
    var debounceJob by remember { mutableStateOf<Job?>(null) }

    // Titik awal lokasi (digunakan saat inisialisasi & tombol recenter)
    val initialPoint = remember { GeoPoint(latitude, longitude) }

    // Mengelola lifecycle MapView agar hemat resource
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> mapViewRef?.onResume()
                Lifecycle.Event.ON_PAUSE -> mapViewRef?.onPause()
                Lifecycle.Event.ON_DESTROY -> mapViewRef?.onDetach()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            debounceJob?.cancel()
            lifecycleOwner.lifecycle.removeObserver(observer)
            mapViewRef?.onDetach()
        }
    }

    // Helper untuk memicu update koordinat dan reverse geocoding setelah peta berhenti bergeser
    fun scheduleLocationUpdate() {
        debounceJob?.cancel()
        debounceJob = coroutineScope.launch {
            isMapMoving = true
            // Debounce delay agar tidak memberatkan saat user sedang aktif menggeser peta
            delay(400)
            isMapMoving = false

            val currentCenter = mapViewRef?.mapCenter ?: return@launch
            val newLat = currentCenter.latitude
            val newLon = currentCenter.longitude

            // Lakukan reverse geocoding di IO thread untuk mendapatkan nama jalan/area
            val (resolvedTitle, resolvedSubtitle) = reverseGeocode(context, newLat, newLon)
            withContext(Dispatchers.Main) {
                onLocationChanged?.invoke(newLat, newLon, resolvedTitle, resolvedSubtitle)
            }
        }
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFFE5E7EB))
    ) {
        // Peta OSM (Map bergerak di bawah pin)
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                Configuration.getInstance().apply {
                    userAgentValue = ctx.packageName
                    load(ctx, ctx.getSharedPreferences("osmdroid", Context.MODE_PRIVATE))
                }

                MapView(ctx).apply {
                    setTileSource(TileSourceFactory.MAPNIK)
                    setMultiTouchControls(true)
                    isTilesScaledToDpi = true
                    zoomController.setVisibility(CustomZoomButtonsController.Visibility.NEVER)

                    // Menangani touch agar swipe map tidak bentrok dengan vertical scroll halaman
                    setOnTouchListener { v, event ->
                        when (event.action) {
                            MotionEvent.ACTION_DOWN -> {
                                v.parent?.requestDisallowInterceptTouchEvent(true)
                                isMapMoving = true
                            }
                            MotionEvent.ACTION_MOVE -> {
                                v.parent?.requestDisallowInterceptTouchEvent(true)
                                isMapMoving = true
                            }
                            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                                v.parent?.requestDisallowInterceptTouchEvent(false)
                                scheduleLocationUpdate()
                            }
                        }
                        false
                    }

                    // Listener pergeseran dan zoom map
                    addMapListener(object : MapListener {
                        override fun onScroll(event: ScrollEvent?): Boolean {
                            scheduleLocationUpdate()
                            return false
                        }

                        override fun onZoom(event: ZoomEvent?): Boolean {
                            scheduleLocationUpdate()
                            return false
                        }
                    })

                    controller.setZoom(16.5)
                    controller.setCenter(initialPoint)

                    mapViewRef = this
                }
            }
        )

        // 1. Titik Target Bayangan (Ground Target Dot tepat di titik tengah peta)
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .size(7.dp)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.38f))
        )

        // 2. Pin Penanda di Tengah Layar (Center Pin)
        // Animasi mengangkat pin sedikit saat peta digeser, dan turun kembali saat diam
        val pinOffsetY by animateDpAsState(
            targetValue = if (isMapMoving) (-26).dp else (-18).dp,
            label = "pinOffset"
        )

        Icon(
            imageVector = Icons.Filled.LocationOn,
            contentDescription = "Target Location Pin",
            tint = PawCareCoral,
            modifier = Modifier
                .align(Alignment.Center)
                .offset(y = pinOffsetY)
                .size(36.dp)
        )

        // 3. Petunjuk Interaktif (Top-Start)
        Row(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(8.dp)
                .clip(RoundedCornerShape(50))
                .background(Color.Black.copy(alpha = 0.65f))
                .padding(horizontal = 9.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Filled.TouchApp,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(12.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = if (isMapMoving) "Menentukan lokasi..." else "Geser peta untuk atur posisi",
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                color = Color.White
            )
        }

        // 4. Tombol Recenter (Top-End)
        IconButton(
            onClick = {
                mapViewRef?.controller?.animateTo(initialPoint)
                scheduleLocationUpdate()
            },
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(8.dp)
                .size(34.dp),
            colors = IconButtonDefaults.iconButtonColors(
                containerColor = Color.White.copy(alpha = 0.94f),
                contentColor = PawCareCoral
            )
        ) {
            Icon(
                imageVector = Icons.Filled.MyLocation,
                contentDescription = "Recenter to initial point",
                modifier = Modifier.size(17.dp)
            )
        }

        // 5. Badge Akurasi Lokasi (Bottom-Start)
        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(8.dp)
                .clip(RoundedCornerShape(50))
                .background(Color.Black.copy(alpha = 0.65f))
                .padding(horizontal = 9.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF4ADE80))
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = locationAccuracy,
                fontSize = 10.sp,
                color = Color.White
            )
        }

        // 6. Atribusi Hak Cipta OpenStreetMap (Bottom-End)
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(6.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(Color.White.copy(alpha = 0.75f))
                .padding(horizontal = 4.dp, vertical = 2.dp)
        ) {
            Text(
                text = "© OpenStreetMap",
                fontSize = 8.sp,
                color = Color(0xFF374151)
            )
        }
    }
}

/**
 * Helper untuk mengubah koordinat (lat, lon) menjadi nama jalan dan area/kecamatan
 * menggunakan Geocoder Android di background thread (IO).
 */
private suspend fun reverseGeocode(
    context: Context,
    lat: Double,
    lon: Double
): Pair<String, String> = withContext(Dispatchers.IO) {
    try {
        if (!Geocoder.isPresent()) {
            return@withContext Pair(
                "Pinpoint Location",
                String.format(Locale.US, "Lat: %.5f, Lon: %.5f", lat, lon)
            )
        }

        val geocoder = Geocoder(context, Locale.getDefault())
        @Suppress("DEPRECATION")
        val addresses = geocoder.getFromLocation(lat, lon, 1)
        val address = addresses?.firstOrNull()

        if (address != null) {
            val title = address.thoroughfare?.let { street ->
                val number = address.subThoroughfare
                if (!number.isNullOrBlank()) "$street No. $number" else street
            } ?: address.featureName ?: address.locality ?: "Pinpoint Location"

            val subtitle = listOfNotNull(
                address.subLocality,
                address.locality,
                address.subAdminArea
            ).distinct().filter { it.isNotBlank() }.joinToString(", ").ifBlank {
                String.format(Locale.US, "%.5f, %.5f", lat, lon)
            }

            Pair(title, subtitle)
        } else {
            Pair(
                "Pinpoint Location",
                String.format(Locale.US, "Lat: %.5f, Lon: %.5f", lat, lon)
            )
        }
    } catch (_: Exception) {
        Pair(
            "Pinpoint Location",
            String.format(Locale.US, "Lat: %.5f, Lon: %.5f", lat, lon)
        )
    }
}
