package com.mindmatrix.nammaraste

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.mindmatrix.nammaraste.data.AppDatabase
import com.mindmatrix.nammaraste.ui.components.BottomNavigationBar
import com.mindmatrix.nammaraste.ui.screens.*
import com.mindmatrix.nammaraste.ui.theme.NammaRasteHealthTheme
import com.mindmatrix.nammaraste.viewmodel.MainViewModel
import com.mindmatrix.nammaraste.viewmodel.MainViewModelFactory
import com.mindmatrix.nammaraste.viewmodel.UserRole
import java.net.URLEncoder

class MainActivity : ComponentActivity() {
    private val database by lazy { AppDatabase.getDatabase(this) }
    private val viewModel: MainViewModel by viewModels {
        MainViewModelFactory(database.appDao())
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        setContent {
            NammaRasteHealthTheme {
                val navController = rememberNavController()
                val userRole by viewModel.currentUserRole.collectAsState()
                
                LaunchedEffect(Unit) {
                    viewModel.seedData()
                }

                val startDestination = if (userRole == UserRole.NONE) "role_selection" else "dashboard"

                Scaffold(
                    bottomBar = { 
                        if (userRole != UserRole.NONE) {
                            BottomNavigationBar(navController) 
                        }
                    }
                ) { innerPadding ->
                    Surface(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        NavHost(navController = navController, startDestination = startDestination) {
                            composable("role_selection") {
                                RoleSelectionScreen(
                                    viewModel = viewModel,
                                    onNavigateToPublic = {
                                        navController.navigate("dashboard") {
                                            popUpTo("role_selection") { inclusive = true }
                                        }
                                    },
                                    onNavigateToGovLogin = {
                                        navController.navigate("gov_login")
                                    }
                                )
                            }
                            composable("gov_login") {
                                GovLoginScreen(
                                    viewModel = viewModel,
                                    onLoginSuccess = {
                                        navController.navigate("dashboard") {
                                            popUpTo("role_selection") { inclusive = true }
                                        }
                                    },
                                    onBack = { navController.popBackStack() }
                                )
                            }
                            composable("dashboard") {
                                DashboardScreen(
                                    viewModel = viewModel,
                                    onNavigateToReport = {
                                        navController.navigate("report_map")
                                    },
                                    onNavigateToInfo = { navController.navigate("project_info") },
                                    onNavigateToNotifications = { navController.navigate("notifications") }
                                )
                            }
                            composable("notifications") {
                                NotificationsScreen(
                                    viewModel = viewModel,
                                    onBack = { navController.popBackStack() }
                                )
                            }
                            composable("project_info") {
                                ProjectInfoScreen(onBack = { navController.popBackStack() })
                            }
                            composable("directory") {
                                RoadDirectoryScreen(
                                    viewModel = viewModel,
                                    onNavigateToDetail = { roadId -> navController.navigate("detail/$roadId") }
                                )
                            }
                            composable(
                                route = "detail/{roadId}",
                                arguments = listOf(navArgument("roadId") { type = NavType.IntType })
                            ) { backStackEntry ->
                                val roadId = backStackEntry.arguments?.getInt("roadId") ?: 1
                                RoadDetailScreen(
                                    roadId = roadId,
                                    viewModel = viewModel,
                                    onNavigateToReport = {
                                        navController.navigate("report_map")
                                    }
                                )
                            }
                            composable("report_map") {
                                ReportMapScreen(
                                    viewModel = viewModel,
                                    onNavigateToReport = { roadId, lat, lng -> 
                                        navController.navigate("report/$roadId/$lat/$lng") 
                                    }
                                )
                            }
                            composable(
                                route = "report/{roadId}/{lat}/{lng}",
                                arguments = listOf(
                                    navArgument("roadId") { type = NavType.IntType },
                                    navArgument("lat") { type = NavType.FloatType },
                                    navArgument("lng") { type = NavType.FloatType }
                                )
                            ) { backStackEntry ->
                                val roadId = backStackEntry.arguments?.getInt("roadId") ?: -1
                                val lat = backStackEntry.arguments?.getFloat("lat")?.toDouble() ?: 0.0
                                val lng = backStackEntry.arguments?.getFloat("lng")?.toDouble() ?: 0.0
                                ReportDamageScreen(
                                    roadId = roadId,
                                    lat = lat,
                                    lng = lng,
                                    viewModel = viewModel,
                                    onNavigateBack = { navController.popBackStack() }
                                )
                            }
                            composable("reports_list") {
                                IssuesListScreen(
                                    viewModel = viewModel,
                                    onIssueClick = { roadId, lat, lng, address, roadName ->
                                        val encodedAddress = URLEncoder.encode(address, "UTF-8")
                                        val encodedRoadName = URLEncoder.encode(roadName, "UTF-8")
                                        navController.navigate("view_issue/$roadId/$lat/$lng/$encodedAddress/$encodedRoadName")
                                    }
                                )
                            }
                            composable(
                                route = "view_issue/{roadId}/{lat}/{lng}/{address}/{roadName}",
                                arguments = listOf(
                                    navArgument("roadId") { type = NavType.IntType },
                                    navArgument("lat") { type = NavType.FloatType },
                                    navArgument("lng") { type = NavType.FloatType },
                                    navArgument("address") { type = NavType.StringType },
                                    navArgument("roadName") { type = NavType.StringType }
                                )
                            ) { backStackEntry ->
                                val roadId = backStackEntry.arguments?.getInt("roadId") ?: -1
                                val lat = backStackEntry.arguments?.getFloat("lat")?.toDouble() ?: 0.0
                                val lng = backStackEntry.arguments?.getFloat("lng")?.toDouble() ?: 0.0
                                val address = backStackEntry.arguments?.getString("address") ?: ""
                                val roadName = backStackEntry.arguments?.getString("roadName") ?: ""
                                IssueLocationScreen(
                                    roadId = roadId,
                                    lat = lat,
                                    lng = lng,
                                    address = address,
                                    roadName = roadName,
                                    viewModel = viewModel,
                                    onBack = { navController.popBackStack() }
                                )
                            }
                            composable("profile") {
                                ProfileScreen(
                                    viewModel = viewModel,
                                    onLogout = {
                                        viewModel.setUserRole(UserRole.NONE)
                                        navController.navigate("role_selection") {
                                            popUpTo(0) { inclusive = true }
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
