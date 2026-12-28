package me.amrbashir.hijriwidget.preference_activity.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import me.amrbashir.hijriwidget.LANGUAGE_TAG
import me.amrbashir.hijriwidget.R
import me.amrbashir.hijriwidget.preference_activity.composables.ui.ConnectedButtonGroup
import me.amrbashir.hijriwidget.preference_activity.composables.ui.ConnectedButtonOption
import me.amrbashir.hijriwidget.preference_activity.composables.ui.OnTextChange

@Composable
fun DateComponentLanguagePicker(
	languageTag: String?,
	onChange: (String?) -> Unit,
) {
	var customLanguage by remember { mutableStateOf(languageTag != null) }
	val language = remember { TextFieldState(languageTag.orEmpty()) }
	val deviceLocale = LocalConfiguration.current.locales[0]

	language.OnTextChange { if (LANGUAGE_TAG.matches(it)) onChange(it) }

	Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
		ConnectedButtonGroup(
			options =
				listOf(
					ConnectedButtonOption(R.string.date_editor_device_language),
					ConnectedButtonOption(R.string.date_editor_custom_language),
				),
			selectedIndex = if (customLanguage) 1 else 0,
			onSelected = { index ->
				customLanguage = index == 1
				if (!customLanguage) {
					onChange(null)
				} else if (LANGUAGE_TAG.matches(language.text)) {
					onChange(language.text.toString())
				}
			},
		)

		if (customLanguage) {
			CustomDateLanguageField(language)
		} else {
			Text(
				stringResource(R.string.date_editor_device_language_hint, deviceLocale.displayName),
				style = MaterialTheme.typography.bodySmall,
				color = MaterialTheme.colorScheme.onSurfaceVariant,
			)
		}
	}
}

@Composable
private fun CustomDateLanguageField(language: TextFieldState) {
	val invalidLanguage = language.text.isNotEmpty() && !LANGUAGE_TAG.matches(language.text)
	val uriHandler = LocalUriHandler.current

	Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
		Text(
			stringResource(R.string.date_editor_custom_language_hint),
			style = MaterialTheme.typography.bodySmall,
			color = MaterialTheme.colorScheme.onSurfaceVariant,
		)

		Row(
			modifier = Modifier.fillMaxWidth(),
			verticalAlignment = Alignment.CenterVertically,
			horizontalArrangement = Arrangement.SpaceBetween,
		) {
			Text(
				stringResource(R.string.date_editor_language),
				style = MaterialTheme.typography.bodySmall,
				color = MaterialTheme.colorScheme.onSurfaceVariant,
			)
			TextButton(
				onClick = {
					uriHandler.openUri("http://www.i18nguy.com/unicode/language-identifiers.html")
				},
				shapes = ButtonDefaults.shapes(),
			) {
				Text(stringResource(R.string.date_editor_view_language_tags))
			}
		}

		TextField(
			state = language,
			shape = TextFieldDefaults.roundedShape,
			colors = TextFieldDefaults.tonalColors(),
			supportingText =
				if (invalidLanguage) {
					{ Text(stringResource(R.string.date_editor_language_error)) }
				} else {
					null
				},
			isError = invalidLanguage,
			lineLimits = TextFieldLineLimits.SingleLine,
			modifier = Modifier.fillMaxWidth(),
		)
	}
}
