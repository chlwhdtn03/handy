package io.github.chlwhdtn03.handy

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.russhwolf.settings.SharedPreferencesSettings
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

private const val PreferencesName = "handy_credentials"
private const val EncryptedPayloadKey = "encrypted_payload"
private const val EncryptedDashboardPayloadKey = "encrypted_dashboard_payload"

@Composable
internal actual fun rememberCredentialStore(): CredentialStore {
    val context = LocalContext.current.applicationContext
    return remember(context) {
        AndroidCredentialStore(
            settings = SharedPreferencesSettings(
                delegate = context.getSharedPreferences(PreferencesName, Context.MODE_PRIVATE),
            ),
        )
    }
}

private class AndroidCredentialStore(
    private val settings: SharedPreferencesSettings,
) : CredentialStore {
    private val cipher = AndroidCredentialCipher()

    override suspend fun load(): StoredCredentials? {
        val encryptedPayload = settings.getStringOrNull(EncryptedPayloadKey) ?: return null
        val decryptedPayload = cipher.decrypt(encryptedPayload) ?: run {
            clear()
            return null
        }

        return deserializeStoredCredentials(decryptedPayload) ?: run {
            clear()
            null
        }
    }

    override suspend fun save(credentials: StoredCredentials) {
        val encryptedPayload = cipher.encrypt(credentials.serialize())
        settings.putString(EncryptedPayloadKey, encryptedPayload)
    }

    override suspend fun clear() {
        settings.remove(EncryptedPayloadKey)
    }

    override suspend fun loadDashboardCache(): String? {
        val encryptedPayload = settings.getStringOrNull(EncryptedDashboardPayloadKey) ?: return null
        return cipher.decrypt(encryptedPayload) ?: run {
            clearDashboardCache()
            null
        }
    }

    override suspend fun saveDashboardCache(payload: String) {
        val encryptedPayload = cipher.encrypt(payload)
        settings.putString(EncryptedDashboardPayloadKey, encryptedPayload)
    }

    override suspend fun clearDashboardCache() {
        settings.remove(EncryptedDashboardPayloadKey)
    }
}

private class AndroidCredentialCipher {
    fun encrypt(value: String): String {
        val cipher = Cipher.getInstance(Transformation)
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateSecretKey())
        val encrypted = cipher.doFinal(value.encodeToByteArray())
        val combined = cipher.iv + encrypted
        return Base64.encodeToString(combined, Base64.NO_WRAP)
    }

    fun decrypt(value: String): String? {
        return runCatching {
            val decoded = Base64.decode(value, Base64.NO_WRAP)
            if (decoded.size <= IvSizeBytes) return null

            val iv = decoded.copyOfRange(0, IvSizeBytes)
            val encryptedPayload = decoded.copyOfRange(IvSizeBytes, decoded.size)
            val cipher = Cipher.getInstance(Transformation)
            cipher.init(
                Cipher.DECRYPT_MODE,
                getOrCreateSecretKey(),
                GCMParameterSpec(TagLengthBits, iv),
            )
            cipher.doFinal(encryptedPayload).decodeToString()
        }.getOrNull()
    }

    private fun getOrCreateSecretKey(): SecretKey {
        val keyStore = KeyStore.getInstance(AndroidKeyStore).apply {
            load(null)
        }

        val existingKey = keyStore.getKey(KeyAlias, null) as? SecretKey
        if (existingKey != null) return existingKey

        val keyGenerator = KeyGenerator.getInstance(
            KeyProperties.KEY_ALGORITHM_AES,
            AndroidKeyStore,
        )
        val spec = KeyGenParameterSpec.Builder(
            KeyAlias,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setUserAuthenticationRequired(false)
            .build()

        keyGenerator.init(spec)
        return keyGenerator.generateKey()
    }

    private companion object {
        const val AndroidKeyStore = "AndroidKeyStore"
        const val KeyAlias = "handy_login_key"
        const val Transformation = "AES/GCM/NoPadding"
        const val IvSizeBytes = 12
        const val TagLengthBits = 128
    }
}
