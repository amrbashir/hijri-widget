package me.amrbashir.hijriwidget.preference_activity.screens.preferences

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import me.amrbashir.hijriwidget.HijriDateCalculationMethod
import me.amrbashir.hijriwidget.R
import me.amrbashir.hijriwidget.preference_activity.LocalAppBarTitleSlot
import me.amrbashir.hijriwidget.preference_activity.LocalSelectedWidget
import me.amrbashir.hijriwidget.preference_activity.animatedContentComposable
import me.amrbashir.hijriwidget.preference_activity.composables.PreferenceScreenLayout
import me.amrbashir.hijriwidget.preference_activity.composables.ScrollableScreenColumn
import me.amrbashir.hijriwidget.preference_activity.composables.ui.SegmentedListGroup
import me.amrbashir.hijriwidget.preference_activity.composables.ui.SegmentedRow

const val CALENDAR_CALCULATION_METHOD_DESTINATION = "/preferences/calendar-calculation-method"

fun NavGraphBuilder.calendarCalculationMethodDestination() {
	animatedContentComposable(route = CALENDAR_CALCULATION_METHOD_DESTINATION) {
		CalendarCalculationMethodScreen()
	}
}

fun NavController.navigateToCalendarCalculationMethod() {
	navigate(route = CALENDAR_CALCULATION_METHOD_DESTINATION)
}

@Composable
fun CalendarCalculationMethodScreen() {
	LocalAppBarTitleSlot.current.provide(
		stringResource(R.string.preferences_calendar_calculation_method_title),
	)

	val prefsManager = LocalSelectedWidget.current.prefsManager

	val savedMethod = prefsManager.calendarCalculationMethod.value

	PreferenceScreenLayout {
		ScrollableScreenColumn(
			verticalArrangement = Arrangement.spacedBy(16.dp),
			modifier =
				Modifier
					.fillMaxSize()
					.imePadding(),
		) {
			SegmentedListGroup(
				label = stringResource(R.string.preferences_calendar_calculation_method_title),
				modifier = Modifier.selectableGroup(),
			) {
				val methods = HijriDateCalculationMethod.entries
				methods.forEachIndexed { index, method ->
					val selected = savedMethod.id == method.id
					SegmentedRow(
						selected = selected,
						onClick = { prefsManager.calendarCalculationMethod.value = method },
						index = index,
						count = methods.size,
						supportingContent = { Text(stringResource(method.description)) },
						leadingContent = { RadioButton(selected = selected, onClick = null) },
					) {
						Text(stringResource(method.label))
					}
				}
			}
		}
	}
}
