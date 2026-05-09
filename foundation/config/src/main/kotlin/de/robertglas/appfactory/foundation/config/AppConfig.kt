package de.robertglas.appfactory.foundation.config

data class AppConfig(
    val appId: String,
    val packageName: String,
    val displayName: String,
    val billing: BillingConfig = BillingConfig.Disabled,
)

sealed interface BillingConfig {
    data object Disabled : BillingConfig

    data class Enabled(
        val products: BillingProducts,
        val premiumFeatures: Set<String>,
    ) : BillingConfig
}

data class BillingProducts(
    val proLifetime: String? = null,
    val premiumMonthly: String? = null,
    val premiumYearly: String? = null,
)

