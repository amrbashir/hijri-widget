package me.amrbashir.hijriwidget.preference_activity.screens.preferences

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import me.amrbashir.hijriwidget.HijriDateCalculationMethod
import me.amrbashir.hijriwidget.R
import me.amrbashir.hijriwidget.preference_activity.LocalSelectedWidget
import me.amrbashir.hijriwidget.preference_activity.animatedContentComposable
import me.amrbashir.hijriwidget.preference_activity.composables.PreferenceScreenLayout
import me.amrbashir.hijriwidget.preference_activity.composables.ScrollableScreenColumn
import me.amrbashir.hijriwidget.preference_activity.composables.ui.Item
import me.amrbashir.hijriwidget.preference_activity.composables.ui.ItemGroup
import me.amrbashir.hijriwidget.preference_activity.composables.ui.RadioIcon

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
internal fun CalendarCalculationMethodScreen() {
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
			ItemGroup(
				label = stringResource(R.string.preferences_calendar_calculation_method_title),
				modifier = Modifier.selectableGroup(),
			) {
				for (method in HijriDateCalculationMethod.entries) {
					Item(
						label = stringResource(method.label),
						modifier =
							Modifier.selectable(
								selected = savedMethod.id == method.id,
								role = Role.RadioButton,
								onClick = {
									prefsManager.calendarCalculationMethod.value = method
								},
							),
						description = stringResource(method.description),
						icon = { RadioIcon(selected = savedMethod.id == method.id) },
					)
				}
			}
		}
	}
}
