package com.recipic.app.data.image

import com.recipic.app.data.remote.RecipeImageResultDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class OnlineImageValidatorTest {

    private val backendBase = "http://192.168.254.161:4000"

    @Test
    fun acceptsVerifiedWikimediaAndPixabayPhotosWithAttribution() {
        val dto = RecipeImageResultDto(
            imageUrl = "http://192.168.254.161:4000/api/images/cache/img-0123456789abcdef.jpg",
            dishName = "Sinigang na Hipon",
            provider = "Wikimedia Commons",
            photographer = "Ralff Nestor Nacor",
            license = "CC BY-SA 4.0",
            licenseUrl = "https://creativecommons.org/licenses/by-sa/4.0",
            sourceUrl = "https://commons.wikimedia.org/wiki/File:Sinigang_na_Hipon_in_bowl.jpg",
            attribution = "Photo by Ralff Nestor Nacor (CC BY-SA 4.0) via Wikimedia Commons",
            width = 960,
            height = 720,
        )

        val mapped = OnlineImageValidator.validateAndMap(dto, "Sinigang na Hipon", backendBase)
        assertNotNull(mapped)
        assertEquals("Wikimedia Commons", mapped?.provider)
        assertEquals("CC BY-SA 4.0", mapped?.license)
        assertTrue(mapped?.attribution?.contains("Ralff Nestor Nacor") == true)
    }

    @Test
    fun rejectsMismatchedProteinAndDishFamilyImages() {
        // Shrimp Sinigang MUST be rejected when Sinigang na Isda was requested
        val shrimpDto = RecipeImageResultDto(
            imageUrl = "https://upload.wikimedia.org/shrimp.jpg",
            dishName = "Sinigang na Hipon",
            provider = "Wikimedia Commons",
            photographer = "Tester",
            license = "CC BY 4.0",
            sourceUrl = "https://commons.wikimedia.org/wiki/File:Sinigang_na_Hipon.jpg",
            attribution = "Photo by Tester via Wikimedia Commons",
        )
        assertNull(OnlineImageValidator.validateAndMap(shrimpDto, "Sinigang na Isda", backendBase))

        // Chicken Inasal MUST be rejected when Beef Tapsilog was requested
        val inasalDto = shrimpDto.copy(
            dishName = "Chicken Inasal",
            sourceUrl = "https://commons.wikimedia.org/wiki/File:Chicken_Inasal.jpg",
        )
        assertNull(OnlineImageValidator.validateAndMap(inasalDto, "Beef Tapsilog", backendBase))

        // Pork Adobo MUST be rejected when Chicken Adobo was requested
        assertTrue(
            OnlineImageValidator.hasDishContradiction(
                requestedDishName = "Chicken Adobo",
                returnedDishName = "Pork Adobo",
                sourceUrl = "https://commons.wikimedia.org/wiki/File:Pork_Adobo.jpg",
            )
        )
    }

    @Test
    fun rejectsUntrustedUrlsUnknownProvidersAndMissingPhotographers() {
        assertTrue(OnlineImageValidator.isTrustedImageUrl("https://cdn.pixabay.com/photo.jpg", backendBase))
        assertTrue(
            OnlineImageValidator.isTrustedImageUrl(
                "$backendBase/api/images/cache/img-abcdef0123456789.jpg",
                backendBase,
            )
        )
        assertFalse(OnlineImageValidator.isTrustedImageUrl("file:///etc/passwd", backendBase))
        assertFalse(OnlineImageValidator.isTrustedImageUrl("javascript:alert(1)", backendBase))
        assertFalse(OnlineImageValidator.isTrustedImageUrl("http://evil.example.com/a.jpg", backendBase))

        val unknownProvider = RecipeImageResultDto(
            imageUrl = "https://example.com/adobo.jpg",
            dishName = "Chicken Adobo",
            provider = "ScrapedWeb",
            photographer = "Unknown",
            sourceUrl = "https://example.com/adobo",
            attribution = "Scraped",
        )
        assertNull(OnlineImageValidator.validateAndMap(unknownProvider, "Chicken Adobo", backendBase))
    }
}
