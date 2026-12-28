package me.amrbashir.hijriwidget.preference_activity.composables

import android.text.SpannableString
import android.util.SizeF
import android.view.View
import android.widget.TextView
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.absolutePadding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAbsoluteAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import me.amrbashir.hijriwidget.HijriDate
import me.amrbashir.hijriwidget.R
import me.amrbashir.hijriwidget.applyFontWeight
import me.amrbashir.hijriwidget.applyHorizontalAlignment
import me.amrbashir.hijriwidget.preference_activity.LocalAnimatedContentScope
import me.amrbashir.hijriwidget.preference_activity.LocalSelectedWidget
import me.amrbashir.hijriwidget.preference_activity.LocalSharedTransitionScope
import me.amrbashir.hijriwidget.widget.LockScreen
import me.amrbashir.hijriwidget.widgetCornerRadius

val WIDGET_PREVIEW_HEIGHT = 150.dp

@Composable
fun WidgetPreview(
	modifier: Modifier = Modifier,
	onSettingsClick: (() -> Unit)? = null,
) {
	val context = LocalContext.current
	val widget = LocalSelectedWidget.current
	val prefsManager = widget.prefsManager
	val isLockScreen = widget.isLockScreen

	// Formats again only when a preference it reads changes, not on each animation frame
	val date by remember(prefsManager) { derivedStateOf { HijriDate.todayFormatted(prefsManager) } }

	val size = if (isLockScreen) LockScreen.tileSizeDp else SizeF(175F, 110F)

	val settingsModifier =
		if (onSettingsClick != null) {
			Modifier.clickable(
				onClickLabel = stringResource(R.string.home_screen_widget_settings),
				role = Role.Button,
				onClick = onSettingsClick,
			)
		} else {
			Modifier
		}

	// Animate every change to the widget's look, so tweaking a preference visibly morphs the preview
	val motionScheme = MaterialTheme.motionScheme
	val spatialSpec = motionScheme.defaultSpatialSpec<Dp>()
	val bgColor by animateColorAsState(
		prefsManager.getBgColor(context, isLockScreen = isLockScreen).getColor(context),
		motionScheme.defaultEffectsSpec(),
	)
	val textColor by animateColorAsState(
		prefsManager.getTextColor(context, isLockScreen = isLockScreen),
		motionScheme.defaultEffectsSpec(),
	)
	val horizontalBias by animateFloatAsState(
		prefsManager.horizontalAlignment.value.bias,
		motionScheme.defaultSpatialSpec(),
	)
	val verticalBias by animateFloatAsState(
		prefsManager.verticalAlignment.value.bias,
		motionScheme.defaultSpatialSpec(),
	)
	val paddingLeft by animateDpAsState(
		prefsManager.paddingLeft.value.dp,
		spatialSpec,
	)
	val paddingTop by animateDpAsState(
		prefsManager.paddingTop.value.dp,
		spatialSpec,
	)
	val paddingRight by animateDpAsState(
		prefsManager.paddingRight.value.dp,
		spatialSpec,
	)
	val paddingBottom by animateDpAsState(
		prefsManager.paddingBottom.value.dp,
		spatialSpec,
	)
	val fontSize by animateFloatAsState(
		prefsManager.fontSize.value,
		motionScheme.defaultSpatialSpec(),
	)

	Box(
		contentAlignment = Alignment.Center,
		modifier =
			modifier
				.clip(MaterialTheme.shapes.largeIncreased)
				.height(WIDGET_PREVIEW_HEIGHT)
				.fillMaxWidth()
				// Clearing the pixels shows the home screen wallpaper behind the window,
				// reading the wallpaper itself needs permissions not granted to regular apps
				.drawBehind { drawRect(Color.Transparent, blendMode = BlendMode.Clear) }
				.then(settingsModifier),
	) {
		Box(
			contentAlignment = BiasAbsoluteAlignment(horizontalBias, verticalBias),
			modifier =
				Modifier
					.height(size.height.dp)
					.width(size.width.dp)
					.widgetCornerRadius(context)
					.drawBehind { drawRect(bgColor) }
					.absolutePadding(
						left = paddingLeft.coerceAtLeast(0.dp),
						top = paddingTop.coerceAtLeast(0.dp),
						right = paddingRight.coerceAtLeast(0.dp),
						bottom = paddingBottom.coerceAtLeast(0.dp),
					),
		) {
			val isDeviceRTL = context.resources.configuration.layoutDirection == View.LAYOUT_DIRECTION_RTL

			AndroidView(
				modifier = Modifier.fillMaxWidth(),
				factory = { TextView(it) },
				update = { view ->
					view.text =
						SpannableString(date).apply {
							applyFontWeight(context, prefsManager.textFontFamily.value, prefsManager.getFontWeight())
							applyHorizontalAlignment(
								prefsManager.horizontalAlignment.value,
								isDeviceRTL,
							)
						}
					view.textSize = fontSize.coerceAtLeast(1F)
					view.gravity = prefsManager.horizontalAlignment.value.gravity
					view.setTextColor(textColor.toArgb())
					if (prefsManager.textShadow.value) {
						view.setShadowLayer(1F, 1F, 1F, android.graphics.Color.argb(128, 0, 0, 0))
					} else {
						view.setShadowLayer(0F, 0F, 0F, android.graphics.Color.TRANSPARENT)
					}
				},
			)
		}

		if (onSettingsClick != null) {
			Box(
				contentAlignment = Alignment.Center,
				modifier =
					Modifier
						.align(Alignment.BottomEnd)
						.padding(8.dp)
						.size(40.dp)
						.background(MaterialTheme.colorScheme.secondaryContainer, CircleShape),
			) {
				Icon(
					Icons.Outlined.Settings,
					contentDescription = null,
					tint = MaterialTheme.colorScheme.onSecondaryContainer,
				)
			}
		}
	}
}

@Composable
@OptIn(ExperimentalSharedTransitionApi::class)
fun SharedWidgetPreview(
	modifier: Modifier = Modifier,
	onSettingsClick: (() -> Unit)? = null,
) {
	val sharedTransitionScope = LocalSharedTransitionScope.current
	val sharedAnimatedContentScope = LocalAnimatedContentScope.current
	val widget = LocalSelectedWidget.current

	val key = "widget_preview_${widget.appWidgetId}"
	val motionScheme = MaterialTheme.motionScheme

	with(receiver = sharedTransitionScope) {
		WidgetPreview(
			onSettingsClick = onSettingsClick,
			modifier =
				modifier.sharedElement(
					sharedContentState = rememberSharedContentState(key),
					animatedVisibilityScope = sharedAnimatedContentScope,
					boundsTransform = { _, _ -> motionScheme.defaultSpatialSpec() },
				),
		)
	}
}
