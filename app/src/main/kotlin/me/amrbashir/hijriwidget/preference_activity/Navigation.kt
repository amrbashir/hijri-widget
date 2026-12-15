package me.amrbashir.hijriwidget.preference_activity

import androidx.compose.animation.AnimatedContentTransitionScope.SlideDirection
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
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
	val motionScheme = MaterialTheme.motionScheme
	val slideDistance = with(LocalDensity.current) { 30.dp.roundToPx() }

	NavHost(
		modifier = modifier,
		navController = navController,
		startDestination = startDestination,
		enterTransition = {
			slideIntoContainer(
				SlideDirection.Start,
				animationSpec = motionScheme.defaultSpatialSpec(),
			) { offset -> offset.coerceIn(-slideDistance, slideDistance) } +
				fadeIn(animationSpec = motionScheme.defaultEffectsSpec())
		},
		exitTransition = {
			slideOutOfContainer(
				SlideDirection.Start,
				animationSpec = motionScheme.defaultSpatialSpec(),
			) { offset -> offset.coerceIn(-slideDistance, slideDistance) } +
				fadeOut(animationSpec = motionScheme.defaultEffectsSpec())
		},
		popEnterTransition = {
			slideIntoContainer(
				SlideDirection.End,
				animationSpec = motionScheme.defaultSpatialSpec(),
			) { offset -> offset.coerceIn(-slideDistance, slideDistance) } +
				fadeIn(animationSpec = motionScheme.defaultEffectsSpec())
		},
		popExitTransition = {
			slideOutOfContainer(
				SlideDirection.End,
				animationSpec = motionScheme.defaultSpatialSpec(),
			) { offset -> offset.coerceIn(-slideDistance, slideDistance) } +
				fadeOut(animationSpec = motionScheme.defaultEffectsSpec())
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
