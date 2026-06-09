package io.github.chlwhdtn03.handy

import androidx.compose.runtime.Composable

internal data class StoredCredentials(
    val studentId: String,
    val password: String,
    val hasAcceptedLegalInfo: Boolean = false,
)

internal interface CredentialStore {
    suspend fun load(): StoredCredentials?
    suspend fun save(credentials: StoredCredentials)
    suspend fun clear()
    suspend fun loadDashboardCache(): String?
    suspend fun saveDashboardCache(payload: String)
    suspend fun clearDashboardCache()
}

internal fun StoredCredentials.serialize(): String {
    return "${studentId}\u0000$password\u0000$hasAcceptedLegalInfo"
}

internal fun deserializeStoredCredentials(raw: String): StoredCredentials? {
    val parts = raw.split('\u0000', limit = 3)
    if (parts.size !in 2..3) return null
    return StoredCredentials(
        studentId = parts[0],
        password = parts[1],
        hasAcceptedLegalInfo = parts.getOrNull(2)?.toBooleanStrictOrNull() ?: false,
    )
}

@Composable
internal expect fun rememberCredentialStore(): CredentialStore
