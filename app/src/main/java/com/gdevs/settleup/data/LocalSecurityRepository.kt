package com.gdevs.settleup.data

import android.content.Context
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Locale
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

class LocalSecurityRepository(context: Context) {
    private val preferences =
        context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)

    val hasPassword: Boolean
        get() = preferences.contains(PASSWORD_HASH_KEY)

    val hasRecoveryKey: Boolean
        get() = preferences.contains(RECOVERY_HASH_KEY)

    fun configure(password: String, recoveryKey: String): Boolean {
        if (hasPassword || password.length < MIN_SECRET_LENGTH ||
            recoveryKey.length < MIN_SECRET_LENGTH
        ) {
            return false
        }
        val passwordHash = PasswordHasher.hash(password)
        val recoveryHash = PasswordHasher.hash(recoveryKey)
        return preferences.edit()
            .putString(PASSWORD_HASH_KEY, passwordHash)
            .putString(RECOVERY_HASH_KEY, recoveryHash)
            .commit()
    }

    fun updatePassword(currentPassword: String, newPassword: String): Boolean {
        if (newPassword.length < MIN_SECRET_LENGTH ||
            !verifySecret(currentPassword, PASSWORD_HASH_KEY)
        ) {
            return false
        }
        return preferences.edit()
            .putString(PASSWORD_HASH_KEY, PasswordHasher.hash(newPassword))
            .commit()
    }

    fun resetPassword(recoveryKey: String, newPassword: String): Boolean {
        if (newPassword.length < MIN_SECRET_LENGTH ||
            !verifySecret(recoveryKey, RECOVERY_HASH_KEY)
        ) {
            return false
        }
        return preferences.edit()
            .putString(PASSWORD_HASH_KEY, PasswordHasher.hash(newPassword))
            .commit()
    }

    fun verifyPassword(password: String): Boolean =
        verifySecret(password, PASSWORD_HASH_KEY)

    private fun verifySecret(secret: String, key: String): Boolean {
        val saved = preferences.getString(key, null) ?: return false
        return PasswordHasher.verify(secret, saved)
    }

    private companion object {
        const val PREFERENCES_NAME = "settle_up_security"
        const val PASSWORD_HASH_KEY = "password_hash"
        const val RECOVERY_HASH_KEY = "recovery_hash"
        const val MIN_SECRET_LENGTH = 6
    }
}

internal object PasswordHasher {
    private const val HASH_VERSION = "v1"
    private const val SALT_LENGTH = 16
    private const val ITERATIONS = 120_000
    private const val KEY_LENGTH_BITS = 256
    private val random = SecureRandom()

    fun hash(secret: String): String {
        val salt = ByteArray(SALT_LENGTH).also(random::nextBytes)
        val hash = derive(secret, salt)
        return "$HASH_VERSION:${salt.toHex()}:${hash.toHex()}"
    }

    fun verify(secret: String, saved: String): Boolean {
        val parts = saved.split(':', limit = 3)
        if (parts.size != 3 || parts[0] != HASH_VERSION) return false
        return try {
            val salt = parts[1].decodeHex()
            val expected = parts[2].decodeHex()
            MessageDigest.isEqual(expected, derive(secret, salt))
        } catch (_: IllegalArgumentException) {
            false
        }
    }

    private fun derive(secret: String, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(secret.toCharArray(), salt, ITERATIONS, KEY_LENGTH_BITS)
        return try {
            SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1")
                .generateSecret(spec)
                .encoded
        } finally {
            spec.clearPassword()
        }
    }

    private fun ByteArray.toHex(): String =
        joinToString(separator = "") { byte ->
            String.format(Locale.ROOT, "%02x", byte.toInt() and 0xff)
        }

    private fun String.decodeHex(): ByteArray {
        require(length % 2 == 0) { "Invalid hex data" }
        return ByteArray(length / 2) { index ->
            substring(index * 2, index * 2 + 2).toInt(16).toByte()
        }
    }
}
