package com.example.data.security

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

private val Context.secureDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "smart_solar_secure_session"
)

/**
 * Encrypts and stores auth tokens using Android Keystore (AES/GCM/NoPadding).
 * Passwords are NEVER stored anywhere on device.
 */
class SecureTokenStore(private val context: Context) {

    companion object {
        private const val KEY_ALIAS = "smart_solar_auth_key_v1"
        private const val ANDROID_KEYSTORE = "AndroidKeyStore"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
        private const val GCM_TAG_BITS = 128

        private val KEY_TOKEN_ENC = stringPreferencesKey("token_enc")
        private val KEY_USER_TYPE = stringPreferencesKey("user_type")
        private val KEY_USER_STATUS = stringPreferencesKey("user_status")
        private val KEY_USER_ID = stringPreferencesKey("user_id")
        private val KEY_USER_NAME = stringPreferencesKey("user_name")
        private val KEY_USER_EMAIL = stringPreferencesKey("user_email")
    }

    @Volatile
    private var cachedToken: String? = null

    private fun getOrCreateSecretKey(): SecretKey {
        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        keyStore.getKey(KEY_ALIAS, null)?.let { return it as SecretKey }

        val keyGenerator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
        val spec = KeyGenParameterSpec.Builder(
            KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .build()
        keyGenerator.init(spec)
        return keyGenerator.generateKey()
    }

    private fun encrypt(plainText: String): String {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateSecretKey())
        val iv = cipher.iv
        val encrypted = cipher.doFinal(plainText.toByteArray(Charsets.UTF_8))
        val combined = ByteArray(1 + iv.size + encrypted.size)
        combined[0] = iv.size.toByte()
        System.arraycopy(iv, 0, combined, 1, iv.size)
        System.arraycopy(encrypted, 0, combined, 1 + iv.size, encrypted.size)
        return Base64.encodeToString(combined, Base64.NO_WRAP)
    }

    private fun decrypt(encoded: String): String? {
        return try {
            val combined = Base64.decode(encoded, Base64.NO_WRAP)
            if (combined.size < 2) return null
            val ivSize = combined[0].toInt() and 0xFF
            if (combined.size <= 1 + ivSize) return null
            val iv = combined.copyOfRange(1, 1 + ivSize)
            val cipherText = combined.copyOfRange(1 + ivSize, combined.size)
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, getOrCreateSecretKey(), GCMParameterSpec(GCM_TAG_BITS, iv))
            String(cipher.doFinal(cipherText), Charsets.UTF_8)
        } catch (_: Exception) {
            null
        }
    }

    suspend fun saveSession(
        token: String,
        userId: Long?,
        userType: String,
        status: String?,
        fullName: String?,
        email: String?,
    ) {
        val encrypted = encrypt(token)
        cachedToken = token
        context.secureDataStore.edit { prefs ->
            prefs[KEY_TOKEN_ENC] = encrypted
            prefs[KEY_USER_TYPE] = userType
            if (status != null) prefs[KEY_USER_STATUS] = status else prefs.remove(KEY_USER_STATUS)
            if (userId != null) prefs[KEY_USER_ID] = userId.toString() else prefs.remove(KEY_USER_ID)
            if (fullName != null) prefs[KEY_USER_NAME] = fullName else prefs.remove(KEY_USER_NAME)
            if (email != null) prefs[KEY_USER_EMAIL] = email else prefs.remove(KEY_USER_EMAIL)
        }
    }

    suspend fun updateUserMeta(status: String?, fullName: String?, email: String?) {
        context.secureDataStore.edit { prefs ->
            if (status != null) prefs[KEY_USER_STATUS] = status
            if (fullName != null) prefs[KEY_USER_NAME] = fullName
            if (email != null) prefs[KEY_USER_EMAIL] = email
        }
    }

    suspend fun getToken(): String? {
        cachedToken?.let { return it }
        val enc = context.secureDataStore.data.first()[KEY_TOKEN_ENC] ?: return null
        return decrypt(enc)?.also { cachedToken = it }
    }

    fun getCachedTokenSync(): String? = cachedToken

    val userTypeFlow: Flow<String?> = context.secureDataStore.data.map { it[KEY_USER_TYPE] }
    val userStatusFlow: Flow<String?> = context.secureDataStore.data.map { it[KEY_USER_STATUS] }
    val userNameFlow: Flow<String?> = context.secureDataStore.data.map { it[KEY_USER_NAME] }
    val userEmailFlow: Flow<String?> = context.secureDataStore.data.map { it[KEY_USER_EMAIL] }
    val userIdFlow: Flow<Long?> = context.secureDataStore.data.map { it[KEY_USER_ID]?.toLongOrNull() }

    suspend fun clearSession() {
        cachedToken = null
        context.secureDataStore.edit { prefs ->
            prefs.clear()
        }
    }
}
