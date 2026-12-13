package com.recipic.app.data.local

import androidx.annotation.DrawableRes
import com.recipic.app.R

/**
 * Resolves verified bundled food, avatar, and video-preview drawables copied from
 * the approved Figma/project PNG assets. Never maps unrelated AI dishes to seeded dish photos.
 */
object LocalDrawableResolver {
    @DrawableRes
    fun resolveByKey(imageKey: String?): Int? = when (imageKey) {
        "adobo" -> R.drawable.adobo
        "sinigang" -> R.drawable.sinigang
        "pancit" -> R.drawable.pancit
        "inasal" -> R.drawable.inasal
        "monggo" -> R.drawable.monggo
        "turon" -> R.drawable.turon
        "tinola" -> R.drawable.tinolang_manok
        "tapsilog" -> R.drawable.beef_tapsilog
        "tomatoEgg" -> R.drawable.tomato_egg_stirfry
        "prep" -> R.drawable.prep
        "avatar" -> R.drawable.avatar
        "ytPreview" -> R.drawable.yt_preview
        else -> null
    }

    @DrawableRes
    fun matchSeededDishDrawable(dishName: String): Int? {
        val lower = dishName.trim().lowercase()
        return when {
            lower.contains("adobo") &&
                !lower.contains("pork") &&
                !lower.contains("baboy") &&
                !lower.contains("pusit") &&
                !lower.contains("squid") &&
                !lower.contains("beef") &&
                !lower.contains("kangkong") -> R.drawable.adobo
            lower.contains("sinigang") && (lower.contains("hipon") || lower.contains("shrimp")) -> R.drawable.sinigang
            lower.contains("pancit canton") -> R.drawable.pancit
            lower.contains("inasal") -> R.drawable.inasal
            lower.contains("monggo") || lower.contains("mung bean") -> R.drawable.monggo
            lower.contains("turon") -> R.drawable.turon
            lower.contains("tinola") && (lower.contains("manok") || lower.contains("chicken")) -> R.drawable.tinolang_manok
            lower.contains("tapsilog") || lower.contains("beef tapa") -> R.drawable.beef_tapsilog
            lower.contains("tomato") && lower.contains("egg") -> R.drawable.tomato_egg_stirfry
            else -> null
        }
    }
}
