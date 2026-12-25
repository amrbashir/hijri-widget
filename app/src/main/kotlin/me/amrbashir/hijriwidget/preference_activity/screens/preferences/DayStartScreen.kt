package me.amrbashir.hijriwidget.preference_activity.screens.preferences

import android.text.format.DateFormat
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimeInput
import androidx.compose.material3.TimeInputDefaults
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.TimePickerDialogDefaults
import androidx.compose.material3.TimePickerDisplayMode
import androidx.compose.material3.VibrantTimePickerDialog
import androidx.compose.material3.isInputValid
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.fromHtml
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import kotlinx.coroutines.flow.drop
import me.amrbashir.hijriwidget.DayStart
import me.amrbashir.hijriwidget.DayStartMode
import me.amrbashir.hijriwidget.PreferencesManager
import me.amrbashir.hijriwidget.R
import me.amrbashir.hijriwidget.SavedLocation
import me.amrbashir.hijriwidget.dayStart
import me.amrbashir.hijriwidget.formatTime
import me.amrbashir.hijriwidget.preference_activity.LocalAppBarTitleSlot
import me.amrbashir.hijriwidget.preference_activity.LocalNavController
import me.amrbashir.hijriwidget.preference_activity.LocalSelectedWidget
import me.amrbashir.hijriwidget.preference_activity.animatedContentComposable
import me.amrbashir.hijriwidget.preference_activity.composables.PreferenceScreenLayout
import me.amrbashir.hijriwidget.preference_activity.composables.ScrollableScreenColumn
import me.amrbashir.hijriwidget.preference_activity.composables.ui.AnimatedText
import me.amrbashir.hijriwidget.preference_activity.composables.ui.SegmentedListGroup
import me.amrbashir.hijriwidget.preference_activity.composables.ui.SegmentedRow
import java.time.ZonedDateTime

const val DAY_START_DESTINATION = "/preferences/day-start"

fun NavGraphBuilder.dayStartDestination() {
	animatedContentComposable(route = DAY_START_DESTINATION) { DayStartScreen() }
}

fun NavController.navigateToDayStart() {
	navigate(route = DAY_START_DESTINATION)
}

fun DayStart.todaysSunEventTime(): String? =
	sunTransitionOn(ZonedDateTime.now())
		?.toLocalTime()
		?.formatTime()

@Composable
fun DayStartScreen() {
	LocalAppBarTitleSlot.current.provide(stringResource(R.string.day_start_title))

	val navController = LocalNavController.current
	val prefsManager = LocalSelectedWidget.current.prefsManager
	val dayStart = prefsManager.dayStart()
	var pickingTime by rememberSaveable { mutableStateOf(false) }

	if (pickingTime) {
		CustomTimeDialog(onDismiss = { pickingTime = false })
	}

	PreferenceScreenLayout {
		ScrollableScreenColumn(
			verticalArrangement = Arrangement.spacedBy(16.dp),
			modifier =
				Modifier
					.fillMaxSize()
					.imePadding(),
		) {
			LocationItem(location = dayStart.location, onClick = { navController.navigateToLocation() })

			DayStartModes(
				prefsManager = prefsManager,
				dayStart = dayStart,
				onFixedClick = { pickingTime = true },
			)
		}
	}
}

@Composable
private fun LocationItem(
	location: SavedLocation?,
	onClick: () -> Unit,
) {
	val locationName = location?.displayName() ?: stringResource(R.string.location_not_set)

	SegmentedRow(
		label = stringResource(R.string.location_title),
		icon = Icons.Outlined.MyLocation,
		onClick = onClick,
		trailingContent = {
			Row(verticalAlignment = Alignment.CenterVertically) {
				Text(
					text = locationName,
					style = MaterialTheme.typography.bodyMedium,
					modifier = Modifier.widthIn(max = 160.dp),
					maxLines = 1,
					overflow = TextOverflow.Ellipsis,
				)
				Icon(
					Icons.AutoMirrored.Outlined.KeyboardArrowRight,
					contentDescription = null,
				)
			}
		},
	)
}

@Composable
private fun DayStartModes(
	prefsManager: PreferencesManager,
	dayStart: DayStart,
	onFixedClick: () -> Unit,
) {
	SegmentedListGroup(
		label = stringResource(R.string.day_start_title),
		modifier = Modifier.selectableGroup(),
	) {
		val sunModes = listOf(DayStartMode.Maghrib, DayStartMode.Fajr)
		val count = sunModes.size + 2

		MidnightItem(
			index = 0,
			count = count,
			dayStart = dayStart,
			onClick = {
				prefsManager.dayStartFixedMinutes.value = 0
				prefsManager.dayStartMode.value = DayStartMode.Fixed
			},
		)
		sunModes.forEachIndexed { index, mode ->
			SunModeItem(
				mode = mode,
				index = index + 1,
				count = count,
				dayStart = dayStart,
				onClick = { prefsManager.dayStartMode.value = mode },
			)
		}

		FixedTimeItem(dayStart = dayStart, index = count - 1, count = count, onClick = onFixedClick)
	}
}

@Composable
private fun MidnightItem(
	index: Int,
	count: Int,
	dayStart: DayStart,
	onClick: () -> Unit,
) {
	val selected = dayStart.mode == DayStartMode.Fixed && dayStart.fixedMinutes == 0
	DayStartModeRow(
		label = stringResource(R.string.day_start_mode_midnight),
		description = stringResource(R.string.day_start_midnight_description),
		index = index,
		count = count,
		selected = selected,
		onClick = onClick,
	)
}

