package com.motosos.driver.ui.navigation

sealed class Destination(val route: String) {
    data object ModeSelection : Destination("mode-selection")
    data object DriverHome : Destination("driver/home")
    data object MonitorHome : Destination("monitor/home")
    data object Emergency : Destination("emergency")
}
