package com.motosos.driver.ui.navigation

sealed class Destination(val route: String) {
    data object ModeSelection : Destination("mode-selection")
    data object DriverHome : Destination("driver/home")
    data object DriverPermissions : Destination("driver/permissions")
    data object DriverTripActive : Destination("driver/trip/active")
    data object DriverIncident : Destination("driver/incident")
    data object DriverHistory : Destination("driver/history")
    data object MonitorHome : Destination("monitor/home")
    data object Emergency : Destination("emergency")
}
