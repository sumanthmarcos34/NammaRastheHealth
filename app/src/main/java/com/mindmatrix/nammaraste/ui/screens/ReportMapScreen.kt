package com.mindmatrix.nammaraste.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.location.Geocoder
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.*
import com.google.maps.android.compose.*
import com.mindmatrix.nammaraste.viewmodel.MainViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

@SuppressLint("MissingPermission")
@OptIn(ExperimentalPermissionsApi::class, ExperimentalMaterial3Api::class)
@Composable
fun ReportMapScreen(
    viewModel: MainViewModel,
    onNavigateToReport: (Int, Double, Double) -> Unit
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val locationPermissionState = rememberPermissionState(Manifest.permission.ACCESS_FINE_LOCATION)
    
    val roads by viewModel.getAllRoads().collectAsState(initial = emptyList())
    val allReports by viewModel.getAllReports().collectAsState(initial = emptyList())
    
    var selectedRoadId by remember { mutableStateOf<Int?>(null) }
    var droppedPin by remember { mutableStateOf<LatLng?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var isSearching by remember { mutableStateOf(false) }
    var detectedRoadName by remember { mutableStateOf<String?>(null) }

    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(LatLng(12.9716, 77.5946), 13f)
    }

    val selectedRoad = roads.find { it.id == selectedRoadId }
    val contractor by if (selectedRoad != null) {
        viewModel.getContractorById(selectedRoad.contractorId).collectAsState(initial = null)
    } else {
        remember { mutableStateOf(null) }
    }

    LaunchedEffect(droppedPin) {
        droppedPin?.let { pin ->
            val nearestDbRoad = viewModel.findNearestRoad(pin.latitude, pin.longitude)
            if (nearestDbRoad != null && nearestDbRoad.second < 0.1) {
                detectedRoadName = nearestDbRoad.first.name
                selectedRoadId = nearestDbRoad.first.id
            } else {
                scope.launch(Dispatchers.IO) {
                    try {
                        val geocoder = Geocoder(context, Locale.getDefault())
                        val addresses = geocoder.getFromLocation(pin.latitude, pin.longitude, 1)
                        withContext(Dispatchers.Main) {
                            if (!addresses.isNullOrEmpty()) {
                                val addr = addresses[0]
                                detectedRoadName = addr.thoroughfare ?: addr.featureName ?: "Custom Location"
                            } else {
                                detectedRoadName = "Custom Location"
                            }
                        }
                    } catch (e: Exception) {
                        withContext(Dispatchers.Main) {
                            detectedRoadName = "Custom Location"
                        }
                    }
                }
            }
        } ?: run {
            detectedRoadName = null
        }
    }

    fun performSearch() {
        if (searchQuery.isBlank()) return
        isSearching = true
        focusManager.clearFocus()
        val foundRoad = roads.find { it.name.contains(searchQuery, ignoreCase = true) }
        if (foundRoad != null) {
            scope.launch {
                cameraPositionState.animate(CameraUpdateFactory.newLatLngZoom(LatLng(foundRoad.startLat, foundRoad.startLng), 16f))
                selectedRoadId = foundRoad.id
                droppedPin = null
                isSearching = false
            }
        } else {
            scope.launch(Dispatchers.IO) {
                try {
                    val geocoder = Geocoder(context, Locale.getDefault())
                    val lat = cameraPositionState.position.target.latitude
                    val lng = cameraPositionState.position.target.longitude
                    val addresses = geocoder.getFromLocationName(searchQuery, 1, lat - 0.5, lng - 0.5, lat + 0.5, lng + 0.5)
                    withContext(Dispatchers.Main) {
                        if (!addresses.isNullOrEmpty()) {
                            val target = LatLng(addresses[0].latitude, addresses[0].longitude)
                            cameraPositionState.animate(CameraUpdateFactory.newLatLngZoom(target, 16f))
                            droppedPin = target
                            selectedRoadId = null
                        } else {
                            val globalAddresses = geocoder.getFromLocationName(searchQuery, 1)
                            if (!globalAddresses.isNullOrEmpty()) {
                                val target = LatLng(globalAddresses[0].latitude, globalAddresses[0].longitude)
                                cameraPositionState.animate(CameraUpdateFactory.newLatLngZoom(target, 16f))
                                droppedPin = target
                                selectedRoadId = null
                            } else {
                                Toast.makeText(context, "Location not found", Toast.LENGTH_SHORT).show()
                            }
                        }
                        isSearching = false
                    }
                } catch (e: Exception) {
                    withContext(Dispatchers.Main) {
                        Toast.makeText(context, "Search error", Toast.LENGTH_SHORT).show()
                        isSearching = false
                    }
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        if (!locationPermissionState.status.isGranted) {
            locationPermissionState.launchPermissionRequest()
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = cameraPositionState,
            properties = MapProperties(
                isMyLocationEnabled = locationPermissionState.status.isGranted,
                mapStyleOptions = MapStyleOptions(googleMapStyle)
            ),
            uiSettings = MapUiSettings(
                myLocationButtonEnabled = false,
                zoomControlsEnabled = false,
                mapToolbarEnabled = false
            ),
            onMapClick = { latLng ->
                droppedPin = latLng
                selectedRoadId = null
                focusManager.clearFocus()
            }
        ) {
            roads.forEach { road ->
                val roadReports = allReports.filter { it.roadId == road.id }
                val hasUnresolvedIssues = roadReports.any { !it.isResolved }
                
                // Color Logic:
                // Red segment for roads with unresolved issues.
                // Green segment for roads where ALL issues are resolved.
                val roadColor = when {
                    hasUnresolvedIssues -> Color(0xFFFF3D00) // Vibrant "Live" Red
                    roadReports.isNotEmpty() -> Color(0xFF00E676) // Vibrant "Fixed" Green
                    else -> MaterialTheme.colorScheme.primary.copy(alpha = 0.2f) // Default subtle
                }

                // Polyline representing the road's current health status
                Polyline(
                    points = listOf(LatLng(road.startLat, road.startLng), LatLng(road.endLat, road.endLng)),
                    color = roadColor,
                    width = 20f,
                    startCap = RoundCap(),
                    endCap = RoundCap(),
                    jointType = JointType.ROUND,
                    clickable = true,
                    zIndex = if (hasUnresolvedIssues) 2f else 1f,
                    onClick = {
                        selectedRoadId = road.id
                        droppedPin = null
                    }
                )

                // Very faint marker to indicate road identity without cluttering
                Marker(
                    state = MarkerState(position = LatLng(road.startLat, road.startLng)),
                    title = road.name,
                    alpha = 0.05f,
                    onClick = {
                        selectedRoadId = road.id
                        droppedPin = null
                        false
                    }
                )
            }
            
            // Markers for each individual report - helps users see exactly where issues are
            allReports.forEach { report ->
                Marker(
                    state = MarkerState(position = LatLng(report.latitude, report.longitude)),
                    title = report.description,
                    snippet = if (report.isResolved) "Fixed ✅" else "Issue Pending ⚠️",
                    icon = BitmapDescriptorFactory.defaultMarker(
                        if (report.isResolved) BitmapDescriptorFactory.HUE_GREEN 
                        else BitmapDescriptorFactory.HUE_RED
                    ),
                    alpha = 0.9f
                )
            }
            
            droppedPin?.let {
                Marker(
                    state = MarkerState(position = it),
                    title = detectedRoadName ?: "Selected Location",
                    icon = BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_AZURE)
                )
            }
        }

        // Search Bar (Translucent Glassmorphism)
        Card(
            modifier = Modifier.fillMaxWidth().padding(16.dp).align(Alignment.TopCenter),
            shape = RoundedCornerShape(28.dp),
            elevation = CardDefaults.cardElevation(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f))
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 12.dp)) {
                TextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Search road or place...", color = MaterialTheme.colorScheme.onSurfaceVariant) },
                    leadingIcon = { 
                        if (isSearching) CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.primary)
                        else Icon(Icons.Default.Search, contentDescription = null, tint = MaterialTheme.colorScheme.primary) 
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = ""; selectedRoadId = null; droppedPin = null }) {
                                Icon(Icons.Default.Close, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    },
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                    ),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { performSearch() })
                )
            }
        }

        // Current Location Tracker
        FloatingActionButton(
            onClick = {
                if (locationPermissionState.status.isGranted) {
                    val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)
                    fusedLocationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
                        .addOnSuccessListener { currentLoc ->
                            currentLoc?.let {
                                scope.launch {
                                    cameraPositionState.animate(CameraUpdateFactory.newLatLngZoom(LatLng(it.latitude, it.longitude), 16f))
                                }
                            }
                        }
                } else {
                    locationPermissionState.launchPermissionRequest()
                }
            },
            modifier = Modifier.padding(bottom = 120.dp, end = 16.dp).align(Alignment.BottomEnd),
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = Color.White,
            shape = CircleShape
        ) {
            Icon(Icons.Default.MyLocation, contentDescription = "My Location")
        }

        // Info Card
        if (selectedRoadId != null || droppedPin != null) {
            Card(
                modifier = Modifier.fillMaxWidth().padding(16.dp).align(Alignment.BottomCenter),
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    val title = detectedRoadName ?: selectedRoad?.name ?: "Custom Location"
                    Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    
                    if (selectedRoadId != null && contractor != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Built by: ${contractor?.companyName}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                    }

                    Spacer(modifier = Modifier.height(20.dp))
                    Button(
                        onClick = {
                            val roadId = selectedRoadId ?: -1
                            val lat = droppedPin?.latitude ?: selectedRoad?.startLat ?: 0.0
                            val lng = droppedPin?.longitude ?: selectedRoad?.startLng ?: 0.0
                            onNavigateToReport(roadId, lat, lng)
                        },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Text("REPORT DAMAGE HERE", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

val googleMapStyle = """
[
  { "elementType": "geometry", "stylers": [ { "color": "#0A1919" } ] },
  { "elementType": "labels.text.fill", "stylers": [ { "color": "#709B9B" } ] },
  { "elementType": "labels.text.stroke", "stylers": [ { "color": "#0A1919" } ] },
  { "featureType": "road", "elementType": "geometry", "stylers": [ { "color": "#1B3636" } ] },
  { "featureType": "road", "elementType": "labels.text.fill", "stylers": [ { "color": "#4D8080" } ] },
  { "featureType": "water", "elementType": "geometry", "stylers": [ { "color": "#001A1A" } ] }
]
""".trimIndent()
