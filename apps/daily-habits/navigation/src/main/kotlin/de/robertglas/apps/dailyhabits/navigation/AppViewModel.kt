package de.robertglas.apps.dailyhabits.navigation

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

private val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")

@HiltViewModel
class AppViewModel @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) : ViewModel() {

    val onboardingCompleted: StateFlow<Boolean?> = dataStore.data
        .map { prefs -> prefs[ONBOARDING_COMPLETED] }
        .stateIn(viewModelScope, SharingStarted.Eagerly, initialValue = null)

    fun completeOnboarding() {
        viewModelScope.launch {
            dataStore.edit { prefs -> prefs[ONBOARDING_COMPLETED] = true }
        }
    }
}
