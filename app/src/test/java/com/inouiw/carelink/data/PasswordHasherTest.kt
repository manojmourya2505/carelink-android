package com.inouiw.carelink.data

// What it does: unit tests for the password hashing (PBKDF2).

import com.inouiw.carelink.data.security.PasswordHasher
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

// Checks the right password works, a wrong one fails, salts make hashes differ,
// and the plain password never appears in the stored hash.
class PasswordHasherTest {

    @Test
    fun `correct password verifies`() {
        val salt = PasswordHasher.newSalt()
        val hash = PasswordHasher.hash("test1234", salt)

        assertTrue(PasswordHasher.verify("test1234", salt, hash))
    }

    @Test
    fun `wrong password does not verify`() {
        val salt = PasswordHasher.newSalt()
        val hash = PasswordHasher.hash("test1234", salt)

        assertFalse(PasswordHasher.verify("test12345", salt, hash))
        assertFalse(PasswordHasher.verify("", salt, hash))
    }

    @Test
    fun `same password and salt give the same hash`() {
        val salt = PasswordHasher.newSalt()

        assertEquals(PasswordHasher.hash("test1234", salt), PasswordHasher.hash("test1234", salt))
    }

    @Test
    fun `different salts give different hashes for the same password`() {
        val first = PasswordHasher.hash("test1234", PasswordHasher.newSalt())
        val second = PasswordHasher.hash("test1234", PasswordHasher.newSalt())

        assertNotEquals(first, second)
    }

    @Test
    fun `hash never contains the plain password`() {
        val hash = PasswordHasher.hash("test1234", PasswordHasher.newSalt())

        assertFalse(hash.contains("test1234"))
    }
}
