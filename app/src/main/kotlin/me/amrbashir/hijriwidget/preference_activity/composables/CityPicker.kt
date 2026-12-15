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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import me.amrbashir.hijriwidget.CityCatalog
import me.amrbashir.hijriwidget.OfflineCity
import me.amrbashir.hijriwidget.R
import me.amrbashir.hijriwidget.logException
import me.amrbashir.hijriwidget.preference_activity.composables.ui.SegmentedRow

private enum class CitySearchStatus { Loading, Ready, Failed }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun CityPicker(
	onDismiss: () -> Unit,
	onSelect: (OfflineCity) -> Unit,
) {
	val searchField = rememberTextFieldState()
	val query = searchField.text.toString()
	var cities by remember { mutableStateOf<List<OfflineCity>>(emptyList()) }
	var status by remember { mutableStateOf(CitySearchStatus.Loading) }
	var searchJob by remember { mutableStateOf<Job?>(null) }
	val scope = rememberCoroutineScope()
	val context = LocalContext.current
	val configuration = LocalConfiguration.current

	fun search() {
		searchJob?.cancel()
		status = CitySearchStatus.Loading
		val searchQuery = query
		searchJob =
			scope.launch {
				try {
					delay(200)
					cities = CityCatalog.search(context, searchQuery)
					status = CitySearchStatus.Ready
				} catch (e: CancellationException) {
					throw e
				} catch (e: Exception) {
					logException(e)
					status = CitySearchStatus.Failed
				}
			}
	}

	LaunchedEffect(query, configuration) {
		search()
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
			CitySearchField(state = searchField)

			CitySearchResults(status = status, cities = cities, onRetry = ::search, onSelect = onSelect)
		}
	}
}

@Composable
private fun CitySearchField(state: TextFieldState) {
	val keyboard = LocalSoftwareKeyboardController.current

	OutlinedTextField(
		state = state,
		lineLimits = TextFieldLineLimits.SingleLine,
		keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
		onKeyboardAction = { keyboard?.hide() },
		shape = MaterialTheme.shapes.extraLarge,
		placeholder = { Text(stringResource(R.string.city_search)) },
		leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
		trailingIcon = {
			if (state.text.isNotEmpty()) {
				ClearCitySearchButton(onClick = { state.clearText() })
			}
		},
		modifier = Modifier.fillMaxWidth(),
	)
}

@Composable
private fun ClearCitySearchButton(onClick: () -> Unit) {
	IconButton(onClick = onClick) {
		Icon(
			imageVector = Icons.Outlined.Close,
			contentDescription = stringResource(R.string.clear_city_search),
		)
	}
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ColumnScope.CitySearchResults(
	status: CitySearchStatus,
	cities: List<OfflineCity>,
	onRetry: () -> Unit,
	onSelect: (OfflineCity) -> Unit,
) {
	Box(
		modifier = Modifier.fillMaxWidth().weight(1F),
		contentAlignment = Alignment.Center,
	) {
		when {
			status == CitySearchStatus.Loading -> LoadingIndicator()
			status == CitySearchStatus.Failed -> CitySearchRetry(onRetry = onRetry)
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
private fun CitySearchRetry(onRetry: () -> Unit) {
	TextButton(onClick = onRetry) {
		Text(text = stringResource(R.string.day_start_try_again))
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
