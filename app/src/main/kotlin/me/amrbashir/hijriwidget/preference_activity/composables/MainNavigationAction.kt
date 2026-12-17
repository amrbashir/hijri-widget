package me.amrbashir.hijriwidget.preference_activity.composables

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.NavBackStackEntry
import androidx.navigation.compose.currentBackStackEntryAsState
import me.amrbashir.hijriwidget.preference_activity.LocalMainNavigationActionSlot
import me.amrbashir.hijriwidget.preference_activity.LocalNavController

internal data class MainNavigationAction(
	val icon: ImageVector,
	@param:StringRes val label: Int,
	val onClick: () -> Unit,
)

internal class MainNavigationActionSlot {
	private var currentRegistration by mutableStateOf<Registration?>(null)

	operator fun get(entry: NavBackStackEntry?): MainNavigationAction? =
		currentRegistration?.takeIf { it.owner === entry }?.action?.value

	fun register(
		entry: NavBackStackEntry,
		action: State<MainNavigationAction>,
	): Registration {
		val registration = Registration(entry, action)
		currentRegistration = registration
		return registration
	}

	fun unregister(registration: Registration) {
		if (currentRegistration === registration) {
			currentRegistration = null
		}
	}

	class Registration(
		val owner: NavBackStackEntry,
		val action: State<MainNavigationAction>,
	)
}

@Composable
internal fun provideMainNavigationAction(
	icon: ImageVector,
	@StringRes label: Int,
	onClick: () -> Unit,
) {
	val slot = LocalMainNavigationActionSlot.current ?: return
	val entry = LocalLifecycleOwner.current as? NavBackStackEntry ?: return
	val currentEntry by LocalNavController.current.currentBackStackEntryAsState()
	if (entry !== currentEntry) return

	val action = rememberUpdatedState(MainNavigationAction(icon, label, onClick))

	DisposableEffect(slot, entry) {
		val registration = slot.register(entry, action)
		onDispose { slot.unregister(registration) }
	}
}
