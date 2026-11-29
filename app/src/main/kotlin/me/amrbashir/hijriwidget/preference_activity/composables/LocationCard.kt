package me.amrbashir.hijriwidget.preference_activity.composables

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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.LocationOff
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState
import kotlinx.coroutines.launch
import me.amrbashir.hijriwidget.R
import me.amrbashir.hijriwidget.SavedLocation
import me.amrbashir.hijriwidget.getCurrentLocation
import me.amrbashir.hijriwidget.hasCoarseLocationPermission
import me.amrbashir.hijriwidget.isLocationEnabled

private enum class LocationStatus {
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
				Ready, NotAllowed -> null
				Blocked -> R.string.day_start_location_blocked_message
				Off -> R.string.day_start_location_off_message
				NotFound -> R.string.day_start_location_failed_message
			}

	@get:StringRes
	val messageWithSaved: Int?
		get() =
			when (this) {
				Ready, NotFound -> null
				NotAllowed -> R.string.day_start_location_stale_not_allowed
				Blocked -> R.string.day_start_location_stale_blocked
				Off -> R.string.day_start_location_stale_off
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

private enum class FetchStatus { Idle, Fetching, Failed, Blocked }

private class LocationCardState(
	val location: SavedLocation?,
	val status: LocationStatus,
	val fetching: Boolean,
	val fix: () -> Unit,
)

@Composable
internal fun LocationCard() {
	val state = rememberLocationCardState()
	val message = if (state.location != null) state.status.messageWithSaved else state.status.message
	val (container, accent) = locationColors(state)

	Card(
		modifier = Modifier.fillMaxWidth(),
		shape = RoundedCornerShape(20.dp),
		colors = CardDefaults.cardColors(container, contentColorFor(container)),
	) {
		Row(
			modifier = Modifier.padding(16.dp),
			horizontalArrangement = Arrangement.spacedBy(12.dp),
		) {
			LocationIcon(state = state, tint = accent)

			Column(
				modifier = Modifier.weight(1F),
				verticalArrangement = Arrangement.spacedBy(2.dp),
			) {
				LocationTitle(state = state)

				message?.let {
					Text(stringResource(it), style = MaterialTheme.typography.bodyMedium)
				}

				state.status.action?.let {
					Button(
						onClick = state.fix,
						colors = ButtonDefaults.buttonColors(accent, contentColorFor(accent)),
						modifier = Modifier.align(Alignment.End).padding(top = 10.dp),
					) {
						Text(stringResource(it))
					}
				}
			}

			val searching = state.fetching || state.location == null
			if (state.status == LocationStatus.Ready && searching) {
				CircularProgressIndicator(
					modifier = Modifier.size(20.dp),
					color = accent,
					strokeWidth = 2.dp,
				)
			}
		}
	}
}

@Composable
private fun rememberLocationCardState(): LocationCardState {
	val context = LocalContext.current
	val activity = LocalActivity.current
	val coroutineScope = rememberCoroutineScope()

	val location = SavedLocation.current

	var fetchStatus by remember { mutableStateOf(FetchStatus.Idle) }

	val granted = rememberRecheckedOnResume { hasCoarseLocationPermission(context) }
	val locationEnabled = rememberRecheckedOnResume { isLocationEnabled(context) }

	val status =
		when {
			!granted && fetchStatus == FetchStatus.Blocked -> LocationStatus.Blocked
			!granted -> LocationStatus.NotAllowed
			!locationEnabled -> LocationStatus.Off
			fetchStatus == FetchStatus.Failed && location == null -> LocationStatus.NotFound
			else -> LocationStatus.Ready
		}

	fun fetchLocation() {
		val activity = activity as? ComponentActivity ?: return
		coroutineScope.launch {
			fetchStatus = FetchStatus.Fetching

			val fetched = getCurrentLocation(activity)

			// Without a rationale to show after a denial, Android won't show the prompt again
			val permission = Manifest.permission.ACCESS_COARSE_LOCATION
			val canAskAgain = ActivityCompat.shouldShowRequestPermissionRationale(activity, permission)

			fetchStatus =
				when {
					fetched != null -> FetchStatus.Idle
					hasCoarseLocationPermission(activity) -> FetchStatus.Failed
					!canAskAgain -> FetchStatus.Blocked
					else -> FetchStatus.Idle
				}
		}
	}

	val settingsLauncher =
		rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
			if (hasCoarseLocationPermission(context)) fetchLocation()
		}

	fun fix() {
		if (fetchStatus == FetchStatus.Fetching) return
		when (status) {
			LocationStatus.Ready -> {}
			LocationStatus.NotAllowed, LocationStatus.NotFound -> fetchLocation()
			LocationStatus.Blocked -> {
				val packageUri = Uri.fromParts("package", context.packageName, null)
				settingsLauncher.launch(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, packageUri))
			}
			LocationStatus.Off -> settingsLauncher.launch(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS))
		}
	}

	LaunchedEffect(granted, locationEnabled) {
		if (granted && locationEnabled && location == null) fetchLocation()
	}

	return LocationCardState(location, status, fetchStatus == FetchStatus.Fetching, ::fix)
}

@Composable
private fun <T> rememberRecheckedOnResume(check: () -> T): T {
	val lifecycleState by LocalLifecycleOwner.current.lifecycle.currentStateAsState()
	return remember(lifecycleState) { check() }
}

/** The card's container color, and the accent used for its icon, spinner and button */
@Composable
private fun locationColors(state: LocationCardState): Pair<Color, Color> {
	val scheme = MaterialTheme.colorScheme

	return when {
		!state.status.isProblem -> CardDefaults.cardColors().containerColor to scheme.primary
		state.location != null -> scheme.tertiaryContainer to scheme.tertiary
		state.status == LocationStatus.NotAllowed -> scheme.primaryContainer to scheme.primary
		else -> scheme.errorContainer to scheme.error
	}
}

@Composable
private fun LocationIcon(
	state: LocationCardState,
	tint: Color,
) {
	val icon =
		when {
			!state.status.isProblem -> Icons.Outlined.LocationOn
			state.location != null -> Icons.Outlined.WarningAmber
			state.status == LocationStatus.NotAllowed -> Icons.Outlined.LocationOn
			state.status == LocationStatus.Off -> Icons.Outlined.LocationOff
			else -> Icons.Outlined.WarningAmber
		}

	Icon(icon, contentDescription = null, tint = tint)
}

@Composable
private fun LocationTitle(state: LocationCardState) {
	val style = MaterialTheme.typography.titleSmall
	val location = state.location

	if (location == null) {
		Text(stringResource(state.status.title), style = style)
		return
	}

	val place =
		location.name ?: stringResource(
			R.string.day_start_coordinates,
			"%.2f".format(location.latitude),
			"%.2f".format(location.longitude),
		)

	val template = stringResource(R.string.day_start_location_times_for)
	val (before, after) = template.split("%1\$s", limit = 2)

	val title =
		buildAnnotatedString {
			append(before)
			withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(place) }
			append(after)
		}

	Text(title, style = style)
}
