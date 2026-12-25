package me.amrbashir.hijriwidget.preference_activity.composables

import android.content.Intent
import android.text.util.Linkify
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import dev.jeziellago.compose.markdowntext.MarkdownText
import me.amrbashir.hijriwidget.CHANGELOG
import me.amrbashir.hijriwidget.R
import me.amrbashir.hijriwidget.preference_activity.composables.ui.SegmentedListGroup
import me.amrbashir.hijriwidget.preference_activity.composables.ui.SegmentedRow

@Composable
fun Changelog() {
	val entries = CHANGELOG.filter { it.content.isNotBlank() }.take(3)

	SegmentedListGroup(
		label = stringResource(R.string.changelog),
		headerAction = { FullChangelogButton() },
	) {
		entries.forEachIndexed { index, entry ->
			ChangelogEntryRow(
				header = entry.header,
				index = index,
				count = entries.size,
				collapsed = index != 0,
				endContent = {
					if (index == 0) {
						LatestReleaseBadge()
					}
				},
			) {
				MarkdownText(
					markdown = entry.content,
					modifier = Modifier.fillMaxWidth(),
					syntaxHighlightColor = MaterialTheme.colorScheme.surfaceBright,
					linkifyMask = Linkify.WEB_URLS,
				)
			}
		}
	}
}

@Composable
private fun ChangelogEntryRow(
	header: String,
	index: Int,
	count: Int,
	collapsed: Boolean = true,
	endContent: (@Composable () -> Unit)? = null,
	content: @Composable (() -> Unit),
) {
	var collapsed by remember { mutableStateOf(collapsed) }

	val motionScheme = MaterialTheme.motionScheme
	val haptics = LocalHapticFeedback.current
	val arrowRotation by animateFloatAsState(
		targetValue = if (collapsed) 0f else 180f,
		animationSpec = motionScheme.fastSpatialSpec(),
		label = "accordion-arrow",
	)

	val expansionState =
		stringResource(if (collapsed) R.string.changelog_collapsed else R.string.changelog_expanded)
	SegmentedRow(
		modifier = Modifier.semantics { stateDescription = expansionState },
		onClick = {
			val feedback = if (collapsed) HapticFeedbackType.ToggleOn else HapticFeedbackType.ToggleOff
			haptics.performHapticFeedback(feedback)

			collapsed = !collapsed
		},
		index = index,
		count = count,
	) {
		Column {
			Row(
				modifier = Modifier.fillMaxWidth(),
				verticalAlignment = Alignment.CenterVertically,
				horizontalArrangement = Arrangement.spacedBy(8.dp),
			) {
				Text(header, modifier = Modifier.weight(1F))
				endContent?.invoke()
				Icon(
					imageVector = Icons.Outlined.KeyboardArrowDown,
					contentDescription = null,
					modifier = Modifier.rotate(arrowRotation),
				)
			}
			AnimatedVisibility(
				visible = !collapsed,
				enter =
					expandVertically(motionScheme.defaultSpatialSpec(), expandFrom = Alignment.Top) +
						fadeIn(motionScheme.defaultEffectsSpec()),
				exit =
					shrinkVertically(motionScheme.fastSpatialSpec(), shrinkTowards = Alignment.Top) +
						fadeOut(motionScheme.fastEffectsSpec()),
			) {
				Box(Modifier.padding(top = 8.dp)) { content() }
			}
		}
	}
}

@Composable
private fun LatestReleaseBadge() {
	Surface(
		shape = RoundedCornerShape(10.dp),
		color = MaterialTheme.colorScheme.surfaceContainer,
		contentColor = MaterialTheme.colorScheme.primary,
	) {
		Text(
			stringResource(R.string.latest_release),
			modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
			style = MaterialTheme.typography.labelSmall,
		)
	}
}

@Composable
private fun FullChangelogButton() {
	val context = LocalContext.current

	TextButton(
		onClick = {
			context.startActivity(
				Intent(
					Intent.ACTION_VIEW,
					"https://github.com/amrbashir/hijri-widget/blob/master/CHANGELOG.md".toUri(),
				),
			)
		},
		shapes = ButtonDefaults.shapes(),
	) {
		Text(stringResource(R.string.full_changelog))
		Spacer(Modifier.size(ButtonDefaults.IconSpacing))
		Icon(
			imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
			contentDescription = null,
			modifier = Modifier.size(ButtonDefaults.IconSize),
		)
	}
}
