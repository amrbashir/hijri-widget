package me.amrbashir.hijriwidget.preference_activity.composables.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow

/**
 * A [Text] that slides the old text out and the new text in when [text] changes.
 *
 * @param slideUp `true` moves the new text in from below, `false` from above.
 */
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
	slideUp: Boolean = true,
) {
	val motionScheme = MaterialTheme.motionScheme

	AnimatedContent(
		targetState = text,
		// The old and the new text both show during the change, so only the new one is
		// given to accessibility services, else TalkBack can read both
		modifier = modifier.clearAndSetSemantics { this.text = AnnotatedString(text) },
		transitionSpec = {
			val direction = if (slideUp) 1 else -1
			val enter =
				slideInVertically(motionScheme.fastSpatialSpec()) { direction * it } +
					fadeIn(motionScheme.fastEffectsSpec())
			val exit =
				slideOutVertically(motionScheme.fastSpatialSpec()) { -direction * it } +
					fadeOut(motionScheme.fastEffectsSpec())

			(enter togetherWith exit).using(
				SizeTransform(clip = false) { _, _ -> motionScheme.fastSpatialSpec() },
			)
		},
	) { currentText ->
		Text(
			text = currentText,
			style = style,
			color = color,
			textAlign = textAlign,
			maxLines = maxLines,
			overflow = overflow,
		)
	}
}
