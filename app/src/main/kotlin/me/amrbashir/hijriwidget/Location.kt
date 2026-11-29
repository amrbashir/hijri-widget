package me.amrbashir.hijriwidget

import android.Manifest
import android.content.Context
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.os.Build
import android.os.CancellationSignal
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.core.content.edit
import androidx.core.content.getSystemService
import androidx.core.location.LocationManagerCompat
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import me.amrbashir.hijriwidget.android.AlarmReceiver
import me.amrbashir.hijriwidget.android.HijriWidgetApp
import me.amrbashir.hijriwidget.widget.HijriWidget
import java.util.Locale
import kotlin.math.roundToLong
import kotlin.time.Duration.Companion.seconds

data class SavedLocation(
	val latitude: Double,
	val longitude: Double,
	val name: String?,
) {
	fun save() {
		prefs.edit {
			putLong(LATITUDE, latitude.toRawBits())
			putLong(LONGITUDE, longitude.toRawBits())
			putString(NAME, name)
		}
		state.value = this
	}

	companion object {
		private const val LATITUDE = "LOCATION_LATITUDE"
		private const val LONGITUDE = "LOCATION_LONGITUDE"
		private const val NAME = "LOCATION_NAME"

		private lateinit var prefs: SharedPreferences

		private val state by lazy { mutableStateOf(read()) }

		fun init(context: Context) {
			prefs = context.applicationContext.getSharedPreferences(APP_PREFS_FILE, Context.MODE_PRIVATE)
		}

		/**
		 * The last location read while the app was open, shared by all widgets.
		 *
		 * Widgets can't read the location themselves, the location permission
		 * only covers the app while it's in use.
		 */
		val current: SavedLocation?
			get() = state.value

		private fun read(): SavedLocation? {
			if (!prefs.contains(LATITUDE) || !prefs.contains(LONGITUDE)) return null

			val latitude = Double.fromBits(prefs.getLong(LATITUDE, 0))
			val longitude = Double.fromBits(prefs.getLong(LONGITUDE, 0))
			val name = prefs.getString(NAME, null)

			return SavedLocation(latitude, longitude, name)
		}
	}
}

suspend fun getCurrentLocation(activity: ComponentActivity): SavedLocation? {
	if (!hasCoarseLocationPermission(activity)) {
		val granted = requestCoarseLocationPermission(activity)
		if (!granted) return null
	}

	return refreshSavedLocation(activity.applicationContext)
}

fun hasCoarseLocationPermission(context: Context): Boolean {
	val permission =
		ContextCompat.checkSelfPermission(
			context,
			Manifest.permission.ACCESS_COARSE_LOCATION,
		)
	return permission == PackageManager.PERMISSION_GRANTED
}

private suspend fun requestCoarseLocationPermission(activity: ComponentActivity): Boolean {
	val result = CompletableDeferred<Boolean>()

	val contract = ActivityResultContracts.RequestPermission()
	val launcher =
		activity.activityResultRegistry.register("location", contract) { result.complete(it) }

	try {
		launcher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
		return result.await()
	} finally {
		launcher.unregister()
	}
}

private suspend fun refreshSavedLocation(context: Context): SavedLocation? {
	val location = currentCoarseLocation(context) ?: return null

	val latitude = location.latitude.roundToKilometer()
	val longitude = location.longitude.roundToKilometer()

	return saveLocation(context, latitude, longitude)
}

private suspend fun currentCoarseLocation(context: Context): Location? {
	val manager = context.getSystemService<LocationManager>() ?: return null
	val provider =
		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
			LocationManager.FUSED_PROVIDER
		} else {
			LocationManager.NETWORK_PROVIDER
		}

	val result = CompletableDeferred<Location?>()
	val signal = CancellationSignal()

	try {
		LocationManagerCompat.getCurrentLocation(manager, provider, signal, Runnable::run) {
			result.complete(it)
		}

		val current = withTimeoutOrNull(15.seconds) { result.await() }
		return current ?: manager.getLastKnownLocation(provider)
	} catch (_: SecurityException) {
		return null
	} finally {
		signal.cancel()
	}
}

private fun Double.roundToKilometer() = (this * 100).roundToLong() / 100.0

private suspend fun saveLocation(
	context: Context,
	latitude: Double,
	longitude: Double,
): SavedLocation {
	val old = SavedLocation.current
	val moved = old == null || old.latitude != latitude || old.longitude != longitude
	if (!moved && old.name != null) return old

	val name = placeName(context, latitude, longitude)
	val location = SavedLocation(latitude, longitude, name)

	location.save()

	if (moved) {
		runCatching { HijriWidget.refreshAll(context) }.onFailure(logException)
		runCatching { AlarmReceiver.scheduleNextUpdate(context) }.onFailure(logException)
	}

	return location
}

/**
 * Uses the device's geocoder, which may look the location up online (e.g. Google on most phones).
 */
private suspend fun placeName(
	context: Context,
	latitude: Double,
	longitude: Double,
): String? {
	if (!Geocoder.isPresent()) return null

	val geocoder = Geocoder(context, Locale.getDefault())

	@Suppress("DEPRECATION")
	val addresses =
		withContext(Dispatchers.IO) {
			runCatching { geocoder.getFromLocation(latitude, longitude, 1) }
		}.onFailure(logException).getOrNull()

	val address = addresses?.firstOrNull() ?: return null

	return address.locality ?: address.subAdminArea ?: address.adminArea ?: address.countryName
}

fun refreshSavedLocationInBackground(context: Context) {
	val appContext = context.applicationContext
	if (!hasCoarseLocationPermission(appContext)) return

	HijriWidgetApp.scope.launch {
		runCatching { refreshSavedLocation(appContext) }.onFailure(logException)
	}
}

fun isLocationEnabled(context: Context): Boolean {
	val locationManager = context.getSystemService<LocationManager>() ?: return false
	return LocationManagerCompat.isLocationEnabled(locationManager)
}
