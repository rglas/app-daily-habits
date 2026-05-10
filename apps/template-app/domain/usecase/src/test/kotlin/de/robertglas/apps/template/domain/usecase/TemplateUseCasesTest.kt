package de.robertglas.apps.template.domain.usecase

import de.robertglas.apps.template.data.local.InMemoryTemplateRepository
import de.robertglas.appfactory.platform.billing.BillingProductId
import de.robertglas.appfactory.platform.billing.BillingRepository
import de.robertglas.appfactory.platform.billing.PurchaseState
import de.robertglas.appfactory.platform.entitlement.EntitlementSource
import de.robertglas.appfactory.platform.entitlement.EntitlementState
import de.robertglas.appfactory.platform.entitlement.FakeEntitlementManager
import de.robertglas.appfactory.platform.entitlement.PremiumFeature
import de.robertglas.appfactory.foundation.preferences.InMemoryPreferencesStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TemplateUseCasesTest {
    @Test
    fun getItemsReturnsDemoContent() = runTest {
        val repository = InMemoryTemplateRepository(InMemoryPreferencesStore())
        val getItems = GetTemplateItemsUseCase(repository)

        assertEquals(3, getItems().first().size)
    }

    @Test
    fun completeOnboardingUpdatesRepository() = runTest {
        val repository = InMemoryTemplateRepository(InMemoryPreferencesStore())
        val completeOnboarding = CompleteOnboardingUseCase(repository)

        completeOnboarding()

        assertTrue(repository.onboardingCompleted.first())
    }

    @Test
    fun premiumExportLockedWhenNotPurchased() = runTest {
        val billingRepository = FakeBillingRepository(PurchaseState.NotPurchased)
        val entitlementManager = FakeEntitlementManager()
        val exportAction = RecordingPremiumExportAction()
        val useCase = ExportTemplateDataUseCase(
            entitlementManager = entitlementManager,
            billingRepository = billingRepository,
            exportAction = exportAction,
            productId = BillingProductId("premium_monthly_v1"),
        )

        val result = useCase()

        assertEquals(PremiumExportResult.PremiumLocked, result)
        assertFalse(exportAction.called)
    }

    @Test
    fun premiumExportUnlockedWhenEntitlementIsActive() = runTest {
        val billingRepository = FakeBillingRepository(PurchaseState.NotPurchased)
        val entitlementManager = FakeEntitlementManager(
            EntitlementState(
                isPremium = true,
                activeFeatures = setOf(PremiumFeature.Export),
                source = EntitlementSource.LocalDebugOverride,
            ),
        )
        val exportAction = RecordingPremiumExportAction()
        val useCase = ExportTemplateDataUseCase(
            entitlementManager = entitlementManager,
            billingRepository = billingRepository,
            exportAction = exportAction,
            productId = BillingProductId("premium_monthly_v1"),
        )

        val result = useCase()

        assertEquals(PremiumExportResult.Success, result)
        assertTrue(exportAction.called)
    }

    @Test
    fun premiumExportPendingWhenPurchaseIsPending() = runTest {
        val billingRepository = FakeBillingRepository(PurchaseState.Pending)
        val entitlementManager = FakeEntitlementManager()
        val exportAction = RecordingPremiumExportAction()
        val useCase = ExportTemplateDataUseCase(
            entitlementManager = entitlementManager,
            billingRepository = billingRepository,
            exportAction = exportAction,
            productId = BillingProductId("premium_monthly_v1"),
        )

        val result = useCase()

        assertEquals(PremiumExportResult.PurchasePending, result)
        assertFalse(exportAction.called)
    }

    @Test
    fun premiumExportFailedWhenPurchaseFailed() = runTest {
        val billingRepository = FakeBillingRepository(PurchaseState.Failed("network"))
        val entitlementManager = FakeEntitlementManager()
        val exportAction = RecordingPremiumExportAction()
        val useCase = ExportTemplateDataUseCase(
            entitlementManager = entitlementManager,
            billingRepository = billingRepository,
            exportAction = exportAction,
            productId = BillingProductId("premium_monthly_v1"),
        )

        val result = useCase()

        assertEquals(PremiumExportResult.PurchaseFailed("network"), result)
        assertFalse(exportAction.called)
    }

    @Test
    fun premiumExportRestoredStateIsReported() = runTest {
        val billingRepository = FakeBillingRepository(PurchaseState.Restored)
        val entitlementManager = FakeEntitlementManager()
        val exportAction = RecordingPremiumExportAction()
        val useCase = ExportTemplateDataUseCase(
            entitlementManager = entitlementManager,
            billingRepository = billingRepository,
            exportAction = exportAction,
            productId = BillingProductId("premium_monthly_v1"),
        )

        val result = useCase()

        assertEquals(PremiumExportResult.PurchaseRestored, result)
        assertFalse(exportAction.called)
    }
}

private class RecordingPremiumExportAction : PremiumExportAction {
    var called: Boolean = false
        private set

    override suspend fun export() {
        called = true
    }
}

private class FakeBillingRepository(
    private val purchaseState: PurchaseState,
) : BillingRepository {
    override suspend fun getPurchaseState(productId: BillingProductId): PurchaseState = purchaseState
}
