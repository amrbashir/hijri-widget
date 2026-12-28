package me.amrbashir.hijriwidget.preference_activity.composables.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.unit.dp

private val segmentSpacing = 2.dp

@Composable
fun SegmentedListGroup(
	modifier: Modifier = Modifier,
	label: String? = null,
	headerAction: (@Composable () -> Unit)? = null,
	content: @Composable ColumnScope.() -> Unit,
) {
	Column(
		modifier = modifier,
		verticalArrangement = Arrangement.spacedBy(segmentSpacing),
	) {
		if (label != null) {
			ListSectionHeader(
				label = label,
				action = headerAction,
			)
		}
		content()
	}
}

/** The label above segmented rows. Lazy lists show it as their own item, spaced like [SegmentedListGroup]. */
@Composable
fun ListSectionHeader(
	label: String,
	modifier: Modifier = Modifier,
	action: (@Composable () -> Unit)? = null,
) {
	Row(
		modifier =
			modifier
				.fillMaxWidth()
				.padding(start = 16.dp, end = 16.dp, bottom = 16.dp - segmentSpacing),
		verticalAlignment = Alignment.CenterVertically,
	) {
		Text(
			label,
			style = MaterialTheme.typography.labelLarge,
			color = MaterialTheme.colorScheme.primary,
			modifier = Modifier.weight(1F).semantics { heading() },
		)
		action?.invoke()
	}
}

@Composable
fun SegmentedRow(
	label: String,
	modifier: Modifier = Modifier,
	index: Int = 0,
	count: Int = 1,
	onClick: (() -> Unit)? = null,
	selected: Boolean? = null,
	description: String? = null,
	icon: ImageVector? = null,
	trailingContent: (@Composable () -> Unit)? = null,
	supportingContent: (@Composable () -> Unit)? = null,
) {
	SegmentedRow(
		index = index,
		count = count,
		modifier = modifier,
		onClick = onClick,
		selected = selected,
		leadingContent = icon?.let { { Icon(it, contentDescription = null) } },
		trailingContent = trailingContent,
		supportingContent = supportingContent ?: description?.let { { Text(it) } },
	) {
		Text(label)
	}
}

@Composable
fun SegmentedRow(
	label: String,
	index: Int = 0,
	count: Int = 1,
	enabled: Boolean = true,
	description: String? = null,
	icon: ImageVector? = null,
	leadingContent: (@Composable () -> Unit)? = null,
	body: @Composable () -> Unit,
) {
	val colors = ListItemDefaults.segmentedColors()
	val leadingColor = if (enabled) colors.leadingContentColor else colors.disabledLeadingContentColor
	SegmentedRow(index = index, count = count, enabled = enabled) {
		Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
			Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
				CompositionLocalProvider(LocalContentColor provides leadingColor) {
					if (leadingContent != null) {
						leadingContent()
					} else {
						icon?.let { Icon(it, contentDescription = null) }
					}
				}
				Column {
					Text(label)
					if (description != null) {
						Text(
							description,
							color =
								if (enabled) colors.supportingContentColor else colors.disabledSupportingContentColor,
							style = MaterialTheme.typography.bodyMedium,
						)
					}
				}
			}
			body()
		}
	}
}

@Composable
fun SegmentedRow(
	modifier: Modifier = Modifier,
	index: Int = 0,
	count: Int = 1,
	onClick: (() -> Unit)? = null,
	selected: Boolean? = null,
	enabled: Boolean = true,
	leadingContent: (@Composable () -> Unit)? = null,
	trailingContent: (@Composable () -> Unit)? = null,
	supportingContent: (@Composable () -> Unit)? = null,
	verticalAlignment: Alignment.Vertical = ListItemDefaults.verticalAlignment(),
	content: @Composable () -> Unit,
) {
	val shapes = ListItemDefaults.segmentedShapes(index = index, count = count)
	val rowModifier = modifier.fillMaxWidth()
	val haptics = LocalHapticFeedback.current

	when {
		onClick == null ->
			SegmentedListItem(
				shapes = shapes,
				modifier = rowModifier,
				enabled = enabled,
				leadingContent = leadingContent,
				trailingContent = trailingContent,
				supportingContent = supportingContent,
				verticalAlignment = verticalAlignment,
				content = content,
			)

		selected != null ->
			SegmentedListItem(
				selected = selected,
				onClick = {
					if (!selected) haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
					onClick()
				},
				shapes = shapes,
				modifier = rowModifier,
				enabled = enabled,
				leadingContent = leadingContent,
				trailingContent = trailingContent,
				supportingContent = supportingContent,
				verticalAlignment = verticalAlignment,
				content = content,
			)

		else ->
			SegmentedListItem(
				onClick = onClick,
				shapes = shapes,
				modifier = rowModifier,
				enabled = enabled,
				leadingContent = leadingContent,
				trailingContent = trailingContent,
				supportingContent = supportingContent,
				verticalAlignment = verticalAlignment,
				content = content,
			)
	}
}

@Composable
fun SegmentedRow(
	label: String,
	checked: Boolean,
	onClick: () -> Unit,
	index: Int = 0,
	count: Int = 1,
	icon: ImageVector? = null,
	supportingContent: (@Composable () -> Unit)? = null,
	highlightChecked: Boolean = true,
) {
	val switchSemantics =
		Modifier.semantics {
			role = Role.Switch
			toggleableState = ToggleableState(checked)
		}
	val haptics = LocalHapticFeedback.current
	val toggle = {
		val feedback = if (!checked) HapticFeedbackType.ToggleOn else HapticFeedbackType.ToggleOff
		haptics.performHapticFeedback(feedback)

		onClick()
	}

	val switchContent: @Composable () -> Unit = {
		CheckSwitch(checked = checked, onCheckedChange = null)
	}

	if (highlightChecked) {
		SegmentedListItem(
			checked = checked,
			onCheckedChange = { toggle() },
			shapes = ListItemDefaults.segmentedShapes(index = index, count = count),
			modifier = switchSemantics.fillMaxWidth(),
			leadingContent = icon?.let { { Icon(it, contentDescription = null) } },
			trailingContent = switchContent,
			supportingContent = supportingContent,
		) {
			Text(label)
		}
	} else {
		SegmentedRow(
			label = label,
			index = index,
			count = count,
			modifier = switchSemantics,
			onClick = toggle,
			icon = icon,
			trailingContent = switchContent,
			supportingContent = supportingContent,
		)
	}
}
