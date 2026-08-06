package com.motosos.driver.domain.sync

data class RetryPolicy(
    val maxAttempts: Int = 3,
    val backoffMillis: Long = 2_000L,
) {
    init {
        require(maxAttempts > 0) { "maxAttempts debe ser mayor a cero" }
        require(backoffMillis >= 0L) { "backoffMillis no puede ser negativo" }
    }

    fun canRetry(attempts: Int): Boolean = attempts < maxAttempts
}
