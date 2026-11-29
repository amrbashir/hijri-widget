package me.amrbashir.hijriwidget.android

import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.core.app.AlarmManagerCompat
import androidx.core.content.getSystemService
import kotlinx.coroutines.launch
import me.amrbashir.hijriwidget.PreferencesManager
import me.amrbashir.hijriwidget.dayStart
import me.amrbashir.hijriwidget.logException
import me.amrbashir.hijriwidget.logTimestamp
import me.amrbashir.hijriwidget.preference_activity.changeLauncherIcon
import me.amrbashir.hijriwidget.widget.HijriWidget
import java.time.ZonedDateTime

class AlarmReceiver : BroadcastReceiver() {
	@SuppressLint("UnsafeProtectedBroadcastReceiver")
	override fun onReceive(
		context: Context,
		intent: Intent,
	) {
		Log.d("AlarmReceiver", "Alarm fired at: ${logTimestamp()}")

		val pendingResult = goAsync()
		HijriWidgetApp.scope.launch {
			try {
				val prefsManagers =
					runCatching { PreferencesManager.loadAll(context) }
						.onFailure(logException)
						.getOrDefault(emptyList())

				runCatching {
					changeLauncherIcon(context, prefsManagers.firstOrNull() ?: PreferencesManager())
				}.onFailure(logException)

				runCatching { HijriWidget.refreshAll(context) }.onFailure(logException)

				runCatching { scheduleNextUpdate(context, prefsManagers) }.onFailure(logException)
			} finally {
				pendingResult.finish()
			}
		}
	}

	companion object {
		private const val ALARM_REQUEST_CODE = 1

		fun nextUpdateDateInMillis(prefsManager: PreferencesManager): Long =
			prefsManager
				.dayStart()
				.next(ZonedDateTime.now())
				.toInstant()
				.toEpochMilli()

		suspend fun scheduleNextUpdate(context: Context) {
			scheduleNextUpdate(context, PreferencesManager.loadAll(context))
		}

		fun scheduleNextUpdate(
			context: Context,
			prefsManagers: List<PreferencesManager>,
		) {
			val alarmManager = context.getSystemService<AlarmManager>() ?: return
			if (!AlarmManagerCompat.canScheduleExactAlarms(alarmManager)) return

			val nextUpdateMillis =
				prefsManagers
					.ifEmpty { listOf(PreferencesManager()) }
					.minOf { nextUpdateDateInMillis(it) }

			val intent = Intent(context, AlarmReceiver::class.java)
			alarmManager.setExact(
				AlarmManager.RTC,
				nextUpdateMillis,
				PendingIntent.getBroadcast(
					context,
					ALARM_REQUEST_CODE,
					intent,
					PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
				),
			)

			Log.d("AlarmReceiver", "Next alarm will fire at: ${logTimestamp(nextUpdateMillis)}")
		}
	}
}
