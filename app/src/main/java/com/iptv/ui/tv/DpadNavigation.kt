package com.iptv.ui.tv

import androidx.compose.foundation.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.unit.dp
import com.iptv.ui.theme.IPTVColors

/**
 * Adds DPAD navigation and select key handling to a focusable element, with focus visual indicators.
 *
 * - DPAD directional keys move focus between focusable elements via the system's
 *   default focus traversal (enabled by [focusable]).
 * - DPAD Center / Enter invokes the [onSelect] callback via [clickable].
 * - Focus state shows a scale (1.05x) + bright border glow for 10-foot UI visibility.
 * - Works on FireStick / Android TV by handling Key.DirectionUp/Down/Left/Right
 *   and Key.DirectionCenter/Key.Enter for selection.
 */
@Composable
fun Modifier.dpadNavigation(
    requester: FocusRequester,
    onSelect: () -> Unit = {}
): Modifier {
    return this
        .focusRequester(requester)
        .focusable()
        .focusProperties { canFocus = true }
        .graphicsLayer {
            scaleX = 1.05f
            scaleY = 1.05f
        }
        .border(
            2.dp,
            Color(IPTVColors.Glow),
            shape = RoundedCornerShape(16.dp)
        )
        .clickable { onSelect() }
        .onKeyEvent { event: KeyEvent -
            when (event.key) {
                Key.DirectionCenter, Key.Enter -> {
                    if (event.type == KeyEventType.KeyDown) {
                        onSelect()
                        true
                    } else false
                }
                Key.DirectionUp, Key.DirectionDown, Key.DirectionLeft, Key.DirectionRight -> {
                    // Let the system handle focus traversal for directional keys
                    false
                }
                else -> false
            }
        }
}
