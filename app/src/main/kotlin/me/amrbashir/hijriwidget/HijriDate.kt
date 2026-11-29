package me.amrbashir.hijriwidget

import android.icu.util.Calendar
import android.icu.util.ULocale
import java.time.ZonedDateTime

object HijriDate {
	fun today(prefsManager: PreferencesManager): Calendar {
		val calcMethod = prefsManager.calendarCalculationMethod.value.id
		val locale = ULocale("@calendar=$calcMethod")
		val calendar = Calendar.getInstance(locale)

		val dayStartShift = prefsManager.dayStart().shift(ZonedDateTime.now())
		calendar.add(Calendar.DAY_OF_MONTH, prefsManager.dayOffset.value + dayStartShift)

		return calendar
	}

	fun todayFormatted(
		prefsManager: PreferencesManager,
		format: String =
			if (prefsManager.dateIsCustomFormat.value) {
				prefsManager.dateCustomFormat.value
			} else {
				prefsManager.dateFormat.value
			},
	): String {
		val today = today(prefsManager)
		val weekdayDate =
			(today.clone() as Calendar).apply {
				add(Calendar.DAY_OF_MONTH, -prefsManager.dayOffset.value)
			}
		return format.formatHijriDate(today, prefsManager.calendarCalculationMethod.value, weekdayDate)
	}

	fun todayNumber(prefsManager: PreferencesManager): Int = today(prefsManager)[Calendar.DAY_OF_MONTH]
}
