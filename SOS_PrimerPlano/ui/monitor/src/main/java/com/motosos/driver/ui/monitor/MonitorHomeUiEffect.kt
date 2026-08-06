package com.motosos.driver.ui.monitor

import com.motosos.driver.domain.model.MonitorAlert

sealed interface MonitorHomeUiEffect {
    data class ViewLocation(val alert: MonitorAlert) : MonitorHomeUiEffect
    data class CallDriver(val phone: String) : MonitorHomeUiEffect
    data class ShareLocation(val alert: MonitorAlert) : MonitorHomeUiEffect
    data class SendMessage(val phone: String) : MonitorHomeUiEffect
}
