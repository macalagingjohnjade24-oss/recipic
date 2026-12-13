package com.recipic.app.data.image

import com.recipic.app.data.model.RecipeImageMetadata
import com.recipic.app.data.remote.RecipeImageResultDto
import java.net.URI

/**
 * Pure JVM-testable client-side validation for online dish photographs returned by
 * `GET /api/images/recipe`.
 *
 * Enforces URL safety (HTTPS or configured backend `/api/images/cache/`), preserves provider
 * attribution/licensing metadata, and applies a belt-and-suspenders dish/protein contradiction
 * guard so mismatched food photos are rejected cleanly in favor of the neutral placeholder.
 */
object OnlineImageValidator {

    private val allowedProviders = setOf("Pixabay", "Wikimedia Commons")

    private val proteinGroups: Map<String, List<String>> = mapOf(
        "fish" to listOf("isda", "fish", "bangus", "milkfish", "tilapia", "salmon", "tuna", "galunggong"),
        "shrimp" to listOf("hipon", "shrimp", "prawn", "prawns", "sugpo"),
        "pork" to listOf("baboy", "pork", "liempo", "lechon", "belly", "pata", "ribs", "bagnet"),
        "beef" to listOf("beef", "baka", "tapa", "tapsilog", "bulalo", "brisket", "oxtail", "shank"),
        "chicken" to listOf("manok", "chicken", "inasal", "drumstick", "thigh", "breast"),
    )

    private val distinctDishFamilies = listOf(
        "sinigang", "adobo", "tinola", "tapsilog", "inasal", "pancit",
        "monggo", "turon", "sisig", "kare-kare", "bulalo", "leche flan",
        "lumpia", "halo-halo", "bicol express", "caldereta", "menudo",
    )

    fun normalizeCacheKey(dishName: String, category: String? = null): String {
        val d = dishName.replace(Regex("\\s+"), " ").trim().lowercase()
        val c = category?.trim()?.lowercase().orEmpty()
        return "$d::$c"
    }

    /**
     * Validates that the image URL is safe: either HTTPS or a cached asset served by the configured
     * Recipic backend (`publicBaseUrl/api/images/cache/...`). Rejects `file://`, `javascript:`,
     * `data:`, and arbitrary untrusted HTTP origins.
     */
    fun isTrustedImageUrl(imageUrl: String?, allowedBackendBaseUrl: String): Boolean {
        val raw = imageUrl?.trim()?.takeIf { it.isNotEmpty() } ?: return false
        val uri = runCatching { URI(raw) }.getOrNull() ?: return false
        val scheme = uri.scheme?.lowercase() ?: return false
        if (scheme == "https" && !uri.host.isNullOrBlank()) {
            return true
        }
        if (scheme == "http") {
            val cleanBase = allowedBackendBaseUrl.trim().trimEnd('/')
            if (cleanBase.startsWith("http://") && raw.startsWith("$cleanBase/api/images/cache/")) {
                return true
            }
        }
        return false
    }

    fun isTrustedSourceUrl(sourceUrl: String?): Boolean {
        val raw = sourceUrl?.trim()?.takeIf { it.isNotEmpty() } ?: return false
        val uri = runCatching { URI(raw) }.getOrNull() ?: return false
        return uri.scheme?.lowercase() == "https" && !uri.host.isNullOrBlank()
    }

    /**
     * Converts and validates a backend [RecipeImageResultDto] against the requested [requestedDishName].
     * Returns `null` whenever metadata, URL safety, licensing/attribution, or dish relevance fails.
     */
    fun validateAndMap(
        dto: RecipeImageResultDto?,
        requestedDishName: String,
        allowedBackendBaseUrl: String,
    ): RecipeImageMetadata? {
        if (dto == null) return null
        if (!isTrustedImageUrl(dto.imageUrl, allowedBackendBaseUrl)) return null
        if (!isTrustedSourceUrl(dto.sourceUrl)) return null

        val provider = dto.provider.trim()
        if (provider !in allowedProviders) return null

        val photographer = dto.photographer.trim()
        if (photographer.isEmpty()) return null

        val attribution = dto.attribution.trim().ifEmpty {
            if (provider == "Pixabay") {
                "Photo by $photographer on Pixabay"
            } else {
                val licPart = dto.license?.trim()?.takeIf { it.isNotEmpty() }?.let { " ($it)" } ?: ""
                "Photo by $photographer$licPart via Wikimedia Commons"
            }
        }

        // Wikimedia Commons MUST carry license or explicit attribution provenance
        if (provider == "Wikimedia Commons" && attribution.isBlank()) return null

        // Client-side relevance guard: verify source filename / returned dish does not contradict requested dish
        if (hasDishContradiction(requestedDishName, dto.dishName, dto.sourceUrl)) {
            return null
        }

        val safeLicenseUrl = dto.licenseUrl?.trim()?.takeIf { isTrustedSourceUrl(it) }

        return RecipeImageMetadata(
            imageUrl = dto.imageUrl.trim(),
            dishName = dto.dishName.trim().ifEmpty { requestedDishName.trim() },
            provider = provider,
            photographer = photographer,
            license = dto.license?.trim()?.takeIf { it.isNotEmpty() },
            licenseUrl = safeLicenseUrl,
            sourceUrl = dto.sourceUrl.trim(),
            attribution = attribution,
            width = dto.width.takeIf { it > 0 },
            height = dto.height.takeIf { it > 0 },
        )
    }

    /**
     * Detects hard protein or iconic dish-family contradictions between the requested dish and the
     * returned image's metadata/source URL (e.g., rejects Pork Sinigang or Shrimp Sinigang when
     * Sinigang na Isda was requested, or Chicken Inasal when Beef Tapsilog was requested).
     */
    fun hasDishContradiction(
        requestedDishName: String,
        returnedDishName: String,
        sourceUrl: String,
    ): Boolean {
        val reqLow = requestedDishName.lowercase()
        val candidateText = "${returnedDishName.lowercase()} ${
            sourceUrl.lowercase().replace('_', ' ').replace('-', ' ')
        }"

        val reqProteins = extractProteins(reqLow)
        val candProteins = extractProteins(candidateText)
        if (reqProteins.isNotEmpty() && candProteins.isNotEmpty()) {
            val hasConflict = candProteins.any { it !in reqProteins }
            val hasMatch = candProteins.any { it in reqProteins }
            if (hasConflict && !hasMatch) return true
        }

        val reqFamilies = extractFamilies(reqLow)
        val candFamilies = extractFamilies(candidateText)
        if (reqFamilies.isNotEmpty() && candFamilies.isNotEmpty()) {
            val hasFamilyConflict = candFamilies.any { it !in reqFamilies }
            val hasFamilyMatch = candFamilies.any { it in reqFamilies }
            if (hasFamilyConflict && !hasFamilyMatch) return true
        }

        return false
    }

    private fun extractProteins(text: String): Set<String> {
        val out = mutableSetOf<String>()
        proteinGroups.forEach { (group, terms) ->
            if (terms.any { containsWholeWord(text, it) }) out.add(group)
        }
        return out
    }

    private fun extractFamilies(text: String): Set<String> {
        val out = mutableSetOf<String>()
        distinctDishFamilies.forEach { fam ->
            if (containsWholeWord(text, fam)) out.add(fam)
        }
        return out
    }

    private fun containsWholeWord(haystack: String, term: String): Boolean {
        val escaped = Regex.escape(term)
        return Regex("""(?<![a-z0-9])$escaped(?![a-z0-9])""").containsMatchIn(haystack)
    }
}
