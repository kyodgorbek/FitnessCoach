package com.yodgorbek.fitnesscoach.feature_progress.ui

import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import org.junit.Rule
import org.junit.Test

/**
 * Instrumented tests for Progress Screen components.
 *
 * Verifies that the UI correctly reflects performance stats and user inputs.
 */
class ProgressScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun todayActivityHeader_displaysSuccess_whenWorkoutsCompleted() {
        composeTestRule.setContent {
            TodayActivityHeader(todayWorkoutsCount = 1, isToday = true)
        }

        // Check for specific success text
        composeTestRule.onNodeWithText("Today's Progress").assertIsDisplayed()
        composeTestRule.onNodeWithText("Performance target achieved! 🔥").assertIsDisplayed()
    }

    @Test
    fun todayActivityHeader_displaysPending_whenNoWorkouts() {
        composeTestRule.setContent {
            TodayActivityHeader(todayWorkoutsCount = 0, isToday = true)
        }

        // Check for specific commitment text
        composeTestRule.onNodeWithText("Today's Progress").assertIsDisplayed()
        composeTestRule.onNodeWithText("Commitment required").assertIsDisplayed()
    }

    @Test
    fun statCard_displaysCorrectValue() {
        composeTestRule.setContent {
            androidx.compose.material3.MaterialTheme {
                StatCard(
                    label = "Weight Log",
                    value = "85.5 kg",
                    icon = androidx.compose.material.icons.Icons.Default.MonitorWeight,
                    containerColor = androidx.compose.material3.MaterialTheme.colorScheme.primaryContainer
                )
            }
        }

        composeTestRule.onNodeWithText("85.5 kg").assertIsDisplayed()
        composeTestRule.onNodeWithText("Weight Log").assertIsDisplayed()
    }
}
