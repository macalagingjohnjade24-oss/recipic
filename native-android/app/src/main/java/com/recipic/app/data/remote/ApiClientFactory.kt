package com.recipic.app.data.remote

import com.recipic.app.BuildConfig
import kotlinx.serialization.json.Json
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.io.IOException
import java.util.concurrent.TimeUnit

/**
 * Thrown immediately by OkHttp before opening any socket when a release build has not been
 * configured with a deployed HTTPS production backend URL (`RECIPIC_RELEASE_API_BASE_URL`).
 */
class BackendNotConfiguredException(
    val userMessage: String = DEFAULT_MESSAGE,
) : IOException(userMessage) {
    companion object {
        const val DEFAULT_MESSAGE =
            "A production HTTPS backend URL is not configured for this build yet. Local recipes and preferences remain available."
    }
}

/**
 * Pure JVM-testable validation of debug vs release backend base URL configuration.
 */
object BackendConfigurationHelper {
    const val UNCONFIGURED_HOST = "unconfigured.invalid"
    private const val UNCONFIGURED_PLACEHOLDER_BASE_URL = "https://$UNCONFIGURED_HOST/"

    fun isValidBaseUrl(url: String?, isDebugBuild: Boolean): Boolean {
        val clean = url?.trim().orEmpty()
        if (clean.isEmpty()) return false
        return if (isDebugBuild) {
            clean.startsWith("https://") || clean.startsWith("http://")
        } else {
            clean.startsWith("https://")
        }
    }

    fun resolveRetrofitBaseUrl(url: String?, isDebugBuild: Boolean): String {
        val clean = url?.trim().orEmpty()
        if (!isValidBaseUrl(clean, isDebugBuild)) {
            return UNCONFIGURED_PLACEHOLDER_BASE_URL
        }
        return if (clean.endsWith("/")) clean else "$clean/"
    }

    fun displayStatusLabel(url: String?, isDebugBuild: Boolean): String {
        val clean = url?.trim().orEmpty()
        return if (isValidBaseUrl(clean, isDebugBuild)) {
            clean
        } else {
            "Production HTTPS backend not configured (local recipes & preferences remain available)"
        }
    }
}

object ApiClientFactory {
    val json: Json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
        isLenient = true
        encodeDefaults = true
    }

    fun createOkHttpClient(
        baseUrl: String = BuildConfig.API_BASE_URL,
        isDebugBuild: Boolean = BuildConfig.DEBUG,
    ): OkHttpClient {
        val isConfigured = BackendConfigurationHelper.isValidBaseUrl(baseUrl, isDebugBuild)
        val builder = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(45, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)

        if (!isConfigured) {
            builder.addInterceptor(
                Interceptor { chain ->
                    if (chain.request().url.host.equals(BackendConfigurationHelper.UNCONFIGURED_HOST, ignoreCase = true)) {
                        throw BackendNotConfiguredException()
                    }
                    chain.proceed(chain.request())
                }
            )
        }

        if (isDebugBuild) {
            val logger = HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BASIC
            }
            builder.addInterceptor(logger)
        }
        return builder.build()
    }

    fun createApiService(
        baseUrl: String = BuildConfig.API_BASE_URL,
        isDebugBuild: Boolean = BuildConfig.DEBUG,
        okHttpClient: OkHttpClient = createOkHttpClient(baseUrl, isDebugBuild),
    ): RecipicApiService {
        val normalizedBaseUrl = BackendConfigurationHelper.resolveRetrofitBaseUrl(baseUrl, isDebugBuild)
        return Retrofit.Builder()
            .baseUrl(normalizedBaseUrl)
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(RecipicApiService::class.java)
    }
}
