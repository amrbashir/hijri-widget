package me.amrbashir.hijriwidget.preference_activity.screens.preferences

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.NearMe
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import me.amrbashir.hijriwidget.R
import me.amrbashir.hijriwidget.SavedLocation
import me.amrbashir.hijriwidget.getCurrentLocation
import me.amrbashir.hijriwidget.hasCoarseLocationPermission
import me.amrbashir.hijriwidget.isLocationEnabled
import me.amrbashir.hijriwidget.logException
import me.amrbashir.hijriwidget.preference_activity.LocalAppBarTitle
import me.amrbashir.hijriwidget.preference_activity.animatedContentComposable
import me.amrbashir.hijriwidget.preference_activity.composables.CityPicker
import me.amrbashir.hijriwidget.preference_activity.composables.PreferenceScreenLayout
import me.amrbashir.hijriwidget.preference_activity.composables.ScrollableScreenColumn
import me.amrbashir.hijriwidget.preference_activity.composables.ui.AnimatedText
import me.amrbashir.hijriwidget.preference_activity.composables.ui.SegmentedListGroup
import me.amrbashir.hijriwidget.preference_activity.composables.ui.SegmentedRow
import me.amrbashir.hijriwidget.rememberRecheckedOnResume
import me.amrbashir.hijriwidget.saveAndRefresh

private const val LOCATION_DESTINATION = "/preferences/day-start/location"

fun NavGraphBuilder.locationDestination() {
	animatedContentComposable(route = LOCATION_DESTINATION) { LocationScreen() }
}

fun NavController.navigateToLocation() {
	navigate(route = LOCATION_DESTINATION)
}

@Composable
fun LocationScreen() {
	val appBarTitle = LocalAppBarTitle.current
	val title = stringResource(R.string.location_title)
	DisposableEffect(appBarTitle, title) {
		val previousTitle = appBarTitle.value
		appBarTitle.value = title
		onDispose { appBarTitle.value = previousTitle }
	}

	val context = LocalContext.current
	val state = rememberLocationSettingsState()
	val deviceSelected = state.location != null && SavedLocation.useDeviceLocation
	val citySelected = state.location != null && !SavedLocation.useDeviceLocation
	var attemptedDevice by rememberSaveable { mutableStateOf(false) }

	var pickingCity by rememberSaveable { mutableStateOf(false) }
	if (pickingCity) {
		CityPicker(onDismiss = { pickingCity = false }, onSelect = { city ->
			SavedLocation.useDeviceLocation = false
			city.location(context).saveAndRefresh(context)
			state.clearFeedback()
			attemptedDevice = false
			pickingCity = false
		})
	}

	PreferenceScreenLayout {
		ScrollableScreenColumn(
			modifier = Modifier.fillMaxSize(),
			verticalArrangement = Arrangement.spacedBy(24.dp),
		) {
			ActiveLocation(
				location = state.location,
				deviceSelected = deviceSelected,
				usingLastSavedPlace = deviceSelected && state.status.action != null && !state.fetching,
			)

			SegmentedListGroup(
				label = stringResource(R.string.location_source_title),
				modifier = Modifier.selectableGroup(),
			) {
				DeviceLocationRow(
					selected = deviceSelected,
					fetching = state.fetching,
					feedback = state.status.takeIf { attemptedDevice || deviceSelected },
					onClick = {
						attemptedDevice = true
						state.requestLocation()
					},
				)
				CityLocationRow(selected = citySelected, onClick = { pickingCity = true })
			}
		}
	}
}

@Composable
private fun ActiveLocation(
	location: SavedLocation?,
	deviceSelected: Boolean,
	usingLastSavedPlace: Boolean,
) {
	Card(
		modifier = Modifier.fillMaxWidth(),
		shape = MaterialTheme.shapes.extraLarge,
		colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
	) {
		Row(
			modifier = Modifier.padding(20.dp),
			horizontalArrangement = Arrangement.spacedBy(12.dp),
			verticalAlignment = Alignment.CenterVertically,
		) {
			Icon(Icons.Outlined.LocationOn, contentDescription = null)
			Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
				AnimatedText(
					text = location?.displayName() ?: stringResource(R.string.location_no_place),
					style = MaterialTheme.typography.titleLargeEmphasized,
				)
				AnimatedText(
					text =
						stringResource(
							when {
								location == null -> R.string.day_start_location_needed_title
								usingLastSavedPlace -> R.string.location_saved_device
								deviceSelected -> R.string.location_device_source
								else -> R.string.location_selected_city
							},
						),
					style = MaterialTheme.typography.bodyMedium,
				)
			}
		}
	}
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun DeviceLocationRow(
	selected: Boolean,
	fetching: Boolean,
	feedback: LocationPermissionStatus?,
	onClick: () -> Unit,
) {
	val message = feedback?.message
	val action = feedback?.action
	SegmentedRow(
		label = stringResource(R.string.location_use_device),
		icon = Icons.Outlined.NearMe,
		index = 0,
		count = 2,
		selected = selected,
		onClick = onClick,
		trailingContent =
			if (selected) {
				{ Icon(Icons.Outlined.Check, contentDescription = null) }
			} else {
				null
			},
		supportingContent = {
			when {
				fetching -> {
					Row(
						horizontalArrangement = Arrangement.spacedBy(8.dp),
						verticalAlignment = Alignment.CenterVertically,
					) {
						LoadingIndicator(modifier = Modifier.size(22.dp))
						Text(stringResource(R.string.day_start_location_finding))
					}
				}
				message != null -> {
					Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
						Text(stringResource(message))
						if (action != null) {
							Text(
								text = stringResource(action),
								style = MaterialTheme.typography.labelLarge,
								color = MaterialTheme.colorScheme.primary,
							)
						}
					}
				}
				else -> Text(stringResource(R.string.location_approximate_description))
			}
		},
	)
}

