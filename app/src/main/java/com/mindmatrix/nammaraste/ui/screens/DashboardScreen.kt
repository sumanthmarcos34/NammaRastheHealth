package com.mindmatrix.nammaraste.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mindmatrix.nammaraste.viewmodel.MainViewModel
import com.mindmatrix.nammaraste.viewmodel.UserRole
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: MainViewModel,
    onNavigateToReport: () -> Unit,
    onNavigateToInfo: () -> Unit,
    onNavigateToNotifications: () -> Unit
) {
    val totalReports by viewModel.getTotalReportsCount().collectAsState(initial = 0)
    val resolvedReports by viewModel.getResolvedReportsCount().collectAsState(initial = 0)
    val roads by viewModel.getAllRoads().collectAsState(initial = emptyList())
    val recentReports by viewModel.getAllReports().collectAsState(initial = emptyList())
    val unreadNotifications by viewModel.getUnreadNotificationsCount().collectAsState(initial = 0)
    val userRole by viewModel.currentUserRole.collectAsState()
    
    val inProgress = (totalReports - resolvedReports).coerceAtLeast(0)
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Column {
                        Text("Namma-Raste", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onPrimary)
                        Text(if (userRole == UserRole.GOVERNMENT) "Authority Portal" else "Citizen Portal", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.7f))
                    }
                },
                actions = {
                    IconButton(onClick = onNavigateToInfo) {
                        Icon(Icons.Default.Info, contentDescription = "Project Info", tint = MaterialTheme.colorScheme.onPrimary)
                    }
                    IconButton(onClick = onNavigateToNotifications) {
                        if (unreadNotifications > 0) {
                            BadgedBox(badge = { Badge { Text(unreadNotifications.toString()) } }) {
                                Icon(Icons.Default.Notifications, contentDescription = "Notifications", tint = MaterialTheme.colorScheme.onPrimary)
                            }
                        } else {
                            Icon(Icons.Default.Notifications, contentDescription = "Notifications", tint = MaterialTheme.colorScheme.onPrimary)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primary)
            )
        },
        floatingActionButton = {
            if (userRole == UserRole.PUBLIC) {
                ExtendedFloatingActionButton(
                    onClick = onNavigateToReport,
                    containerColor = MaterialTheme.colorScheme.secondary,
                    contentColor = Color.White,
                    shape = RoundedCornerShape(16.dp),
                    elevation = FloatingActionButtonDefaults.elevation(8.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("REPORT DAMAGE", fontWeight = FontWeight.Bold)
                }
            }
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
            // Top background gradient header
            Box(modifier = Modifier.fillMaxWidth().height(140.dp).background(
                Brush.verticalGradient(listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.primaryContainer))
            ))

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
            ) {
                // Welcome Text
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        "Namaste, ${if (userRole == UserRole.GOVERNMENT) "Officer" else "Friend"}",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        if (userRole == UserRole.GOVERNMENT) "Real-time infrastructure health monitor." else "Help us build better roads for our village.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
                    )
                }

                // Stats Row
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CoolStatCard(
                        title = "Issues",
                        value = totalReports.toString(),
                        icon = Icons.Rounded.ReportProblem,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.weight(1f)
                    )
                    CoolStatCard(
                        title = "Fixed",
                        value = resolvedReports.toString(),
                        icon = Icons.Rounded.Verified,
                        color = Color(0xFF4CAF50),
                        modifier = Modifier.weight(1f)
                    )
                    CoolStatCard(
                        title = "Pending",
                        value = inProgress.toString(),
                        icon = Icons.Rounded.Pending,
                        color = Color(0xFFFF9800),
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Analytics Card
                Text(
                    "Analytics & Insights",
                    modifier = Modifier.padding(horizontal = 20.dp),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                
                Spacer(modifier = Modifier.height(12.dp))

                Card(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(24.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        DonutChart(
                            modifier = Modifier.size(120.dp),
                            fixed = resolvedReports,
                            pending = inProgress
                        )
                        
                        Spacer(modifier = Modifier.width(32.dp))
                        
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            LegendItem("Good Health", "45%", Color(0xFF4CAF50))
                            LegendItem("Maintenance", "35%", Color(0xFFFFC107))
                            LegendItem("Critical", "20%", MaterialTheme.colorScheme.error)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Recent Reports List
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Recent Activity", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                    TextButton(onClick = { /* Navigate */ }) {
                        Text("View All", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    }
                }

                if (recentReports.isEmpty()) {
                    Box(modifier = Modifier.fillMaxWidth().height(150.dp), contentAlignment = Alignment.Center) {
                        Text("No reports found. You're all clear!", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                } else {
                    recentReports.take(4).forEach { report ->
                        DashboardReportItem(report.description, report.roadName, report.timestamp, report.isResolved)
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }
                
                Spacer(modifier = Modifier.height(80.dp)) // Extra space for FAB
            }
        }
    }
}

@Composable
fun LegendItem(label: String, percentage: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(10.dp).background(color, CircleShape))
        Spacer(modifier = Modifier.width(8.dp))
        Text(label, fontSize = 12.sp, modifier = Modifier.width(85.dp), fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface)
        Text(percentage, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
    }
}

@Composable
fun CoolStatCard(title: String, value: String, icon: ImageVector, color: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.shadow(8.dp, RoundedCornerShape(20.dp), spotColor = color.copy(alpha = 0.5f)),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Box(
                modifier = Modifier.size(36.dp).background(color.copy(alpha = 0.1f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(value, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onSurface)
            Text(title, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun DonutChart(modifier: Modifier, fixed: Int, pending: Int) {
    val total = (fixed + pending).coerceAtLeast(1).toFloat()
    val fixedAngle = (fixed / total) * 360f
    val pendingColor = Color(0xFFFFC107)
    val fixedColor = Color(0xFF4CAF50)
    
    Canvas(modifier = modifier) {
        // Background track
        drawArc(
            color = Color(0xFFF1F2F6).copy(alpha = 0.1f),
            startAngle = 0f,
            sweepAngle = 360f,
            useCenter = false,
            style = Stroke(width = 30f, cap = StrokeCap.Round)
        )
        // Fixed portion
        drawArc(
            color = fixedColor,
            startAngle = -90f,
            sweepAngle = fixedAngle,
            useCenter = false,
            style = Stroke(width = 30f, cap = StrokeCap.Round)
        )
        // Pending portion
        drawArc(
            color = pendingColor,
            startAngle = -90f + fixedAngle,
            sweepAngle = (360f - fixedAngle).coerceAtLeast(1f),
            useCenter = false,
            style = Stroke(width = 30f, cap = StrokeCap.Round)
        )
    }
}

@Composable
fun DashboardReportItem(title: String, road: String, timestamp: Long, isResolved: Boolean) {
    val date = SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault()).format(Date(timestamp))
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(48.dp).clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    if (isResolved) Icons.Default.DoneAll else Icons.Default.Traffic,
                    contentDescription = null,
                    tint = if (isResolved) Color(0xFF4CAF50) else MaterialTheme.colorScheme.primary
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.Bold, maxLines = 1, color = MaterialTheme.colorScheme.onSurface)
                Text("$road • $date", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Surface(
                color = if (isResolved) Color(0xFF1B5E20).copy(alpha = 0.2f) else Color(0xFFFFAB00).copy(alpha = 0.2f),
                shape = CircleShape
            ) {
                Text(
                    if (isResolved) "FIXED" else "PENDING",
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isResolved) Color(0xFF81C784) else Color(0xFFFFD54F),
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}
