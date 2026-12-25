package me.amrbashir.hijriwidget.preference_activity.composables

import android.content.Intent
import androidx.annotation.DrawableRes
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.outlined.Gavel
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import kotlinx.coroutines.launch
import me.amrbashir.hijriwidget.BuildConfig
import me.amrbashir.hijriwidget.R
import me.amrbashir.hijriwidget.preference_activity.LocalNavController
import me.amrbashir.hijriwidget.preference_activity.composables.ui.SegmentedListGroup
import me.amrbashir.hijriwidget.preference_activity.composables.ui.SegmentedRow
import me.amrbashir.hijriwidget.preference_activity.composables.ui.adaptiveIconPainterResource
import me.amrbashir.hijriwidget.preference_activity.screens.settings.navigateToLicenses

private data class QuickLink(
	val label: Int,
	@param:DrawableRes val iconResId: Int? = null,
	val icon: ImageVector? = null,
	val url: String,
)

private val QUICK_LINKS =
	listOf(
		QuickLink(
			label = R.string.quick_link_github,
			iconResId = R.drawable.ic_fab_github,
			url = "https://github.com/amrbashir/hijri-widget",
		),
		QuickLink(
			label = R.string.quick_link_twitter,
			iconResId = R.drawable.ic_fab_twitter,
			url = "https://twitter.com/amrbashir_dev",
		),
		QuickLink(
			label = R.string.quick_link_linkedin,
			iconResId = R.drawable.ic_fab_linkedin,
			url = "https://www.linkedin.com/in/amrbashir-dev",
		),
		QuickLink(
			label = R.string.quick_link_privacy,
			icon = Icons.Filled.PrivacyTip,
			url = "https://hijri-widget.amrbashir.me/PRIVACY.md",
		),
	)

private const val APP_INFO_ROW_COUNT = 3

@Composable
fun AppInfo() {
	val navController = LocalNavController.current
	SegmentedListGroup(label = stringResource(R.string.about_screen_title)) {
		SegmentedRow(
			index = 0,
			count = APP_INFO_ROW_COUNT,
			supportingContent = { Text("${BuildConfig.VERSION_NAME} (${BuildConfig.GIT_SHA})") },
			verticalAlignment = Alignment.CenterVertically,
			leadingContent = { SpinningAppIcon() },
		) {
			Text(stringResource(R.string.app_name))
		}

		SegmentedRow(
			index = 1,
			count = APP_INFO_ROW_COUNT,
		) {
			Row(
				horizontalArrangement = Arrangement.SpaceEvenly,
				modifier = Modifier.fillMaxWidth(),
			) {
				for (link in QUICK_LINKS) QuickLinkButton(link)
			}
		}

		SegmentedRow(
			onClick = { navController.navigateToLicenses() },
			index = 2,
			count = APP_INFO_ROW_COUNT,
			supportingContent = { Text(stringResource(R.string.licenses_description)) },
			leadingContent = { Icon(Icons.Outlined.Gavel, contentDescription = null) },
		) {
			Text(stringResource(R.string.licenses_title))
		}
	}
}

/** The app icon, which does a bouncy spin when tapped, just because */
@Composable
private fun SpinningAppIcon() {
	val scope = rememberCoroutineScope()
	val rotation = remember { Animatable(0F) }
	val spinSpec = MaterialTheme.motionScheme.defaultSpatialSpec<Float>()

	Image(
		painter = adaptiveIconPainterResource(R.mipmap.ic_launcher),
		contentDescription = null,
		modifier =
			Modifier
				.size(64.dp)
				.graphicsLayer { rotationZ = rotation.value }
				// A tap gesture, not clickable, because the spin only decorates: TalkBack skips it
				.pointerInput(Unit) {
					detectTapGestures {
						scope.launch { rotation.animateTo(rotation.targetValue + 360F, spinSpec) }
					}
				},
	)
}

@Composable
private fun RowScope.QuickLinkButton(link: QuickLink) {
	val context = LocalContext.current
	val description = stringResource(link.label)

	val openLink = {
		context.startActivity(
			Intent(
				Intent.ACTION_VIEW,
				link.url.toUri(),
			),
		)
	}

	TextButton(
		modifier = Modifier.weight(1F).semantics { contentDescription = description },
		colors =
			ButtonDefaults
				.textButtonColors()
				.copy(contentColor = MaterialTheme.colorScheme.onSurface),
		shapes = ButtonDefaults.shapes(shape = RoundedCornerShape(12.dp)),
		onClick = openLink,
	) {
		Column(
			horizontalAlignment = Alignment.CenterHorizontally,
			verticalArrangement = Arrangement.spacedBy(8.dp),
		) {
			QuickLinkButtonIcon(link)
			Text(stringResource(link.label))
		}
	}
}

@Composable
private fun QuickLinkButtonIcon(link: QuickLink) {
	val modifier = Modifier.size(24.dp)

	link.iconResId?.let {
		Image(
			painter = painterResource(link.iconResId),
			contentDescription = null,
			modifier = modifier,
			colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onSurface),
		)
	}

	link.icon?.let {
		Icon(
			imageVector = link.icon,
			contentDescription = null,
			modifier = modifier,
		)
	}
}
