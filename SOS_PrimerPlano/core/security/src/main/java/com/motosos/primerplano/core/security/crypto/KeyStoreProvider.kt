package com.motosos.driver.core.security.crypto

interface KeyStoreProvider {
    fun getOrCreateKeyAlias(): String
}
