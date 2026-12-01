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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.NearMe
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.semantics.Role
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
import me.amrbashir.hijriwidget.preference_activity.LocalAppBarTitle
import me.amrbashir.hijriwidget.preference_activity.animatedContentComposable
import me.amrbashir.hijriwidget.preference_activity.composables.CityPicker
import me.amrbashir.hijriwidget.preference_activity.composables.PreferenceScreenLayout
import me.amrbashir.hijriwidget.preference_activity.composables.ScrollableScreenColumn
import me.amrbashir.hijriwidget.preference_activity.composables.ui.Item
import me.amrbashir.hijriwidget.preference_activity.composables.ui.ItemGroup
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
internal fun LocationScreen() {
	val appBarTitle = LocalAppBarTitle.current
	val title = stringResource(R.string.location_title)
	DisposableEffect(appBarTitle, title) {
		val previousTitle = appBarTitle.value
		appBarTitle.value = title
		onDispose { appBarTitle.value = previousTitle }
	}

	val context = LocalContext.current
	val state = rememberLocationSettingsState()

	var pickingCity by rememberSaveable { mutableStateOf(false) }
	if (pickingCity) {
		CityPicker(onDismiss = { pickingCity = false }, onSelect = { city ->
			SavedLocation.useDeviceLocation = false
			city.location(context).saveAndRefresh(context)
			pickingCity = false
		})
	}

	PreferenceScreenLayout {
		ScrollableScreenColumn(
			modifier = Modifier.fillMaxSize(),
			verticalArrangement = Arrangement.spacedBy(24.dp),
		) {
			if (state.status.isProblem) {
				ItemGroup {
					Item(
						label = stringResource(state.status.title),
						description = state.status.message?.let { stringResource(it) },
						icon = {
							Icon(
								Icons.Outlined.WarningAmber,
								contentDescription = null,
								tint = MaterialTheme.colorScheme.error,
							)
						},
						content = {
							state.status.action?.let { action ->
								TextButton(
									onClick = state.requestLocation,
									enabled = !state.fetching,
								) { Text(stringResource(action)) }
							}
						},
					)
				}
			}

			ItemGroup {
				UseCurrentLocationItem(
					location = state.location,
					fetching = state.fetching,
					onEnable = state.requestLocation,
				)

				SearchCityItem(
					location = state.location.takeUnless { SavedLocation.useDeviceLocation },
					onClick = { pickingCity = true },
				)
			}
		}
	}
}

@Composable
private fun UseCurrentLocationItem(
	location: SavedLocation?,
	fetching: Boolean,
	onEnable: () -> Unit,
) {
	Item(
		label = stringResource(R.string.location_use_current),
		modifier =
			Modifier.toggleable(
				value = SavedLocation.useDeviceLocation,
				role = Role.Switch,
				onValueChange = { enabled ->
					if (enabled) {
						onEnable()
					} else {
						SavedLocation.useDeviceLocation = false
					}
				},
			),
		descriptionContent = {
			if (fetching) {
				LocationLoadingDescription()
			} else if (SavedLocation.useDeviceLocation) {
				location?.let {
					Text(
						text = it.displayName(),
						style = MaterialTheme.typography.bodyMedium,
						color = MaterialTheme.colorScheme.onSurfaceVariant,
					)
				}
			}
		},
		icon = Icons.Outlined.NearMe,
		verticalAlignment = Alignment.CenterVertically,
		endContent = {
			Switch(
				checked = SavedLocation.useDeviceLocation,
				onCheckedChange = null,
			)
		},
	)
}

@Composable
private fun LocationLoadingDescription() {
	Row(
		horizontalArrangement = Arrangement.spacedBy(8.dp),
		verticalAlignment = Alignment.CenterVertically,
	) {
		CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp)
		Text(
			text = stringResource(R.string.day_start_location_finding),
			style = MaterialTheme.typography.bodyMedium,
			color = MaterialTheme.colorScheme.onSurfaceVariant,
		)
	}
}

@Composable
private fun SearchCityItem(
	location: SavedLocation?,
	onClick: () -> Unit,
) {
	Item(
		label = stringResource(R.string.location_search_city),
		description = location?.displayName(),
		icon = Icons.Outlined.Search,
		verticalAlignment = Alignment.CenterVertically,
		onClick = onClick,
		endContent = {
			Icon(
				Icons.AutoMirrored.Outlined.KeyboardArrowRight,
				contentDescription = null,
			)
		},
	)
}

private enum class LocationPermissionStatus {
	Ready,
	NotAllowed,
	Blocked,
	Off,
	NotFound,
	;

	@get:StringRes
	val title: Int
		get() =
			when (this) {
				Ready -> R.string.day_start_location_finding
				NotAllowed -> R.string.day_start_location_needed_title
				Blocked -> R.string.day_start_location_blocked_title
				Off -> R.string.day_start_location_off_title
				NotFound -> R.string.day_start_location_failed_title
			}

	@get:StringRes
	val message: Int?
		get() =
			when (this) {
				Ready -> null
				NotAllowed -> R.string.location_permission_description
				Blocked -> R.string.day_start_location_blocked_message
				Off -> R.string.day_start_location_off_message
				NotFound -> R.string.day_start_location_failed_message
			}

	@get:StringRes
	val action: Int?
		get() =
			when (this) {
				Ready -> null
				NotAllowed -> R.string.day_start_allow_location
				Blocked -> R.string.day_start_open_settings
				Off -> R.string.day_start_turn_on_location
				NotFound -> R.string.day_start_try_again
			}

	val isProblem: Boolean
		get() = action != null
}

private enum class LocationFetchStatus { Idle, Fetching, Failed, Blocked }

private class LocationSettingsState(
	val location: SavedLocation?,
	val status: LocationPermissionStatus,
	val fetching: Boolean,
	val requestLocation: () -> Unit,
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
			!granted -> LocationPermissionStatus.NotAllowed
			!locationEnabled -> LocationPermissionStatus.Off
			fetchStatus == LocationFetchStatus.Failed -> LocationPermissionStatus.NotFound
			else -> LocationPermissionStatus.Ready
		}

	fun fetchLocation() {
		val activity = activity as? ComponentActivity ?: return
		coroutineScope.launch {
			fetchStatus = LocationFetchStatus.Fetching

			val fetched =
				try {
					getCurrentLocation(activity)
				} catch (e: CancellationException) {
					fetchStatus = LocationFetchStatus.Idle
					throw e
				}

			// Without a rationale to show after a denial, Android won't show the prompt again
			val permission = Manifest.permission.ACCESS_COARSE_LOCATION
			val canAskAgain = ActivityCompat.shouldShowRequestPermissionRationale(activity, permission)

			fetchStatus =
				when {
					fetched != null -> LocationFetchStatus.Idle
					hasCoarseLocationPermission(activity) -> LocationFetchStatus.Failed
					!canAskAgain -> LocationFetchStatus.Blocked
					else -> LocationFetchStatus.Idle
				}
		}
	}

	val settingsLauncher =
		rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
			if (hasCoarseLocationPermission(context)) fetchLocation()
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
			LocationPermissionStatus.NotAllowed, LocationPermissionStatus.NotFound -> fetchLocation()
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
	)
}