@Composable
private fun CityLocationRow(
	selected: Boolean,
	onClick: () -> Unit,
) {
	val cityAction = if (selected) R.string.location_change_city else R.string.location_choose_city
	SegmentedRow(
		label = stringResource(cityAction),
		icon = Icons.Outlined.Search,
		index = 1,
		count = 2,
		selected = selected,
		onClick = onClick,
		description = stringResource(R.string.location_offline_city_description),
		trailingContent = {
			Icon(
				if (selected) Icons.Outlined.Check else Icons.AutoMirrored.Outlined.KeyboardArrowRight,
				contentDescription = null,
			)
		},
	)
}

private enum class LocationPermissionStatus {
	Ready,
	NotAllowed,
	Denied,
	Blocked,
	Off,
	NotFound,
	;

	@get:StringRes
	val message: Int?
		get() =
			when (this) {
				Ready -> null
				NotAllowed -> R.string.location_permission_description
				Denied -> R.string.location_denied_city_option
				Blocked -> R.string.location_blocked_city_option
				Off -> R.string.day_start_location_off_message
				NotFound -> R.string.location_failed_city_option
			}

	@get:StringRes
	val action: Int?
		get() =
			when (this) {
				Ready -> null
				NotAllowed, Denied -> R.string.day_start_allow_location
				Blocked -> R.string.day_start_open_settings
				Off -> R.string.day_start_turn_on_location
				NotFound -> R.string.day_start_try_again
			}
}

private enum class LocationFetchStatus { Idle, Fetching, Failed, Denied, Blocked }

private class LocationSettingsState(
	val location: SavedLocation?,
	val status: LocationPermissionStatus,
	val fetching: Boolean,
	val requestLocation: () -> Unit,
	val clearFeedback: () -> Unit,
)

@Composable
private fun rememberLocationSettingsState(): LocationSettingsState {
	val context = LocalContext.current
	val activity = LocalActivity.current
	val coroutineScope = rememberCoroutineScope()

	val location = SavedLocation.current

	var fetchStatus by remember { mutableStateOf(LocationFetchStatus.Idle) }

	val granted = rememberRecheckedOnResume { hasCoarseLocationPermission(context) }
	val locationEnabled = rememberRecheckedOnResume { isLocationEnabled(context) }

	val status =
		when {
			!granted && fetchStatus == LocationFetchStatus.Blocked -> LocationPermissionStatus.Blocked
			!granted && fetchStatus == LocationFetchStatus.Denied -> LocationPermissionStatus.Denied
			!granted -> LocationPermissionStatus.NotAllowed
			!locationEnabled -> LocationPermissionStatus.Off
			fetchStatus == LocationFetchStatus.Failed -> LocationPermissionStatus.NotFound
			else -> LocationPermissionStatus.Ready
		}

	fun fetchLocation() {
		val activity = activity as? ComponentActivity ?: return
		if (fetchStatus == LocationFetchStatus.Fetching) return
		fetchStatus = LocationFetchStatus.Fetching
		coroutineScope.launch {
			val fetched =
				try {
					getCurrentLocation(activity)
				} catch (e: CancellationException) {
					fetchStatus = LocationFetchStatus.Idle
					throw e
				} catch (e: Exception) {
					logException(e)
					null
				}

			// Without a rationale to show after a denial, Android won't show the prompt again
			val permission = Manifest.permission.ACCESS_COARSE_LOCATION
			val canAskAgain = ActivityCompat.shouldShowRequestPermissionRationale(activity, permission)

			fetchStatus =
				when {
					fetched != null -> LocationFetchStatus.Idle
					hasCoarseLocationPermission(activity) -> LocationFetchStatus.Failed
					!canAskAgain -> LocationFetchStatus.Blocked
					else -> LocationFetchStatus.Denied
				}
		}
	}

	val settingsLauncher =
		rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
			if (hasCoarseLocationPermission(context) && isLocationEnabled(context)) fetchLocation()
		}

	fun openAppSettings() {
		val packageUri = Uri.fromParts("package", context.packageName, null)
		settingsLauncher.launch(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, packageUri))
	}

	fun openLocationSettings() {
		settingsLauncher.launch(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS))
	}

	fun requestLocation() {
		if (fetchStatus == LocationFetchStatus.Fetching) return
		when (status) {
			LocationPermissionStatus.Ready -> fetchLocation()
			LocationPermissionStatus.NotAllowed,
			LocationPermissionStatus.Denied,
			LocationPermissionStatus.NotFound,
			-> fetchLocation()
			LocationPermissionStatus.Blocked -> openAppSettings()
			LocationPermissionStatus.Off -> openLocationSettings()
		}
	}

	LaunchedEffect(granted, locationEnabled) {
		if (granted && locationEnabled && SavedLocation.useDeviceLocation) fetchLocation()
	}

	return LocationSettingsState(
		location,
		status,
		fetchStatus == LocationFetchStatus.Fetching,
		::requestLocation,
		clearFeedback = { fetchStatus = LocationFetchStatus.Idle },
	)
}
