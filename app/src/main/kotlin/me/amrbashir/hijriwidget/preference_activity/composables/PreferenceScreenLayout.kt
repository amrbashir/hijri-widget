package me.amrbashir.hijriwidget.preference_activity.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import me.amrbashir.hijriwidget.R
import me.amrbashir.hijriwidget.preference_activity.LocalSelectedWidget
import me.amrbashir.hijriwidget.preference_activity.LocalShowMainNavigation
import me.amrbashir.hijriwidget.preference_activity.LocalShowWidgetPreview

@Composable
fun PreferenceScreenLayout(
	modifier: Modifier = Modifier,
	content: @Composable () -> Unit,
) {
	if (LocalShowMainNavigation.current) SaveWidgetAction()

	ScreenLayout(
		modifier = modifier,
		verticalArrangement = Arrangement.spacedBy(16.dp),
	) {
		if (LocalShowWidgetPreview.current) {
			SharedWidgetPreview()
		}
		content()
	}
}

@Composable
private fun SaveWidgetAction() {
	if (LocalSelectedWidget.current.prefsManager.hasUnsavedChanges) {
		provideMainNavigationAction(
			icon = Icons.Outlined.Check,
			label = R.string.save,
			onClick = rememberSaveAction {},
		)
	}
}
