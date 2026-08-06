package com.motosos.driver.core.security.crypto

import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SecureTokenGeneratorTest {

    private val generator = SecureTokenGenerator()

    @Test
    fun `token is non empty and unique`() {
        val first = generator.generate()
        val second = generator.generate()
        assertTrue(first.isNotBlank())
        assertNotEquals(first, second)
    }

    @Test
    fun `token uses hex charset`() {
        val token = generator.generate()
        assertTrue(token.matches(Regex("^[0-9a-f]+$")))
    }
}
