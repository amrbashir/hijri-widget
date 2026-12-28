package me.amrbashir.hijriwidget.preference_activity.screens.preferences

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.Typeface
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import me.amrbashir.hijriwidget.R
import me.amrbashir.hijriwidget.preference_activity.LocalAppBarTitleSlot
import me.amrbashir.hijriwidget.preference_activity.LocalSelectedWidget
import me.amrbashir.hijriwidget.preference_activity.animatedContentComposable
import me.amrbashir.hijriwidget.preference_activity.composables.PreferenceScreenLayout
import me.amrbashir.hijriwidget.preference_activity.composables.mainNavigationBarContentPadding
import me.amrbashir.hijriwidget.preference_activity.composables.ui.ListSectionHeader
import me.amrbashir.hijriwidget.preference_activity.composables.ui.PickerSearchField
import me.amrbashir.hijriwidget.preference_activity.composables.ui.SegmentedRow
import me.amrbashir.hijriwidget.systemFontFamilies
import android.graphics.Typeface as AndroidTypeface

@Serializable
data object FontRoute

fun NavGraphBuilder.fontDestination() {
	animatedContentComposable<FontRoute> { FontScreen() }
}

fun NavController.navigateToFont() {
	navigate(route = FontRoute)
}

@Composable
fun FontScreen() {
	LocalAppBarTitleSlot.current.provide(stringResource(R.string.font_family))

	val prefsManager = LocalSelectedWidget.current.prefsManager
	val searchField = rememberTextFieldState()

	val defaultLabel = stringResource(R.string.font_system_default)
	val defaultChoice = FontChoice(label = defaultLabel)

	val families by produceState(listOf("sans-serif", "serif", "monospace")) {
		value = withContext(Dispatchers.IO) { systemFontFamilies() }
	}
	val familyChoices = families.map { family -> FontChoice(label = family, familyName = family) }

	val allChoices = listOf(defaultChoice) + familyChoices
	val choices = allChoices.filter { it.label.contains(searchField.text, ignoreCase = true) }

	PreferenceScreenLayout {
		Column(
			modifier = Modifier.fillMaxSize(),
			verticalArrangement = Arrangement.spacedBy(16.dp),
		) {
			PickerSearchField(state = searchField, placeholder = stringResource(R.string.font_search))

			LazyColumn(
				modifier = Modifier.weight(1F).selectableGroup(),
				contentPadding = mainNavigationBarContentPadding(),
				verticalArrangement = Arrangement.spacedBy(2.dp),
			) {
				item { ListSectionHeader(label = stringResource(R.string.font_family)) }
				itemsIndexed(choices) { index, choice ->
					FontChoiceItem(
						choice = choice,
						index = index,
						count = choices.size,
						selected = choice.familyName == prefsManager.textFontFamily.value.ifEmpty { null },
						onClick = {
							prefsManager.textFontFamily.value = choice.familyName.orEmpty()
							prefsManager.textWeight.value = prefsManager.getFontWeight().toFloat()
						},
					)
				}
				if (choices.isEmpty()) {
					item {
						Text(stringResource(R.string.font_no_results), style = MaterialTheme.typography.bodySmall)
					}
				}
			}
		}
	}
}

@Composable
private fun FontChoiceItem(
	choice: FontChoice,
	index: Int,
	count: Int,
	selected: Boolean,
	onClick: () -> Unit,
) {
	val typeface =
		remember(choice.familyName) {
			AndroidTypeface.create(choice.familyName, AndroidTypeface.NORMAL)
		}

	SegmentedRow(
		selected = selected,
		onClick = onClick,
		index = index,
		count = count,
		leadingContent = { RadioButton(selected = selected, onClick = null) },
	) {
		Text(choice.label, fontFamily = FontFamily(Typeface(typeface)))
	}
}

private data class FontChoice(
	val label: String,
	val familyName: String? = null,
)
