package com.motosos.driver.core.security.crypto

import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PasswordHasherTest {

    private val hasher = PasswordHasher()

    @Test
    fun `hash then verify with same password succeeds`() {
        val stored = hasher.hash("mi-password-secreta")
        assertTrue(hasher.verify("mi-password-secreta", stored))
    }

    @Test
    fun `verify with wrong password fails`() {
        val stored = hasher.hash("correcta")
        assertFalse(hasher.verify("incorrecta", stored))
    }

    @Test
    fun `hash produces salted non-deterministic values`() {
        val first = hasher.hash("misma")
        val second = hasher.hash("misma")
        assertNotEquals(first, second)
        assertTrue(hasher.verify("misma", first))
        assertTrue(hasher.verify("misma", second))
    }

    @Test
    fun `verify rejects malformed stored value`() {
        assertFalse(hasher.verify("x", "no-es-un-hash"))
        assertFalse(hasher.verify("x", "pbkdf2_sha256${'$'}abc${'$'}xyz${'$'}zz"))
    }

    @Test
    fun `verify rejects tampered stored hash`() {
        val stored = hasher.hash("clave")
        val tampered = stored.dropLast(1) + if (stored.last() == '0') '1' else '0'
        assertFalse(hasher.verify("clave", tampered))
    }
}
