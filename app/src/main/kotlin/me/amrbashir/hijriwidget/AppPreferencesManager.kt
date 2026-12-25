package me.amrbashir.hijriwidget

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.mutableStateOf
import org.json.JSONObject

object AppPreferencesManager {
	const val FILE_NAME = "HijriWidgetApp"

	private val _preferences = mutableListOf<Preference<*>>()

	val deviceLocation =
		jsonPreference("DEVICE_LOCATION", SavedLocation::fromJson, SavedLocation::toJson)

	fun load(context: Context) {
		val sharedPreferences = context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)
		for (pref in _preferences) {
			pref.load(sharedPreferences)
		}
	}

	fun save(context: Context): Boolean {
		val editor = context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE).edit()
		for (pref in _preferences) {
			pref.save(editor)
		}
		return editor.commit()
	}

	private fun <T> preference(
		key: String,
		default: T,
		loader: SharedPreferences.(String, T) -> T,
		saver: SharedPreferences.Editor.(String, T) -> Unit,
	): Preference<T> {
		val pref = Preference(key, default, loader, saver)
		_preferences.add(pref)
		return pref
	}

	private fun <T : Any> jsonPreference(
		key: String,
		decode: (JSONObject) -> T,
		encode: (T) -> JSONObject,
	): Preference<T?> =
		preference(
			key = key,
			default = null,
			loader = { name, _ ->
				getString(name, null)?.let {
					runCatching { decode(JSONObject(it)) }.onFailure(logException).getOrNull()
				}
			},
			saver = { name, value -> putString(name, value?.let(encode)?.toString()) },
		)

	class Preference<T>(
		val key: String,
		val default: T,
		private val loader: SharedPreferences.(String, T) -> T,
		private val saver: SharedPreferences.Editor.(String, T) -> Unit,
	) {
		private val _value = mutableStateOf(default)
		var value: T
			get() = _value.value
			set(v) {
				_value.value = v
			}

		fun load(prefs: SharedPreferences) {
			value = loader(prefs, key, default)
		}

		fun save(editor: SharedPreferences.Editor) {
			saver(editor, key, value)
		}
	}
}
