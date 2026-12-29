package me.amrbashir.hijriwidget.preference_activity.composables.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.togetherWith
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow

/** A [Text] that fades out the old text before fading in the new text. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AnimatedText(
	text: String,
	modifier: Modifier = Modifier,
	style: TextStyle = LocalTextStyle.current,
	color: Color = Color.Unspecified,
	textAlign: TextAlign? = null,
	maxLines: Int = Int.MAX_VALUE,
	overflow: TextOverflow = TextOverflow.Clip,
) {
	val motionScheme = MaterialTheme.motionScheme

	AnimatedContent(
		targetState = text,
		// Both text nodes exist during the transition. Expose only the new text to TalkBack.
		modifier = modifier.clearAndSetSemantics { this.text = AnnotatedString(text) },
		transitionSpec = {
			(EnterTransition.None togetherWith ExitTransition.None).using(
				SizeTransform { _, _ -> motionScheme.fastSpatialSpec() },
			)
		},
	) { currentText ->
		val visibility =
			transition.animateFloat(
				transitionSpec = { motionScheme.fastEffectsSpec() },
				label = "Text visibility",
			) { state ->
				if (state == EnterExitState.Visible) 1F else 0F
			}

		Text(
			text = currentText,
			// Use the first half of the exit and the second half of the enter to avoid overlap.
			modifier = Modifier.graphicsLayer { alpha = (visibility.value * 2F - 1F).coerceIn(0F, 1F) },
			style = style,
			color = color,
			textAlign = textAlign,
			maxLines = maxLines,
			overflow = overflow,
		)
	}
}
