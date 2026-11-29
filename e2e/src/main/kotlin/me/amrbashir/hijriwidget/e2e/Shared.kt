package me.amrbashir.hijriwidget.e2e

import android.content.ComponentName
import android.os.ParcelFileDescriptor
import androidx.test.platform.app.InstrumentationRegistry

const val APP_PACKAGE = "me.amrbashir.hijriwidget.e2e"

/** Kept by its manifest entry, so R8 never renames it */
val WIDGET_PROVIDER =
	ComponentName(APP_PACKAGE, "me.amrbashir.hijriwidget.widget.HijriWidgetReceiver")

const val TIMEOUT_MS = 30_000L

private const val WESTERN_DIGITS_HIJRI_YEAR = """1[45]\d{2}"""
private const val EASTERN_ARABIC_DIGITS_HIJRI_YEAR = """١[٤٥][٠-٩]{2}"""

val HIJRI_YEAR = Regex("$WESTERN_DIGITS_HIJRI_YEAR|$EASTERN_ARABIC_DIGITS_HIJRI_YEAR")

fun shell(command: String): String {
	val output = InstrumentationRegistry.getInstrumentation().uiAutomation.executeShellCommand(command)
	return ParcelFileDescriptor.AutoCloseInputStream(output).bufferedReader().use { it.readText() }
}
