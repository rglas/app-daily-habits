package de.robertglas.apps.template

import de.robertglas.appfactory.foundation.config.BillingConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TemplateAppConfigTest {
    @Test
    fun templateAppStartsWithBillingDisabled() {
        val config = TemplateAppDefaults.config

        assertEquals("template", config.appId)
        assertEquals("de.robertglas.apps.template", config.packageName)
        assertTrue(config.billing is BillingConfig.Disabled)
    }
}

