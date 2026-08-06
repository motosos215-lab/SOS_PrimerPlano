package com.motosos.driver.ui.monitor

import com.motosos.driver.domain.model.MonitorAlert

sealed interface MonitorHomeUiEffect {
    data class ViewLocation(val alert: MonitorAlert) : MonitorHomeUiEffect
    data class CallDriver(val phone: String) : MonitorHomeUiEffect
}
