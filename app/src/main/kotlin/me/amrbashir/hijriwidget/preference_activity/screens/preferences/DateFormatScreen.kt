package me.amrbashir.hijriwidget.preference_activity.screens.preferences

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.fromHtml
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import kotlinx.serialization.Serializable
import me.amrbashir.hijriwidget.DATE_FORMAT_PRESETES
import me.amrbashir.hijriwidget.HijriDate
import me.amrbashir.hijriwidget.R
import me.amrbashir.hijriwidget.preference_activity.LocalAppBarTitleSlot
import me.amrbashir.hijriwidget.preference_activity.LocalSelectedWidget
import me.amrbashir.hijriwidget.preference_activity.animatedContentComposable
import me.amrbashir.hijriwidget.preference_activity.composables.PreferenceScreenLayout
import me.amrbashir.hijriwidget.preference_activity.composables.ScrollableScreenColumn
import me.amrbashir.hijriwidget.preference_activity.composables.VisualDateFormatEditor
import me.amrbashir.hijriwidget.preference_activity.composables.parseDateFormatRows
import me.amrbashir.hijriwidget.preference_activity.composables.ui.ConnectedButtonGroup
import me.amrbashir.hijriwidget.preference_activity.composables.ui.ConnectedButtonOption
import me.amrbashir.hijriwidget.preference_activity.composables.ui.OnTextChange
import me.amrbashir.hijriwidget.preference_activity.composables.ui.SegmentedListGroup
import me.amrbashir.hijriwidget.preference_activity.composables.ui.SegmentedRow
import me.amrbashir.hijriwidget.validateDatePatternStructure

@Serializable
data object DateFormatRoute

fun NavGraphBuilder.dateFormatDestination() {
	animatedContentComposable<DateFormatRoute> { DateFormatScreen() }
}

fun NavController.navigateToDateFormat() {
	navigate(route = DateFormatRoute)
}

@Composable
fun DateFormatScreen() {
	LocalAppBarTitleSlot.current.provide(stringResource(R.string.preferences_date_format_title))

	val prefsManager = LocalSelectedWidget.current.prefsManager

	val savedFormat = prefsManager.dateFormat.value
	var editingPattern by rememberSaveable { mutableStateOf(false) }

	val customPattern = prefsManager.dateCustomFormat.value
	val patternError = remember(customPattern) { validateDatePatternStructure(customPattern) }
	val parsedRows = remember(customPattern) { parseDateFormatRows(customPattern) }
	val invalidPattern = patternError != null
	val showPattern = editingPattern

	PreferenceScreenLayout {
		ScrollableScreenColumn(
			verticalArrangement = Arrangement.spacedBy(16.dp),
			modifier =
				Modifier
					.fillMaxSize()
					.imePadding(),
		) {
			SegmentedListGroup(
				label = stringResource(R.string.date_format_group_title),
				modifier = Modifier.selectableGroup(),
			) {
				val formatCount = DATE_FORMAT_PRESETES.size + 1
				DATE_FORMAT_PRESETES.forEachIndexed { index, format ->
					val selected = !prefsManager.dateIsCustomFormat.value && savedFormat == format
					FormatOption(
						label = HijriDate.todayFormatted(prefsManager, format),
						index = index,
						count = formatCount,
						selected = selected,
						onClick = {
							prefsManager.dateIsCustomFormat.value = false
							prefsManager.dateFormat.value = format
						},
					)
				}
				FormatOption(
					label = stringResource(R.string.date_format_custom),
					index = DATE_FORMAT_PRESETES.size,
					count = formatCount,
					selected = prefsManager.dateIsCustomFormat.value,
					onClick = {
						if (!prefsManager.dateIsCustomFormat.value &&
							prefsManager.dateCustomFormat.value.isEmpty()
						) {
							prefsManager.dateCustomFormat.value = savedFormat
						}
						prefsManager.dateIsCustomFormat.value = true
					},
				)
			}

			if (prefsManager.dateIsCustomFormat.value) {
				Card(
					modifier = Modifier.fillMaxWidth(),
					shape = MaterialTheme.shapes.extraLarge,
					colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceBright),
				) {
					Column(
						verticalArrangement = Arrangement.spacedBy(16.dp),
						modifier = Modifier.padding(16.dp),
					) {
						Text(
							text = stringResource(R.string.date_format_editor_title),
							style = MaterialTheme.typography.titleMediumEmphasized,
							modifier = Modifier.semantics { heading() },
						)
						ConnectedButtonGroup(
							options =
								listOf(
									ConnectedButtonOption(R.string.date_format_visual),
									ConnectedButtonOption(R.string.date_format_pattern),
								),
							selectedIndex = if (showPattern) 1 else 0,
							onSelected = { editingPattern = it == 1 },
						)

						if (showPattern) {
							val pattern = remember { TextFieldState(customPattern) }
							pattern.OnTextChange { prefsManager.dateCustomFormat.value = it }

							OutlinedTextField(
								modifier = Modifier.fillMaxWidth(),
								state = pattern,
								shape = OutlinedTextFieldDefaults.roundedShape,
								isError = invalidPattern,
								supportingText = {
									if (patternError != null) Text(stringResource(patternError.messageRes))
								},
							)
							DateFormatGuideText()
						} else if (parsedRows != null) {
							VisualDateFormatEditor(
								initialRows = parsedRows,
								onPatternChange = { prefsManager.dateCustomFormat.value = it },
							)
						} else {
							InvalidDatePatternState(
								onEditPattern = { editingPattern = true },
								onStartFresh = { prefsManager.dateCustomFormat.value = "" },
							)
						}
					}
				}
			}
		}
	}
}

