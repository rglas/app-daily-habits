package de.robertglas.appfactory.platform.billing

data class BillingProductId(val value: String) {
    init {
        require(value == value.lowercase()) { "Product IDs must be lowercase." }
        require(!value.contains(" ")) { "Product IDs must not contain spaces." }
    }
}

sealed interface PurchaseState {
    data object NotPurchased : PurchaseState
    data object Purchased : PurchaseState
    data object Pending : PurchaseState
    data class Failed(val reason: String) : PurchaseState
    data object Restored : PurchaseState
    data object Revoked : PurchaseState
    data object Unknown : PurchaseState
}

interface BillingRepository {
    suspend fun getPurchaseState(productId: BillingProductId): PurchaseState
}

