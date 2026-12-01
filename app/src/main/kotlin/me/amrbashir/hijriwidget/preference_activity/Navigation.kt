package me.amrbashir.hijriwidget.preference_activity

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import me.amrbashir.hijriwidget.preference_activity.screens.homeDestination
import me.amrbashir.hijriwidget.preference_activity.screens.preferences.PREFERENCES_DESTINATION
import me.amrbashir.hijriwidget.preference_activity.screens.preferences.PREFERENCES_LIST_DESTINATION
import me.amrbashir.hijriwidget.preference_activity.screens.preferences.calendarCalculationMethodDestination
import me.amrbashir.hijriwidget.preference_activity.screens.preferences.customColorDestination
import me.amrbashir.hijriwidget.preference_activity.screens.preferences.dateFormatDestination
import me.amrbashir.hijriwidget.preference_activity.screens.preferences.dayStartDestination
import me.amrbashir.hijriwidget.preference_activity.screens.preferences.fontDestination
import me.amrbashir.hijriwidget.preference_activity.screens.preferences.layoutDestination
import me.amrbashir.hijriwidget.preference_activity.screens.preferences.locationDestination
import me.amrbashir.hijriwidget.preference_activity.screens.preferences.preferenceListDestination
import me.amrbashir.hijriwidget.preference_activity.screens.settings.licensesDestination
import me.amrbashir.hijriwidget.preference_activity.screens.settings.logsDestination
import me.amrbashir.hijriwidget.preference_activity.screens.settings.settingsDestination

@Composable
fun Navigation(
	startDestination: String,
	modifier: Modifier = Modifier,
) {
	val navController = LocalNavController.current

	NavHost(
		modifier = modifier,
		navController = navController,
		startDestination = startDestination,
		enterTransition = {
			slideIntoContainer(
				AnimatedContentTransitionScope.SlideDirection.Left,
				animationSpec = tween(500),
			)
		},
		exitTransition = {
			slideOutOfContainer(
				AnimatedContentTransitionScope.SlideDirection.Left,
				animationSpec = tween(500),
			)
		},
		popEnterTransition = {
			slideIntoContainer(
				AnimatedContentTransitionScope.SlideDirection.Right,
				animationSpec = tween(500),
			)
		},
		popExitTransition = {
			slideOutOfContainer(
				AnimatedContentTransitionScope.SlideDirection.Right,
				animationSpec = tween(500),
			)
		},
	) {
		homeDestination()
		settingsDestination()
		logsDestination()
		licensesDestination()
		navigation(
			route = PREFERENCES_DESTINATION,
			startDestination = PREFERENCES_LIST_DESTINATION,
		) {
			preferenceListDestination()
			dateFormatDestination()
			dayStartDestination()
			locationDestination()
			calendarCalculationMethodDestination()
			layoutDestination()
			fontDestination()
			customColorDestination()
		}
	}
}

fun NavGraphBuilder.animatedContentComposable(
	route: String,
	content: @Composable () -> Unit,
) {
	composable(route) {
		CompositionLocalProvider(
			LocalAnimatedContentScope provides this,
		) {
			content()
		}
	}
}
