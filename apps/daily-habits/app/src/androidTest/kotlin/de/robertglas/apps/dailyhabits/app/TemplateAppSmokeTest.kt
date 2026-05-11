package de.robertglas.apps.dailyhabits.app

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import org.junit.Rule
import org.junit.Test

class DailyHabitsSmokeTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun launchShowsOnboardingScreen() {
        composeRule.onNodeWithText("Daily Habits").assertIsDisplayed()
        composeRule.onNodeWithText("Get started").assertIsDisplayed()
    }
}
