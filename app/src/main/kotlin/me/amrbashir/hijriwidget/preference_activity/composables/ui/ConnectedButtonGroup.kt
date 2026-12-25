package me.amrbashir.hijriwidget.preference_activity.composables.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.ButtonGroup
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign

data class ConnectedButtonOption(
	@param:StringRes val label: Int,
	val icon: ImageVector? = null,
)

/** Single-choice group. An option with an icon shows only the icon and uses its label for screen readers. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ConnectedButtonGroup(
	options: List<ConnectedButtonOption>,
	selectedIndex: Int,
	onSelected: (Int) -> Unit,
	modifier: Modifier = Modifier,
) {
	ButtonGroup(
		overflowIndicator = { ButtonGroupDefaults.OverflowIndicator(it) },
		modifier = modifier.fillMaxWidth().selectableGroup(),
		horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
	) {
		options.forEachIndexed { index, (label, icon) ->
			customItem(
				buttonGroupContent = {
					ToggleButton(
						checked = index == selectedIndex,
						onCheckedChange = { onSelected(index) },
						modifier = Modifier.weight(1F).semantics { role = Role.RadioButton },
						shapes =
							when (index) {
								0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
								options.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
								else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
							},
					) {
						if (icon != null) {
							Icon(icon, contentDescription = stringResource(label))
						} else {
							Text(stringResource(label), textAlign = TextAlign.Center)
						}
					}
				},
				menuContent = { menu ->
					DropdownMenuItem(
						text = { Text(stringResource(label)) },
						leadingIcon = icon?.let { { Icon(it, contentDescription = null) } },
						onClick = {
							menu.dismiss()
							onSelected(index)
						},
					)
				},
			)
		}
	}
}
