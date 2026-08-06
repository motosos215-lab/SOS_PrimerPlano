package com.motosos.driver.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.motosos.driver.ui.driver.DriverHomeRoute
import com.motosos.driver.ui.emergency.EmergencyRoute
import com.motosos.driver.ui.monitor.MonitorHomeRoute
import com.motosos.driver.ui.permissions.PermissionsRoute
import com.motosos.driver.core.permissions.TripRequirements

@Composable
fun MotoSosNavHost(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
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
            DriverHomeRoute()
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
