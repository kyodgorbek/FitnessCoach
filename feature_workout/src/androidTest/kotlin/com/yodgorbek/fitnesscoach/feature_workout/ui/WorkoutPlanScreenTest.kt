package com.yodgorbek.fitnesscoach.feature_workout.ui

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.yodgorbek.fitnesscoach.domain.model.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Compose UI tests for workout plan screen components.
 */
@RunWith(AndroidJUnit4::class)
class WorkoutPlanScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val fakePlan = WorkoutPlan(
        id    = "test-plan",
        title = "Beginner Full Body",
        days  = listOf(
            WorkoutDay(
                day       = "Monday",
                focus     = "Upper Body",
                exercises = listOf(
                    Exercise("Push-up", 3, "10-15", "60s", "Keep core tight"),
                    Exercise("Dumbbell Row", 3, "12", "60s")
                )
            ),
            WorkoutDay(
                day       = "Wednesday",
                focus     = "Lower Body",
                exercises = listOf(
                    Exercise("Squat", 4, "8-10", "90s")
                )
            )
        )
    )

    // ─── WorkoutPlanCard ──────────────────────────────────────────────────────

    @Test
    fun workoutPlanCard_displaysTitleAndDayCount() {
        composeTestRule.setContent {
            WorkoutPlanCard(plan = fakePlan, onComplete = {}, onClick = {})
        }
        composeTestRule.onNodeWithText("Beginner Full Body").assertIsDisplayed()
        composeTestRule.onNodeWithText("2 days / week").assertIsDisplayed()
    }

    @Test
    fun workoutPlanCard_expandsOnClick_showsExercises() {
        composeTestRule.setContent {
            WorkoutPlanCard(plan = fakePlan, onComplete = {}, onClick = {})
        }
        // Tap to expand
        composeTestRule.onNodeWithText("Beginner Full Body").performClick()

        // Exercises should now be visible
        composeTestRule.onNodeWithText("Monday — Upper Body").assertIsDisplayed()
        composeTestRule.onAllNodesWithText("Push-up")[0].assertIsDisplayed()
    }

    @Test
    fun workoutPlanCard_expanded_showsSetsRepsAndRest() {
        composeTestRule.setContent {
            WorkoutPlanCard(plan = fakePlan, onComplete = {}, onClick = {})
        }
        composeTestRule.onNodeWithText("Beginner Full Body").performClick()
        composeTestRule.onNodeWithText("3×10-15 | 60s").assertIsDisplayed()
    }

    @Test
    fun workoutPlanCard_expanded_showsMarkCompleteButton() {
        composeTestRule.setContent {
            WorkoutPlanCard(plan = fakePlan, onComplete = {}, onClick = {})
        }
        composeTestRule.onNodeWithText("Beginner Full Body").performClick()
        composeTestRule.onNodeWithText("Mark as Completed").assertIsDisplayed()
    }

    @Test
    fun workoutPlanCard_markComplete_callsCallback() {
        var completeCalled = false
        composeTestRule.setContent {
            WorkoutPlanCard(plan = fakePlan, onComplete = { completeCalled = true }, onClick = {})
        }
        composeTestRule.onNodeWithText("Beginner Full Body").performClick()
        composeTestRule.onNodeWithText("Mark as Completed").performClick()
        assert(completeCalled)
    }

    @Test
    fun workoutPlanCard_collapsesOnSecondTap() {
        composeTestRule.setContent {
            WorkoutPlanCard(plan = fakePlan, onComplete = {}, onClick = {})
        }
        // Expand
        composeTestRule.onNodeWithText("Beginner Full Body").performClick()
        composeTestRule.onNodeWithText("Monday — Upper Body").assertIsDisplayed()

        // Collapse
        composeTestRule.onNodeWithText("Beginner Full Body").performClick()
        composeTestRule.onNodeWithText("Monday — Upper Body").assertDoesNotExist()
    }

    // ─── WorkoutDayItem ───────────────────────────────────────────────────────

    @Test
    fun workoutDayItem_displaysAllExercises() {
        val day = WorkoutDay(
            day       = "Friday",
            focus     = "Full Body",
            exercises = listOf(
                Exercise("Deadlift",  4, "5",    "3min"),
                Exercise("Pull-up",   3, "6-8",  "90s"),
                Exercise("Plank",     3, "30s",  "45s")
            )
        )
        composeTestRule.setContent { WorkoutDayItem(day = day) }
        composeTestRule.onNodeWithText("Friday — Full Body").assertIsDisplayed()
        composeTestRule.onAllNodesWithText("Deadlift")[0].assertIsDisplayed()
        composeTestRule.onAllNodesWithText("Pull-up")[0].assertIsDisplayed()
        composeTestRule.onAllNodesWithText("Plank")[0].assertIsDisplayed()
    }
}
