package io.github.chlwhdtn03.handy

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.russhwolf.settings.ExperimentalSettingsImplementation
import com.russhwolf.settings.KeychainSettings

private const val PayloadKey = "stored_lms_credentials"
private const val DashboardPayloadKey = "stored_dashboard_cache"
private const val ServiceName = "io.github.chlwhdtn03.handy.credentials"

@OptIn(ExperimentalSettingsImplementation::class)
@Composable
internal actual fun rememberCredentialStore(): CredentialStore {
    return remember {
        MacOSCredentialStore(
            settings = KeychainSettings(service = ServiceName),
        )
    }
}

@OptIn(ExperimentalSettingsImplementation::class)
private class MacOSCredentialStore(
    private val settings: KeychainSettings,
) : CredentialStore {
    override suspend fun load(): StoredCredentials? {
        val payload = runCatching { settings.getStringOrNull(PayloadKey) }.getOrNull() ?: return null
        return deserializeStoredCredentials(payload)
    }

    override suspend fun save(credentials: StoredCredentials) {
        runCatching {
            settings.putString(PayloadKey, credentials.serialize())
        }
    }

    override suspend fun clear() {
        runCatching {
            settings.remove(PayloadKey)
        }
    }

    override suspend fun loadDashboardCache(): String? {
        return runCatching { settings.getStringOrNull(DashboardPayloadKey) }.getOrNull()
    }

    override suspend fun saveDashboardCache(payload: String) {
        runCatching {
            settings.putString(DashboardPayloadKey, payload)
        }
    }

    override suspend fun clearDashboardCache() {
        runCatching {
            settings.remove(DashboardPayloadKey)
        }
    }
}
