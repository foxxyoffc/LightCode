package com.foxxy.lightcode.core.security

import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

object PasswordHasher {
    private const val ITERATIONS = 120_000
    private const val KEY_LENGTH = 256
    private const val SALT_BYTES = 16
    private const val PREFIX = "pbkdf2_sha256"

    private val random = SecureRandom()

    fun hash(password: String): String {
        val salt = ByteArray(SALT_BYTES).also(random::nextBytes)
        val hash = derive(password, salt, ITERATIONS)
        val encoder = Base64.getEncoder().withoutPadding()
        return "$PREFIX$$ITERATIONS$${encoder.encodeToString(salt)}$${encoder.encodeToString(hash)}"
    }

    fun verify(password: String, stored: String): Boolean {
        return runCatching {
            val parts = stored.split('$')
            if (parts.size != 4 || parts[0] != PREFIX) return false
            val iterations = parts[1].toInt()
            val decoder = Base64.getDecoder()
            val salt = decoder.decode(parts[2])
            val expected = decoder.decode(parts[3])
            val actual = derive(password, salt, iterations)
            MessageDigest.isEqual(expected, actual)
        }.getOrDefault(false)
    }

    fun needsRehash(stored: String): Boolean {
        val iterations = stored.split('$').getOrNull(1)?.toIntOrNull() ?: return true
        return iterations < ITERATIONS
    }

    fun constantTimeEquals(first: String, second: String): Boolean =
        MessageDigest.isEqual(first.toByteArray(), second.toByteArray())

    private fun derive(password: String, salt: ByteArray, iterations: Int): ByteArray {
        val spec = PBEKeySpec(password.toCharArray(), salt, iterations, KEY_LENGTH)
        return try {
            SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }
}
