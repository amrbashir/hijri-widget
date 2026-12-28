package me.amrbashir.hijriwidget.preference_activity.composables

import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Interpolatable
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.blur.BlurRadiusSpec
import androidx.compose.ui.graphics.blur.BlurStop
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.navigation.compose.currentBackStackEntryAsState
import me.amrbashir.hijriwidget.R
import me.amrbashir.hijriwidget.preference_activity.LocalInWidgetSheet
import me.amrbashir.hijriwidget.preference_activity.LocalMainNavigationActionSlot
import me.amrbashir.hijriwidget.preference_activity.LocalNavController
import me.amrbashir.hijriwidget.preference_activity.screens.HOME_DESTINATION
import me.amrbashir.hijriwidget.preference_activity.screens.settings.SETTINGS_DESTINATION

data class MainDestination(
	val route: String,
	@param:StringRes val label: Int,
	val icon: ImageVector,
	val selectedIcon: ImageVector,
)

private val BAR_HEIGHT = 60.dp
private val BAR_MARGIN = 16.dp

val MAIN_DESTINATIONS =
	listOf(
		MainDestination(
			HOME_DESTINATION,
			R.string.navigation_home,
			Icons.Outlined.Home,
			Icons.Filled.Home,
		),
		MainDestination(
			SETTINGS_DESTINATION,
			R.string.settings_title,
			Icons.Outlined.Settings,
			Icons.Filled.Settings,
		),
	)

/**
 * Inspired by https://x.com/pashapuma1/status/2117532568031576380
 * Pashapuma Design: https://github.com/pashapuma
 */
@Composable
fun MainNavigationBar(modifier: Modifier = Modifier) {
	val navController = LocalNavController.current
	val entry by navController.currentBackStackEntryAsState()
	val currentRoute = entry?.destination?.route

	Row(
		modifier =
			modifier
				.navigationBarsPadding()
				.padding(BAR_MARGIN),
		verticalAlignment = Alignment.CenterVertically,
		horizontalArrangement = Arrangement.Center,
	) {
		BackButton(
			enabled = currentRoute != HOME_DESTINATION,
			onClick = { navController.navigateUp() },
		)

		Pill(modifier = Modifier.zIndex(1F)) {
			MAIN_DESTINATIONS.forEach { destination ->
				DestinationButton(
					destination = destination,
					selected = currentRoute == destination.route,
					onClick = {
						if (currentRoute != destination.route) {
							navController.navigate(destination.route) {
								popUpTo(HOME_DESTINATION)
								launchSingleTop = true
							}
						}
					},
				)
			}
		}

		ActionButton()
	}
}

@Composable
private fun RowScope.BackButton(
	enabled: Boolean,
	onClick: () -> Unit,
) {
	val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
	val outerEdge = if (isRtl) Alignment.End else Alignment.Start
	val sizeSpec = MaterialTheme.motionScheme.fastSpatialSpec<IntSize>()

	AnimatedVisibility(
		visible = enabled,
		// Keep the circle intact while the later-drawn pill moves over it.
		enter = expandHorizontally(sizeSpec, expandFrom = outerEdge, clip = false),
		exit = shrinkHorizontally(sizeSpec, shrinkTowards = outerEdge, clip = false),
	) {
		// Animate the gap too, so removing this child cannot shift the centered row.
		Box(Modifier.padding(end = 10.dp)) {
			OutlinedIconButton(
				onClick = onClick,
				shapes = IconButtonDefaults.shapes(),
				enabled = enabled,
				modifier = Modifier.size(52.dp),
				colors =
					IconButtonDefaults.outlinedIconButtonColors(
						containerColor = MaterialTheme.colorScheme.surfaceContainer,
						disabledContainerColor = MaterialTheme.colorScheme.surfaceContainer,
					),
				border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
			) {
				Icon(
					imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
					contentDescription = stringResource(R.string.navigation_back),
				)
			}
		}
	}
}

@Composable
private fun Pill(
	modifier: Modifier = Modifier,
	content: @Composable RowScope.() -> Unit,
) {
	// One selection group, so accessibility services announce the destinations as a set
	Row(
		modifier =
			modifier
				.clip(CircleShape)
				.background(MaterialTheme.colorScheme.surfaceContainer)
				.border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
				.padding(6.dp)
				.selectableGroup(),
		horizontalArrangement = Arrangement.spacedBy(4.dp),
		content = content,
	)
}

