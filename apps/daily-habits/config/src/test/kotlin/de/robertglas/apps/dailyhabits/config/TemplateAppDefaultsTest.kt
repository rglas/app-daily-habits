package de.robertglas.apps.dailyhabits.config

import de.robertglas.appfactory.foundation.config.BillingConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TemplateAppDefaultsTest {
    @Test
    fun appConfigHasCorrectIdentifiers() {
        val config = TemplateAppDefaults.config

        assertEquals("daily-habits", config.appId)
        assertEquals("de.robertglas.apps.dailyhabits", config.packageName)
        assertTrue(config.billing is BillingConfig.Disabled)
    }
}
