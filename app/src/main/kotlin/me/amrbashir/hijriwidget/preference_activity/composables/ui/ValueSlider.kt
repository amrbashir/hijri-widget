package me.amrbashir.hijriwidget.preference_activity.composables.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.SettingsBackupRestore
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import me.amrbashir.hijriwidget.R
import kotlin.math.roundToInt

@Composable
fun ValueSlider(
	value: Float,
	onValueChange: (Float) -> Unit,
	default: Float,
	valueRange: ClosedFloatingPointRange<Float>,
	steps: Int,
	valueLabel: String = value.roundToInt().toString(),
) {
	val haptics = LocalHapticFeedback.current
	// Android uses the softer tick when a slider has many values close together
	val stepTick =
		if (steps > 10) HapticFeedbackType.SegmentFrequentTick else HapticFeedbackType.SegmentTick

	// Which way the value label rolls: up when the value grows, down when it shrinks
	var slideUp by remember { mutableStateOf(true) }

	fun changeValue(newValue: Float) {
		slideUp = newValue >= value
		onValueChange(newValue)
	}

	val motionScheme = MaterialTheme.motionScheme
	val sliderState = remember(steps, valueRange) { SliderState(value, steps, valueRange) }
	sliderState.value = value

	Row(
		verticalAlignment = Alignment.CenterVertically,
	) {
		Slider(
			modifier = Modifier.weight(1F),
			state = sliderState,
			onValueChange = {
				// Tick on every step the thumb lands on, like a physical detent
				if (it.roundToInt() != value.roundToInt()) haptics.performHapticFeedback(stepTick)

				changeValue(it)
			},
		)

		Spacer(modifier = Modifier.width(8.dp))

		// Rolls up when the value grows and down when it shrinks, like an odometer
		AnimatedText(
			text = valueLabel,
			style = MaterialTheme.typography.titleMedium,
			textAlign = TextAlign.Center,
			modifier = Modifier.widthIn(min = 28.dp),
			slideUp = slideUp,
		)

		val isDefault = value == default
		// Grows and shrinks its width with the scale, so the slider smoothly gives up or takes back
		// the space instead of jumping once the button is gone
		AnimatedVisibility(
			visible = !isDefault,
			enter =
				expandHorizontally(motionScheme.fastSpatialSpec(), expandFrom = Alignment.Start) +
					scaleIn(motionScheme.fastSpatialSpec()) +
					fadeIn(motionScheme.fastEffectsSpec()),
			exit =
				shrinkHorizontally(motionScheme.fastSpatialSpec(), shrinkTowards = Alignment.Start) +
					scaleOut(motionScheme.fastSpatialSpec()) +
					fadeOut(motionScheme.fastEffectsSpec()),
		) {
			FilledTonalIconButton(
				onClick = { changeValue(default) },
				shapes = IconButtonDefaults.shapes(),
				modifier = Modifier.padding(start = 8.dp),
			) {
				Icon(
					imageVector = Icons.Outlined.SettingsBackupRestore,
					contentDescription = stringResource(R.string.reset_to_default),
				)
			}
		}
	}
}
