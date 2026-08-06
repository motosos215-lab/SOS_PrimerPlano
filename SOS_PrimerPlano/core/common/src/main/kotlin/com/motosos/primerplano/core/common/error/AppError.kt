package com.motosos.driver.core.common.error

sealed interface AppError {
    data object NetworkUnavailable : AppError
    data object Unauthorized : AppError
    data class Unknown(val cause: Throwable) : AppError
}
