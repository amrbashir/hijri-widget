package me.amrbashir.hijriwidget.preference_activity.screens

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MediumExtendedFloatingActionButton
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState
import androidx.navigation.NavGraphBuilder
import me.amrbashir.hijriwidget.R
import me.amrbashir.hijriwidget.preference_activity.LocalAppBarTitleSlot
import me.amrbashir.hijriwidget.preference_activity.LocalOpenWidgetPrefs
import me.amrbashir.hijriwidget.preference_activity.LocalSelectedWidget
import me.amrbashir.hijriwidget.preference_activity.WidgetInstance
import me.amrbashir.hijriwidget.preference_activity.animatedContentComposable
import me.amrbashir.hijriwidget.preference_activity.composables.ScreenLayout
import me.amrbashir.hijriwidget.preference_activity.composables.ScrollableScreenColumn
import me.amrbashir.hijriwidget.preference_activity.composables.SharedWidgetPreview
import me.amrbashir.hijriwidget.preference_activity.composables.mainNavigationBarPadding
import me.amrbashir.hijriwidget.preference_activity.composables.provideMainNavigationAction
import me.amrbashir.hijriwidget.widget.HijriWidgetReceiver

const val HOME_DESTINATION = "/"

fun NavGraphBuilder.homeDestination() {
	animatedContentComposable(route = HOME_DESTINATION) { HomeScreen() }
}

@Composable
private fun rememberWidgetsReloadedOnStart(): List<WidgetInstance>? {
	val context = LocalContext.current
	var widgets by remember { mutableStateOf<List<WidgetInstance>?>(null) }

	val lifecycleState by LocalLifecycleOwner.current.lifecycle.currentStateAsState()
	LaunchedEffect(lifecycleState) {
		// Not waiting for `RESUMED`, which is only reached after the navigation transition ends
		// but loading again then, as the launcher's add widget dialog only pauses the app
		if (!lifecycleState.isAtLeast(Lifecycle.State.STARTED)) return@LaunchedEffect

		widgets = WidgetInstance.loadAll(context)
	}

	return widgets
}

@Composable
private fun HomeScreen() {
	LocalAppBarTitleSlot.current.provide(stringResource(R.string.app_name))

	val context = LocalContext.current
	val appWidgetManager = remember { AppWidgetManager.getInstance(context) }

	val loadedWidgets = rememberWidgetsReloadedOnStart()

	val canAddWidget = appWidgetManager.isRequestPinAppWidgetSupported
	val addWidget: () -> Unit = {
		appWidgetManager.requestPinAppWidget(
			ComponentName(context, HijriWidgetReceiver::class.java),
			null,
			null,
		)
	}

	if (canAddWidget) {
		provideMainNavigationAction(
			icon = Icons.Outlined.Add,
			label = R.string.home_screen_add_widget,
			onClick = addWidget,
		)
	}

	// Fades between loading, empty and widgets. The key is null while loading, then whether
	// the list is empty, so a reloaded widget list updates in place instead of fading again
	val motionScheme = MaterialTheme.motionScheme
	AnimatedContent(
		targetState = loadedWidgets,
		contentKey = { widgets -> widgets?.isEmpty() },
		modifier = Modifier.fillMaxSize(),
		transitionSpec = {
			fadeIn(motionScheme.defaultEffectsSpec()) togetherWith
				fadeOut(motionScheme.fastEffectsSpec())
		},
	) { widgets ->
		when {
			widgets == null -> LoadingHomeScreen()
			widgets.isEmpty() -> EmptyHomeScreen(canAddWidget, addWidget)
			else -> WidgetsHomeScreen(widgets)
		}
	}
}

@Composable
private fun WidgetsHomeScreen(widgets: List<WidgetInstance>) {
	val openWidgetPrefs = LocalOpenWidgetPrefs.current

	ScreenLayout {
		ScrollableScreenColumn(
			verticalArrangement = Arrangement.spacedBy(16.dp),
			modifier =
				Modifier
					.fillMaxSize(),
		) {
			for (widget in widgets) {
				key(widget.appWidgetId) {
					CompositionLocalProvider(LocalSelectedWidget provides widget) {
						SharedWidgetPreview(
							modifier = Modifier.shadow(6.dp, MaterialTheme.shapes.largeIncreased),
							onSettingsClick = { openWidgetPrefs(widget) },
						)
					}
				}
			}
		}
	}
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun LoadingHomeScreen() {
	Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
		ContainedLoadingIndicator()
	}
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun EmptyHomeScreen(
	canAddWidget: Boolean,
	addWidget: () -> Unit,
) {
	ScreenLayout(
		modifier = Modifier.fillMaxSize(),
	) {
		Box(Modifier.fillMaxSize()) {
			Column(
				horizontalAlignment = Alignment.CenterHorizontally,
				modifier = Modifier.align(Alignment.Center).mainNavigationBarPadding(),
			) {
				Box(
					contentAlignment = Alignment.Center,
					modifier =
						Modifier
							.size(160.dp)
							.background(
								MaterialTheme.colorScheme.tertiaryContainer,
								MaterialShapes.Cookie9Sided.toShape(),
							),
				) {
					Icon(
						Icons.Outlined.Widgets,
						contentDescription = null,
						tint = MaterialTheme.colorScheme.onTertiaryContainer,
						modifier = Modifier.size(56.dp),
					)
				}

				Spacer(Modifier.height(24.dp))

				Text(
					stringResource(R.string.home_screen_no_widgets_title),
					style = MaterialTheme.typography.headlineSmallEmphasized,
					textAlign = TextAlign.Center,
				)

				Spacer(Modifier.height(16.dp))

				if (canAddWidget) {
					MediumExtendedFloatingActionButton(
						icon = { Icon(Icons.Outlined.Add, contentDescription = null) },
						text = { Text(stringResource(R.string.home_screen_add_widget)) },
						onClick = addWidget,
					)
				} else {
					Text(
						stringResource(R.string.home_screen_no_widgets),
						style = MaterialTheme.typography.bodyMedium,
						color = MaterialTheme.colorScheme.onSurfaceVariant,
						textAlign = TextAlign.Center,
						modifier = Modifier.padding(horizontal = 16.dp),
					)
				}
			}
		}
	}
}
