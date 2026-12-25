package me.amrbashir.hijriwidget

import androidx.annotation.StringRes
import dev.jamesyox.kastro.sol.SolarEvent
import dev.jamesyox.kastro.sol.SolarEventSequence
import dev.jamesyox.kastro.sol.SolarEventType
import java.time.Duration
import java.time.LocalTime
import java.time.ZonedDateTime
import kotlin.time.toJavaInstant
import kotlin.time.toKotlinDuration
import kotlin.time.toKotlinInstant

private const val NOON_MINUTES = 12 * 60

enum class DayStartMode {
	Fixed,
	Maghrib,
	Fajr,
	;

	@get:StringRes
	val label: Int
		get() =
			when (this) {
				Fixed -> R.string.day_start_mode_custom
				Maghrib -> R.string.day_start_mode_maghrib
				Fajr -> R.string.day_start_mode_fajr
			}

	@get:StringRes
	val description: Int
		get() =
			when (this) {
				Fixed -> R.string.day_start_custom_description
				Maghrib -> R.string.day_start_maghrib_description
				Fajr -> R.string.day_start_fajr_description
			}

	val sunEventType: SolarEventType?
		get() =
			when (this) {
				Fixed -> null
				Maghrib -> SolarEvent.Sunset
				Fajr -> SolarEvent.AstronomicalDawn
			}
}

fun PreferencesManager.dayStart() =
	DayStart(
		mode = dayStartMode.value,
		fixedMinutes = dayStartFixedMinutes.value,
		location = effectiveLocation(),
	)

data class DayStart(
	val mode: DayStartMode,
	val fixedMinutes: Int,
	val location: SavedLocation?,
) {
	private val startsBeforeMidnight: Boolean
		get() =
			when (mode) {
				DayStartMode.Fixed -> fixedMinutes >= NOON_MINUTES
				DayStartMode.Maghrib -> true
				DayStartMode.Fajr -> false
			}

	/**
	 * The [transitionOn] of a sun mode: its sun event on the date of [day], or null in
	 * [DayStartMode.Fixed], without a location, or when the event doesn't happen that day
	 * (e.g. no sunset in polar day).
	 */
	fun sunTransitionOn(day: ZonedDateTime): ZonedDateTime? {
		val eventType = mode.sunEventType ?: return null
		val location = location ?: return null

		val date = day.toLocalDate()
		val dayBegin = date.atStartOfDay(day.zone)
		val dayEnd = date.plusDays(1).atStartOfDay(day.zone)

		val events =
			SolarEventSequence(
				start = dayBegin.toInstant().toKotlinInstant(),
				latitude = location.latitude,
				longitude = location.longitude,
				limit = Duration.between(dayBegin, dayEnd).toKotlinDuration(),
				requestedSolarEvents = listOf(eventType),
			)

		val time = events.firstOrNull()?.time ?: return null
		return time.toJavaInstant().atZone(day.zone)
	}

	/**
	 * The moment the Hijri date changes on the date of [day], or null in a sun mode
	 * without a location or when the sun event doesn't happen that day.
	 */
	private fun transitionOn(day: ZonedDateTime): ZonedDateTime? {
		if (mode == DayStartMode.Fixed) {
			val time = LocalTime.of(fixedMinutes / 60, fixedMinutes % 60)
			return ZonedDateTime.of(day.toLocalDate(), time, day.zone)
		}

		return sunTransitionOn(day)
	}

	fun shift(now: ZonedDateTime): Int {
		val transition = transitionOn(now) ?: return 0

		return when {
			// After an evening start (e.g. Maghrib), it's already the next Hijri day
			startsBeforeMidnight && now >= transition -> 1
			// Before a morning start (e.g. Fajr), it's still the previous Hijri day
			!startsBeforeMidnight && now < transition -> -1
			// Otherwise the Hijri day lines up with the Gregorian one
			else -> 0
		}
	}

	fun next(now: ZonedDateTime): ZonedDateTime {
		val todaysTransition = transitionOn(now)
		if (todaysTransition != null && todaysTransition > now) return todaysTransition

		val tomorrow = now.plusDays(1)
		val tomorrowsTransition = transitionOn(tomorrow)
		if (tomorrowsTransition != null) return tomorrowsTransition

		return tomorrow.toLocalDate().atStartOfDay(tomorrow.zone)
	}
}
