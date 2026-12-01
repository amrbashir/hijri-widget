package me.amrbashir.hijriwidget

import android.content.Context
import android.icu.text.DateFormat
import android.os.Build
import android.util.Log
import androidx.annotation.MainThread
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.glance.GlanceModifier
import androidx.glance.appwidget.cornerRadius
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hierarchy
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.job
import kotlinx.coroutines.withContext
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Date
import java.util.Locale

fun Char.isRtl(): Boolean =
	when (Character.getDirectionality(this)) {
		Character.DIRECTIONALITY_RIGHT_TO_LEFT,
		Character.DIRECTIONALITY_RIGHT_TO_LEFT_ARABIC,
		Character.DIRECTIONALITY_RIGHT_TO_LEFT_EMBEDDING,
		Character.DIRECTIONALITY_RIGHT_TO_LEFT_OVERRIDE,
		-> true

		else -> false
	}

inline fun <T : Any> Modifier.addIfNotNull(
	value: T?,
	factory: Modifier.(T) -> Modifier,
): Modifier = if (value != null) factory(value) else this

inline fun <T : Any> GlanceModifier.addIfNotNull(
	value: T?,
	factory: GlanceModifier.(T) -> GlanceModifier,
): GlanceModifier = if (value != null) factory(value) else this

fun GlanceModifier.widgetCornerRadius(): GlanceModifier {
	val cornerRadiusModifier =
		if (Build.VERSION.SDK_INT >= 31) {
			GlanceModifier.cornerRadius(android.R.dimen.system_app_widget_background_radius)
		} else {
			GlanceModifier
		}

	return this.then(cornerRadiusModifier)
}

@Composable
fun Modifier.widgetCornerRadius(context: Context): Modifier {
	val cornerRadiusModifier =
		if (Build.VERSION.SDK_INT >= 31) {
			val radiusId = android.R.dimen.system_app_widget_background_radius
			val radius = context.resources.getDimension(radiusId)
			Modifier.clip(RoundedCornerShape(radius))
		} else {
			Modifier
		}

	return this.then(cornerRadiusModifier)
}

fun Int.formatTime(): String? {
	val hour = this / 60
	val minute = this % 60
	return LocalTime.of(hour, minute).formatTime()
}

fun LocalTime.formatTime(): String = format(DateTimeFormatter.ofPattern("hh:mm a"))

fun logTimestamp(date: Long = System.currentTimeMillis()): String {
	val dateFormatter =
		DateFormat.getDateTimeInstance(
			DateFormat.DEFAULT,
			DateFormat.DEFAULT,
			Locale.ENGLISH,
		)
	return dateFormatter.format(Date(date))
}

val logException = fun(tr: Throwable) {
	Log.e("Exception", null, tr)
}

fun NavDestination.hasRouteInHierarchy(route: String): Boolean =
	this.hierarchy.any {
		it.route == route
	}

internal fun Char.isAsciiLetter(): Boolean = this in 'a'..'z' || this in 'A'..'Z'

/** Runs work on the main thread, cancelling this instance's previous task. */
internal class SingleTaskRunner {
	private var job: Job? = null

	@get:MainThread
	val isActive: Boolean
		get() = job?.isActive == true

	@MainThread
	fun cancel() {
		job?.cancel()
	}

	suspend fun <T> run(block: suspend () -> T): T =
		withContext(Dispatchers.Main.immediate) {
			coroutineScope {
				cancel()
				val task = currentCoroutineContext().job
				job = task
				try {
					block()
				} finally {
					if (job === task) job = null
				}
			}
		}
}

@Composable
internal fun <T> rememberRecheckedOnResume(check: () -> T): T {
	val lifecycleState by LocalLifecycleOwner.current.lifecycle.currentStateAsState()
	return remember(lifecycleState) { check() }
}
