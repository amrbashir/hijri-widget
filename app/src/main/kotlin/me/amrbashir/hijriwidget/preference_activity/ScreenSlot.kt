package me.amrbashir.hijriwidget.preference_activity

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.NavBackStackEntry
import androidx.navigation.compose.currentBackStackEntryAsState

/**
 * Holds a value that the current screen gives to UI outside the navigation host, such as the
 * app bar title. Each value belongs to the screen that gave it, so during a navigation animation
 * the screen that leaves can't overwrite the value of the screen that enters.
 */
class ScreenSlot<T : Any> {
	private var currentRegistration by mutableStateOf<Registration<T>?>(null)

	/** The value that [entry] gave, or null if it gave none */
	operator fun get(entry: NavBackStackEntry?): T? =
		currentRegistration?.takeIf { it.owner === entry }?.value?.value

	/** Gives [value] to this slot while the screen that calls this is the current screen */
	@Composable
	fun provide(value: T) {
		val entry = LocalLifecycleOwner.current as? NavBackStackEntry ?: return
		val currentEntry by LocalNavController.current.currentBackStackEntryAsState()
		if (entry !== currentEntry) return

		val state = rememberUpdatedState(value)
		DisposableEffect(entry) {
			val registration = Registration(entry, state)
			currentRegistration = registration
			onDispose {
				if (currentRegistration === registration) {
					currentRegistration = null
				}
			}
		}
	}

	private class Registration<T>(
		val owner: NavBackStackEntry,
		val value: State<T>,
	)
}
