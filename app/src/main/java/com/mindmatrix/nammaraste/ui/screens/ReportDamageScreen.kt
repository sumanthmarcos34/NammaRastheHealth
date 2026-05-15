package com.mindmatrix.nammaraste.ui.screens

import android.content.Context
import android.location.Geocoder
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import coil.compose.rememberAsyncImagePainter
import com.mindmatrix.nammaraste.viewmodel.MainViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportDamageScreen(
    roadId: Int,
    lat: Double,
    lng: Double,
    viewModel: MainViewModel,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    var description by remember { mutableStateOf("") }
    var capturedImageUri by remember { mutableStateOf<Uri?>(null) }
    var tempImageUri by remember { mutableStateOf<Uri?>(null) }

    // Nearest road and Address detection
    var detectedRoadName by remember { mutableStateOf("Detecting nearest road...") }
    var fullAddress by remember { mutableStateOf("Fetching address...") }
    var pincode by remember { mutableStateOf("") }
    var detectedRoadId by remember { mutableStateOf(roadId) }
    
    // MLA / Contractor details (Simulated internet fetch)
    var mlaName by remember { mutableStateOf("Fetching MLA info...") }
    var mlaContact by remember { mutableStateOf("") }

    LaunchedEffect(lat, lng) {
        // Fetch Road Name and Address
        withContext(Dispatchers.IO) {
            val geocoder = Geocoder(context, Locale.getDefault())
            val addresses = try {
                geocoder.getFromLocation(lat, lng, 1)
            } catch (e: Exception) {
                null
            }

            if (roadId == -1) {
                val nearest = viewModel.findNearestRoad(lat, lng)
                withContext(Dispatchers.Main) {
                    if (nearest != null) {
                        detectedRoadName = nearest.first.name
                        detectedRoadId = nearest.first.id
                    } else if (!addresses.isNullOrEmpty()) {
                        val addr = addresses[0]
                        detectedRoadName = addr.thoroughfare ?: addr.featureName ?: "Custom Location"
                    } else {
                        detectedRoadName = "Custom Location"
                    }
                }
            } else {
                viewModel.getRoadById(roadId).collect { road ->
                    withContext(Dispatchers.Main) {
                        if (road != null) {
                            detectedRoadName = road.name
                        }
                    }
                }
            }

            withContext(Dispatchers.Main) {
                if (!addresses.isNullOrEmpty()) {
                    val addr = addresses[0]
                    fullAddress = addr.getAddressLine(0) ?: "Address not found"
                    pincode = addr.postalCode ?: "Unknown"
                    
                    // Simulated Internet Fetch for MLA based on pincode
                    mlaName = getMlaNameForPincode(pincode)
                    mlaContact = getMlaContactForPincode(pincode)
                } else {
                    fullAddress = "Address not found"
                    pincode = "Unknown"
                    mlaName = "Not available"
                }
            }
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            capturedImageUri = tempImageUri
        }
    }

    val currentTimestamp = remember {
        SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Report Issue", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.primary
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("LOCATION DETAILS", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(detectedRoadName, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onSurface)
                    Text(fullAddress, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            "Pincode: $pincode", 
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelLarge, 
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.3f)),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Responsible Authority", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSecondaryContainer)
                    Text(mlaName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSecondaryContainer)
                    if (mlaContact.isNotEmpty()) {
                        Text("Contact: $mlaContact", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.7f))
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
            
            Text("Evidence Photo", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
            Spacer(modifier = Modifier.height(8.dp))
            
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    if (capturedImageUri != null) {
                        Image(
                            painter = rememberAsyncImagePainter(capturedImageUri),
                            contentDescription = "Captured Image",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(12.dp)
                                .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(8.dp))
                        ) {
                            Text(
                                "PHOTO SAVED",
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    } else {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            IconButton(
                                onClick = {
                                    try {
                                        val uri = createTempPictureUri(context)
                                        tempImageUri = uri
                                        cameraLauncher.launch(uri)
                                    } catch (e: Exception) {
                                        Toast.makeText(context, "Camera failed: ${e.message}", Toast.LENGTH_LONG).show()
                                    }
                                },
                                modifier = Modifier
                                    .size(64.dp)
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), CircleShape)
                            ) {
                                Icon(Icons.Default.CameraAlt, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(32.dp))
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Take a Photo", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(20.dp))
            
            Text("Issue Description", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
            Spacer(modifier = Modifier.height(8.dp))
            
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                modifier = Modifier.fillMaxWidth().height(120.dp),
                placeholder = { Text("Describe the damage (e.g. large pothole, broken side)") },
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                )
            )
            
            Spacer(modifier = Modifier.height(32.dp))
            
            Button(
                onClick = {
                    if (capturedImageUri != null && description.isNotBlank()) {
                        viewModel.reportDamage(
                            roadId = detectedRoadId,
                            roadName = detectedRoadName,
                            address = fullAddress,
                            pincode = pincode,
                            contractorName = mlaName,
                            contractorPhone = mlaContact,
                            description = description,
                            latitude = lat,
                            longitude = lng,
                            imageUri = capturedImageUri.toString()
                        )
                        Toast.makeText(context, "Report Submitted! Authorities notified.", Toast.LENGTH_SHORT).show()
                        onNavigateBack()
                    } else {
                        val message = if (capturedImageUri == null) "Photo is mandatory" else "Description is mandatory"
                        Toast.makeText(context, message, Toast.LENGTH_LONG).show()
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                shape = RoundedCornerShape(16.dp),
                enabled = capturedImageUri != null && description.isNotBlank()
            ) {
                Text("SUBMIT REPORT", fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                "Time: $currentTimestamp", 
                modifier = Modifier.fillMaxWidth(),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                style = MaterialTheme.typography.labelSmall, 
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
            )
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

// Helper functions for simulated MLA lookup
private fun getMlaNameForPincode(pincode: String): String {
    return when {
        pincode.startsWith("560001") -> "Shri N.A. Haris"
        pincode.startsWith("560004") -> "Shri Uday Garudachar"
        pincode.startsWith("560066") -> "Shri Manjunatha R."
        pincode.startsWith("560002") -> "Shri R. Ashok"
        pincode.length >= 6 -> "MLA of Area $pincode"
        else -> "Local Representative"
    }
}

private fun getMlaContactForPincode(pincode: String): String {
    return if (pincode.length >= 6) "+91 8022${pincode.takeLast(4)}" else "+91 9900012345"
}

private fun createTempPictureUri(context: Context): Uri {
    val tempFile = File.createTempFile(
        "JPEG_${SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())}_",
        ".jpg",
        context.cacheDir
    )
    return FileProvider.getUriForFile(
        context,
        "com.mindmatrix.nammaraste.fileprovider",
        tempFile
    )
}
