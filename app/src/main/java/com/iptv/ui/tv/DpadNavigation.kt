package com.iptv.ui.tv

import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester

/**
 * Adds DPAD navigation and select key handling to a focusable element.
 *
 * - DPAD directional keys move focus between focusable elements via the system's
 *   default focus traversal (enabled by [focusable]).
 * - DPAD Center / Enter invokes the [onSelect] callback via [clickable].
 *
 * Use this on every focusable card, button, or nav item so a Firestick remote can
 * navigate the UI without touch.
 */
@Composable
fun Modifier.dpadNavigation(
    requester: FocusRequester,
    onSelect: () -> Unit = {}
): Modifier = this
    .focusRequester(requester)
    .focusable()
    .clickable { onSelect() }
