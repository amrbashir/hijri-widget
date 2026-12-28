package me.amrbashir.hijriwidget.preference_activity.composables

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Colorize
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.inset
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import me.amrbashir.hijriwidget.ColorMode
import me.amrbashir.hijriwidget.preference_activity.composables.ui.animatedMorphShape
import kotlin.math.ceil
import kotlin.math.floor

@Composable
fun SwatchRow(
	modes: List<ColorMode>,
	selectedMode: ColorMode,
	previewColor: @Composable (ColorMode) -> Color,
	onModeSelected: (ColorMode) -> Unit,
	enabled: Boolean = true,
) {
	BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
		val count = modes.size
		val capacity = floor((maxWidth.value + 8F) / 58F).toInt().coerceAtLeast(1)
		val rowCount = ceil(count.toFloat() / capacity).toInt().coerceAtLeast(1)
		val itemsPerRow = ceil(count.toFloat() / rowCount).toInt().coerceAtLeast(1)

		FlowRow(
			maxItemsInEachRow = itemsPerRow,
			modifier = Modifier.fillMaxWidth().selectableGroup(),
			horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
			verticalArrangement = Arrangement.spacedBy(8.dp),
		) {
			modes.forEach { mode ->
				Swatch(
					mode = mode,
					color = previewColor(mode),
					description = stringResource(mode.label),
					selectedOption = mode == selectedMode,
					enabled = enabled,
					onClick = { onModeSelected(mode) },
				)
			}
		}
	}
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun Swatch(
	mode: ColorMode,
	color: Color,
	description: String,
	selectedOption: Boolean,
	enabled: Boolean,
	onClick: () -> Unit,
) {
	val icon =
		when (mode) {
			ColorMode.DeviceTheme -> DeviceThemeColorIcon
			ColorMode.Custom -> Icons.Outlined.Colorize
			else -> null
		}

	val colors = MaterialTheme.colorScheme

	// Custom colors show exactly as they are, see-through parts included, so their icon is
	// picked against how the color looks over the row behind it
	val rowColor = ListItemDefaults.segmentedColors().containerColor
	val visibleColor = color.compositeOver(rowColor)

	val contentColors = listOf(colors.onSurface, colors.inverseOnSurface)
	val tint =
		when {
			mode == ColorMode.DeviceTheme -> Color.Unspecified
			mode != ColorMode.Custom -> LocalContentColor.current
			else -> contentColors.maxBy { contrastRatio(it, visibleColor) }
		}
	val ringColor by animateColorAsState(
		if (selectedOption) colors.primary else colors.outlineVariant,
		MaterialTheme.motionScheme.defaultEffectsSpec(),
	)
	// The selected swatch puffs into a scalloped cookie, the others relax back into circles.
	// The ring and the swatch share the shape, so the ring puffs out around it too.
	val shape =
		animatedMorphShape(
			start = MaterialShapes.Circle,
			end = MaterialShapes.Cookie9Sided,
			toEnd = selectedOption,
		)

	TooltipBox(
		positionProvider = TooltipDefaults.rememberTooltipPositionProvider(TooltipAnchorPosition.Above),
		tooltip = { PlainTooltip { Text(description) } },
		state = rememberTooltipState(),
		enableUserInput = enabled,
	) {
		Box(
			modifier =
				Modifier
					.size(50.dp)
					.detachedRing(color = ringColor, shape = shape)
					.padding(5.dp),
		) {
			Surface(
				selected = selectedOption,
				onClick = onClick,
				enabled = enabled,
				modifier =
					Modifier.size(40.dp).semantics {
						contentDescription = description
						role = Role.RadioButton
					},
				shape = shape,
				color = color,
			) {
				if (mode == ColorMode.Transparent) {
					NoColorMark(shape = shape, color = tint)
				} else if (icon != null) {
					Icon(
						imageVector = icon,
						contentDescription = null,
						modifier = if (mode == ColorMode.Custom) Modifier.padding(10.dp) else Modifier,
						tint = tint,
					)
				}
			}

			if (mode.isDynamic) {
				DynamicColorBadge(modifier = Modifier.align(Alignment.BottomEnd).offset(x = 4.dp, y = 4.dp))
			}
		}
	}
}

/** A crossed-out outline in the swatch's own shape, so it wrinkles into a cookie like the others */
@Composable
private fun NoColorMark(
	shape: Shape,
	color: Color,
) {
	Box(
		modifier =
			Modifier.fillMaxSize().drawBehind {
				val stroke = 3.dp.toPx()
				// Its outer edge sits where the other swatches' fill ends, so the gap to the ring matches
				inset(stroke / 2) {
					drawOutline(
						outline = shape.createOutline(size, layoutDirection, this),
						color = color,
						style = Stroke(stroke),
					)
					// The slash reaches the outline at its diagonals, as in the "block" icon
					val reach = size.minDimension / 2 * 0.7071F
					drawLine(
						color = color,
						start = center + Offset(-reach, reach),
						end = center + Offset(reach, -reach),
						strokeWidth = stroke,
					)
				}
			},
	)
}

@Composable
private fun DynamicColorBadge(modifier: Modifier = Modifier) {
	Surface(
		modifier = modifier.size(20.dp),
		shape = CircleShape,
		color = MaterialTheme.colorScheme.secondaryContainer,
		border = BorderStroke(2.dp, MaterialTheme.colorScheme.surfaceBright),
	) {
		Icon(
			imageVector = Icons.Outlined.AutoAwesome,
			contentDescription = null,
			modifier = Modifier.padding(4.dp),
		)
	}
}

private val DeviceThemeColorIcon =
	ImageVector
		.Builder(
			name = "SystemColor",
			defaultWidth = 40.dp,
			defaultHeight = 40.dp,
			viewportWidth = 40F,
			viewportHeight = 40F,
		).apply {
			// Halves of the whole tile rather than of a circle, so the swatch's shape clips them
			path(fill = SolidColor(Color(0xFF151515))) {
				moveTo(0F, 0F)
				lineTo(20F, 0F)
				lineTo(20F, 40F)
				lineTo(0F, 40F)
				close()
			}
			path(fill = SolidColor(Color.White)) {
				moveTo(20F, 0F)
				lineTo(40F, 0F)
				lineTo(40F, 40F)
				lineTo(20F, 40F)
				close()
			}
		}.build()

/** A ring with a gap around the swatch, in the swatch's own shape, drawn without clipping the swatch's badge */
private fun Modifier.detachedRing(
	color: Color,
	shape: Shape,
): Modifier =
	drawBehind {
		val stroke = 3.dp.toPx()
		inset(stroke / 2) {
			drawOutline(
				outline = shape.createOutline(size, layoutDirection, this),
				color = color,
				style = Stroke(stroke),
			)
		}
	}

/** The WCAG contrast ratio of two opaque colors, from 1 (none) to 21 (black on white) */
private fun contrastRatio(
	a: Color,
	b: Color,
): Float {
	val lighter = maxOf(a.luminance(), b.luminance())
	val darker = minOf(a.luminance(), b.luminance())
	return (lighter + 0.05F) / (darker + 0.05F)
}
