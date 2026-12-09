package com.foxxy.lightcode.data.remote

import com.foxxy.lightcode.BuildConfig

/**
 * Public backend configuration. Only the anon/public key may ever be embedded.
 * The service-role key must never be shipped in an Android build.
 */
object BackendConfig {
    val supabaseUrl: String = BuildConfig.SUPABASE_URL.trim()
    val supabaseAnonKey: String = BuildConfig.SUPABASE_ANON_KEY.trim()

    val isConfigured: Boolean
        get() = supabaseUrl.startsWith("https://") && supabaseAnonKey.isNotBlank()

    val statusLabel: String
        get() = if (isConfigured) {
            "Backend terdeteksi. Verifikasi developer memakai Edge Function; sinkronisasi progres belum diaktifkan pada build ini."
        } else {
            "Backend belum dikonfigurasi. Semua data tersimpan lokal di perangkat."
        }
}

sealed interface BackendResult<out T> {
    data class Success<T>(val value: T) : BackendResult<T>
    data class Unavailable(val reason: String) : BackendResult<Nothing>
    data class Error(val message: String) : BackendResult<Nothing>
}

/**
 * Contract for a future Supabase/HTTP implementation. The current build ships
 * an explicit unavailable gateway instead of pretending remote features work.
 */
interface BackendGateway {
    val isAvailable: Boolean
    suspend fun signIn(identifier: String, password: String): BackendResult<String>
    suspend fun fetchGlobalLeaderboard(limit: Int): BackendResult<List<RemoteLeaderboardRow>>
    suspend fun syncProgress(payload: String): BackendResult<Unit>
    suspend fun verifyDeveloperRole(userId: String): BackendResult<Boolean>
}

data class RemoteLeaderboardRow(
    val publicId: String,
    val username: String,
    val xp: Int,
    val score: Int,
)

class UnavailableBackendGateway : BackendGateway {
    override val isAvailable: Boolean = false

    private fun unavailable(): BackendResult<Nothing> =
        BackendResult.Unavailable(BackendConfig.statusLabel)

    override suspend fun signIn(identifier: String, password: String): BackendResult<String> = unavailable()

    override suspend fun fetchGlobalLeaderboard(limit: Int): BackendResult<List<RemoteLeaderboardRow>> = unavailable()

    override suspend fun syncProgress(payload: String): BackendResult<Unit> = unavailable()

    override suspend fun verifyDeveloperRole(userId: String): BackendResult<Boolean> = unavailable()
}
