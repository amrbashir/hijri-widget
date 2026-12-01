package me.amrbashir.hijriwidget.preference_activity.composables.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import me.amrbashir.hijriwidget.addIfNotNull

@Composable
fun Item(
	label: String,
	modifier: Modifier = Modifier,
	icon: ImageVector,
	iconModifier: Modifier = Modifier,
	verticalAlignment: Alignment.Vertical = Alignment.Top,
	labelFontFamily: FontFamily? = null,
	enabled: Boolean = true,
	description: String? = null,
	onClick: (() -> Unit)? = null,
	endContent: (@Composable () -> Unit)? = null,
	content: (@Composable () -> Unit)? = null,
) {
	Item(
		icon = {
			Icon(
				imageVector = icon,
				contentDescription = null,
				modifier = iconModifier.size(24.dp),
				tint = MaterialTheme.colorScheme.primary,
			)
		},
		verticalAlignment = verticalAlignment,
		labelFontFamily = labelFontFamily,
		label = label,
		modifier = modifier,
		enabled = enabled,
		description = description,
		onClick = onClick,
		endContent = endContent,
		content = content,
	)
}

@Composable
fun Item(
	label: String,
	modifier: Modifier = Modifier,
	icon: ImageVector,
	iconModifier: Modifier = Modifier,
	verticalAlignment: Alignment.Vertical = Alignment.Top,
	labelFontFamily: FontFamily? = null,
	enabled: Boolean = true,
	descriptionContent: @Composable () -> Unit,
	onClick: (() -> Unit)? = null,
	endContent: (@Composable () -> Unit)? = null,
	content: (@Composable () -> Unit)? = null,
) {
	Item(
		icon = {
			Icon(
				imageVector = icon,
				contentDescription = null,
				modifier = iconModifier.size(24.dp),
				tint = MaterialTheme.colorScheme.primary,
			)
		},
		verticalAlignment = verticalAlignment,
		labelFontFamily = labelFontFamily,
		label = label,
		modifier = modifier,
		enabled = enabled,
		descriptionContent = descriptionContent,
		onClick = onClick,
		endContent = endContent,
		content = content,
	)
}

@Composable
fun Item(
	label: String? = null,
	modifier: Modifier = Modifier,
	enabled: Boolean = true,
	icon: (@Composable () -> Unit)? = null,
	iconSize: Dp = 32.dp,
	verticalAlignment: Alignment.Vertical = Alignment.Top,
	labelFontFamily: FontFamily? = null,
	description: String? = null,
	onClick: (() -> Unit)? = null,
	endContent: (@Composable () -> Unit)? = null,
	content: (@Composable () -> Unit)? = null,
) {
	Item(
		label = label,
		modifier = modifier,
		enabled = enabled,
		icon = icon,
		iconSize = iconSize,
		verticalAlignment = verticalAlignment,
		labelFontFamily = labelFontFamily,
		descriptionContent = {
			description?.let {
				Text(
					text = it,
					color = MaterialTheme.colorScheme.onSurfaceVariant,
					style = MaterialTheme.typography.bodyMedium,
				)
			}
		},
		onClick = onClick,
		endContent = endContent,
		content = content,
	)
}

@Composable
fun Item(
	label: String? = null,
	modifier: Modifier = Modifier,
	enabled: Boolean = true,
	icon: (@Composable () -> Unit)? = null,
	iconSize: Dp = 32.dp,
	verticalAlignment: Alignment.Vertical = Alignment.Top,
	labelFontFamily: FontFamily? = null,
	descriptionContent: @Composable () -> Unit,
	onClick: (() -> Unit)? = null,
	endContent: (@Composable () -> Unit)? = null,
	content: (@Composable () -> Unit)? = null,
) {
	Column(
		verticalArrangement = Arrangement.spacedBy(8.dp),
		modifier =
			modifier
				.addIfNotNull(onClick) { clickable(enabled, onClick = it) }
				.clip(RoundedCornerShape(4.dp))
				.background(MaterialTheme.colorScheme.surfaceBright)
				.padding(16.dp)
				.then(if (enabled) Modifier else Modifier.alpha(DISABLED_ALPHA)),
	) {
		if (label != null) {
			Row(
				horizontalArrangement = Arrangement.spacedBy(16.dp),
				verticalAlignment = verticalAlignment,
			) {
				icon?.let {
					Box(
						contentAlignment = Alignment.Center,
						modifier = Modifier.size(iconSize),
					) {
						icon()
					}
				}

				Row(
					modifier = Modifier.fillMaxWidth(),
					verticalAlignment = Alignment.CenterVertically,
				) {
					Column(
						modifier = Modifier.weight(1F),
					) {
						Text(
							label,
							color = MaterialTheme.colorScheme.onBackground,
							style = MaterialTheme.typography.bodyLarge,
							fontFamily = labelFontFamily,
						)

						descriptionContent()
					}

					if (endContent != null) endContent()
				}
			}
		}

		if (content != null) content()
	}
}

private const val DISABLED_ALPHA = 0.38F
