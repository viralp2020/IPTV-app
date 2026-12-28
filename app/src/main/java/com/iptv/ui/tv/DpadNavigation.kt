package com.iptv.ui.tv

import androidx.compose.foundation.focusable
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.platform.LocalFocusManager

/**
 * Adds DPAD directional navigation and select key handling to a focusable element.
 *
 * - DPAD Up/Down/Left/Right moves focus to the nearest focusable element in that direction
 *   via [FocusManager.moveFocus].
 * - DPAD Center / Enter invokes the [onSelect] callback.
 *
 * Use this on every focusable card, button, or nav item so a Firestick remote can navigate
 * the UI without touch.
 */
@Composable
fun Modifier.dpadNavigation(
    requester: FocusRequester,
    onSelect: () -> Unit = {}
): Modifier {
    val focusManager = LocalFocusManager.current
    return this
        .focusRequester(requester)
        .focusable()
        .onKeyEvent { keyEvent ->
            when (keyEvent.key) {
                Key.DpadUp -> {
                    if (keyEvent.type == KeyEventType.KeyDown) {
                        focusManager.moveFocus(FocusDirection.Up)
                        true
                    } else false
                }
                Key.DpadDown -> {
                    if (keyEvent.type == KeyEventType.KeyDown) {
                        focusManager.moveFocus(FocusDirection.Down)
                        true
                    } else false
                }
                Key.DpadLeft -> {
                    if (keyEvent.type == KeyEventType.KeyDown) {
                        focusManager.moveFocus(FocusDirection.Left)
                        true
                    } else false
                }
                Key.DpadRight -> {
                    if (keyEvent.type == KeyEventType.KeyDown) {
                        focusManager.moveFocus(FocusDirection.Right)
                        true
                    } else false
                }
                Key.DpadCenter, Key.Enter -> {
                    if (keyEvent.type == KeyEventType.KeyDown) {
                        onSelect()
                        true
                    } else false
                }
                else -> false
            }
        }
}
