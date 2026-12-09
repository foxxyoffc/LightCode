package com.foxxy.lightcode.data.remote

import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

/**
 * Optional Supabase gateway. It is only constructed when both the project URL
 * and the public anon key are configured. The service-role key must never be
 * shipped in the app; privileged operations belong in Edge Functions.
 *
 * Current wiring uses this gateway only for developer-role verification. The
 * global leaderboard/sync methods are implemented against documented tables
 * and RPCs, but the UI deliberately stays local-only until those backend
 * pieces are deployed and tested.
 */
class SupabaseBackendGateway(
    private val baseUrl: String = BackendConfig.supabaseUrl.trimEnd('/'),
    private val anonKey: String = BackendConfig.supabaseAnonKey,
) : BackendGateway {

    override val isAvailable: Boolean
        get() = baseUrl.startsWith("https://") && anonKey.isNotBlank()

    override suspend fun signIn(identifier: String, password: String): BackendResult<String> {
        val payload = JSONObject()
            .put("email", identifier.trim())
            .put("password", password)
            .toString()
        return when (val response = request("/auth/v1/token?grant_type=password", "POST", payload)) {
            is BackendResult.Success -> {
                val token = runCatching {
                    JSONObject(response.value).optString("access_token")
                }.getOrDefault("")
                if (token.isBlank()) {
                    BackendResult.Error("Backend tidak mengembalikan access token.")
                } else {
                    BackendResult.Success(token)
                }
            }
            is BackendResult.Error -> response
            is BackendResult.Unavailable -> response
        }
    }

    override suspend fun fetchGlobalLeaderboard(limit: Int): BackendResult<List<RemoteLeaderboardRow>> {
        val safeLimit = limit.coerceIn(1, 100)
        val path = "/rest/v1/leaderboard" +
            "?select=public_id,username,total_xp,total_score" +
            "&order=total_xp.desc,total_score.desc" +
            "&limit=$safeLimit"
        return when (val response = request(path, "GET")) {
            is BackendResult.Success -> runCatching {
                val rows = JSONArray(response.value)
                buildList {
                    for (index in 0 until rows.length()) {
                        val row = rows.getJSONObject(index)
                        add(
                            RemoteLeaderboardRow(
                                publicId = row.optString("public_id"),
                                username = row.optString("username"),
                                xp = row.optInt("total_xp"),
                                score = row.optInt("total_score"),
                            ),
                        )
                    }
                }
            }.fold(
                onSuccess = { BackendResult.Success(it) },
                onFailure = { BackendResult.Error("Format leaderboard backend tidak valid.") },
            )
            is BackendResult.Error -> response
            is BackendResult.Unavailable -> response
        }
    }

    override suspend fun syncProgress(payload: String): BackendResult<Unit> =
        when (val response = request("/rest/v1/rpc/sync_progress", "POST", payload)) {
            is BackendResult.Success -> BackendResult.Success(Unit)
            is BackendResult.Error -> response
            is BackendResult.Unavailable -> response
        }

    override suspend fun verifyDeveloperRole(userId: String): BackendResult<Boolean> {
        val payload = JSONObject().put("userId", userId).toString()
        return when (val response = request("/functions/v1/verify-developer-role", "POST", payload)) {
            is BackendResult.Success -> runCatching {
                val body = JSONObject(response.value)
                body.optBoolean("developer", false)
            }.fold(
                onSuccess = { BackendResult.Success(it) },
                onFailure = { BackendResult.Error("Respons verifikasi developer tidak valid.") },
            )
            is BackendResult.Error -> response
            is BackendResult.Unavailable -> response
        }
    }

    private suspend fun request(
        path: String,
        method: String,
        body: String? = null,
    ): BackendResult<String> = withContext(Dispatchers.IO) {
        if (!isAvailable) return@withContext BackendResult.Unavailable(BackendConfig.statusLabel)
        var connection: HttpURLConnection? = null
        try {
            connection = (URL("$baseUrl$path").openConnection() as HttpURLConnection).apply {
                requestMethod = method
                connectTimeout = 12_000
                readTimeout = 15_000
                setRequestProperty("apikey", anonKey)
                setRequestProperty("Authorization", "Bearer $anonKey")
                setRequestProperty("Accept", "application/json")
                if (body != null) {
                    doOutput = true
                    setRequestProperty("Content-Type", "application/json")
                }
            }
            if (body != null) {
                connection.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
            }
            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val text = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
            if (code in 200..299) {
                BackendResult.Success(text)
            } else {
                BackendResult.Error("Backend menolak permintaan (HTTP $code).")
            }
        } catch (error: Throwable) {
            BackendResult.Error(
                "Tidak dapat menghubungi backend: ${error.javaClass.simpleName}.",
            )
        } finally {
            connection?.disconnect()
        }
    }
}
