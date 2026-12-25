package me.amrbashir.hijriwidget.preference_activity.screens.preferences

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FormatAlignCenter
import androidx.compose.material.icons.outlined.FormatAlignLeft
import androidx.compose.material.icons.outlined.FormatAlignRight
import androidx.compose.material.icons.outlined.VerticalAlignBottom
import androidx.compose.material.icons.outlined.VerticalAlignCenter
import androidx.compose.material.icons.outlined.VerticalAlignTop
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonGroup
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ToggleButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import me.amrbashir.hijriwidget.HorizontalAlignment
import me.amrbashir.hijriwidget.PreferencesManager
import me.amrbashir.hijriwidget.R
import me.amrbashir.hijriwidget.VerticalAlignment
import me.amrbashir.hijriwidget.preference_activity.LocalAppBarTitleSlot
import me.amrbashir.hijriwidget.preference_activity.LocalSelectedWidget
import me.amrbashir.hijriwidget.preference_activity.animatedContentComposable
import me.amrbashir.hijriwidget.preference_activity.composables.PreferenceScreenLayout
import me.amrbashir.hijriwidget.preference_activity.composables.ScrollableScreenColumn
import me.amrbashir.hijriwidget.preference_activity.composables.ui.SegmentedListGroup
import me.amrbashir.hijriwidget.preference_activity.composables.ui.SegmentedRow

private const val LAYOUT_DESTINATION = "/preferences/layout"

fun NavGraphBuilder.layoutDestination() {
	animatedContentComposable(route = LAYOUT_DESTINATION) { LayoutScreen() }
}

fun NavController.navigateToLayout() {
	navigate(route = LAYOUT_DESTINATION)
}

@Composable
private fun LayoutScreen() {
	LocalAppBarTitleSlot.current.provide(stringResource(R.string.preferences_layout_title))

	val prefsManager = LocalSelectedWidget.current.prefsManager

	PreferenceScreenLayout {
		ScrollableScreenColumn(
			modifier = Modifier.fillMaxSize().imePadding(),
			verticalArrangement = Arrangement.spacedBy(16.dp),
		) {
			AlignmentPicker(prefsManager = prefsManager)

			SegmentedListGroup(label = stringResource(R.string.layout_padding)) {
				PaddingPicker(prefsManager = prefsManager)
			}
		}
	}
}

