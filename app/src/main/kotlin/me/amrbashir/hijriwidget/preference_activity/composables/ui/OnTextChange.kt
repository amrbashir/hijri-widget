package me.amrbashir.hijriwidget.preference_activity.composables.ui

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import kotlinx.coroutines.flow.drop

/** Calls [action] each time the text changes, but not for the initial text. */
@Composable
fun TextFieldState.OnTextChange(action: (String) -> Unit) {
	val currentAction by rememberUpdatedState(action)

	LaunchedEffect(this) {
		snapshotFlow { text.toString() }
			.drop(1)
			.collect { currentAction(it) }
	}
}
