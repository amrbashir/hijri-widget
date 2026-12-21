package me.amrbashir.hijriwidget.preference_activity.composables

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import me.amrbashir.hijriwidget.preference_activity.LocalMainNavigationActionSlot

data class MainNavigationAction(
	val icon: ImageVector,
	@param:StringRes val label: Int,
	val onClick: () -> Unit,
)

@Composable
fun provideMainNavigationAction(
	icon: ImageVector,
	@StringRes label: Int,
	onClick: () -> Unit,
) {
	LocalMainNavigationActionSlot.current?.provide(MainNavigationAction(icon, label, onClick))
}