@Composable
private fun DestinationButton(
	destination: MainDestination,
	selected: Boolean,
	onClick: () -> Unit,
) {
	val colors = MaterialTheme.colorScheme
	val contentColor by animateColorAsState(
		if (selected) colors.onSecondaryContainer else colors.onSurfaceVariant,
		MaterialTheme.motionScheme.defaultEffectsSpec(),
	)

	// Grows out from the center of the selected destination and fades in, with the same
	// springs as the M3 navigation bar's indicator
	val indicatorWidth by animateFloatAsState(
		targetValue = if (selected) 1F else 0F,
		animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
	)
	val indicatorAlpha by animateFloatAsState(
		targetValue = if (selected) 1F else 0F,
		animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
	)
	val indicatorColor = colors.secondaryContainer

	IconButton(
		onClick = onClick,
		modifier =
			Modifier
				.semantics {
					// Same role as the M3 navigation bar's items, so TalkBack reads them as tabs
					role = Role.Tab
					this.selected = selected
				}.drawBehind {
					val width = size.width * indicatorWidth.coerceAtLeast(0F)
					drawRoundRect(
						color = indicatorColor,
						topLeft = Offset((size.width - width) / 2, 0F),
						size = Size(width, size.height),
						cornerRadius = CornerRadius(size.height / 2),
						alpha = indicatorAlpha,
					)
				},
		colors = IconButtonDefaults.iconButtonColors(contentColor = contentColor),
	) {
		Icon(
			imageVector = if (selected) destination.selectedIcon else destination.icon,
			contentDescription = stringResource(destination.label),
		)
	}
}

@Composable
private fun ActionButton() {
	val entry by LocalNavController.current.currentBackStackEntryAsState()
	val action = LocalMainNavigationActionSlot.current?.get(entry)

	val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
	val outerEdge = if (isRtl) Alignment.Start else Alignment.End

	val motionScheme = MaterialTheme.motionScheme

	AnimatedContent(
		targetState = action,
		contentKey = { it != null },
		transitionSpec = {
			val sizeSpec = motionScheme.fastSpatialSpec<IntSize>()
			val alphaSpec = motionScheme.fastEffectsSpec<Float>()
			val enter =
				expandHorizontally(sizeSpec, expandFrom = outerEdge, clip = false) + fadeIn(alphaSpec)
			val exit =
				shrinkHorizontally(sizeSpec, shrinkTowards = outerEdge, clip = false) + fadeOut(alphaSpec)
			(enter togetherWith exit) using null
		},
		label = "Navigation action",
	) { displayedAction ->
		if (displayedAction == null) return@AnimatedContent

		val cornerProgress by transition.animateFloat(
			transitionSpec = { motionScheme.fastSpatialSpec() },
			label = "Navigation action shape",
		) { state -> if (state == EnterExitState.PostExit) 1F else 0F }
		val restingShape = MaterialTheme.shapes.large
		val buttonShape =
			when {
				cornerProgress <= 0F -> restingShape
				cornerProgress >= 1F -> CircleShape
				else -> Interpolatable.lerp(restingShape, CircleShape, cornerProgress) as Shape
			}

		FilledIconButton(
			onClick = { action?.onClick?.invoke() },
			modifier = Modifier.padding(start = 10.dp).size(BAR_HEIGHT),
			shapes =
				IconButtonDefaults.shapes(
					shape = buttonShape,
					pressedShape = CircleShape,
				),
		) {
			Icon(
				imageVector = displayedAction.icon,
				contentDescription = stringResource(displayedAction.label),
			)
		}
	}
}

/** Keeps content clear of [MainNavigationBar], which floats above the system navigation bar */
@Composable
fun Modifier.mainNavigationBarPadding(): Modifier =
	if (LocalInWidgetSheet.current) {
		this
	} else {
		this
			.windowInsetsPadding(WindowInsets.navigationBars.only(WindowInsetsSides.Bottom))
			.padding(bottom = BAR_HEIGHT + BAR_MARGIN * 2)
	}

/** Same as [mainNavigationBarPadding], but for lazy lists, so their items scroll behind the bar */
@Composable
fun mainNavigationBarContentPadding(): PaddingValues {
	if (LocalInWidgetSheet.current) return PaddingValues()

	val systemBar = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
	return PaddingValues(bottom = systemBar + BAR_HEIGHT + BAR_MARGIN * 2)
}

fun Modifier.mainNavigationBlur(enabled: Boolean): Modifier =
	composed {
		if (!enabled) return@composed this

		val density = LocalDensity.current
		val bottomInset = with(density) { WindowInsets.navigationBars.getBottom(this).toDp() }

		blur {
			val start = size.height - bottomInset - BAR_HEIGHT * 0.75F
			blurRadiusSpec =
				BlurRadiusSpec.linearGradient(
					start = DpOffset(0.dp, start),
					end = DpOffset(0.dp, size.height),
					stops = listOf(BlurStop(0F, 0.dp), BlurStop(1F, 24.dp)),
				)
		}
	}