@Composable
private fun SunModeItem(
	mode: DayStartMode,
	index: Int,
	count: Int,
	dayStart: DayStart,
	onClick: () -> Unit,
) {
	val todaysTime =
		remember(mode, dayStart.location) {
			dayStart.copy(mode = mode).todaysSunEventTime()
		}

	val status =
		when {
			dayStart.location == null -> stringResource(R.string.day_start_needs_location)
			todaysTime != null -> stringResource(R.string.day_start_today_at, todaysTime)
			else -> stringResource(R.string.day_start_no_event_today)
		}

	DayStartModeRow(
		label = stringResource(mode.label),
		description = "${stringResource(mode.description)}\n$status",
		index = index,
		count = count,
		selected = dayStart.mode == mode,
		enabled = dayStart.location != null,
		onClick = onClick,
	)
}

@Composable
private fun FixedTimeItem(
	index: Int,
	count: Int,
	dayStart: DayStart,
	onClick: () -> Unit,
) {
	val selected = dayStart.mode == DayStartMode.Fixed && dayStart.fixedMinutes != 0
	val description = stringResource(DayStartMode.Fixed.description)
	DayStartModeRow(
		label = stringResource(DayStartMode.Fixed.label),
		description = "${dayStart.fixedMinutes.formatTime()}\n$description",
		index = index,
		count = count,
		selected = selected,
		onClick = onClick,
	)
}

@Composable
private fun DayStartModeRow(
	label: String,
	description: String,
	index: Int,
	count: Int,
	selected: Boolean,
	onClick: () -> Unit,
	enabled: Boolean = true,
) {
	SegmentedRow(
		selected = selected,
		onClick = onClick,
		index = index,
		count = count,
		enabled = enabled,
		leadingContent = {
			if (enabled) {
				RadioButton(selected = selected, onClick = null)
			} else {
				Icon(Icons.Outlined.Lock, contentDescription = null)
			}
		},
		supportingContent = { AnimatedText(description) },
	) {
		Text(label)
	}
}

@Composable
private fun CustomTimeDialog(onDismiss: () -> Unit) {
	val context = LocalContext.current
	val prefsManager = LocalSelectedWidget.current.prefsManager
	val haptics = LocalHapticFeedback.current
	var typingTime by rememberSaveable { mutableStateOf(false) }
	val displayMode = if (typingTime) TimePickerDisplayMode.Input else TimePickerDisplayMode.Picker
	val title = stringResource(R.string.day_start_mode_custom)

	val timePickerState =
		rememberTimePickerState(
			initialHour = prefsManager.dayStartFixedMinutes.value / 60,
			initialMinute = prefsManager.dayStartFixedMinutes.value % 60,
			is24Hour = DateFormat.is24HourFormat(context),
		)

	// Android recommends a soft tick for each hour and minute the clock hand passes
	LaunchedEffect(timePickerState) {
		snapshotFlow { timePickerState.hour to timePickerState.minute }
			.drop(1)
			.collect { haptics.performHapticFeedback(HapticFeedbackType.SegmentFrequentTick) }
	}

	VibrantTimePickerDialog(
		onDismissRequest = onDismiss,
		modifier = Modifier.semantics { paneTitle = title },
		modeToggleButton = {
			TimePickerDialogDefaults.DisplayModeToggle(
				onDisplayModeChange = {
					if (typingTime) {
						timePickerState.hourInput = timePickerState.hour
						timePickerState.minuteInput = timePickerState.minute
					}
					typingTime = !typingTime
				},
				displayMode = displayMode,
			)
		},
		dismissButton = {
			TextButton(onClick = onDismiss, shapes = ButtonDefaults.shapes()) {
				Text(stringResource(R.string.cancel))
			}
		},
		confirmButton = {
			// A typed time that isn't valid leaves the state at the last valid time, so saving
			// then would store a time the user doesn't see
			Button(
				onClick = {
					prefsManager.dayStartFixedMinutes.value = timePickerState.hour * 60 + timePickerState.minute
					prefsManager.dayStartMode.value = DayStartMode.Fixed
					haptics.performHapticFeedback(HapticFeedbackType.Confirm)
					onDismiss()
				},
				shapes = ButtonDefaults.shapes(),
				enabled = timePickerState.isInputValid,
			) {
				Text(stringResource(R.string.confirm))
			}
		},
	) {
		if (typingTime) {
			TimeInput(state = timePickerState, shapes = TimeInputDefaults.shapes())
		} else {
			TimePicker(state = timePickerState, shapes = TimePickerDefaults.shapes())
		}

		AmPmExplanation(modifier = Modifier.align(Alignment.CenterHorizontally))
	}
}

@Composable
private fun AmPmExplanation(modifier: Modifier) {
	Text(
		AnnotatedString.fromHtml(stringResource(R.string.day_start_description)),
		modifier = modifier.widthIn(max = 272.dp).padding(start = 8.dp, top = 12.dp, end = 8.dp),
		style = MaterialTheme.typography.bodySmall,
		color = MaterialTheme.colorScheme.onSurfaceVariant,
	)
}
