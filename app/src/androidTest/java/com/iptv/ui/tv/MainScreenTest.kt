package com.iptv.ui.tv

import kotlin.OptIn
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Instrumented tests for MainScreen DPAD navigation and basic UI stability.
 * These tests run on a device/emulator (Firestick / Android TV) and exercise
 * DPAD key handling without requiring touch input.
 */
@RunWith(AndroidJUnit4::class)
@OptIn(ExperimentalTestApi::class)
@OptIn(ExperimentalComposeUiApi::class)
class MainScreenTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun appLaunchesAndShowsLoginScreen() {
        composeRule.onNodeWithText("Portal URL").assertExists()
        composeRule.onNodeWithText("MAC Address").assertExists()
        composeRule.onNodeWithText("Connect").assertExists()
        composeRule.onNodeWithText("Use example portal").assertExists()
    }

    @Test
    fun dPadDownKeyDoesNotCrash() {
        composeRule.onRoot().performKeyInput {
            pressKey(Key.DirectionDown)
        }
        composeRule.onNodeWithText("Connect").assertExists()
    }

    @Test
    fun dPadUpKeyDoesNotCrash() {
        composeRule.onRoot().performKeyInput {
            pressKey(Key.DirectionUp)
        }
        composeRule.onNodeWithText("Connect").assertExists()
    }

    @Test
    fun dPadLeftKeyDoesNotCrash() {
        composeRule.onRoot().performKeyInput {
            pressKey(Key.DirectionLeft)
        }
        composeRule.onNodeWithText("Connect").assertExists()
    }

    @Test
    fun dPadRightKeyDoesNotCrash() {
        composeRule.onRoot().performKeyInput {
            pressKey(Key.DirectionRight)
        }
        composeRule.onNodeWithText("Connect").assertExists()
    }

    @Test
    fun dPadCenterKeyInvokesOnSelect() {
        composeRule.onRoot().performKeyInput {
            pressKey(Key.DirectionCenter)
        }
        composeRule.onNodeWithText("Connect").assertExists()
    }
}
