package com.recipic.app.i18n

import com.recipic.app.data.model.LanguageCode
import org.junit.Assert.assertTrue
import org.junit.Test

class RecipicLocalizationTest {
    @Test
    fun allLanguagesLoadWithoutLargeConstructorLimit() {
        LanguageCode.entries.forEach { code ->
            val s = RecipicLocalization.forLanguage(code)
            assertTrue(s.tabHome.isNotBlank())
            assertTrue(s.generateRecipeCta.isNotBlank())
            assertTrue(s.startCooking.isNotBlank())
            assertTrue(s.openCookingTimer.isNotBlank())
            assertTrue(s.savedRecipesTab.isNotBlank())
            assertTrue(s.scanHistoryTab.isNotBlank())
            assertTrue(s.chatHeader.isNotBlank())
            assertTrue(s.chatAskAboutRecipe.isNotBlank())
            assertTrue(s.videosHeader.isNotBlank())
            assertTrue(s.watchOnYouTube.isNotBlank())
            assertTrue(s.playerHeader.isNotBlank())
            assertTrue(s.profileMyProfile.isNotBlank())
            assertTrue(s.profileCookingPreferences.isNotBlank())
            assertTrue(s.profileAppSettings.isNotBlank())
            assertTrue(s.profileSupportInfo.isNotBlank())
            assertTrue(s.profileDataStorage.isNotBlank())
            assertTrue(s.profileLightMode.isNotBlank())
            assertTrue(s.profileDarkMode.isNotBlank())
            assertTrue(s.profileSystemDefault.isNotBlank())
        }
    }
}
