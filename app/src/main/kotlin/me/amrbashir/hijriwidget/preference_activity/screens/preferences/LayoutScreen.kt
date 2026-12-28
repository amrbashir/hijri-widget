package me.amrbashir.hijriwidget.preference_activity.screens.preferences

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FormatAlignCenter
import androidx.compose.material.icons.outlined.FormatAlignLeft
import androidx.compose.material.icons.outlined.FormatAlignRight
import androidx.compose.material.icons.outlined.VerticalAlignBottom
import androidx.compose.material.icons.outlined.VerticalAlignCenter
import androidx.compose.material.icons.outlined.VerticalAlignTop
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import kotlinx.serialization.Serializable
import me.amrbashir.hijriwidget.HorizontalAlignment
import me.amrbashir.hijriwidget.PreferencesManager
import me.amrbashir.hijriwidget.R
import me.amrbashir.hijriwidget.VerticalAlignment
import me.amrbashir.hijriwidget.preference_activity.LocalAppBarTitleSlot
import me.amrbashir.hijriwidget.preference_activity.LocalSelectedWidget
import me.amrbashir.hijriwidget.preference_activity.animatedContentComposable
import me.amrbashir.hijriwidget.preference_activity.composables.PreferenceScreenLayout
import me.amrbashir.hijriwidget.preference_activity.composables.ScrollableScreenColumn
import me.amrbashir.hijriwidget.preference_activity.composables.ui.ConnectedButtonGroup
import me.amrbashir.hijriwidget.preference_activity.composables.ui.ConnectedButtonOption
import me.amrbashir.hijriwidget.preference_activity.composables.ui.OnTextChange
import me.amrbashir.hijriwidget.preference_activity.composables.ui.SegmentedListGroup
import me.amrbashir.hijriwidget.preference_activity.composables.ui.SegmentedRow

@Serializable
private data object LayoutRoute

fun NavGraphBuilder.layoutDestination() {
	animatedContentComposable<LayoutRoute> { LayoutScreen() }
}

fun NavController.navigateToLayout() {
	navigate(route = LayoutRoute)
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
			ConnectedButtonGroup(
				options =
					listOf(
						ConnectedButtonOption(R.string.layout_left, Icons.Outlined.FormatAlignLeft),
						ConnectedButtonOption(R.string.layout_center, Icons.Outlined.FormatAlignCenter),
						ConnectedButtonOption(R.string.layout_right, Icons.Outlined.FormatAlignRight),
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
			ConnectedButtonGroup(
				options =
					listOf(
						ConnectedButtonOption(R.string.layout_top, Icons.Outlined.VerticalAlignTop),
						ConnectedButtonOption(R.string.layout_center, Icons.Outlined.VerticalAlignCenter),
						ConnectedButtonOption(R.string.layout_bottom, Icons.Outlined.VerticalAlignBottom),
					),
				selectedIndex = prefsManager.verticalAlignment.value.ordinal,
				onSelected = { prefsManager.verticalAlignment.value = VerticalAlignment.entries[it] },
			)
		}
	}
}

@Composable
private fun PaddingPicker(prefsManager: PreferencesManager) {
	val focusManager = LocalFocusManager.current
	val top = remember(prefsManager) { TextFieldState(prefsManager.paddingTop.value.toString()) }
	val left = remember(prefsManager) { TextFieldState(prefsManager.paddingLeft.value.toString()) }
	val right = remember(prefsManager) { TextFieldState(prefsManager.paddingRight.value.toString()) }
	val bottom = remember(prefsManager) { TextFieldState(prefsManager.paddingBottom.value.toString()) }

	Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceBright)) {
		Column(
			modifier = Modifier.fillMaxWidth().padding(16.dp),
			verticalArrangement = Arrangement.spacedBy(10.dp),
		) {
			Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
				Spacer(modifier = Modifier.weight(1F))
				PaddingInput(
					label = stringResource(R.string.layout_top),
					state = top,
					onValueChange = { prefsManager.paddingTop.value = it },
					modifier = Modifier.weight(1F),
				)
				Spacer(modifier = Modifier.weight(1F))
			}

			Row(
				horizontalArrangement = Arrangement.Absolute.spacedBy(10.dp),
			) {
				PaddingInput(
					label = stringResource(R.string.layout_left),
					state = left,
					onValueChange = { prefsManager.paddingLeft.value = it },
					modifier = Modifier.weight(1F),
				)
				Spacer(modifier = Modifier.weight(1F))
				PaddingInput(
					label = stringResource(R.string.layout_right),
					state = right,
					onValueChange = { prefsManager.paddingRight.value = it },
					modifier = Modifier.weight(1F),
				)
			}

			Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
				Spacer(modifier = Modifier.weight(1F))
				PaddingInput(
					label = stringResource(R.string.layout_bottom),
					state = bottom,
					onValueChange = { prefsManager.paddingBottom.value = it },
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
					top.setTextAndPlaceCursorAtEnd(prefsManager.paddingTop.value.toString())
					left.setTextAndPlaceCursorAtEnd(prefsManager.paddingLeft.value.toString())
					right.setTextAndPlaceCursorAtEnd(prefsManager.paddingRight.value.toString())
					bottom.setTextAndPlaceCursorAtEnd(prefsManager.paddingBottom.value.toString())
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
	state: TextFieldState,
	onValueChange: (Int) -> Unit,
	modifier: Modifier = Modifier,
) {
	val value = state.text.toString()
	val invalid = value.isNotEmpty() && value.toIntOrNull() == null
	val focusManager = LocalFocusManager.current

	state.OnTextChange { text -> text.toIntOrNull()?.let(onValueChange) }

	OutlinedTextField(
		state = state,
		shape = OutlinedTextFieldDefaults.roundedShape,
		inputTransformation = {
			if (!asCharSequence().all(Char::isDigit)) revertAllChanges()
		},
		label = { Text(label) },
		lineLimits = TextFieldLineLimits.SingleLine,
		isError = invalid,
		supportingText =
			if (invalid) {
				{ Text(stringResource(R.string.layout_padding_invalid)) }
			} else {
				null
			},
		textStyle = MaterialTheme.typography.titleLarge.copy(textAlign = TextAlign.Center),
		keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
		onKeyboardAction = { focusManager.clearFocus() },
		modifier = modifier,
	)
}
