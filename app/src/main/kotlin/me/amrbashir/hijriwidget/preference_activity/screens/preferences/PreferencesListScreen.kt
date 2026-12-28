package me.amrbashir.hijriwidget.preference_activity.screens.preferences

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ViewQuilt
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.Brightness6
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.ColorLens
import androidx.compose.material.icons.outlined.FontDownload
import androidx.compose.material.icons.outlined.FormatBold
import androidx.compose.material.icons.outlined.FormatColorFill
import androidx.compose.material.icons.outlined.MoreTime
import androidx.compose.material.icons.outlined.SettingsBackupRestore
import androidx.compose.material.icons.outlined.TextIncrease
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import kotlinx.serialization.Serializable
import me.amrbashir.hijriwidget.ColorMode
import me.amrbashir.hijriwidget.DayStartMode
import me.amrbashir.hijriwidget.R
import me.amrbashir.hijriwidget.dayStart
import me.amrbashir.hijriwidget.formatTime
import me.amrbashir.hijriwidget.preference_activity.LocalAppBarTitleSlot
import me.amrbashir.hijriwidget.preference_activity.LocalNavController
import me.amrbashir.hijriwidget.preference_activity.LocalSelectedWidget
import me.amrbashir.hijriwidget.preference_activity.animatedContentComposable
import me.amrbashir.hijriwidget.preference_activity.composables.PreferenceScreenLayout
import me.amrbashir.hijriwidget.preference_activity.composables.ScrollableScreenColumn
import me.amrbashir.hijriwidget.preference_activity.composables.SwatchRow
import me.amrbashir.hijriwidget.preference_activity.composables.ui.SegmentedListGroup
import me.amrbashir.hijriwidget.preference_activity.composables.ui.SegmentedRow
import me.amrbashir.hijriwidget.preference_activity.composables.ui.ValueSlider
import kotlin.math.roundToInt

@Serializable
data object PreferencesRoute

@Serializable
data object PreferencesListRoute

private const val FUNCTIONALITY_ROW_COUNT = 4
private const val APPEARANCE_ROW_COUNT = 7

fun NavGraphBuilder.preferenceListDestination() {
	animatedContentComposable<PreferencesListRoute> { PreferenceListScreen() }
}

