package me.amrbashir.hijriwidget.preference_activity.composables.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/** A [Switch] that shows a check icon in its thumb while it is on. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun CheckSwitch(
	checked: Boolean,
	onCheckedChange: ((Boolean) -> Unit)?,
	modifier: Modifier = Modifier,
	enabled: Boolean = true,
) {
	Switch(
		checked = checked,
		onCheckedChange = onCheckedChange,
		modifier = modifier,
		enabled = enabled,
		thumbContent = {
			AnimatedVisibility(
				visible = checked,
				enter = scaleIn(MaterialTheme.motionScheme.fastSpatialSpec()),
				exit = scaleOut(MaterialTheme.motionScheme.fastSpatialSpec()),
			) {
				Icon(
					Icons.Filled.Check,
					contentDescription = null,
					modifier = Modifier.size(SwitchDefaults.IconSize),
				)
			}
		},
	)
}