@Composable
private fun InvalidDatePatternState(
	onEditPattern: () -> Unit,
	onStartFresh: () -> Unit,
) {
	Column(
		modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
		horizontalAlignment = Alignment.CenterHorizontally,
		verticalArrangement = Arrangement.spacedBy(12.dp),
	) {
		Icon(
			Icons.Outlined.ErrorOutline,
			contentDescription = null,
			modifier = Modifier.size(32.dp),
			tint = MaterialTheme.colorScheme.error,
		)
		Text(
			stringResource(R.string.date_editor_invalid_pattern_title),
			style = MaterialTheme.typography.titleMedium,
			color = MaterialTheme.colorScheme.error,
		)
		Text(
			text =
				AnnotatedString.fromHtml(
					htmlString = stringResource(R.string.date_editor_pattern_needs_editing),
					linkStyles = TextLinkStyles(SpanStyle(color = MaterialTheme.colorScheme.primary)),
					linkInteractionListener = { link ->
						when ((link as? LinkAnnotation.Url)?.url) {
							"pattern" -> onEditPattern()
							"fresh" -> onStartFresh()
						}
					},
				),
			textAlign = TextAlign.Center,
			style = MaterialTheme.typography.bodyMedium,
			color = MaterialTheme.colorScheme.onSurfaceVariant,
		)
	}
}

@Composable
private fun FormatOption(
	label: String,
	selected: Boolean,
	index: Int = 0,
	count: Int = 1,
	onClick: () -> Unit,
) {
	SegmentedRow(
		verticalAlignment = Alignment.CenterVertically,
		selected = selected,
		onClick = onClick,
		index = index,
		count = count,
		leadingContent = {
			RadioButton(
				selected = selected,
				onClick = null,
				modifier = Modifier.size(20.dp),
			)
		},
	) {
		// Same direction as on the widget, which follows the date and not the app language
		Text(label, style = LocalTextStyle.current.copy(textDirection = TextDirection.Content))
	}
}

@Composable
private fun DateFormatGuideText() {
	val languageIDsURL = "http://www.i18nguy.com/unicode/language-identifiers.html"

	val linkStyles =
		TextLinkStyles(
			style = SpanStyle(color = MaterialTheme.colorScheme.primary.copy(alpha = 0.7F)),
		)

	Text(
		AnnotatedString.fromHtml(
			stringResource(id = R.string.date_format_guide, languageIDsURL),
			linkStyles,
		),
		modifier = Modifier.fillMaxWidth(),
		style =
			MaterialTheme.typography.bodyMedium.merge(
				color =
					MaterialTheme.colorScheme.onSurfaceVariant.copy(
						alpha = 0.7F,
					),
				textDirection = TextDirection.ContentOrLtr,
			),
	)
}
