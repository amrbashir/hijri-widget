package me.amrbashir.hijriwidget

import android.os.Build
import androidx.annotation.StringRes

enum class ColorMode {
	Dynamic,
	DynamicPrimary,
	DynamicSecondary,
	DynamicTertiary,
	DynamicPrimaryContainer,
	DynamicSecondaryContainer,
	DynamicTertiaryContainer,
	DeviceTheme,
	Dark,
	Light,
	Transparent,
	Custom,
	;

	@get:StringRes
	val label: Int
		get() =
			when (this) {
				Dynamic -> R.string.color_mode_dynamic
				DynamicPrimary -> R.string.dynamic_color_primary
				DynamicSecondary -> R.string.dynamic_color_secondary
				DynamicTertiary -> R.string.dynamic_color_tertiary
				DynamicPrimaryContainer -> R.string.dynamic_color_primary_container
				DynamicSecondaryContainer -> R.string.dynamic_color_secondary_container
				DynamicTertiaryContainer -> R.string.dynamic_color_tertiary_container
				DeviceTheme -> R.string.color_mode_device_theme
				Dark -> R.string.color_mode_dark
				Light -> R.string.color_mode_light
				Transparent -> R.string.color_mode_transparent
				Custom -> R.string.color_mode_custom
			}

	@get:StringRes
	val description: Int
		get() =
			when (this) {
				Dynamic,
				DynamicPrimary,
				DynamicSecondary,
				DynamicTertiary,
				DynamicPrimaryContainer,
				DynamicSecondaryContainer,
				DynamicTertiaryContainer,
				-> R.string.color_mode_dynamic_description
				DeviceTheme -> R.string.color_mode_device_theme_description
				Dark -> R.string.color_mode_dark_description
				Light -> R.string.color_mode_light_description
				Transparent -> R.string.color_mode_transparent_description
				Custom -> R.string.color_mode_custom_description
			}

	val isDynamic: Boolean
		get() =
			this in
				listOf(
					Dynamic,
					DynamicPrimary,
					DynamicSecondary,
					DynamicTertiary,
					DynamicPrimaryContainer,
					DynamicSecondaryContainer,
					DynamicTertiaryContainer,
				)

	companion object {
		fun all(): List<ColorMode> = dynamicModes(false) + listOf(DeviceTheme, Dark, Light, Custom)

		fun allForBg(): List<ColorMode> =
			listOf(Transparent) + dynamicModes(true) + listOf(DeviceTheme, Dark, Light, Custom)

		private fun dynamicModes(background: Boolean): List<ColorMode> =
			if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
				emptyList()
			} else if (background) {
				listOf(DynamicPrimaryContainer, DynamicSecondaryContainer, DynamicTertiaryContainer)
			} else {
				listOf(DynamicPrimary, DynamicSecondary, DynamicTertiary)
			}
	}
}
