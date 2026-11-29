package com.mystx.app.service.discovery

import com.mystx.app.api.ApiClientUtils
import com.mystx.app.model.ModelInfo
import com.mystx.app.model.ProviderType
import com.mystx.app.model.SarvamModels
import com.mystx.app.provider.SarvamConfig
import com.wasimaster.wmkeyboard.core.netlog.NetCall
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection

/**
 * Discovers available models for Sarvam AI V2 via `https://api.sarvam.ai/v2/models`.
 */
class SarvamModelDiscovery : ProviderModelDiscovery {

    override val providerType: String = ProviderType.SARVAM

    override fun fallbackModels(): List<ModelInfo> =
        SarvamModels.OPTIONS.map { (id, label) ->
            ModelInfo(id = id, displayName = label, provider = ProviderType.SARVAM)
        }

    override suspend fun discover(apiKey: String?, endpoint: String): Result<List<ModelInfo>> =
        withContext(Dispatchers.IO) {
            val key = apiKey?.replace("\r", "")?.replace("\n", "")?.trim()
            if (key.isNullOrBlank()) {
                return@withContext Result.failure(Exception("API key required for Sarvam AI model discovery"))
            }

            var connection: HttpURLConnection? = null
            var netCall: NetCall? = null
            val completionHandle = currentCoroutineContext()[Job]?.invokeOnCompletion { cause ->
                if (cause is CancellationException) connection?.disconnect()
            }
            try {
                val url = "${SarvamConfig.ENDPOINT}/models"
                val opened = ApiClientUtils.openLoggedConnection(url, method = "GET")
                connection = opened.first
                netCall = opened.second
                connection.instanceFollowRedirects = false
                connection.requestMethod = "GET"
                connection.setRequestProperty("Authorization", "Bearer $key")
                connection.setRequestProperty("api-subscription-key", key)
                connection.connectTimeout = 15_000
                connection.readTimeout = 15_000

                val responseCode = connection.responseCode
                netCall.status = responseCode
                if (responseCode in 200..299) {
                    val body = ApiClientUtils.readResponseBounded(connection)
                    val ids = ApiClientUtils.parseModelIds(body)
                    val models = ids.map { id ->
                        ModelInfo(id = id, displayName = SarvamModels.label(id), provider = ProviderType.SARVAM)
                    }
                    Result.success(if (models.isNotEmpty()) models else fallbackModels())
                } else {
                    val errorBody = ApiClientUtils.readErrorBody(connection)
                    val apiMessage = ApiClientUtils.redactSecrets(
                        ApiClientUtils.extractApiErrorMessage(errorBody),
                        key
                    )
                    val detail = if (apiMessage.isNotBlank()) apiMessage else "Error $responseCode"
                    Result.failure(Exception(detail))
                }
            } catch (e: CancellationException) {
                netCall?.fail(e)
                throw e
            } catch (e: Exception) {
                netCall?.fail(e)
                val safeMsg = ApiClientUtils.redactSecrets(e.message ?: "Model discovery failed", key)
                Result.failure(Exception(safeMsg))
            } finally {
                netCall?.end()
                completionHandle?.dispose()
                connection?.disconnect()
            }
        }
}
