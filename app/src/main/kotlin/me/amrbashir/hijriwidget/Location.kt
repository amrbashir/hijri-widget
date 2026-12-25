package me.amrbashir.hijriwidget

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.os.Build
import android.os.CancellationSignal
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.core.content.ContextCompat
import androidx.core.content.getSystemService
import androidx.core.location.LocationManagerCompat
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import me.amrbashir.hijriwidget.android.AlarmReceiver
import me.amrbashir.hijriwidget.android.HijriWidgetApp
import me.amrbashir.hijriwidget.widget.HijriWidget
import org.json.JSONObject
import java.io.IOException
import java.util.Locale
import kotlin.math.roundToLong
import kotlin.time.Duration.Companion.seconds

data class SavedLocation(
	val latitude: Double,
	val longitude: Double,
	val name: String?,
) {
	@Composable
	fun displayName(): String =
		name ?: stringResource(
			R.string.day_start_coordinates,
			"%.2f".format(latitude),
			"%.2f".format(longitude),
		)

	fun toJson(): JSONObject =
		JSONObject()
			.put(LATITUDE_KEY, latitude)
			.put(LONGITUDE_KEY, longitude)
			.put(NAME_KEY, name)

	companion object {
		private const val LATITUDE_KEY = "latitude"
		private const val LONGITUDE_KEY = "longitude"
		private const val NAME_KEY = "name"

		fun fromJson(json: JSONObject): SavedLocation =
			SavedLocation(
				latitude = json.getDouble(LATITUDE_KEY),
				longitude = json.getDouble(LONGITUDE_KEY),
				name = json.optString(NAME_KEY).takeIf { json.has(NAME_KEY) },
			)
	}
}

sealed interface WidgetLocation {
	data object Device : WidgetLocation

	data class Fixed(
		val location: SavedLocation,
	) : WidgetLocation

	fun toJson(): JSONObject =
		when (this) {
			Device -> JSONObject().put(SOURCE_KEY, DEVICE_SOURCE)
			is Fixed -> location.toJson().put(SOURCE_KEY, FIXED_SOURCE)
		}

	companion object {
		private const val SOURCE_KEY = "source"
		private const val DEVICE_SOURCE = "device"
		private const val FIXED_SOURCE = "fixed"

		fun fromJson(json: JSONObject): WidgetLocation =
			when (val source = json.getString(SOURCE_KEY)) {
				DEVICE_SOURCE -> Device
				FIXED_SOURCE -> Fixed(SavedLocation.fromJson(json))
				else -> error("Unknown widget location source: $source")
			}
	}
}

fun PreferencesManager.effectiveLocation(): SavedLocation? =
	when (val location = location.value) {
		WidgetLocation.Device -> AppPreferencesManager.deviceLocation.value
		is WidgetLocation.Fixed -> location.location
		null -> null
	}

private val locationRequest = SingleTaskRunner()
private val deviceLocationSaveDispatcher = Dispatchers.IO.limitedParallelism(1)

suspend fun getCurrentLocation(activity: ComponentActivity): SavedLocation? =
	locationRequest.run {
		if (!hasCoarseLocationPermission(activity)) {
			val granted = requestCoarseLocationPermission(activity)
			if (!granted) return@run null
		}
		updateDeviceLocation(activity.applicationContext)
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

private suspend fun updateDeviceLocation(context: Context): SavedLocation? {
	val location = currentCoarseLocation(context) ?: return null

	val latitude = location.latitude.roundToKilometer()
	val longitude = location.longitude.roundToKilometer()

	val deviceLocation = AppPreferencesManager.deviceLocation
	val last = deviceLocation.value
	if (last != null &&
		last.latitude == latitude &&
		last.longitude == longitude &&
		last.name != null
	) {
		return last
	}

	val saved = SavedLocation(latitude, longitude, placeName(context, latitude, longitude))
	if (saved == last) return saved

	return withContext(deviceLocationSaveDispatcher) {
		val previous = deviceLocation.value
		deviceLocation.value = saved
		val commit = runCatching { AppPreferencesManager.save(context) }
		if (!commit.getOrDefault(false)) {
			deviceLocation.value = previous
			logException(commit.exceptionOrNull() ?: IllegalStateException("Could not save device location"))
			return@withContext null
		}

		HijriWidgetApp.scope.launch {
			runCatching {
				for (id in HijriWidget.glanceIds(context)) {
					val preferences = PreferencesManager.load(context, id)
					if (preferences.location.value == WidgetLocation.Device) {
						HijriWidget.refresh(context, id)
					}
				}
			}.onFailure(logException)
			runCatching { AlarmReceiver.scheduleNextUpdate(context) }.onFailure(logException)
		}
		saved
	}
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

	val addresses =
		try {
			if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
				geocoder.getAddresses(latitude = latitude, longitude = longitude)
			} else {
				withContext(Dispatchers.IO) {
					@Suppress("DEPRECATION")
					geocoder.getFromLocation(latitude, longitude, 1)
				}
			}
		} catch (e: CancellationException) {
			throw e
		} catch (e: Exception) {
			logException(e)
			null
		}

	val address = addresses?.firstOrNull() ?: return null

	return address.locality ?: address.subAdminArea ?: address.adminArea ?: address.countryName
}

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
private suspend fun Geocoder.getAddresses(
	latitude: Double,
	longitude: Double,
): List<Address> {
	val result = CompletableDeferred<List<Address>>()
	getFromLocation(
		latitude,
		longitude,
		1,
		object : Geocoder.GeocodeListener {
			override fun onGeocode(addresses: MutableList<Address>) {
				result.complete(addresses)
			}

			override fun onError(errorMessage: String?) {
				result.completeExceptionally(IOException(errorMessage))
			}
		},
	)
	return result.await()
}

fun isLocationEnabled(context: Context): Boolean {
	val locationManager = context.getSystemService<LocationManager>() ?: return false
	return LocationManagerCompat.isLocationEnabled(locationManager)
}

/** Updates the cached fix asynchronously while an app activity is in use. */
suspend fun refreshDeviceLocation(context: Context) {
	if (locationRequest.isActive) return
	if (!hasCoarseLocationPermission(context) || !isLocationEnabled(context)) return

	val appContext = context.applicationContext
	val usesDeviceLocation =
		HijriWidget.glanceIds(appContext).any { id ->
			val preferences = PreferencesManager.load(appContext, id)
			preferences.location.value == WidgetLocation.Device
		}
	if (usesDeviceLocation && !locationRequest.isActive) {
		locationRequest.run { updateDeviceLocation(appContext) }
	}
}
