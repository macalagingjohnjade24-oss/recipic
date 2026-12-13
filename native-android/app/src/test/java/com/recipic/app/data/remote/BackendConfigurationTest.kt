package com.recipic.app.data.remote

import com.recipic.app.data.chat.ChatFailureKind
import com.recipic.app.data.chat.ChatParser
import com.recipic.app.data.recipe.RecipeFailureKind
import com.recipic.app.data.recipe.RecipeResponseParser
import com.recipic.app.data.scan.RecognitionParser
import com.recipic.app.data.scan.ScanFailureKind
import com.recipic.app.data.video.VideoSearchFailureKind
import com.recipic.app.data.video.YouTubeEmbedHelper
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BackendConfigurationTest {

    private val json = ApiClientFactory.json

    @Test
    fun releaseBuildRejectsCleartextHttpAndBlankUrls() {
        assertFalse(BackendConfigurationHelper.isValidBaseUrl("", isDebugBuild = false))
        assertFalse(BackendConfigurationHelper.isValidBaseUrl("http://192.168.254.161:4000", isDebugBuild = false))
        assertTrue(BackendConfigurationHelper.isValidBaseUrl("https://api.example.com", isDebugBuild = false))
        assertEquals(
            "https://unconfigured.invalid/",
            BackendConfigurationHelper.resolveRetrofitBaseUrl("", isDebugBuild = false),
        )
        assertTrue(
            BackendConfigurationHelper.displayStatusLabel("", isDebugBuild = false)
                .contains("not configured", ignoreCase = true)
        )
    }

    @Test
    fun debugBuildAcceptsLanHttpAndHttpsUrls() {
        assertTrue(BackendConfigurationHelper.isValidBaseUrl("http://192.168.254.161:4000", isDebugBuild = true))
        assertTrue(BackendConfigurationHelper.isValidBaseUrl("https://staging.example.com", isDebugBuild = true))
        assertEquals(
            "http://192.168.254.161:4000/",
            BackendConfigurationHelper.resolveRetrofitBaseUrl("http://192.168.254.161:4000", isDebugBuild = true),
        )
    }

    @Test
    fun unconfiguredReleaseApiServiceFailsFastWithTypedException() = runTest {
        val api = ApiClientFactory.createApiService(
            baseUrl = "",
            isDebugBuild = false,
        )
        val result = runCatching { api.getHealth() }
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is BackendNotConfiguredException)
    }

    @Test
    fun allFeatureParsersClassifyBackendNotConfiguredCleanly() {
        val err = BackendNotConfiguredException()

        val scanErr = RecognitionParser.classifyThrowable(err, json)
        assertEquals(ScanFailureKind.AI_NOT_CONFIGURED, scanErr.kind)
        assertTrue(scanErr.safeMessage.contains("HTTPS backend", ignoreCase = true))

        val recipeErr = RecipeResponseParser.classifyThrowable(err, json)
        assertEquals(RecipeFailureKind.AI_NOT_CONFIGURED, recipeErr.kind)

        val chatErr = ChatParser.classifyThrowable(err, json)
        assertEquals(ChatFailureKind.AI_NOT_CONFIGURED, chatErr.kind)

        val videoErr = YouTubeEmbedHelper.classifyThrowable(err, json)
        assertEquals(VideoSearchFailureKind.NOT_CONFIGURED, videoErr.kind)
    }
}
