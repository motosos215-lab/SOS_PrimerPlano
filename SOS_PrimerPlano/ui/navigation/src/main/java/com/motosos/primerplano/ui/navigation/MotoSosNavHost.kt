package com.motosos.driver.ui.navigation

import android.content.Intent
import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.motosos.driver.core.permissions.TripRequirements
import com.motosos.driver.service.monitoring.MonitoringForegroundService
import com.motosos.driver.ui.driver.DriverHomeRoute
import com.motosos.driver.ui.emergency.EmergencyRoute
import com.motosos.driver.ui.monitor.MonitorHomeRoute
import com.motosos.driver.ui.permissions.PermissionsRoute

@Composable
fun MotoSosNavHost(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    val context = LocalContext.current
    NavHost(
        navController = navController,
        startDestination = Destination.ModeSelection.route,
        modifier = modifier,
    ) {
        composable(Destination.ModeSelection.route) {
            ModeSelectionScreen(
                onDriverSelected = { navController.navigate(Destination.DriverHome.route) },
                onMonitorSelected = { navController.navigate(Destination.MonitorHome.route) },
                onEmergencySelected = { navController.navigate(Destination.Emergency.route) },
            )
        }
        composable(Destination.DriverHome.route) {
            DriverHomeRoute(
                onStartTrip = {
                    val intent = MonitoringForegroundService.createStartIntent(context)
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        context.startForegroundService(intent)
                    } else {
                        context.startService(intent)
                    }
                },
                onNavigateToPermissions = {
                    navController.navigate(Destination.DriverPermissions.route)
                },
            )
        }
        composable(Destination.DriverPermissions.route) {
            PermissionsRoute(
                permissions = TripRequirements.driverStart,
                onBack = { navController.popBackStack() },
            )
        }
        composable(Destination.MonitorHome.route) {
            MonitorHomeRoute()
        }
        composable(Destination.Emergency.route) {
            EmergencyRoute()
        }
    }
}
