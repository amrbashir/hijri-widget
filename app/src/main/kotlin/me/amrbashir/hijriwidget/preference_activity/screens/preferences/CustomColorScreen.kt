package me.amrbashir.hijriwidget.preference_activity.screens.preferences

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import kotlinx.serialization.Serializable
import me.amrbashir.hijriwidget.R
import me.amrbashir.hijriwidget.preference_activity.LocalAppBarTitleSlot
import me.amrbashir.hijriwidget.preference_activity.LocalSelectedWidget
import me.amrbashir.hijriwidget.preference_activity.animatedContentComposable
import me.amrbashir.hijriwidget.preference_activity.composables.PreferenceScreenLayout
import me.amrbashir.hijriwidget.preference_activity.composables.ScrollableScreenColumn
import me.amrbashir.hijriwidget.preference_activity.composables.ui.ColorPicker
import me.amrbashir.hijriwidget.preference_activity.composables.ui.ListSectionHeader

@Serializable
private data object CustomTextColorRoute

@Serializable
private data object CustomBackgroundColorRoute

fun NavGraphBuilder.customColorDestination() {
	animatedContentComposable<CustomTextColorRoute> {
		val prefsManager = LocalSelectedWidget.current.prefsManager
		CustomColorScreen(
			label = stringResource(R.string.text_color),
			color = prefsManager.textCustomColor.value,
			onColorChanged = { prefsManager.textCustomColor.value = it.toArgb() },
		)
	}
	animatedContentComposable<CustomBackgroundColorRoute> {
		val prefsManager = LocalSelectedWidget.current.prefsManager
		CustomColorScreen(
			label = stringResource(R.string.background_color),
			color = prefsManager.bgCustomColor.value,
			onColorChanged = { prefsManager.bgCustomColor.value = it.toArgb() },
		)
	}
}

fun NavController.navigateToCustomTextColor() {
	navigate(route = CustomTextColorRoute)
}

fun NavController.navigateToCustomBackgroundColor() {
	navigate(route = CustomBackgroundColorRoute)
}

@Composable
private fun CustomColorScreen(
	label: String,
	color: Int,
	onColorChanged: (Color) -> Unit,
) {
	LocalAppBarTitleSlot.current.provide(label)

	PreferenceScreenLayout {
		ScrollableScreenColumn(modifier = Modifier.fillMaxSize().imePadding()) {
			ListSectionHeader(label = stringResource(R.string.custom_color))
			Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
				ColorPicker(
					initialColor = color,
					onColorChanged = onColorChanged,
				)
			}
		}
	}
}
