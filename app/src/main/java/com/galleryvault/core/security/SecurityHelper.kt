package com.galleryvault.core.security

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import dagger.hilt.android.qualifiers.ApplicationContext
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SecurityHelper @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val masterKey by lazy {
        MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .setKeyGenParameterSpec(
                KeyGenParameterSpec.Builder(
                    MasterKey.DEFAULT_MASTER_KEY_ALIAS,
                    KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
                )
                    .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                    .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                    .setKeySize(256)
                    .build()
            )
            .build()
    }

    private val encryptedPrefs by lazy {
        EncryptedSharedPreferences.create(
            context,
            ENCRYPTED_PREFS_NAME,
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }

    fun setPin(pin: String): Boolean {
        return try {
            val salt = generateSalt()
            val hashedPin = hashPin(pin, salt)
            encryptedPrefs.edit()
                .putString(KEY_PIN_HASH, hashedPin)
                .putString(KEY_PIN_SALT, salt)
                .apply()
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    fun verifyPin(pin: String): Boolean {
        return try {
            val storedHash = encryptedPrefs.getString(KEY_PIN_HASH, null) ?: return false
            val storedSalt = encryptedPrefs.getString(KEY_PIN_SALT, null) ?: return false
            val inputHash = hashPin(pin, storedSalt)
            storedHash == inputHash
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    fun hasPin(): Boolean {
        return encryptedPrefs.contains(KEY_PIN_HASH)
    }

    fun removePin(): Boolean {
        return try {
            encryptedPrefs.edit()
                .remove(KEY_PIN_HASH)
                .remove(KEY_PIN_SALT)
                .apply()
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    fun setLockedAlbums(albumIds: Set<String>) {
        encryptedPrefs.edit()
            .putStringSet(KEY_LOCKED_ALBUMS, albumIds)
            .apply()
    }

    fun getLockedAlbums(): Set<String> {
        return encryptedPrefs.getStringSet(KEY_LOCKED_ALBUMS, emptySet()) ?: emptySet()
    }

    fun isAlbumLocked(albumId: String): Boolean {
        return getLockedAlbums().contains(albumId)
    }

    fun lockAlbum(albumId: String) {
        val albums = getLockedAlbums().toMutableSet()
        albums.add(albumId)
        setLockedAlbums(albums)
    }

    fun unlockAlbum(albumId: String) {
        val albums = getLockedAlbums().toMutableSet()
        albums.remove(albumId)
        setLockedAlbums(albums)
    }

    private fun generateSalt(): String {
        val random = SecureRandom()
        val salt = ByteArray(SALT_LENGTH)
        random.nextBytes(salt)
        return Base64.getEncoder().encodeToString(salt)
    }

    private fun hashPin(pin: String, salt: String): String {
        val saltBytes = Base64.getDecoder().decode(salt)
        val pinBytes = pin.toByteArray(Charsets.UTF_8)
        val combined = saltBytes + pinBytes

        val digest = MessageDigest.getInstance(HASH_ALGORITHM)
        var hash = combined
        repeat(HASH_ITERATIONS) {
            hash = digest.digest(hash)
        }

        return Base64.getEncoder().encodeToString(hash)
    }

    companion object {
        private const val ENCRYPTED_PREFS_NAME = "gallery_vault_secure_prefs"
        private const val KEY_PIN_HASH = "pin_hash"
        private const val KEY_PIN_SALT = "pin_salt"
        private const val KEY_LOCKED_ALBUMS = "locked_albums"
        private const val SALT_LENGTH = 32
        private const val HASH_ALGORITHM = "SHA-256"
        private const val HASH_ITERATIONS = 10000
    }
}
