package com.motosos.driver.core.security.crypto

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class OtpGeneratorTest {

    private val generator = OtpGenerator()

    @Test
    fun `generated code is six digits`() {
        val code = generator.generate()
        assertEquals(6, code.length)
        assertTrue(code.all { it.isDigit() })
    }

    @Test
    fun `generated codes are random`() {
        assertNotEquals(generator.generate(), generator.generate())
    }

    @Test
    fun `isValidFormat accepts six digits and rejects others`() {
        assertTrue(generator.isValidFormat("123456"))
        assertFalse(generator.isValidFormat("12345"))
        assertFalse(generator.isValidFormat("abcdef"))
        assertFalse(generator.isValidFormat("1234567"))
    }

    @Test
    fun `isExpired respects ttl`() {
        val issuedAt = 1_000L
        assertFalse(generator.isExpired(issuedAt, issuedAt))
        assertTrue(generator.isExpired(issuedAt, issuedAt + generator.ttlMillis() + 1))
    }
}
