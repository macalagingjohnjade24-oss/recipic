package com.recipic.app.data.video

import com.recipic.app.data.remote.VideoSearchResponseDto
import com.recipic.app.data.remote.YouTubeVideoDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class YouTubeEmbedHelperTest {

    @Test
    fun validatesYouTubeVideoIdsAndBuildsOfficialUrls() {
        assertTrue(YouTubeEmbedHelper.isValidVideoId("dQw4w9WgXcQ"))
        assertTrue(YouTubeEmbedHelper.isValidVideoId("abc_123-XYZ"))
        assertFalse(YouTubeEmbedHelper.isValidVideoId(""))
        assertFalse(YouTubeEmbedHelper.isValidVideoId("short"))
        assertFalse(YouTubeEmbedHelper.isValidVideoId("bad<script>1"))

        assertEquals(
            "https://www.youtube.com/watch?v=dQw4w9WgXcQ",
            YouTubeEmbedHelper.buildWatchUrl("dQw4w9WgXcQ"),
        )
        val embedUrl = YouTubeEmbedHelper.buildEmbedUrl("dQw4w9WgXcQ")
        assertTrue(embedUrl.startsWith("https://www.youtube.com/embed/dQw4w9WgXcQ?"))
        assertTrue(embedUrl.contains("autoplay=0"))
        assertTrue(embedUrl.contains("controls=1"))
    }

    @Test
    fun generatesSafeEmbedHtmlAndRestrictsTopFrameNavigation() {
        val html = YouTubeEmbedHelper.buildEmbedHtml("dQw4w9WgXcQ", "#111111")
        assertTrue(html.contains("strict-origin-when-cross-origin"))
        assertTrue(html.contains("https://www.youtube.com/embed/dQw4w9WgXcQ"))
        assertTrue(html.contains("RecipicYouTubeBridge"))

        // Invalid video ID produces empty string (zero injection surface)
        assertEquals("", YouTubeEmbedHelper.buildEmbedHtml("\" onclick=alert(1)"))

        assertTrue(YouTubeEmbedHelper.isAllowedTopFrameUrl("https://com.recipic.app/"))
        assertTrue(YouTubeEmbedHelper.isAllowedTopFrameUrl("https://www.youtube.com/embed/dQw4w9WgXcQ"))
        assertFalse(YouTubeEmbedHelper.isAllowedTopFrameUrl("https://evil.example.com/phish"))
        assertFalse(YouTubeEmbedHelper.isAllowedTopFrameUrl("javascript:alert(1)"))
        assertFalse(YouTubeEmbedHelper.isAllowedTopFrameUrl("http://www.youtube.com/embed/dQw4w9WgXcQ"))
    }

    @Test
    fun parsesSearchResponseAndDropsMalformedOrDuplicateVideos() {
        val dto = VideoSearchResponseDto(
            query = "Chicken Adobo cooking tutorial",
            dish = "Chicken Adobo",
            searchUrl = "https://www.youtube.com/results?search_query=Chicken+Adobo",
            apiConfigured = true,
            videos = listOf(
                YouTubeVideoDto(
                    videoId = "aBcDeFgHiJk",
                    title = "Authentic Chicken Adobo",
                    channelName = "Panlasang Pinoy",
                    thumbnailUrl = "https://i.ytimg.com/vi/aBcDeFgHiJk/hqdefault.jpg",
                    duration = "8:45",
                    embeddable = true,
                    url = "https://www.youtube.com/watch?v=aBcDeFgHiJk",
                ),
                // Duplicate video ID should be skipped
                YouTubeVideoDto(
                    videoId = "aBcDeFgHiJk",
                    title = "Duplicate",
                    channelName = "Other",
                    url = "https://www.youtube.com/watch?v=aBcDeFgHiJk",
                ),
                // Invalid video ID should be dropped
                YouTubeVideoDto(
                    videoId = "bad_id",
                    title = "Broken",
                    channelName = "Broken Channel",
                    url = "https://example.com",
                ),
                // Missing channel name should be dropped (never fabricated)
                YouTubeVideoDto(
                    videoId = "zYxWvUtSrQp",
                    title = "No Channel Video",
                    channelName = "   ",
                    url = "https://www.youtube.com/watch?v=zYxWvUtSrQp",
                ),
                // Valid video with untrusted non-YouTube thumbnail drops thumbnail cleanly
                YouTubeVideoDto(
                    videoId = "mNoPqRsTuVw",
                    title = "Easy Adobo Recipe",
                    channelName = "Pinoy Kitchen",
                    thumbnailUrl = "http://untrusted.example.com/img.jpg",
                    url = "https://www.youtube.com/watch?v=mNoPqRsTuVw",
                ),
            ),
        )

        val parsed = YouTubeEmbedHelper.parseSearchResponse(dto)
        assertEquals(2, parsed.videos.size)
        assertNotNull(parsed.videos[0].thumbnailUrl)
        assertEquals("8:45", parsed.videos[0].duration)
        assertNull(parsed.videos[1].thumbnailUrl)
    }

    @Test
    fun classifiesYouTubeEmbedErrorsAccurately() {
        assertEquals(YouTubeEmbedErrorKind.INVALID_ID, YouTubeEmbedHelper.classifyEmbedErrorCode(2))
        assertEquals(YouTubeEmbedErrorKind.UNAVAILABLE, YouTubeEmbedHelper.classifyEmbedErrorCode(100))
        assertEquals(YouTubeEmbedErrorKind.EMBED_DISABLED, YouTubeEmbedHelper.classifyEmbedErrorCode(101))
        assertEquals(YouTubeEmbedErrorKind.EMBED_DISABLED, YouTubeEmbedHelper.classifyEmbedErrorCode(150))
        assertEquals(YouTubeEmbedErrorKind.EMBED_DISABLED, YouTubeEmbedHelper.classifyEmbedErrorCode(153))
        assertEquals(YouTubeEmbedErrorKind.PLAYBACK_ERROR, YouTubeEmbedHelper.classifyEmbedErrorCode(5))
    }

    @Test
    fun decodesHtmlEntitiesInYouTubeVideoTitles() {
        assertEquals(
            "Mom's Chicken & Pork Adobo \"Classic\" 🇵🇭",
            YouTubeEmbedHelper.decodeHtmlEntities("Mom&#39;s Chicken &amp; Pork Adobo &quot;Classic&quot; &#127477;&#127469;"),
        )
    }
}
