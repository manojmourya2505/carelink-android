package com.inouiw.carelink.data.security

// What it does: turns a password into a scrambled value so the real password is never stored.
// The method is PBKDF2-HMAC-SHA256: the hash is repeated many times with a salt, which makes guessing slow.

import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

// Hashes and checks passwords with PBKDF2.
// Stored value = PBKDF2(password, salt, 120000 rounds, 256-bit key).
/**
 * Salted PBKDF2 hashing so the plain password never touches the database.
 * Call from a background dispatcher: it is deliberately slow.
 */
object PasswordHasher {
    // How many rounds the hash runs. More rounds make each guess slower for an attacker.
    // 120,000 is a common secure choice.
    private const val ITERATIONS = 120_000
    private const val KEY_LENGTH_BITS = 256

    // A salt is random data mixed into the password before hashing. Two users with the same password
    // get different hashes, so one lookup table can't crack many accounts at once.
    fun newSalt(): String {
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        return Base64.getEncoder().encodeToString(bytes)
    }

    // Hashes a password with the salt, using PBKDF2. Returns the result as text, for saving.
    fun hash(password: String, salt: String): String {
        val spec = PBEKeySpec(password.toCharArray(), Base64.getDecoder().decode(salt), ITERATIONS, KEY_LENGTH_BITS)
        try {
            val key = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
            return Base64.getEncoder().encodeToString(key)
        } finally {
            spec.clearPassword()
        }
    }

    // Checks a typed password: hash it with the saved salt, then compare with the saved hash.
    // The compare takes the same time whether it matches or not, so timing can't leak clues.
    /** Constant-time compare so timing doesn't leak how much of the hash matched. */
    fun verify(password: String, salt: String, expectedHash: String): Boolean =
        MessageDigest.isEqual(hash(password, salt).toByteArray(), expectedHash.toByteArray())
}
