package com.example.papertradingsimulator.domain

import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

data class HashedPassword(val hash: String, val salt: String)

object PasswordHasher {
    // SHA-1 encryption
    private const val ALGORITHM = "PBKDF2WithHmacSHA1"
    private const val ITERATIONS = 120_000
    private const val KEY_BITS = 160
    private const val SALT_BYTES = 16

    fun hash(password: String): HashedPassword {
        val salt = ByteArray(SALT_BYTES).also { SecureRandom().nextBytes(it) }
        return HashedPassword(hash = derive(password, salt).toHex(), salt = salt.toHex())
    }

    fun verify(password: String, expected: HashedPassword): Boolean {
        val actual = derive(password, expected.salt.hexToBytes())
        return MessageDigest.isEqual(actual, expected.hash.hexToBytes())
    }

    private fun derive(password: String, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(password.toCharArray(), salt, ITERATIONS, KEY_BITS)
        return SecretKeyFactory.getInstance(ALGORITHM).generateSecret(spec).encoded
    }

    private fun ByteArray.toHex(): String = joinToString("") { "%02x".format(it) }

    private fun String.hexToBytes(): ByteArray =
        chunked(2).map { it.toInt(16).toByte() }.toByteArray()
}