// Widget alignment uses physical left and right in every layout direction.
@Suppress("DEPRECATION")
@Composable
private fun AlignmentPicker(prefsManager: PreferencesManager) {
	SegmentedListGroup(label = stringResource(R.string.layout_alignment)) {
		SegmentedRow(
			index = 0,
			count = 2,
			label = stringResource(R.string.layout_horizontal),
		) {
			AlignmentOptions(
				options =
					listOf(
						R.string.layout_left to Icons.Outlined.FormatAlignLeft,
						R.string.layout_center to Icons.Outlined.FormatAlignCenter,
						R.string.layout_right to Icons.Outlined.FormatAlignRight,
					),
				selectedIndex = prefsManager.horizontalAlignment.value.ordinal,
				onSelected = {
					prefsManager.horizontalAlignment.value = HorizontalAlignment.entries[it]
				},
			)
		}
		SegmentedRow(
			index = 1,
			count = 2,
			label = stringResource(R.string.layout_vertical),
		) {
			AlignmentOptions(
				options =
					listOf(
						R.string.layout_top to Icons.Outlined.VerticalAlignTop,
						R.string.layout_center to Icons.Outlined.VerticalAlignCenter,
						R.string.layout_bottom to Icons.Outlined.VerticalAlignBottom,
					),
				selectedIndex = prefsManager.verticalAlignment.value.ordinal,
				onSelected = { prefsManager.verticalAlignment.value = VerticalAlignment.entries[it] },
			)
		}
	}
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun AlignmentOptions(
	options: List<Pair<Int, ImageVector>>,
	selectedIndex: Int,
	onSelected: (Int) -> Unit,
) {
	ButtonGroup(
		overflowIndicator = { ButtonGroupDefaults.OverflowIndicator(it) },
		modifier = Modifier.fillMaxWidth().selectableGroup(),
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
						Icon(icon, contentDescription = stringResource(label))
					}
				},
				menuContent = { menu ->
					DropdownMenuItem(
						text = { Text(stringResource(label)) },
						leadingIcon = { Icon(icon, contentDescription = null) },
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

@Composable
private fun PaddingPicker(prefsManager: PreferencesManager) {
	val focusManager = LocalFocusManager.current
	var top by remember(prefsManager) { mutableStateOf(prefsManager.paddingTop.value.toString()) }
	var left by remember(prefsManager) { mutableStateOf(prefsManager.paddingLeft.value.toString()) }
	var right by remember(prefsManager) { mutableStateOf(prefsManager.paddingRight.value.toString()) }
	var bottom by remember(
		prefsManager,
	) { mutableStateOf(prefsManager.paddingBottom.value.toString()) }

	Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceBright)) {
		Column(
			modifier = Modifier.fillMaxWidth().padding(16.dp),
			verticalArrangement = Arrangement.spacedBy(10.dp),
		) {
			Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
				Spacer(modifier = Modifier.weight(1F))
				PaddingInput(
					label = stringResource(R.string.layout_top),
					value = top,
					onValueChange = {
						top = it
						it.toIntOrNull()?.let { value -> prefsManager.paddingTop.value = value }
					},
					modifier = Modifier.weight(1F),
				)
				Spacer(modifier = Modifier.weight(1F))
			}

			Row(
				horizontalArrangement = Arrangement.Absolute.spacedBy(10.dp),
			) {
				PaddingInput(
					label = stringResource(R.string.layout_left),
					value = left,
					onValueChange = {
						left = it
						it.toIntOrNull()?.let { value -> prefsManager.paddingLeft.value = value }
					},
					modifier = Modifier.weight(1F),
				)
				Spacer(modifier = Modifier.weight(1F))
				PaddingInput(
					label = stringResource(R.string.layout_right),
					value = right,
					onValueChange = {
						right = it
						it.toIntOrNull()?.let { value -> prefsManager.paddingRight.value = value }
					},
					modifier = Modifier.weight(1F),
				)
			}

			Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
				Spacer(modifier = Modifier.weight(1F))
				PaddingInput(
					label = stringResource(R.string.layout_bottom),
					value = bottom,
					onValueChange = {
						bottom = it
						it.toIntOrNull()?.let { value -> prefsManager.paddingBottom.value = value }
					},
					modifier = Modifier.weight(1F),
				)
				Spacer(modifier = Modifier.weight(1F))
			}

			PaddingPickerFooter(
				onReset = {
					focusManager.clearFocus()
					prefsManager.paddingLeft.reset()
					prefsManager.paddingTop.reset()
					prefsManager.paddingRight.reset()
					prefsManager.paddingBottom.reset()
					top = prefsManager.paddingTop.value.toString()
					left = prefsManager.paddingLeft.value.toString()
					right = prefsManager.paddingRight.value.toString()
					bottom = prefsManager.paddingBottom.value.toString()
				},
			)
		}
	}
}

@Composable
private fun PaddingPickerFooter(onReset: () -> Unit) {
	Column(
		modifier = Modifier.fillMaxWidth(),
		verticalArrangement = Arrangement.spacedBy(10.dp),
	) {
		Text(
			stringResource(R.string.layout_padding_hint),
			style = MaterialTheme.typography.bodySmall,
			color = MaterialTheme.colorScheme.onSurfaceVariant,
		)
		TextButton(
			onClick = onReset,
			shapes = ButtonDefaults.shapes(),
			modifier = Modifier.align(Alignment.End),
		) {
			Text(stringResource(R.string.reset_to_default))
		}
	}
}

@Composable
private fun PaddingInput(
	label: String,
	value: String,
	onValueChange: (String) -> Unit,
	modifier: Modifier = Modifier,
) {
	val invalid = value.isNotEmpty() && value.toIntOrNull() == null
	val focusManager = LocalFocusManager.current

	OutlinedTextField(
		value = value,
		shape = OutlinedTextFieldDefaults.roundedShape,
		onValueChange = {
			if (it.all(Char::isDigit)) onValueChange(it)
		},
		label = { Text(label) },
		singleLine = true,
		isError = invalid,
		supportingText =
			if (invalid) {
				{ Text(stringResource(R.string.layout_padding_invalid)) }
			} else {
				null
			},
		textStyle = MaterialTheme.typography.titleLarge.copy(textAlign = TextAlign.Center),
		keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
		keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
		modifier = modifier,
	)
}