fun NavController.navigateToPreferences() {
	navigate(route = PreferencesRoute)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PreferenceListScreen() {
	LocalAppBarTitleSlot.current.provide(stringResource(R.string.app_name))

	val widget = LocalSelectedWidget.current
	val prefsManager = widget.prefsManager
	val navController = LocalNavController.current
	val weights = prefsManager.supportedFontWeights()
	var showRestoreDefaultsDialog by rememberSaveable { mutableStateOf(false) }
	val haptics = LocalHapticFeedback.current

	PreferenceScreenLayout {
		ScrollableScreenColumn(
			verticalArrangement = Arrangement.spacedBy(16.dp),
			modifier =
				Modifier
					.fillMaxSize()
					.imePadding(),
		) {
			SegmentedListGroup(
				label = stringResource(R.string.preferences_functionality_group_title),
			) {
				SegmentedRow(
					label = stringResource(R.string.preferences_date_format_title),
					index = 0,
					count = FUNCTIONALITY_ROW_COUNT,
					description = stringResource(R.string.preferences_date_format_description),
					icon = Icons.Outlined.Translate,
					onClick = {
						navController.navigateToDateFormat()
					},
				)

				val dayStart = prefsManager.dayStart()
				val dayStartValue =
					if (dayStart.mode == DayStartMode.Fixed) {
						dayStart.fixedMinutes.formatTime() ?: ""
					} else {
						val modeLabel = stringResource(dayStart.mode.label)
						val todaysTime = remember(dayStart) { dayStart.todaysSunEventTime() }
						todaysTime?.let { stringResource(R.string.preferences_day_start_sun_value, modeLabel, it) }
							?: modeLabel
					}
				SegmentedRow(
					label = stringResource(R.string.preferences_day_start_title, dayStartValue),
					index = 1,
					count = FUNCTIONALITY_ROW_COUNT,
					description = stringResource(R.string.preferences_day_start_description),
					icon = Icons.Outlined.AccessTime,
					onClick = {
						navController.navigateToDayStart()
					},
				)

				SegmentedRow(
					label = stringResource(R.string.preferences_calendar_calculation_method_title),
					index = 2,
					count = FUNCTIONALITY_ROW_COUNT,
					description =
						stringResource(
							R.string.preferences_calendar_calculation_method_description,
						),
					icon = Icons.Outlined.CalendarMonth,
					onClick = {
						navController.navigateToCalendarCalculationMethod()
					},
				)

				SegmentedRow(
					index = 3,
					count = FUNCTIONALITY_ROW_COUNT,
					label = stringResource(R.string.preferences_day_offset_title),
					description = stringResource(R.string.preferences_day_offset_description),
					icon = Icons.Outlined.MoreTime,
				) {
					ValueSlider(
						value = prefsManager.dayOffset.value.toFloat(),
						onValueChange = { prefsManager.dayOffset.value = it.toInt() },
						default = prefsManager.dayOffset.default.toFloat(),
						valueRange = -2F..2F,
						steps = 3,
					)
				}
			}

			val context = LocalContext.current
			val colorsEnabled = !widget.isLockScreen
			val lockScreenUnsupported = stringResource(R.string.preferences_lock_screen_unsupported)

			SegmentedListGroup(label = stringResource(R.string.preferences_appearance_group_title)) {
				SegmentedRow(
					index = 0,
					count = APPEARANCE_ROW_COUNT,
					label = stringResource(R.string.text_color),
					icon = Icons.Outlined.ColorLens,
					enabled = colorsEnabled,
					description = if (colorsEnabled) null else lockScreenUnsupported,
				) {
					SwatchRow(
						modes = ColorMode.all(),
						selectedMode = prefsManager.textColorMode.value,
						previewColor = { prefsManager.getTextColor(context, it) },
						onModeSelected = {
							prefsManager.textColorMode.value = it
							if (it == ColorMode.Custom) navController.navigateToCustomTextColor()
						},
						enabled = colorsEnabled,
					)
				}

				SegmentedRow(
					index = 1,
					count = APPEARANCE_ROW_COUNT,
					label = stringResource(R.string.background_color),
					icon = Icons.Outlined.FormatColorFill,
					enabled = colorsEnabled,
					description = if (colorsEnabled) null else lockScreenUnsupported,
				) {
					SwatchRow(
						modes = ColorMode.allForBg(),
						selectedMode = prefsManager.bgColorMode.value,
						previewColor = { prefsManager.getBgColor(context, it).getColor(context) },
						onModeSelected = {
							prefsManager.bgColorMode.value = it
							if (it == ColorMode.Custom) navController.navigateToCustomBackgroundColor()
						},
						enabled = colorsEnabled,
					)
				}

				SegmentedRow(
					label = stringResource(R.string.preferences_text_shadow_title),
					icon = Icons.Outlined.Brightness6,
					checked = prefsManager.textShadow.value,
					highlightChecked = false,
					onClick = { prefsManager.textShadow.value = !prefsManager.textShadow.value },
					index = 2,
					count = APPEARANCE_ROW_COUNT,
					supportingContent = { Text(stringResource(R.string.preferences_text_shadow_description)) },
				)

				SegmentedRow(
					index = 3,
					count = APPEARANCE_ROW_COUNT,
					label = stringResource(R.string.preferences_font_size_title),
					description = stringResource(R.string.preferences_font_size_description),
					icon = Icons.Outlined.TextIncrease,
				) {
					ValueSlider(
						value = prefsManager.fontSize.value,
						onValueChange = { prefsManager.fontSize.value = it.roundToInt().toFloat() },
						default = prefsManager.fontSize.default,
						valueRange = 1F..50F,
						steps = 48,
					)
				}

				SegmentedRow(
					label = stringResource(R.string.font_family),
					index = 4,
					count = APPEARANCE_ROW_COUNT,
					description =
						prefsManager.textFontFamily.value.ifEmpty {
							stringResource(R.string.font_system_default)
						},
					icon = Icons.Outlined.FontDownload,
					onClick = { navController.navigateToFont() },
				)

				SegmentedRow(
					index = 5,
					count = APPEARANCE_ROW_COUNT,
					label = stringResource(R.string.font_weight),
					description = stringResource(R.string.font_weight_hint),
					icon = Icons.Outlined.FormatBold,
				) {
					if (weights.size == 1) {
						Text(weights.single().toString())
					} else {
						val defaultWeightIndex =
							weights.indices.minBy {
								kotlin.math.abs(weights[it] - prefsManager.textWeight.default)
							}

						ValueSlider(
							value = weights.indexOf(prefsManager.getFontWeight()).toFloat(),
							onValueChange = { value ->
								prefsManager.textWeight.value = weights[value.roundToInt()].toFloat()
							},
							default = defaultWeightIndex.toFloat(),
							valueLabel = prefsManager.getFontWeight().toString(),
							valueRange = 0F..weights.lastIndex.toFloat(),
							steps = weights.size - 2,
						)
					}
				}

				SegmentedRow(
					label = stringResource(R.string.preferences_layout_title),
					index = 6,
					count = APPEARANCE_ROW_COUNT,
					description = stringResource(R.string.preferences_layout_description),
					icon = Icons.AutoMirrored.Outlined.ViewQuilt,
					onClick = { navController.navigateToLayout() },
				)
			}

			SegmentedListGroup(label = stringResource(R.string.preferences_misc_group_title)) {
				SegmentedRow(
					label = stringResource(R.string.preferences_restore_defaults_title),
					description = stringResource(R.string.preferences_restore_defaults_description),
					icon = Icons.Outlined.SettingsBackupRestore,
					onClick = { showRestoreDefaultsDialog = true },
				)
			}
		}
	}

	if (showRestoreDefaultsDialog) {
		AlertDialog(
			onDismissRequest = { showRestoreDefaultsDialog = false },
			icon = { Icon(Icons.Outlined.SettingsBackupRestore, contentDescription = null) },
			title = { Text(stringResource(R.string.preferences_restore_defaults_title)) },
			text = { Text(stringResource(R.string.preferences_restore_defaults_confirmation)) },
			confirmButton = {
				TextButton(
					onClick = {
						showRestoreDefaultsDialog = false
						haptics.performHapticFeedback(HapticFeedbackType.Confirm)
						prefsManager.reset()
					},
					shapes = ButtonDefaults.shapes(),
				) {
					Text(stringResource(R.string.preferences_restore_defaults_title))
				}
			},
			dismissButton = {
				TextButton(
					onClick = { showRestoreDefaultsDialog = false },
					shapes = ButtonDefaults.shapes(),
				) {
					Text(stringResource(R.string.cancel))
				}
			},
		)
	}
}
