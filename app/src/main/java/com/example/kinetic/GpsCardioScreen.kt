package com.example.kinetic

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import androidx.glance.appwidget.updateAll
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.location.Location
import android.location.LocationManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DirectionsBike
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kinetic.ui.components.InPageTopActions
import com.example.kinetic.ui.theme.RecoveryRed
import com.example.kinetic.ui.theme.buttonBg
import com.example.kinetic.ui.theme.buttonText
import com.example.kinetic.ui.theme.appPalette
import com.example.kinetic.ui.theme.JetBrainsMono
import com.example.kinetic.ui.theme.Varien
import com.example.kinetic.ui.theme.LightTextPrimary
import com.example.kinetic.ui.theme.LightTextSecondary
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import com.example.kinetic.ui.theme.*

data class GpsPoint(val lat: Double, val lng: Double, val timestamp: Long)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GpsCardioScreen(
    isDark: Boolean,
    strings: Strings,
    userId: String,
    onBack: () -> Unit,
    onMenuClick: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val p = appPalette(isDark)
    val surfaceBg = p.bg
    val textPrimary = p.tp
    val textSecondary = p.ts
    val cardBg = p.card
    val accent = p.ac

    val gpsState = GpsTrackingState
    val fusedLocationClient = remember { LocationServices.getFusedLocationProviderClient(context) }
    var savedRoutes by remember { mutableStateOf<List<CardioRouteEntity>>(emptyList()) }
    var showSaveDialog by remember { mutableStateOf(false) }
    var showSavedRoutes by remember { mutableStateOf(false) }
    var selectedRoute by remember { mutableStateOf<CardioRouteEntity?>(null) }
    var hasLocationPermission by remember { mutableStateOf(false) }
    var locationStatus by remember { mutableStateOf(strings.gpsSearching) }
    var showGpsDisabledDialog by remember { mutableStateOf(false) }
    var showLocationDeniedDialog by remember { mutableStateOf(false) }
    var pendingStartAfterPermission by remember { mutableStateOf(false) }

    // ── Puls din ceas (Health Connect) ──
    val healthAvailable = remember { HeartRateHealth.isAvailable(context) }
    val heartPermission = remember { HeartRateHealth.permission() }
    val heartContract = remember { HeartRateHealth.permissionContract() }
    var heartRateGranted by remember { mutableStateOf(false) }
    var heartRateSamples by remember { mutableStateOf<List<Pair<Long, Int>>>(emptyList()) }
    val heartPermissionLauncher = if (heartContract != null) {
        rememberLauncherForActivityResult(contract = heartContract) { result ->
            heartRateGranted = heartPermission != null && heartPermission in result
        }
    } else null

    val locationManager = remember {
        context.getSystemService(LocationManager::class.java)
    }

    val sensorManager = remember {
        context.getSystemService(SensorManager::class.java)
    }
    val rotationMatrix = remember { FloatArray(9) }
    val orientationAngles = remember { FloatArray(3) }

    DisposableEffect(gpsState.isTracking) {
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                if (!gpsState.isTracking) return
                SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                SensorManager.getOrientation(rotationMatrix, orientationAngles)
                val azimuth = -Math.toDegrees(orientationAngles[0].toDouble()).toFloat()
                gpsState.bearing = azimuth
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }
        if (gpsState.isTracking) {
            val rotationSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
            rotationSensor?.let {
                sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI)
            }
        }
        onDispose {
            sensorManager?.unregisterListener(listener)
        }
    }

    fun checkGpsEnabled(): Boolean {
        val gpsEnabled = locationManager?.isProviderEnabled(LocationManager.GPS_PROVIDER) == true
        val networkEnabled = locationManager?.isProviderEnabled(LocationManager.NETWORK_PROVIDER) == true
        return gpsEnabled || networkEnabled
    }

    // ── Tracking is delegated to GpsTrackingService (foreground service + notification),
    // so the session keeps running reliably when the app is in the background.
    fun startTrackingService() {
        heartRateSamples = emptyList()
        try {
            val intent = Intent(context, GpsTrackingService::class.java).apply {
                action = GpsTrackingService.ACTION_START
                putExtra("activity_type", GpsTrackingState.activityType)
            }
            androidx.core.content.ContextCompat.startForegroundService(context, intent)
        } catch (e: Exception) {
            GpsTrackingState.isTracking = false
            android.widget.Toast.makeText(context, "${strings.gpsError}: ${e.message}", android.widget.Toast.LENGTH_LONG).show()
        }
    }

    fun stopTrackingService() {
        try {
            val intent = Intent(context, GpsTrackingService::class.java).apply {
                action = GpsTrackingService.ACTION_STOP
            }
            context.startService(intent)
        } catch (_: Exception) {}
        GpsTrackingState.isTracking = false
        GpsTrackingState.isPaused = false
    }

    fun pauseTrackingService() {
        try {
            val intent = Intent(context, GpsTrackingService::class.java).apply {
                action = GpsTrackingService.ACTION_PAUSE
            }
            context.startService(intent)
        } catch (_: Exception) {}
        GpsTrackingState.isTracking = false
        GpsTrackingState.isPaused = true
    }

    fun resumeTrackingService() {
        try {
            val intent = Intent(context, GpsTrackingService::class.java).apply {
                action = GpsTrackingService.ACTION_RESUME
            }
            androidx.core.content.ContextCompat.startForegroundService(context, intent)
        } catch (e: Exception) {
            GpsTrackingState.isTracking = false
            android.widget.Toast.makeText(context, "${strings.gpsError}: ${e.message}", android.widget.Toast.LENGTH_LONG).show()
        }
    }

    fun cancelTrackingService() {
        try {
            val intent = Intent(context, GpsTrackingService::class.java).apply {
                action = GpsTrackingService.ACTION_STOP
            }
            context.startService(intent)
        } catch (_: Exception) {}
        GpsTrackingState.reset()
    }

    fun refreshPermissionAndGps() {
        val fine = androidx.core.content.ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
        val coarse = androidx.core.content.ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION)
        hasLocationPermission = fine == PackageManager.PERMISSION_GRANTED ||
            coarse == PackageManager.PERMISSION_GRANTED
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        hasLocationPermission = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (pendingStartAfterPermission) {
            pendingStartAfterPermission = false
            if (hasLocationPermission && checkGpsEnabled()) {
                startTrackingService()
            } else if (hasLocationPermission) {
                showGpsDisabledDialog = true
            } else {
                locationStatus = strings.locationPermissionRequired
            }
        }
    }

    fun tryStartTracking() {
        refreshPermissionAndGps()

        if (!hasLocationPermission) {
            pendingStartAfterPermission = true
            locationPermissionLauncher.launch(
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
            )
        } else if (!checkGpsEnabled()) {
            showGpsDisabledDialog = true
        } else {
            startTrackingService()
        }
    }

    fun tryResumeTracking() {
        refreshPermissionAndGps()

        if (!hasLocationPermission) {
            pendingStartAfterPermission = true
            locationPermissionLauncher.launch(
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
            )
        } else if (!checkGpsEnabled()) {
            showGpsDisabledDialog = true
        } else {
            resumeTrackingService()
        }
    }

    LaunchedEffect(hasLocationPermission) {
        refreshPermissionAndGps()
        if (hasLocationPermission && gpsState.lastLocation == null) {
            try {
                @SuppressLint("MissingPermission")
                val loc = fusedLocationClient.lastLocation.await()
                if (loc != null && gpsState.lastLocation == null) {
                    gpsState.lastLocation = loc
                }
            } catch (_: Exception) {}
        }
    }

    LaunchedEffect(showGpsDisabledDialog) {
        if (!showGpsDisabledDialog) return@LaunchedEffect
        while (true) {
            kotlinx.coroutines.delay(1000)
            refreshPermissionAndGps()
            if (hasLocationPermission && checkGpsEnabled()) {
                showGpsDisabledDialog = false
                startTrackingService()
                break
            }
        }
    }

    LaunchedEffect(showLocationDeniedDialog) {
        if (!showLocationDeniedDialog) return@LaunchedEffect
        while (true) {
            kotlinx.coroutines.delay(1000)
            refreshPermissionAndGps()
            if (hasLocationPermission) {
                showLocationDeniedDialog = false
                if (checkGpsEnabled()) {
                    startTrackingService()
                } else {
                    showGpsDisabledDialog = true
                }
                break
            }
        }
    }

    LaunchedEffect(userId) {
        withContext(Dispatchers.IO) {
            val db = AppDatabase.getDatabase(context)
            savedRoutes = db.cardioRouteDao().getAllForUser(userId)
        }
    }

    // Verifică permisiunea Health Connect pentru puls.
    LaunchedEffect(healthAvailable, heartPermission) {
        heartRateGranted = if (healthAvailable && heartPermission != null) {
            withContext(Dispatchers.IO) {
                HeartRateHealth.hasPermission(context, heartPermission)
            }
        } else false
    }

    // Citește pulsul din ceas la fiecare 5s cât timp sesiunea e activă sau pe pauză.
    LaunchedEffect(heartRateGranted, gpsState.isTracking, gpsState.isPaused) {
        if (!heartRateGranted) return@LaunchedEffect
        if (!gpsState.isTracking && !gpsState.isPaused && gpsState.routePoints.isEmpty()) {
            heartRateSamples = emptyList()
            return@LaunchedEffect
        }
        while (true) {
            val startMs = gpsState.routePoints.firstOrNull()?.timestamp
                ?: (System.currentTimeMillis() - gpsState.elapsedTime - 60_000L)
            val samples = withContext(Dispatchers.IO) {
                HeartRateHealth.readSamples(
                    context = context,
                    startMs = startMs,
                    endMs = System.currentTimeMillis()
                )
            }
            if (samples.isNotEmpty()) heartRateSamples = samples
            if (!gpsState.isTracking && !gpsState.isPaused) break
            delay(5_000)
        }
    }

    fun formatDuration(ms: Long): String {
        val totalSeconds = ms / 1000
        val hours = totalSeconds / 3600
        val minutes = (totalSeconds % 3600) / 60
        val seconds = totalSeconds % 60
        return if (hours > 0) String.format(Locale.US, "%d:%02d:%02d", hours, minutes, seconds)
        else String.format(Locale.US, "%02d:%02d", minutes, seconds)
    }

    fun formatPace(speedKmh: Double): String {
        if (speedKmh <= 0) return "--:--"
        val paceMinPerKm = 60.0 / speedKmh
        val minutes = paceMinPerKm.toInt()
        val seconds = ((paceMinPerKm - minutes) * 60).toInt()
        return String.format(Locale.US, "%d:%02d /km", minutes, seconds)
    }

    fun averageSpeedKmh(): Double =
        if (gpsState.elapsedTime > 0) {
            gpsState.totalDistance / (gpsState.elapsedTime / 3_600_000.0)
        } else 0.0

    fun estimateCalories(distanceKm: Double, type: String): Double {
        val calPerKm = when (type) {
            "running" -> 70.0
            "cycling" -> 30.0
            "walking" -> 40.0
            else -> 50.0
        }
        return distanceKm * calPerKm
    }

    BackHandler {
        if (selectedRoute != null) {
            selectedRoute = null
        } else if (gpsState.isTracking) {
            val activity = context as? MainActivity
            activity?.enterPipMode()
        } else if (showSavedRoutes) {
            showSavedRoutes = false
        } else {
            onBack()
        }
    }

    if (gpsState.isInPipMode) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
        ) {
            Box(modifier = Modifier.weight(1f)) {
                RouteCanvas(
                    points = gpsState.routePoints,
                    isTracking = gpsState.isTracking,
                    lastLocation = gpsState.lastLocation,
                    bearing = gpsState.bearing,
                    forceCenterOnLocation = gpsState.lastLocation != null,
                    isDark = isDark,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(DarkCard)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        String.format(Locale.US, "%.1f", gpsState.currentSpeed),
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        fontFamily = JetBrainsMono
                    )
                    Text("km/h", color = Color.White.copy(alpha = 0.6f), fontSize = 12.sp)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        String.format(Locale.US, "%.2f", gpsState.totalDistance),
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        fontFamily = JetBrainsMono
                    )
                    Text(strings.distance, color = Color.White.copy(alpha = 0.6f), fontSize = 12.sp)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        formatDuration(gpsState.elapsedTime),
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        fontFamily = JetBrainsMono
                    )
                    Text(strings.duration, color = Color.White.copy(alpha = 0.6f), fontSize = 12.sp)
                }
            }
        }
        return
    }

    if (showGpsDisabledDialog) {
        AlertDialog(
            onDismissRequest = { showGpsDisabledDialog = false },
            containerColor = cardBg,
            titleContentColor = textPrimary,
            title = { Text(strings.gpsDisabledTitle, fontWeight = FontWeight.Bold) },
            text = {
                Text(strings.gpsDisabledMessage, color = textSecondary, fontSize = 14.sp)
            },
            confirmButton = {
                Button(
                    onClick = {
                        showGpsDisabledDialog = false
                        try {
                            context.startActivity(android.content.Intent(android.provider.Settings.ACTION_LOCATION_SOURCE_SETTINGS))
                        } catch (_: Exception) {}
                    },
                    modifier = Modifier.background(buttonBg(isDark), RoundedCornerShape(10.dp)),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent, contentColor = buttonText(isDark)),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(strings.openSettings, color = buttonText(isDark), fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showGpsDisabledDialog = false }) {
                    Text(strings.cancel, color = accent)
                }
            }
        )
    }

    if (showLocationDeniedDialog) {
        AlertDialog(
            onDismissRequest = { showLocationDeniedDialog = false },
            containerColor = cardBg,
            titleContentColor = textPrimary,
            title = { Text(strings.locationPermissionRequired, fontWeight = FontWeight.Bold) },
            text = {
                Text(strings.gpsDisabledMessage, color = textSecondary, fontSize = 14.sp)
            },
            confirmButton = {
                Button(
                    onClick = {
                        showLocationDeniedDialog = false
                        try {
                            val intent = android.content.Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                            intent.data = android.net.Uri.fromParts("package", context.packageName, null)
                            context.startActivity(intent)
                        } catch (_: Exception) {}
                    },
                    modifier = Modifier.background(buttonBg(isDark), RoundedCornerShape(10.dp)),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent, contentColor = buttonText(isDark)),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(strings.openSettings, color = buttonText(isDark), fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLocationDeniedDialog = false }) {
                    Text(strings.cancel, color = accent)
                }
            }
        )
    }

    if (showSaveDialog) {
        var routeName by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            containerColor = cardBg,
            titleContentColor = textPrimary,
            title = { Text(strings.saveRoute, fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text(strings.routeName, color = textSecondary, fontSize = 13.sp)
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = routeName,
                        onValueChange = { routeName = it },
                        placeholder = { Text(strings.routeName, color = textSecondary.copy(alpha = 0.5f)) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = accent,
                            unfocusedBorderColor = textSecondary.copy(alpha = 0.3f),
                            cursorColor = accent,
                            focusedTextColor = textPrimary,
                            unfocusedTextColor = textPrimary
                        ),
                        shape = RoundedCornerShape(10.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (routeName.isNotBlank()) {
                            scope.launch {
                                withContext(Dispatchers.IO) {
                                    val db = AppDatabase.getDatabase(context)
                                    val route = CardioRouteEntity(
                                        userId = userId,
                                        name = routeName.trim(),
                                        routePoints = gpsState.routePoints.joinToString(";") { "${it.lat},${it.lng}" },
                                        distanceKm = gpsState.totalDistance,
                                        durationMs = gpsState.elapsedTime,
                                        avgSpeedKmh = gpsState.currentSpeed,
                                        avgPaceMinKm = if (gpsState.currentSpeed > 0) 60.0 / gpsState.currentSpeed else 0.0,
                                        caloriesBurned = estimateCalories(gpsState.totalDistance, gpsState.activityType),
                                        startTime = if (gpsState.routePoints.isNotEmpty()) gpsState.routePoints.first().timestamp else System.currentTimeMillis(),
                                        endTime = System.currentTimeMillis(),
                                        activityType = gpsState.activityType,
                                        updatedAt = System.currentTimeMillis()
                                    )
                                    val upm = UserProfileManager(context)
                                    val prefs = PreferencesManager(context, upm)
                                    val syncRepo = SyncRepository(db, NetworkClient.api, prefs)
                                    syncRepo.saveCardioRoute(route)
                                    savedRoutes = db.cardioRouteDao().getAllForUser(userId)
                                    // Refresh the home-screen widget instantly so the user
                                    // sees the updated totals without waiting for the 1s poll.
                                    try {
                                        KineticStepsGlanceWidget().updateAll(context)
                                    } catch (_: Exception) {}
                                }
                            }
                            showSaveDialog = false
                        }
                    },
                    modifier = Modifier.background(buttonBg(isDark), RoundedCornerShape(10.dp)),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent, contentColor = buttonText(isDark)),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(strings.save, color = buttonText(isDark), fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSaveDialog = false }) {
                    Text(strings.cancel, color = accent)
                }
            }
        )
    }

    Scaffold(
        containerColor = Color.Transparent
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 96.dp)
            ) {
                InPageTopActions(
                    onBack = {
                        if (selectedRoute != null) {
                            selectedRoute = null
                        } else if (gpsState.isTracking || gpsState.isPaused) cancelTrackingService() else onBack()
                    },
                    onMenuClick = onMenuClick,
                    horizontalPadding = 16.dp,
                    extraActions = {
                        if (selectedRoute == null && !gpsState.isTracking) {
                            IconButton(onClick = { showSavedRoutes = !showSavedRoutes }) {
                                Icon(
                                    painterResource(R.drawable.ic_route_map),
                                    contentDescription = strings.savedRoutes,
                                    tint = p.tp,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                        if (gpsState.isTracking) {
                            val pulseAlpha by rememberInfiniteTransition(label = "pulse").animateFloat(
                                initialValue = 1f,
                                targetValue = 0.3f,
                                animationSpec = infiniteRepeatable(
                                    animation = tween(1200, easing = LinearEasing),
                                    repeatMode = RepeatMode.Reverse
                                ),
                                label = "pulseAlpha"
                            )
                            Box(
                                modifier = Modifier
                                    .padding(horizontal = 8.dp)
                                    .size(10.dp)
                                    .background(RecoveryRed.copy(alpha = pulseAlpha), CircleShape)
                            )
                        }
                    }
                )
                if (selectedRoute != null) {
                        RouteDetailContent(
                            route = selectedRoute!!,
                            accent = accent,
                            cardBg = cardBg,
                            textPrimary = textPrimary,
                            textSecondary = textSecondary,
                            isDark = isDark,
                            strings = strings
                        )
                    } else if (showSavedRoutes) {
                        SavedRoutesSection(
                            routes = savedRoutes,
                            accent = accent,
                            cardBg = cardBg,
                            textPrimary = textPrimary,
                            textSecondary = textSecondary,
                            isDark = isDark,
                            strings = strings,
                            onRouteClick = { route -> selectedRoute = route },
                            onDelete = { route ->
                                scope.launch {
                                    withContext(Dispatchers.IO) {
                                        val db = AppDatabase.getDatabase(context)
                                        db.cardioRouteDao().delete(route)
                                        savedRoutes = db.cardioRouteDao().getAllForUser(userId)
                                    }
                                }
                            }
                        )
                    } else {
                        AnimatedVisibility(
                            visible = !gpsState.isTracking || gpsState.routePoints.isEmpty(),
                            exit = shrinkVertically(animationSpec = tween(300)) + fadeOut(animationSpec = tween(300))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                val activities = remember {
                                    listOf(
                                        Triple("running", Icons.Default.DirectionsRun, strings.running),
                                        Triple("cycling", Icons.Default.DirectionsBike, strings.cycling),
                                        Triple("walking", Icons.Default.DirectionsWalk, strings.walking)
                                    )
                                }
                                activities.forEach { (type, icon, label) ->
                                    val isActive = gpsState.activityType == type
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(if (isActive) accent.copy(alpha = 0.14f) else cardBg)
                                            .border(
                                                1.dp,
                                                if (isActive) accent else textSecondary.copy(alpha = 0.18f),
                                                RoundedCornerShape(14.dp)
                                            )
                                            .clickable(enabled = !gpsState.isTracking) {
                                                gpsState.activityType = type
                                            }
                                            .padding(vertical = 10.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Icon(
                                            icon,
                                            contentDescription = null,
                                            tint = if (isActive) accent else textSecondary,
                                            modifier = Modifier.size(22.dp)
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            label,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (isActive) accent else textSecondary,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }

                        val mapCornerRadius = 12.dp
                        // La Start Tracking harta crește (200 -> 250dp); spațiul vine de la
                        // chip-urile de activitate care se strâng odată cu pornirea sesiunii.
                        val mapHeight by animateDpAsState(
                            targetValue = if (gpsState.isTracking) 250.dp else 200.dp,
                            animationSpec = tween(300),
                            label = "mapHeight"
                        )
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(mapHeight)
                                .padding(horizontal = 16.dp),
                            shape = RoundedCornerShape(mapCornerRadius),
                            colors = CardDefaults.cardColors(containerColor = cardBg)
                        ) {
                            Box(modifier = Modifier.fillMaxSize()) {
                                RouteCanvas(
                                    points = gpsState.routePoints,
                                    isTracking = gpsState.isTracking,
                                    lastLocation = gpsState.lastLocation,
                                    bearing = gpsState.bearing,
                                    forceCenterOnLocation = gpsState.lastLocation != null,
                                    isDark = isDark,
                                    modifier = Modifier.fillMaxSize()
                                )
                                if (gpsState.lastLocation == null || !hasLocationPermission) {
                                    Card(
                                        modifier = Modifier
                                            .align(Alignment.BottomCenter)
                                            .padding(12.dp),
                                        colors = CardDefaults.cardColors(containerColor = cardBg.copy(alpha = 0.92f)),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Text(
                                            locationStatus,
                                            color = textPrimary,
                                            fontSize = 12.sp,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }

                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(8.dp)
                                        .size(32.dp)
                                                                                .background(Color.Black.copy(alpha = 0.5f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    val normalizedBearing = ((gpsState.bearing % 360) + 360) % 360
                                    val direction = when {
                                        normalizedBearing < 45 || normalizedBearing >= 315 -> "N"
                                        normalizedBearing < 135 -> "E"
                                        normalizedBearing < 225 -> "S"
                                        else -> "W"
                                    }
                                    Text(
                                        direction,
                                        color = Color.White,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(10.dp))

                        Text(
                            strings.metricsLabel.uppercase(),
                            fontSize = 11.sp,
                            letterSpacing = 2.sp,
                            fontWeight = FontWeight.Bold,
                            color = textSecondary,
                            modifier = Modifier.padding(horizontal = 18.dp)
                        )
                        Spacer(Modifier.height(6.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MetricTile(
                                modifier = Modifier.weight(1f),
                                iconPainter = painterResource(R.drawable.ic_distance),
                                value = String.format(Locale.US, "%.2f", gpsState.totalDistance),
                                unit = "km",
                                label = strings.distance,
                                iconColor = accent,
                                cardBg = cardBg,
                                textPrimary = textPrimary,
                                textSecondary = textSecondary
                            )
                            MetricTile(
                                modifier = Modifier.weight(1f),
                                icon = Icons.Default.Timer,
                                value = formatDuration(gpsState.elapsedTime),
                                unit = "",
                                label = strings.duration,
                                iconColor = ActionBlue,
                                cardBg = cardBg,
                                textPrimary = textPrimary,
                                textSecondary = textSecondary
                            )
                            MetricTile(
                                modifier = Modifier.weight(1f),
                                icon = Icons.Default.Speed,
                                value = String.format(Locale.US, "%.1f", averageSpeedKmh()),
                                unit = "km/h",
                                label = strings.avgSpeed,
                                iconColor = ActionGreen,
                                cardBg = cardBg,
                                textPrimary = textPrimary,
                                textSecondary = textSecondary
                            )
                        }

                        Spacer(Modifier.height(8.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MetricTile(
                                modifier = Modifier.weight(1f),
                                icon = Icons.AutoMirrored.Filled.TrendingUp,
                                value = formatPace(averageSpeedKmh()),
                                unit = "",
                                label = strings.avgPace,
                                iconColor = RecoveryOrange,
                                cardBg = cardBg,
                                textPrimary = textPrimary,
                                textSecondary = textSecondary
                            )
                            MetricTile(
                                modifier = Modifier.weight(1f),
                                icon = Icons.Default.LocalFireDepartment,
                                value = String.format(Locale.US, "%.0f", estimateCalories(gpsState.totalDistance, gpsState.activityType)),
                                unit = "kcal",
                                label = strings.caloriesBurned,
                                iconColor = WarningAmberDeep,
                                cardBg = cardBg,
                                textPrimary = textPrimary,
                                textSecondary = textSecondary
                            )
                            MetricTile(
                                modifier = Modifier.weight(1f),
                                iconPainter = painterResource(R.drawable.ic_footstep),
                                value = gpsState.estimatedSteps.toString(),
                                unit = "",
                                label = strings.steps,
                                iconColor = accent,
                                cardBg = cardBg,
                                textPrimary = textPrimary,
                                textSecondary = textSecondary
                            )
                        }

                        Spacer(Modifier.height(10.dp))

                        PulseCard(
                            healthAvailable = healthAvailable,
                            granted = heartRateGranted,
                            samples = heartRateSamples,
                            onConnect = {
                                heartPermissionLauncher?.launch(setOfNotNull(heartPermission))
                            },
                            cardBg = cardBg,
                            accent = accent,
                            textPrimary = textPrimary,
                            textSecondary = textSecondary,
                            strings = strings
                        )

                        Spacer(Modifier.height(12.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (gpsState.isTracking) {
                                // Floating Window (PiP) Button
                                Column(
                                    modifier = Modifier.weight(1f),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(56.dp)
                                            .background(InfoBlue, CircleShape)
                                            .clickable {
                                                val activity = context as? MainActivity
                                                activity?.enterPipMode()
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            Icons.Default.Map,
                                            contentDescription = strings.floatingWindow,
                                            tint = Color.White,
                                            modifier = Modifier.size(28.dp)
                                        )
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Text(strings.float, color = InfoBlue, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                }
                                Column(
                                    modifier = Modifier.weight(1f),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(56.dp)
                                            .background(ActionGray, CircleShape)
                                            .clickable { cancelTrackingService() },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.Close, contentDescription = null, tint = Color.White, modifier = Modifier.size(28.dp))
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Text(strings.cancel, color = ActionGrayLight, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                }
                                Column(
                                    modifier = Modifier.weight(1f),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(56.dp)
                                            .background(WarningAmberDeep, CircleShape)
                                            .clickable { pauseTrackingService() },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.Pause, contentDescription = null, tint = Color.White, modifier = Modifier.size(28.dp))
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Text(strings.pauseTracking, color = WarningAmberDeep, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                }
                            } else if (gpsState.isPaused) {
                                // Floating Window (PiP) Button
                                Column(
                                    modifier = Modifier.weight(1f),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(56.dp)
                                            .background(InfoBlue, CircleShape)
                                            .clickable {
                                                val activity = context as? MainActivity
                                                activity?.enterPipMode()
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            Icons.Default.Map,
                                            contentDescription = strings.floatingWindow,
                                            tint = Color.White,
                                            modifier = Modifier.size(28.dp)
                                        )
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Text(strings.float, color = InfoBlue, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                }
                                Column(
                                    modifier = Modifier.weight(1f),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(56.dp)
                                            .background(ActionGray, CircleShape)
                                            .clickable { cancelTrackingService() },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.Close, contentDescription = null, tint = Color.White, modifier = Modifier.size(28.dp))
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Text(strings.cancel, color = ActionGrayLight, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                }
                                Column(
                                    modifier = Modifier.weight(1f),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(56.dp)
                                            .background(WarningAmberDeep, CircleShape)
                                            .clickable { tryResumeTracking() },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(28.dp))
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Text(strings.resumeTracking, color = WarningAmberDeep, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                }
                                Column(
                                    modifier = Modifier.weight(1f),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(56.dp)
                                            .background(buttonBg(isDark), CircleShape)
                                            .clickable { showSaveDialog = true },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.Save, contentDescription = null, tint = buttonText(isDark), modifier = Modifier.size(28.dp))
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Text(strings.save, color = RecoveryRed, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                }
                            } else {
                                Button(
                                    onClick = { tryStartTracking() },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent, contentColor = buttonText(isDark)),
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(52.dp)
                                        .background(buttonBg(isDark), RoundedCornerShape(16.dp))
                                ) {
                                    Icon(Icons.Default.PlayArrow, contentDescription = null, tint = buttonText(isDark), modifier = Modifier.size(24.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text(strings.startTracking, color = buttonText(isDark), fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                }
                            }
                        }

                        Spacer(Modifier.height(16.dp))
                    }
                }
            }
    }
}

// ---------- Harta cardio cu Mapbox GL JS (WebView local) ----------
// RouteCanvas pastreaza semnatura veche osmdroid, deci call-site-urile raman neschimbate.
// Payload-ul ajunge in assets/mapbox/map.html prin window.kineticUpdate(...).
// ?dark=1 comuta stilul intre dark-v11 si streets-v12.
// Pagina e servita prin WebViewAssetLoader peste https://appassets.androidplatform.net
// (origin https real -> blob Worker + CORS + dynamic import functioneaza; file:// nu).

private fun buildMapPayload(
    points: List<GpsPoint>,
    lastLocation: Location?,
    bearing: Float,
    isTracking: Boolean,
    force: Boolean
): String {
    val pts = org.json.JSONArray()
    points.forEach { p -> pts.put(org.json.JSONArray().put(p.lat).put(p.lng)) }
    val obj = org.json.JSONObject()
    obj.put("points", pts)
    if (lastLocation != null) {
        obj.put("lat", lastLocation.latitude)
        obj.put("lng", lastLocation.longitude)
    } else {
        obj.put("lat", org.json.JSONObject.NULL)
        obj.put("lng", org.json.JSONObject.NULL)
    }
    obj.put("bearing", bearing.toDouble())
    obj.put("isTracking", isTracking)
    obj.put("force", force)
    return obj.toString()
}

@Composable
private fun RouteCanvas(
    points: List<GpsPoint>,
    isTracking: Boolean,
    lastLocation: Location?,
    bearing: Float = 0f,
    forceCenterOnLocation: Boolean = false,
    isDark: Boolean = false,
    modifier: Modifier = Modifier
) {
    val pageReady = remember { mutableStateOf(false) }
    val pendingJs = remember { mutableStateOf<String?>(null) }
    val lastPushed = remember { mutableStateOf<String?>(null) }
    val payload = remember(points, lastLocation, bearing, isTracking, forceCenterOnLocation) {
        buildMapPayload(points, lastLocation, bearing, isTracking, forceCenterOnLocation)
    }
    // ref accesibil din webViewClient (creat o singură dată în factory)
    val latestPayload = remember { mutableStateOf(payload) }
    latestPayload.value = payload

    AndroidView(
        factory = { ctx ->
            pageReady.value = false
            val assetLoader = androidx.webkit.WebViewAssetLoader.Builder()
                .addPathHandler("/assets/", androidx.webkit.WebViewAssetLoader.AssetsPathHandler(ctx))
                .build()
            if (com.example.kinetic.BuildConfig.DEBUG) {
                android.webkit.WebView.setWebContentsDebuggingEnabled(true)
            }
            android.webkit.WebView(ctx).apply {
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                settings.mediaPlaybackRequiresUserGesture = true
                setBackgroundColor(android.graphics.Color.rgb(220, 220, 220))
                webChromeClient = object : android.webkit.WebChromeClient() {
                    override fun onConsoleMessage(consoleMessage: android.webkit.ConsoleMessage?): Boolean {
                        consoleMessage?.let {
                            android.util.Log.d(
                                "MapWebView",
                                "JS ${it.messageLevel()} ${it.message()} (${it.sourceId()}:${it.lineNumber()})"
                            )
                        }
                        return true
                    }
                }
                webViewClient = object : android.webkit.WebViewClient() {
                    override fun shouldInterceptRequest(
                        view: android.webkit.WebView?,
                        request: android.webkit.WebResourceRequest?
                    ): android.webkit.WebResourceResponse? {
                        val url = request?.url ?: return null
                        return assetLoader.shouldInterceptRequest(url)
                    }

                    override fun onPageFinished(view: android.webkit.WebView?, url: String?) {
                        android.util.Log.i("MapWebView", "pageFinished: $url")
                        pageReady.value = true
                        // re-împinge payloadul curent la fiecare load (pagina se poate
                        // reîncărca o dată singură — guard anti-0px — și atunci harta
                        // pornește goală fără retrimitea rutelor)
                        pendingJs.value?.let { view?.evaluateJavascript(it, null) }
                        pendingJs.value = null
                        view?.evaluateJavascript(
                            "window.kineticUpdate&&window.kineticUpdate(${latestPayload.value});", null
                        )
                    }

                    override fun onReceivedError(
                        view: android.webkit.WebView?,
                        request: android.webkit.WebResourceRequest?,
                        error: android.webkit.WebResourceError?
                    ) {
                        android.util.Log.e(
                            "MapWebView",
                            "loadError ${error?.errorCode} '${error?.description}' url=${request?.url}"
                        )
                    }
                }
                // Încărcăm pagina DOUP după ce WebView-ul are dimensiune reală.
                // Primul layout din Compose AndroidView e adesea 0px; dacă mapbox
                // construiește harta atunci, cere 0 tile și nu se mai pornște.
                val mapUrl = "https://appassets.androidplatform.net/assets/mapbox/map.html" +
                    if (isDark) "?dark=1" else ""
                var loadStarted = false
                addOnLayoutChangeListener { v, _, _, _, _, _, _, _, _ ->
                    if (!loadStarted && v.width > 0 && v.height > 0) {
                        loadStarted = true
                        loadUrl(mapUrl)
                    }
                }
                // safety: dacă layout-ul vine târziu, încărcăm oricum după 400ms
                postDelayed({ if (!loadStarted) { loadStarted = true; loadUrl(mapUrl) } }, 400)
            }
        },
        update = { webView ->
            if (payload != lastPushed.value) {
                lastPushed.value = payload
                val js = "window.kineticUpdate&&window.kineticUpdate($payload);"
                if (pageReady.value) webView.evaluateJavascript(js, null) else pendingJs.value = js
            }
        },
        onRelease = { webView ->
            webView.stopLoading()
            webView.destroy()
        },
        modifier = modifier
    )
}

@Composable
private fun MetricTile(
    modifier: Modifier = Modifier,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    iconPainter: Painter? = null,
    value: String,
    unit: String,
    label: String,
    iconColor: Color,
    cardBg: Color,
    textPrimary: Color,
    textSecondary: Color
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (iconPainter != null) {
                Icon(
                    iconPainter,
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier.size(18.dp)
                )
            } else if (icon != null) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(Modifier.height(4.dp))
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    value,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Black,
                    color = textPrimary,
                    fontFamily = JetBrainsMono,
                    maxLines = 1
                )
                if (unit.isNotEmpty()) {
                    Spacer(Modifier.width(2.dp))
                    Text(unit, fontSize = 9.sp, color = textSecondary)
                }
            }
            Spacer(Modifier.height(2.dp))
            Text(
                label,
                fontSize = 9.sp,
                color = textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun PulseCard(
    healthAvailable: Boolean,
    granted: Boolean,
    samples: List<Pair<Long, Int>>,
    onConnect: () -> Unit,
    cardBg: Color,
    accent: Color,
    textPrimary: Color,
    textSecondary: Color,
    strings: Strings
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .background(RecoveryRed.copy(alpha = 0.14f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Favorite,
                        contentDescription = null,
                        tint = RecoveryRed,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Spacer(Modifier.width(10.dp))
                Text(
                    strings.pulse.uppercase(),
                    fontSize = 12.sp,
                    letterSpacing = 2.sp,
                    fontWeight = FontWeight.Bold,
                    color = textPrimary
                )
                Spacer(Modifier.weight(1f))
                if (samples.isNotEmpty()) {
                    Text("bpm", fontSize = 10.sp, color = textSecondary, fontFamily = JetBrainsMono)
                }
            }
            Spacer(Modifier.height(12.dp))

            when {
                !healthAvailable -> {
                    Text(
                        strings.connectWatchHint,
                        fontSize = 12.sp,
                        color = textSecondary,
                        lineHeight = 17.sp
                    )
                }
                !granted -> {
                    Text(
                        strings.connectWatchHint,
                        fontSize = 12.sp,
                        color = textSecondary,
                        lineHeight = 17.sp
                    )
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = onConnect,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = RecoveryRed,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(
                            Icons.Default.Favorite,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(strings.connectWatch, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    }
                }
                samples.isEmpty() -> {
                    Text(strings.noHeartRateData, fontSize = 12.sp, color = textSecondary)
                }
                else -> {
                    val current = samples.last().second
                    val min = samples.minOf { it.second }
                    val max = samples.maxOf { it.second }
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            "$current",
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Black,
                            color = textPrimary,
                            fontFamily = JetBrainsMono
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            "bpm",
                            fontSize = 11.sp,
                            color = textSecondary,
                            modifier = Modifier.padding(bottom = 5.dp)
                        )
                        Spacer(Modifier.weight(1f))
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                "${strings.heartRateMin} $min",
                                fontSize = 11.sp,
                                color = textSecondary,
                                fontFamily = JetBrainsMono
                            )
                            Text(
                                "${strings.heartRateMax} $max",
                                fontSize = 11.sp,
                                color = textSecondary,
                                fontFamily = JetBrainsMono
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    PulseChart(
                        samples = samples,
                        lineColor = RecoveryRed,
                        fillColor = RecoveryRed.copy(alpha = 0.22f),
                        gridColor = textSecondary.copy(alpha = 0.18f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(84.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun PulseChart(
    samples: List<Pair<Long, Int>>,
    lineColor: Color,
    fillColor: Color,
    gridColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        if (samples.size < 2) return@Canvas
        for (i in 1..3) {
            val y = size.height * i / 4f
            drawLine(
                color = gridColor,
                start = Offset(0f, y),
                end = Offset(size.width, y),
                strokeWidth = 1.dp.toPx()
            )
        }
        val minV = samples.minOf { it.second }.toFloat()
        val maxV = samples.maxOf { it.second }.toFloat()
        val range = (maxV - minV).coerceAtLeast(4f)
        val stepX = size.width / (samples.size - 1)
        val topPad = size.height * 0.12f
        val usable = size.height - topPad * 2
        val path = Path()
        val fill = Path()
        samples.forEachIndexed { index, sample ->
            val x = index * stepX
            val y = size.height - topPad - ((sample.second - minV) / range) * usable
            if (index == 0) {
                path.moveTo(x, y)
                fill.moveTo(x, size.height)
                fill.lineTo(x, y)
            } else {
                path.lineTo(x, y)
                fill.lineTo(x, y)
            }
        }
        fill.lineTo(size.width, size.height)
        fill.close()
        drawPath(fill, brush = Brush.verticalGradient(listOf(fillColor, Color.Transparent)))
        drawPath(
            path,
            color = lineColor,
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

@Composable
private fun StatCard(
    modifier: Modifier = Modifier,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    iconPainter: Painter? = null,
    value: String,
    unit: String,
    label: String,
    cardBg: Color,
    accent: Color,
    textPrimary: Color,
    textSecondary: Color,
    iconBgColor: Color = accent,
    isPrimary: Boolean = false,
    valueColor: Color = textPrimary
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = if (isPrimary) DarkCard else cardBg)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(if (isPrimary) 16.dp else 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(if (isPrimary) 44.dp else 36.dp)
                                        .background(iconBgColor.copy(alpha = 0.18f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (iconPainter != null) {
                    Icon(
                        iconPainter,
                        contentDescription = null,
                        tint = iconBgColor,
                        modifier = Modifier.size(if (isPrimary) 22.dp else 18.dp)
                    )
                } else {
                    Icon(
                        icon!!,
                        contentDescription = null,
                        tint = iconBgColor,
                        modifier = Modifier.size(if (isPrimary) 22.dp else 18.dp)
                    )
                }
            }
            Spacer(Modifier.width(10.dp))
            Column {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        value,
                        fontSize = if (isPrimary) 22.sp else 16.sp,
                        fontWeight = FontWeight.Black,
                        color = if (isPrimary) Color.White else valueColor,
                        fontFamily = JetBrainsMono
                    )
                    if (unit.isNotEmpty()) {
                        Spacer(Modifier.width(3.dp))
                        Text(
                            unit,
                            fontSize = if (isPrimary) 11.sp else 11.sp,
                            color = if (isPrimary) Color.White.copy(alpha = 0.6f) else textSecondary,
                            modifier = Modifier.padding(bottom = if (isPrimary) 2.dp else 2.dp)
                        )
                    }
                }
                Text(
                    label,
                    fontSize = if (isPrimary) 12.sp else 11.sp,
                    color = if (isPrimary) Color.White.copy(alpha = 0.5f) else textSecondary
                )
            }
        }
    }
}

@Composable
private fun RouteDetailContent(
    route: CardioRouteEntity,
    accent: Color,
    cardBg: Color,
    textPrimary: Color,
    textSecondary: Color,
    isDark: Boolean,
    strings: Strings
) {
    val routePoints = remember(route) {
        route.routePoints.split(";").filter { it.contains(",") }.mapNotNull { pair ->
            val parts = pair.split(",")
            if (parts.size == 2) {
                val lat = parts[0].toDoubleOrNull()
                val lng = parts[1].toDoubleOrNull()
                if (lat != null && lng != null) GpsPoint(lat, lng, 0L) else null
            } else null
        }
    }

    val stepsEstimate = (route.distanceKm * 1312).toInt().coerceIn(0, 99999)

    Column(modifier = Modifier.padding(16.dp)) {
        Text(
            strings.savedRoutes.uppercase(),
            fontSize = 12.sp,
            letterSpacing = 2.sp,
            color = accent,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(12.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp),
            colors = CardDefaults.cardColors(containerColor = cardBg)
        ) {
            Box(modifier = Modifier.height(300.dp).fillMaxWidth()) {
                RouteCanvas(
                    points = routePoints,
                    isTracking = false,
                    lastLocation = null,
                    isDark = isDark,
                    modifier = Modifier.fillMaxSize()
                )
                if (routePoints.isEmpty()) {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            painterResource(R.drawable.ic_route_map),
                            contentDescription = null,
                            tint = textPrimary,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            strings.noDataYet,
                            color = textSecondary,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StatCard(
                modifier = Modifier.weight(1f),
                iconPainter = painterResource(R.drawable.ic_distance),
                value = String.format(Locale.US, "%.2f", route.distanceKm),
                unit = "km",
                label = strings.distance,
                cardBg = cardBg,
                accent = accent,
                textPrimary = textPrimary,
                textSecondary = textSecondary,
                iconBgColor = textPrimary
            )
            StatCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Default.Timer,
                value = formatDurationShort(route.durationMs),
                unit = "",
                label = strings.duration,
                cardBg = cardBg,
                accent = accent,
                textPrimary = textPrimary,
                textSecondary = textSecondary,
                iconBgColor = textPrimary
            )
        }

        Spacer(Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StatCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Default.Speed,
                value = String.format(Locale.US, "%.1f", route.avgSpeedKmh),
                unit = "km/h",
                label = strings.speed,
                cardBg = cardBg,
                accent = accent,
                textPrimary = textPrimary,
                textSecondary = textSecondary
            )
            StatCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Default.LocalFireDepartment,
                value = String.format(Locale.US, "%.0f", route.caloriesBurned),
                unit = "kcal",
                label = strings.caloriesBurned,
                cardBg = cardBg,
                accent = accent,
                textPrimary = textPrimary,
                textSecondary = textSecondary
            )
        }

        Spacer(Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StatCard(
                modifier = Modifier.weight(1f),
                iconPainter = painterResource(R.drawable.ic_footstep),
                value = "$stepsEstimate",
                unit = "",
                label = strings.steps,
                cardBg = cardBg,
                accent = accent,
                textPrimary = textPrimary,
                textSecondary = textSecondary
            )
            StatCard(
                modifier = Modifier.weight(1f),
                icon = Icons.Default.FitnessCenter,
                value = routePoints.size.toString(),
                unit = "pts",
                label = strings.routePoints,
                cardBg = cardBg,
                accent = accent,
                textPrimary = textPrimary,
                textSecondary = textSecondary
            )
        }

        Spacer(Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = cardBg)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    route.name,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = textPrimary
                )
                Spacer(Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()).format(Date(route.startTime)),
                        fontSize = 12.sp,
                        color = textSecondary
                    )
                    Text(
                        route.activityType.let { when(it) { "running" -> strings.running; "cycling" -> strings.cycling; "walking" -> strings.walking; else -> it } },
                        fontSize = 12.sp,
                        color = accent
                    )
                }
            }
        }
    }
}

@Composable
private fun SavedRoutesSection(
    routes: List<CardioRouteEntity>,
    accent: Color,
    cardBg: Color,
    textPrimary: Color,
    textSecondary: Color,
    isDark: Boolean,
    strings: Strings,
    onRouteClick: (CardioRouteEntity) -> Unit,
    onDelete: (CardioRouteEntity) -> Unit
) {
    Column(modifier = Modifier.padding(16.dp)) {
        Text(
            strings.savedRoutes.uppercase(),
            fontSize = 12.sp,
            letterSpacing = 2.sp,
            color = accent,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(12.dp))

        if (routes.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = cardBg)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(painterResource(R.drawable.ic_route_map), contentDescription = null, tint = textSecondary, modifier = Modifier.size(40.dp))
                    Spacer(Modifier.height(8.dp))
                    Text(strings.noSavedRoutes, color = textSecondary, fontSize = 13.sp, textAlign = TextAlign.Center)
                }
            }
        } else {
            routes.forEach { route ->
                var showDeleteConfirm by remember { mutableStateOf(false) }
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                        .clickable { onRouteClick(route) },
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = cardBg)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                                                .background(accent.copy(alpha = 0.12f), RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                when (route.activityType) {
                                    "cycling" -> Icons.Default.DirectionsBike
                                    "walking" -> Icons.Default.DirectionsWalk
                                    else -> Icons.Default.DirectionsRun
                                },
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(route.name, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = textPrimary)
                            Spacer(Modifier.height(2.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text("${String.format(Locale.US, "%.2f", route.distanceKm)} km", fontSize = 12.sp, color = textSecondary, fontFamily = JetBrainsMono)
                                Text(formatDurationShort(route.durationMs), fontSize = 12.sp, color = textSecondary, fontFamily = JetBrainsMono)
                                Text("${String.format(Locale.US, "%.0f", route.caloriesBurned)} kcal", fontSize = 12.sp, color = textSecondary, fontFamily = JetBrainsMono)
                            }
                            Spacer(Modifier.height(2.dp))
                            Text(
                                SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()).format(Date(route.startTime)),
                                fontSize = 12.sp,
                                color = textSecondary.copy(alpha = 0.6f)
                            )
                        }
                        IconButton(onClick = { showDeleteConfirm = true }) {
                            Icon(Icons.Default.Delete, contentDescription = strings.delete, tint = RecoveryRed, modifier = Modifier.size(18.dp))
                        }
                    }
                }

                if (showDeleteConfirm) {
                    AlertDialog(
                        onDismissRequest = { showDeleteConfirm = false },
                        containerColor = cardBg,
                        titleContentColor = textPrimary,
                        title = { Text(strings.deleteRoute, fontWeight = FontWeight.Bold) },
                        confirmButton = {
                            Button(
                                onClick = { onDelete(route); showDeleteConfirm = false },
                                modifier = Modifier.background(buttonBg(isDark), RoundedCornerShape(10.dp)),
                                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent, contentColor = buttonText(isDark)),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(strings.delete, color = buttonText(isDark))
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { showDeleteConfirm = false }) {
                                Text(strings.cancel, color = accent)
                            }
                        }
                    )
                }
            }
        }
    }
}

private fun formatDurationShort(ms: Long): String {
    val totalSeconds = ms / 1000
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60
    return if (hours > 0) String.format(Locale.US, "%d:%02d:%02d", hours, minutes, seconds)
    else String.format(Locale.US, "%02d:%02d", minutes, seconds)
}
