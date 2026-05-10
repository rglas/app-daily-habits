package de.robertglas.apps.template.domain.usecase

import de.robertglas.appfactory.platform.billing.BillingProductId
import de.robertglas.appfactory.platform.billing.BillingRepository
import de.robertglas.appfactory.platform.billing.PurchaseState
import de.robertglas.appfactory.platform.entitlement.EntitlementManager
import de.robertglas.appfactory.platform.entitlement.PremiumFeature

sealed interface PremiumExportResult {
    data object Success : PremiumExportResult
    data object PremiumLocked : PremiumExportResult
    data object PurchasePending : PremiumExportResult
    data class PurchaseFailed(val reason: String) : PremiumExportResult
    data object PurchaseRestored : PremiumExportResult
}

fun interface PremiumExportAction {
    suspend fun export()
}

class ExportTemplateDataUseCase(
    private val entitlementManager: EntitlementManager,
    private val billingRepository: BillingRepository,
    private val exportAction: PremiumExportAction,
    private val productId: BillingProductId,
) {
    suspend operator fun invoke(): PremiumExportResult {
        if (entitlementManager.hasAccess(PremiumFeature.Export)) {
            exportAction.export()
            return PremiumExportResult.Success
        }

        return when (val purchaseState = billingRepository.getPurchaseState(productId)) {
            PurchaseState.Pending -> PremiumExportResult.PurchasePending
            is PurchaseState.Failed -> PremiumExportResult.PurchaseFailed(purchaseState.reason)
            PurchaseState.Restored -> PremiumExportResult.PurchaseRestored
            else -> PremiumExportResult.PremiumLocked
        }
    }
}
