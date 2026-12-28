package me.amrbashir.hijriwidget.preference_activity.composables.ui

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.SearchBarValue
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSearchBarState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import me.amrbashir.hijriwidget.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PickerSearchField(
	state: TextFieldState,
	placeholder: String,
) {
	val keyboard = LocalSoftwareKeyboardController.current
	Surface(
		modifier = Modifier.fillMaxWidth(),
		shape = SearchBarDefaults.inputFieldShape,
		color = MaterialTheme.colorScheme.surfaceBright,
	) {
		SearchBarDefaults.InputField(
			textFieldState = state,
			// The results are always visible below the field, so there is nothing to expand.
			searchBarState = rememberSearchBarState(SearchBarValue.Expanded),
			onSearch = { keyboard?.hide() },
			modifier = Modifier.fillMaxWidth(),
			placeholder = { Text(placeholder) },
			leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
			trailingIcon = {
				if (state.text.isNotEmpty()) {
					IconButton(onClick = { state.clearText() }, shapes = IconButtonDefaults.shapes()) {
						Icon(Icons.Outlined.Close, contentDescription = stringResource(R.string.clear_search))
					}
				}
			},
		)
	}
}
