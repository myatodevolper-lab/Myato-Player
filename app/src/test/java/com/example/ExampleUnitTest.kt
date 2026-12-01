package com.example

import com.example.data.model.AnimeThemePresets
import com.example.data.model.EqualizerPresetType
import com.example.data.model.PresetValues
import com.example.data.model.ReverbMode
import com.example.data.update.AppUpdateManager
import com.example.util.DynamicIconManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun testAll20AnimeThemesPresent() {
        val themes = AnimeThemePresets.ALL_THEMES
        assertEquals(20, themes.size)
        assertEquals("the_boxer", AnimeThemePresets.BOXER_YU.id)
        assertEquals("Yu", AnimeThemePresets.BOXER_YU.character)

        val soloLeveling = AnimeThemePresets.getThemeById("solo_leveling")
        assertEquals("Solo Leveling", soloLeveling.name)
        assertEquals("Sung Jin-Woo", soloLeveling.character)
    }

    @Test
    fun testEqualizerPresets() {
        EqualizerPresetType.values().forEach { preset ->
            val bands = PresetValues.getBandsForPreset(preset)
            assertEquals(5, bands.size)
        }
    }

    @Test
    fun testReverbPresets() {
        ReverbMode.values().forEach { mode ->
            val reverbSettings = PresetValues.getReverbPreset(mode)
            assertNotNull(reverbSettings)
            assertTrue(reverbSettings.decayTimeMs > 0)
            assertTrue(reverbSettings.roomSizePercent in 0..100)
        }
    }

    @Test
    fun testDynamicIconsCatalog() {
        val allIcons = DynamicIconManager.ALL_ICONS
        // 1 default icon + 20 anime icons = 21 icons
        assertEquals(21, allIcons.size)
        val defaultIcon = DynamicIconManager.getIconOptionById("default")
        assertEquals("default", defaultIcon.id)

        val boxerIcon = DynamicIconManager.getIconOptionById("the_boxer")
        assertEquals("the_boxer", boxerIcon.id)
        assertEquals("com.example.MainActivityAlias_TheBoxer", boxerIcon.aliasName)
    }

    @Test
    fun testAppUpdateManagerConstants() {
        assertTrue(AppUpdateManager.DIRECT_APK_DOWNLOAD_URL.endsWith("MyatoMusic-release.apk"))
        assertTrue(AppUpdateManager.GITHUB_REPO == "myatomusic")
    }
}
