package me.amrbashir.hijriwidget.preference_activity.composables

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.navigation.compose.currentBackStackEntryAsState
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import me.amrbashir.hijriwidget.android.AlarmReceiver
import me.amrbashir.hijriwidget.preference_activity.LocalAppBarTitleSlot
import me.amrbashir.hijriwidget.preference_activity.LocalNavController
import me.amrbashir.hijriwidget.preference_activity.LocalSelectedWidget
import me.amrbashir.hijriwidget.preference_activity.darkLightContainerColor
import me.amrbashir.hijriwidget.widget.HijriWidget

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopAppBar(scrollBehavior: TopAppBarScrollBehavior) {
	val containerColor = MaterialTheme.colorScheme.darkLightContainerColor
	val entry by LocalNavController.current.currentBackStackEntryAsState()
	val title = LocalAppBarTitleSlot.current[entry].orEmpty()

	LargeFlexibleTopAppBar(
		title = { Text(title) },
		colors =
			TopAppBarDefaults.topAppBarColors(
				containerColor = containerColor,
				scrolledContainerColor = containerColor,
			),
		scrollBehavior = scrollBehavior,
	)
}

/** Saves the selected widget's preferences and updates it, then calls [onSave] */
@Composable
fun rememberSaveAction(onSave: suspend () -> Unit): () -> Unit {
	val context = LocalContext.current
	val widget = LocalSelectedWidget.current
	val coroutineScope = rememberCoroutineScope()
	val haptics = LocalHapticFeedback.current

	return {
		coroutineScope.launch {
			// Leaving the screen right after saving must not cancel it midway
			withContext(NonCancellable) {
				widget.prefsManager.save(context, widget.id)
				HijriWidget().update(context, widget.id)
				AlarmReceiver.scheduleNextUpdate(context)
			}
			haptics.performHapticFeedback(HapticFeedbackType.Confirm)
			onSave()
		}
	}
}
