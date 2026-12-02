package io.github.haku47.fuwari.core.security

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class PasswordHasherTest {

    @Test
    fun `hash verifies matching secret and rejects wrong secret`() {
        val salt = PasswordHasher.generateSalt()
        val hash = PasswordHasher.hash("fuwari-secret-123", salt)
        assertTrue(PasswordHasher.verify("fuwari-secret-123", salt, hash))
        assertFalse(PasswordHasher.verify("wrong-secret", salt, hash))
    }

    @Test
    fun `different salts produce different hashes for same secret`() {
        val saltA = PasswordHasher.generateSalt()
        val saltB = PasswordHasher.generateSalt()
        val hashA = PasswordHasher.hash("same-password", saltA)
        val hashB = PasswordHasher.hash("same-password", saltB)
        assertNotEquals(hashA, hashB)
    }
}
