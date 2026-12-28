package me.amrbashir.hijriwidget

import android.annotation.SuppressLint
import android.icu.text.DateFormat
import android.icu.text.SimpleDateFormat
import android.icu.util.Calendar
import android.icu.util.ULocale
import androidx.annotation.StringRes
import java.text.AttributedCharacterIterator
import java.text.CharacterIterator

val DATE_FORMAT_PRESETES =
	listOf(
		"d MMMM yyyy",
		"d / MM / yy",
		"ar-SA{d MMMM yyyy}",
		"ar-SA{d / MM / yy}",
		"en-GB{d MMMM yyyy}",
		"en-GB{d / MM / yy}",
		"en-GB{d} ar-SA{MMMM} en-GB{yyyy}",
	)

data class DateFormatSegment(
	/** null uses the device’s default locale for unwrapped text and anonymous {...} groups. */
	val langCode: String?,
	val format: String,
)

val LANGUAGE_TAG = Regex("[a-zA-Z]{2,8}(?:-[a-zA-Z0-9]{1,8})*")

enum class DatePatternStructureError {
	UnclosedQuote,
	InvalidGroupBoundary,
	;

	@get:StringRes
	val messageRes: Int
		get() =
			when (this) {
				UnclosedQuote -> R.string.date_editor_invalid_pattern
				InvalidGroupBoundary -> R.string.date_editor_invalid_group
			}
}

fun validateDatePatternStructure(input: String): DatePatternStructureError? {
	var quoted = false
	var inGroup = false
	var index = 0

	while (index < input.length) {
		val char = input[index++]
		if (char == '\'') {
			if (index < input.length && input[index] == '\'') {
				index++
			} else {
				quoted = !quoted
			}
		} else if (!quoted) {
			when (char) {
				'{' -> {
					if (inGroup) return DatePatternStructureError.InvalidGroupBoundary
					inGroup = true
				}
				'}' -> {
					if (!inGroup) return DatePatternStructureError.InvalidGroupBoundary
					inGroup = false
				}
			}
		}
	}

	return when {
		quoted -> DatePatternStructureError.UnclosedQuote
		inGroup -> DatePatternStructureError.InvalidGroupBoundary
		else -> null
	}
}

fun parseDateFormat(input: String): List<DateFormatSegment> =
	buildList {
		val quotedText = """'(?:''|[^'])*(?:'|$)"""
		val group = """(?<lang>${LANGUAGE_TAG.pattern})?\{(?<body>(?:$quotedText|[^'}])+)\}"""
		val regex = Regex("$quotedText|$group")
		var currentIndex = 0

		for (match in regex.findAll(input)) {
			val body = match.groups["body"] ?: continue

			val matchStart = match.range.first
			val matchEnd = match.range.last + 1

			// Add literal text before the match
			// for example: dd MMMM en-GB{yyyy}
			//              ^^^^^^^^
			// or for example: en-GB{dd} MMMM en-GB{yyyy}
			//                           ^^^^
			if (matchStart > currentIndex) {
				val literal = input.substring(currentIndex, matchStart)
				add(DateFormatSegment(null, literal))
			}

			add(DateFormatSegment(match.groups["lang"]?.value, body.value))

			currentIndex = matchEnd
		}

		// Add any trailing literal text
		// for example: en-GB{dd MMMM} yyyy
		//                             ^^^^
		// or in case there was never language-format pair, add whole string
		// for example: dd MMMM yyyy
		//              ^^^^^^^^^^^^^
		if (currentIndex < input.length) {
			add(DateFormatSegment(null, input.substring(currentIndex)))
		}
	}

private const val LEFT_TO_RIGHT_MARK = "\u200E"

private data class FormattedSegment(
	val text: String,
	/** null for text without a direction, such as spaces and punctuation */
	val isRtl: Boolean?,
)

@SuppressLint("SimpleDateFormat")
fun String.formatHijriDate(
	date: Calendar,
	calcMethod: HijriDateCalculationMethod,
	weekdayDate: Calendar = date,
): String {
	val lines = mutableListOf(mutableListOf<FormattedSegment>())

	for (segment in parseDateFormat(this)) {
		val language = segment.langCode ?: ULocale.getDefault().toLanguageTag()
		val locale = ULocale("$language@calendar=${calcMethod.id}")
		val formatted =
			runCatching { SimpleDateFormat(segment.format, locale).format(date, weekdayDate) }
				.onFailure(logException)
				// if failed to format probably due to invalid format
				// just add the format as is
				.getOrDefault(segment.format)

		formatted.split('\n').forEachIndexed { index, text ->
			if (index > 0) lines.add(mutableListOf())

			val isRtl =
				when {
					text.any { it.isRtl() } -> true
					text.any { it.isLetter() } -> false
					// Numbers follow the direction of their language
					text.any { it.isDigit() } -> locale.isRightToLeft
					else -> null
				}
			lines.last().add(FormattedSegment(text, isRtl))
		}
	}

	return lines.joinToString("\n") { it.joinToLine() }
}

/**
 * Joins the segments of one line.
 *
 * In mixed directions, like `en-GB{dd} ar-SA{MMMM} en-GB{yyyy}`, the marks around the RTL part
 * keep the line flowing from left to right. A line that is all RTL, like `ar-SA{dd MMMM yyyy}`
 * or `ar-SA{dd} ar-SA{MMMM}`, has no marks, as they would move the spaces between its segments.
 */
private fun List<FormattedSegment>.joinToLine(): String {
	val mixed = any { it.isRtl == true } && any { it.isRtl == false }
	if (!mixed) return joinToString("") { it.text }

	val line = StringBuilder()
	var rtlEnd: Int? = null
	for (segment in this) {
		if (segment.isRtl == true && rtlEnd == null) line.append(LEFT_TO_RIGHT_MARK)
		if (segment.isRtl == false && rtlEnd != null) {
			line.insert(rtlEnd, LEFT_TO_RIGHT_MARK)
			rtlEnd = null
		}

		line.append(segment.text)
		if (segment.isRtl == true) rtlEnd = line.length
	}
	return line.toString()
}

private val WEEKDAY_FIELDS = setOf(DateFormat.Field.DAY_OF_WEEK, DateFormat.Field.DOW_LOCAL)

/** Formats [date], but with the weekday of [weekdayDate] */
private fun SimpleDateFormat.format(
	date: Calendar,
	weekdayDate: Calendar,
): String {
	val weekdays =
		formatToCharacterIterator(weekdayDate)
			.runs()
			.filter { it.isWeekday }
			.map { it.text }
			.iterator()

	return formatToCharacterIterator(date).runs().joinToString("") { (text, isWeekday) ->
		if (isWeekday && weekdays.hasNext()) weekdays.next() else text
	}
}

private data class FormattedRun(
	val text: String,
	val isWeekday: Boolean,
)

private fun AttributedCharacterIterator.runs(): List<FormattedRun> {
	val runs = mutableListOf<FormattedRun>()
	first()
	while (current() != CharacterIterator.DONE) {
		val isWeekday = attributes.keys.any { it in WEEKDAY_FIELDS }
		val limit = getRunLimit(WEEKDAY_FIELDS)
		val text = StringBuilder()
		while (index < limit) {
			text.append(current())
			next()
		}
		runs.add(FormattedRun(text.toString(), isWeekday))
	}
	return runs
}
