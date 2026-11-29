package me.amrbashir.hijriwidget.widget

import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import me.amrbashir.hijriwidget.PreferencesManager
import me.amrbashir.hijriwidget.preference_activity.PreferenceActivityTheme
import me.amrbashir.hijriwidget.preference_activity.PreferencesProvider
import me.amrbashir.hijriwidget.preference_activity.PreferencesScaffold
import me.amrbashir.hijriwidget.preference_activity.changeLauncherIcon
import me.amrbashir.hijriwidget.preference_activity.composables.WidgetSheet
import me.amrbashir.hijriwidget.preference_activity.screens.preferences.PREFERENCES_DESTINATION
import me.amrbashir.hijriwidget.refreshSavedLocationInBackground

class WidgetConfigurationActivity : ComponentActivity() {
	// Get the App Widget ID from the intent that launched the activity
	private val appWidgetId: Int by lazy {
		intent?.extras?.getInt(
			AppWidgetManager.EXTRA_APPWIDGET_ID,
			AppWidgetManager.INVALID_APPWIDGET_ID,
		) ?: AppWidgetManager.INVALID_APPWIDGET_ID
	}

	override fun onStart() {
		super.onStart()
		refreshSavedLocationInBackground(this)
	}

	override fun onCreate(savedInstanceState: Bundle?) {
		super.onCreate(savedInstanceState)
		enableEdgeToEdge()

		// Set the activity result to RESULT_CANCELED.
		//
		// This way, if the user backs out of the activity before reaching the end,
		// the system notifies the app widget host that the configuration is canceled
		// and the host doesn't add the widget:
		val resultValue = Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
		setResult(RESULT_CANCELED, resultValue)

		if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID) {
			finish()
			return
		}

		setContent {
			PreferenceActivityTheme {
				PreferencesProvider(appWidgetId = appWidgetId, loading = {}) {
					WidgetSheet(
						onDismiss = { finish() },
						onSave = {
							// Unlike the main activity, nothing else updates the launcher icon after this one
							val context = this@WidgetConfigurationActivity
							changeLauncherIcon(context, PreferencesManager.loadFirstOrDefault(context))

							val res = Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
							setResult(RESULT_OK, res)
						},
					) {
						PreferencesScaffold(startDestination = PREFERENCES_DESTINATION, showMainNavigation = false)
					}
				}
			}
		}
	}
}
