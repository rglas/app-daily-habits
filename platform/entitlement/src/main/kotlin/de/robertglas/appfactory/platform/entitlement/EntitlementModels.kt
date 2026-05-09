package de.robertglas.appfactory.platform.entitlement

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

sealed interface PremiumFeature {
    data object NoAds : PremiumFeature
    data object UnlimitedUsage : PremiumFeature
    data object Export : PremiumFeature
    data object AdvancedStats : PremiumFeature
}

data class EntitlementState(
    val isPremium: Boolean,
    val activeFeatures: Set<PremiumFeature>,
    val source: EntitlementSource,
)

enum class EntitlementSource {
    None,
    LocalDebugOverride,
    GooglePlay,
    Backend,
    RevenueCat,
}

interface EntitlementManager {
    suspend fun hasAccess(feature: PremiumFeature): Boolean
    fun observeEntitlements(): Flow<EntitlementState>
}

class FakeEntitlementManager(
    initialState: EntitlementState = EntitlementState(
        isPremium = false,
        activeFeatures = emptySet(),
        source = EntitlementSource.None,
    ),
) : EntitlementManager {
    private val state = MutableStateFlow(initialState)

    override suspend fun hasAccess(feature: PremiumFeature): Boolean =
        state.value.isPremium && feature in state.value.activeFeatures

    override fun observeEntitlements(): StateFlow<EntitlementState> = state

    fun update(value: EntitlementState) {
        state.value = value
    }
}

