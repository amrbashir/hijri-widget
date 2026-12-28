package me.amrbashir.hijriwidget.preference_activity.screens.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import kotlinx.serialization.Serializable
import me.amrbashir.hijriwidget.R
import me.amrbashir.hijriwidget.preference_activity.LocalAppBarTitleSlot
import me.amrbashir.hijriwidget.preference_activity.LocalNavController
import me.amrbashir.hijriwidget.preference_activity.composables.AppInfo
import me.amrbashir.hijriwidget.preference_activity.composables.Changelog
import me.amrbashir.hijriwidget.preference_activity.composables.Contributors
import me.amrbashir.hijriwidget.preference_activity.composables.ScreenLayout
import me.amrbashir.hijriwidget.preference_activity.composables.ScrollableScreenColumn
import me.amrbashir.hijriwidget.preference_activity.composables.ui.SegmentedRow

@Serializable
data object SettingsRoute

fun NavGraphBuilder.settingsDestination() {
	composable<SettingsRoute> { SettingsScreen() }
}

@Composable
private fun SettingsScreen() {
	LocalAppBarTitleSlot.current.provide(stringResource(R.string.settings_title))

	val navController = LocalNavController.current
	ScreenLayout {
		ScrollableScreenColumn(verticalArrangement = Arrangement.spacedBy(24.dp)) {
			SegmentedRow(
				onClick = { navController.navigate(LogsRoute) },
				leadingContent = { Icon(Icons.Outlined.Description, contentDescription = null) },
				supportingContent = { Text(stringResource(R.string.logs_description)) },
			) {
				Text(stringResource(R.string.logs))
			}

			AppInfo()
			Contributors()
			Changelog()
		}
	}
}
