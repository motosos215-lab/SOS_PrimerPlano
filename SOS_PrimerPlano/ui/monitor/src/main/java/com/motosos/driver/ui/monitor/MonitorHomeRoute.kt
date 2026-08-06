package com.motosos.driver.ui.monitor

import androidx.compose.runtime.Composable

@Composable
fun MonitorHomeRoute() {
    MonitorHomeScreen(
        state = MonitorHomeUiState(),
        onEnterInviteCode = {},
    )
}
