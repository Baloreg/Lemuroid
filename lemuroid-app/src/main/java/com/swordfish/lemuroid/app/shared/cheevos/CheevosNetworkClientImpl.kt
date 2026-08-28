package com.swordfish.lemuroid.app.shared.cheevos

import com.swordfish.libretrodroid.CheevosNetworkClient
import com.swordfish.libretrodroid.CheevosServerResponse
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import timber.log.Timber
import javax.inject.Inject

// Called from a dedicated native thread (see CheevosClient::rcClientServerCall on the
// native side), never from the main/UI thread. Safe to block here.
class CheevosNetworkClientImpl @Inject constructor(
    private val okHttpClient: OkHttpClient,
) : CheevosNetworkClient {
    init {
        Timber.tag("Cheevos").i("CheevosNetworkClientImpl initialized")
    }

    override fun performRequest(url: String, postData: ByteArray?, contentType: String?): CheevosServerResponse {
        Timber.tag("Cheevos").d("performRequest: $url")
        return try {
            val requestBuilder = Request.Builder()
                .url(url)
                .header("User-Agent", "Cignuroid-Cheevos/0.1")

            if (postData != null) {
                val mediaType = (contentType ?: "application/x-www-form-urlencoded").toMediaTypeOrNull()
                requestBuilder.post(postData.toRequestBody(mediaType))
            }

            okHttpClient.newCall(requestBuilder.build()).execute().use { response ->
                val body = response.body?.bytes()
                Timber.tag("Cheevos").d("Response code for $url: ${response.code}")
                CheevosServerResponse(response.code, body)
            }
        } catch (e: Exception) {
            Timber.e(e, "Cheevos network request failed for url: $url")
            CheevosServerResponse(0, null)
        }
    }
}
