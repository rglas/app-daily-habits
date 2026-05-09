package de.robertglas.appfactory.platform.entitlement

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FakeEntitlementManagerTest {
    @Test
    fun lockedFeatureDoesNotHaveAccess() = runTest {
        val manager = FakeEntitlementManager()

        assertFalse(manager.hasAccess(PremiumFeature.Export))
    }

    @Test
    fun unlockedFeatureHasAccess() = runTest {
        val manager = FakeEntitlementManager(
            EntitlementState(
                isPremium = true,
                activeFeatures = setOf(PremiumFeature.Export),
                source = EntitlementSource.LocalDebugOverride,
            ),
        )

        assertTrue(manager.hasAccess(PremiumFeature.Export))
    }
}

