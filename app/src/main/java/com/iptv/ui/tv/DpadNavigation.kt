package com.iptv.ui.tv

import androidx.compose.foundation.focusable
import androidx.compose.foundation.focus.LocalFocusManager
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventAction
import androidx.compose.ui.input.key.onKeyEvent

/**
 * Adds DPAD directional navigation and select key handling to a focusable element.
 *
 * - DPAD Up/Down/Left/Right moves focus to the nearest focusable element in that direction
 *   via [FocusRequester.moveFocus].
 * - DPAD Center / Enter invokes the [onSelect] callback.
 *
 * Use this on every focusable card, button, or nav item so a Firestick remote can navigate
 * the UI without touch.
 */
fun Modifier.dpadNavigation(
    focusRequester: FocusRequester,
    onSelect: () -> Unit = {}
): Modifier = this
    .focusRequester(focusRequester)
    .focusable()
    .onKeyEvent { keyEvent: KeyEvent ->
        when (keyEvent.key) {
            Key.DpadUp -> {
                if (keyEvent.action == KeyEventAction.Down) {
                    LocalFocusManager.current.moveFocus(FocusDirection.Up)
                    true
                } else false
            }
            Key.DpadDown -> {
                if (keyEvent.action == KeyEventAction.Down) {
                    LocalFocusManager.current.moveFocus(FocusDirection.Down)
                    true
                } else false
            }
            Key.DpadLeft -> {
                if (keyEvent.action == KeyEventAction.Down) {
                    LocalFocusManager.current.moveFocus(FocusDirection.Left)
                    true
                } else false
            }
            Key.DpadRight -> {
                if (keyEvent.action == KeyEventAction.Down) {
                    LocalFocusManager.current.moveFocus(FocusDirection.Right)
                    true
                } else false
            }
            Key.DpadCenter, Key.Enter -> {
                if (keyEvent.action == KeyEventAction.Down) {
                    onSelect()
                    true
                } else false
            }
            else -> false
        }
    }
