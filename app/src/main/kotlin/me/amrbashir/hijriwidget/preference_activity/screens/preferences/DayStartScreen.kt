package me.amrbashir.hijriwidget.preference_activity.screens.preferences

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.fromHtml
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.dialog
import me.amrbashir.hijriwidget.DayStart
import me.amrbashir.hijriwidget.DayStartMode
import me.amrbashir.hijriwidget.PreferencesManager
import me.amrbashir.hijriwidget.R
import me.amrbashir.hijriwidget.SavedLocation
import me.amrbashir.hijriwidget.dayStart
import me.amrbashir.hijriwidget.formatTime
import me.amrbashir.hijriwidget.preference_activity.LocalNavController
import me.amrbashir.hijriwidget.preference_activity.LocalSelectedWidget
import me.amrbashir.hijriwidget.preference_activity.animatedContentComposable
import me.amrbashir.hijriwidget.preference_activity.composables.PreferenceScreenLayout
import me.amrbashir.hijriwidget.preference_activity.composables.ScrollableScreenColumn
import me.amrbashir.hijriwidget.preference_activity.composables.ui.RadioIcon
import me.amrbashir.hijriwidget.preference_activity.composables.ui.SegmentedListGroup
import me.amrbashir.hijriwidget.preference_activity.composables.ui.SegmentedRow
import java.time.ZonedDateTime

const val DAY_START_DESTINATION = "/preferences/day-start"
private const val CUSTOM_DAY_START_DESTINATION = "/preferences/day-start/custom"

fun NavGraphBuilder.dayStartDestination() {
	animatedContentComposable(route = DAY_START_DESTINATION) { DayStartScreen() }
	dialog(route = CUSTOM_DAY_START_DESTINATION) { CustomTimeDialog() }
}

fun NavController.navigateToDayStart() {
	navigate(route = DAY_START_DESTINATION)
}

private fun NavController.navigateToCustomDayStart() {
	navigate(route = CUSTOM_DAY_START_DESTINATION)
}

fun DayStart.todaysSunEventTime(): String? =
	sunTransitionOn(ZonedDateTime.now())
		?.toLocalTime()
		?.formatTime()

@Composable
internal fun DayStartScreen() {
	val navController = LocalNavController.current
	val prefsManager = LocalSelectedWidget.current.prefsManager
	val dayStart = prefsManager.dayStart()
	val location = SavedLocation.current

	PreferenceScreenLayout {
		ScrollableScreenColumn(
			verticalArrangement = Arrangement.spacedBy(16.dp),
			modifier =
				Modifier
					.fillMaxSize()
					.imePadding(),
		) {
			LocationItem(location = location, onClick = { navController.navigateToLocation() })

			DayStartModes(
				prefsManager = prefsManager,
				dayStart = dayStart,
				location = location,
				onFixedClick = { navController.navigateToCustomDayStart() },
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
	location: SavedLocation?,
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
				location = location,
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
	location: SavedLocation?,
	onClick: () -> Unit,
) {
	val todaysTime =
		remember(mode, location) {
			dayStart.copy(mode = mode).todaysSunEventTime()
		}

	val status =
		when {
			location == null -> stringResource(R.string.day_start_needs_location)
			todaysTime != null -> stringResource(R.string.day_start_today_at, todaysTime)
			else -> stringResource(R.string.day_start_no_event_today)
		}

	DayStartModeRow(
		label = stringResource(mode.label),
		description = "${stringResource(mode.description)}\n$status",
		index = index,
		count = count,
		selected = dayStart.mode == mode,
		enabled = location != null,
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
		modifier = Modifier.fillMaxWidth(),
		enabled = enabled,
		leadingContent = {
			if (enabled) {
				RadioIcon(selected = selected)
			} else {
				Icon(Icons.Outlined.Lock, contentDescription = null)
			}
		},
		supportingContent = { Text(description) },
	) {
		Text(label)
	}
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CustomTimeDialog() {
	val navController = LocalNavController.current
	val prefsManager = LocalSelectedWidget.current.prefsManager

	val timePickerState =
		rememberTimePickerState(
			initialHour = prefsManager.dayStartFixedMinutes.value / 60,
			initialMinute = prefsManager.dayStartFixedMinutes.value % 60,
			is24Hour = false,
		)

	Card {
		Column(
			modifier =
				Modifier
					.fillMaxWidth()
					.padding(16.dp),
		) {
			TimePicker(state = timePickerState)

			Text(
				AnnotatedString.fromHtml(stringResource(R.string.day_start_description)),
				style = MaterialTheme.typography.bodySmall,
				color = MaterialTheme.colorScheme.onSurfaceVariant,
			)

			Row(
				modifier = Modifier.fillMaxWidth(),
				horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
			) {
				TextButton(onClick = { navController.navigateUp() }) {
					Text(stringResource(R.string.cancel))
				}

				Button(onClick = {
					prefsManager.dayStartFixedMinutes.value = timePickerState.hour * 60 + timePickerState.minute
					prefsManager.dayStartMode.value = DayStartMode.Fixed
					navController.navigateUp()
				}) {
					Text(stringResource(R.string.confirm))
				}
			}
		}
	}
}
