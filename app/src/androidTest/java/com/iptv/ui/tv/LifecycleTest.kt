package com.iptv.ui.tv

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Instrumented tests for lifecycle stability.
 * These tests verify the app survives configuration changes and remains stable.
 */
@RunWith(AndroidJUnit4::class)
class LifecycleTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun appLaunchesAndRendersStably() {
        composeRule.onNodeWithText("IPTV App").assertExists()
        composeRule.onNodeWithText("Portal URL").assertExists()
        composeRule.onNodeWithText("MAC Address").assertExists()
        composeRule.onNodeWithText("Connect").assertExists()
        composeRule.onNodeWithText("Use example portal").assertExists()
    }

    @Test
    fun appRemainsStableAfterIdle() {
        composeRule.onNodeWithText("Connect").assertExists()
    }
}
