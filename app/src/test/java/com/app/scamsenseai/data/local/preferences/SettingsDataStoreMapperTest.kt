package com.app.scamsenseai.data.local.preferences

import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.mutablePreferencesOf
import com.app.scamsenseai.domain.model.AppSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SettingsDataStoreMapperTest {

    @Test
    fun `map empty preferences returns all defaults enabled`() {
        val mapped = SettingsDataStoreMapper.map(emptyPreferences())

        assertEquals(AppSettings(), mapped)
        assertTrue(mapped.realTimeProtectionEnabled)
        assertTrue(mapped.cloudAiEngineEnabled)
        assertTrue(mapped.offlineFallbackEnabled)
        assertTrue(mapped.autoSaveHistoryEnabled)
        assertTrue(mapped.strictLinkWarningsEnabled)
    }

    @Test
    fun `map populated preferences reflects individual toggled flags`() {
        val prefs = mutablePreferencesOf(
            SettingsPreferenceKeys.CLOUD_AI_ENGINE to false,
            SettingsPreferenceKeys.AUTO_SAVE_HISTORY to false,
            SettingsPreferenceKeys.STRICT_LINK_WARNINGS to true
        )

        val mapped = SettingsDataStoreMapper.map(prefs)

        assertTrue(mapped.realTimeProtectionEnabled)
        assertFalse(mapped.cloudAiEngineEnabled)
        assertTrue(mapped.offlineFallbackEnabled)
        assertFalse(mapped.autoSaveHistoryEnabled)
        assertTrue(mapped.strictLinkWarningsEnabled)
    }
}
