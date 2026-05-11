package de.robertglas.apps.dailyhabits.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import de.robertglas.apps.dailyhabits.feature.home.HomeScreen
import de.robertglas.apps.dailyhabits.feature.onboarding.OnboardingScreen
import de.robertglas.apps.dailyhabits.feature.settings.SettingsScreen

private const val ROUTE_ONBOARDING = "onboarding"
private const val ROUTE_HOME = "home"
private const val ROUTE_SETTINGS = "settings"

@Composable
fun DailyHabitsNavGraph(
    navController: NavHostController,
    appViewModel: AppViewModel = hiltViewModel(),
) {
    val onboardingCompleted by appViewModel.onboardingCompleted.collectAsState()

    // Wait for DataStore to emit before committing to a start destination.
    val resolved = onboardingCompleted ?: return

    val startDestination = if (resolved) ROUTE_HOME else ROUTE_ONBOARDING

    NavHost(navController = navController, startDestination = startDestination) {
        composable(ROUTE_ONBOARDING) {
            OnboardingScreen(
                onGetStarted = {
                    appViewModel.completeOnboarding()
                    navController.navigate(ROUTE_HOME) {
                        popUpTo(ROUTE_ONBOARDING) { inclusive = true }
                    }
                },
            )
        }
        composable(ROUTE_HOME) {
            HomeScreen(
                onOpenSettings = { navController.navigate(ROUTE_SETTINGS) },
            )
        }
        composable(ROUTE_SETTINGS) {
            SettingsScreen()
        }
    }
}
