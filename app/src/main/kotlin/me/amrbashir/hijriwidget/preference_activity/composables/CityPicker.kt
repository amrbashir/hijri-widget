package me.amrbashir.hijriwidget.preference_activity.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import me.amrbashir.hijriwidget.CityCatalog
import me.amrbashir.hijriwidget.OfflineCity
import me.amrbashir.hijriwidget.R
import me.amrbashir.hijriwidget.preference_activity.composables.ui.PickerSearchField
import me.amrbashir.hijriwidget.preference_activity.composables.ui.SegmentedRow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CityPicker(
	onDismiss: () -> Unit,
	onSelect: (OfflineCity) -> Unit,
) {
	val searchField = rememberTextFieldState()
	val query = searchField.text.toString()
	val context = LocalContext.current
	val configuration = LocalConfiguration.current

	// Null while searching
	val cities by produceState<List<OfflineCity>?>(null, query, configuration) {
		value = null
		// Wait until the user stops typing. A new query cancels this search.
		delay(200)
		value = withContext(Dispatchers.Default) { CityCatalog.search(context, query) }
	}

	ModalBottomSheet(
		onDismissRequest = onDismiss,
		sheetState =
			rememberBottomSheetState(
				initialValue = SheetValue.Hidden,
				enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
			),
	) {
		Column(
			modifier = Modifier.fillMaxWidth().fillMaxHeight(0.85F).padding(horizontal = 20.dp),
			verticalArrangement = Arrangement.spacedBy(12.dp),
		) {
			PickerSearchField(state = searchField, placeholder = stringResource(R.string.city_search))

			CitySearchResults(cities = cities, onSelect = onSelect)
		}
	}
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ColumnScope.CitySearchResults(
	cities: List<OfflineCity>?,
	onSelect: (OfflineCity) -> Unit,
) {
	Box(
		modifier = Modifier.fillMaxWidth().weight(1F),
		contentAlignment = Alignment.Center,
	) {
		when {
			cities == null -> LoadingIndicator()
			cities.isEmpty() -> CitySearchNoResults()
			else -> {
				LazyColumn(
					modifier = Modifier.fillMaxSize(),
					verticalArrangement = Arrangement.spacedBy(2.dp),
				) {
					itemsIndexed(cities, key = { _, city -> city.id }) { index, city ->
						CityRow(city = city, index = index, count = cities.size, onClick = { onSelect(city) })
					}
				}
			}
		}
	}
}

@Composable
private fun CitySearchNoResults() {
	Text(
		text = stringResource(R.string.city_no_results),
		textAlign = TextAlign.Center,
	)
}

@Composable
private fun CityRow(
	city: OfflineCity,
	index: Int,
	count: Int,
	onClick: () -> Unit,
) {
	val context = LocalContext.current
	SegmentedRow(
		label = stringResource(city.nameRes),
		description = city.description(context),
		onClick = onClick,
		index = index,
		count = count,
	)
}
