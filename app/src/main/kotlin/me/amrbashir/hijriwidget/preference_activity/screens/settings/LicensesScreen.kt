package me.amrbashir.hijriwidget.preference_activity.screens.settings

import android.net.Uri
import androidx.annotation.RawRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.mikepenz.aboutlibraries.Libs
import com.mikepenz.aboutlibraries.entity.Library
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import me.amrbashir.hijriwidget.R
import me.amrbashir.hijriwidget.preference_activity.LocalAppBarTitleSlot
import me.amrbashir.hijriwidget.preference_activity.LocalNavController
import me.amrbashir.hijriwidget.preference_activity.composables.ScreenLayout
import me.amrbashir.hijriwidget.preference_activity.composables.mainNavigationBarContentPadding
import me.amrbashir.hijriwidget.preference_activity.composables.ui.ListSectionHeader
import me.amrbashir.hijriwidget.preference_activity.composables.ui.SegmentedListGroup
import me.amrbashir.hijriwidget.preference_activity.composables.ui.SegmentedRow

private const val LICENSES_DESTINATION = "/Settings/Licenses"
private const val LICENSE_DETAILS_DESTINATION = "$LICENSES_DESTINATION/{componentId}"

fun NavGraphBuilder.licensesDestination() {
	composable(LICENSES_DESTINATION) { LicensesScreen() }
	composable(LICENSE_DETAILS_DESTINATION) { entry ->
		LicenseDetailsScreen(componentId = checkNotNull(entry.arguments?.getString("componentId")))
	}
}

fun NavController.navigateToLicenses() {
	navigate(LICENSES_DESTINATION)
}

private fun NavController.navigateToLicenseDetails(componentId: String) {
	navigate("$LICENSES_DESTINATION/${Uri.encode(componentId)}")
}

@Composable
private fun rememberLibraries(): Libs? {
	val context = LocalContext.current
	val libraries by produceState<Libs?>(null, context) {
		value =
			withContext(Dispatchers.IO) {
				val json =
					context.resources
						.openRawResource(
							R.raw.aboutlibraries,
						).bufferedReader()
						.use {
							it.readText()
						}
				Libs.Builder().withJson(json).build()
			}
	}
	return libraries
}

@Composable
private fun LicensesScreen() {
	LocalAppBarTitleSlot.current.provide(stringResource(R.string.licenses_title))

	val libraries = rememberLibraries()
	val navController = LocalNavController.current
	ScreenLayout {
		LazyColumn(
			modifier = Modifier.fillMaxSize(),
			contentPadding = mainNavigationBarContentPadding(),
			verticalArrangement = Arrangement.spacedBy(2.dp),
		) {
			item {
				Text(
					text = stringResource(R.string.licenses_description),
					style = MaterialTheme.typography.bodyMedium,
					modifier = Modifier.padding(bottom = 14.dp),
				)
			}
			item {
				val datasets =
					listOf(
						DatasetEntry("geonames", "GeoNames", stringResource(R.string.licenses_geonames_description)),
						DatasetEntry(
							id = "iana",
							name = stringResource(R.string.licenses_iana_title),
							description = stringResource(R.string.licenses_iana_description),
						),
					)
				SegmentedListGroup(
					label = stringResource(R.string.licenses_datasets),
					modifier = Modifier.padding(bottom = 14.dp),
				) {
					datasets.forEachIndexed { index, dataset ->
						LicenseItem(
							name = dataset.name,
							description = dataset.description,
							index = index,
							count = datasets.size,
							onClick = { navController.navigateToLicenseDetails(dataset.id) },
						)
					}
				}
			}
			item {
				LicenseItem(
					name = stringResource(R.string.licenses_notices),
					description = stringResource(R.string.licenses_notices_description),
					onClick = { navController.navigateToLicenseDetails("notices") },
					modifier = Modifier.padding(bottom = 14.dp),
				)
			}
			item { ListSectionHeader(label = stringResource(R.string.licenses_libraries)) }
			if (libraries == null) {
				item { LicenseLoadingIndicator() }
			} else {
				val entries = libraries.libraries
				itemsIndexed(entries, key = { _, library -> library.uniqueId }) { index, library ->
					val description = listOfNotNull(library.artifactVersion) + library.licenses.map { it.name }
					LicenseItem(
						name = library.name,
						description = description.joinToString(" · "),
						index = index,
						count = entries.size,
						onClick = { navController.navigateToLicenseDetails(library.uniqueId) },
					)
				}
			}
		}
	}
}

@Composable
private fun LicenseItem(
	name: String,
	description: String,
	onClick: () -> Unit,
	modifier: Modifier = Modifier,
	index: Int = 0,
	count: Int = 1,
) {
	SegmentedRow(
		onClick = onClick,
		index = index,
		count = count,
		modifier = modifier.fillMaxWidth(),
		supportingContent = { Text(description) },
		trailingContent = {
			Icon(
				Icons.AutoMirrored.Outlined.KeyboardArrowRight,
				contentDescription = null,
			)
		},
	) {
		Text(name)
	}
}

@Composable
private fun LicenseDetailsScreen(componentId: String) {
	when (componentId) {
		"geonames" ->
			DatasetLicenseScreen(
				title = "GeoNames",
				description = stringResource(R.string.licenses_geonames_attribution),
				source = "https://www.geonames.org/",
				licenseName = "CC BY 4.0",
				licenseUrl = "https://creativecommons.org/licenses/by/4.0/",
				licenseResource = R.raw.geonames_license,
				attributionResource = R.raw.geonames_attribution,
			)
		"iana" ->
			DatasetLicenseScreen(
				title = stringResource(R.string.licenses_iana_title),
				description = stringResource(R.string.licenses_iana_attribution),
				source = "https://data.iana.org/time-zones/tzdb-2026f/zone.tab",
				licenseName = stringResource(R.string.licenses_public_domain),
				licenseUrl = "https://data.iana.org/time-zones/tzdb-2026f/LICENSE",
				licenseResource = R.raw.iana_license,
				attributionResource = R.raw.iana_attribution,
			)
		"notices" ->
			RawLicenseScreen(
				title = stringResource(R.string.licenses_notices),
				resource = R.raw.third_party_notices,
			)
		else -> {
			val libraries = rememberLibraries()
			val library = libraries?.libraries?.firstOrNull { it.uniqueId == componentId }
			if (library == null) {
				LicenseLoadingIndicator()
			} else {
				LibraryLicenseScreen(library = library)
			}
		}
	}
}

@Composable
private fun LibraryLicenseScreen(library: Library) {
	LocalAppBarTitleSlot.current.provide(library.name)

	val sourceLabel = stringResource(R.string.licenses_source)
	ScreenLayout {
		LazyColumn(
			modifier = Modifier.fillMaxSize(),
			contentPadding = mainNavigationBarContentPadding(),
			verticalArrangement = Arrangement.spacedBy(16.dp),
		) {
			item {
				val source =
					listOfNotNull(library.website, library.scm?.url).firstOrNull {
						it.startsWith("https://") || it.startsWith("http://")
					}
				val description =
					listOfNotNull(
						library.artifactVersion,
						library.uniqueId,
						library.developers.mapNotNull { it.name }.joinToString(),
					).joinToString("\n")
				LicenseDetails(
					listOfNotNull(
						LicenseDetail(library.name, description),
						source?.let { LicenseDetail(sourceLabel, it, url = it) },
					),
				)
			}
			library.licenses.forEach { license ->
				item {
					LicenseDetails(listOf(LicenseDetail(license.name, license.url, url = license.url)))
				}
				items(
					license.licenseContent.orEmpty().split("\n\n"),
				) { paragraph -> LicenseParagraph(text = paragraph) }
			}
		}
	}
}

@Composable
private fun DatasetLicenseScreen(
	title: String,
	description: String,
	source: String,
	licenseName: String,
	licenseUrl: String,
	@RawRes licenseResource: Int,
	@RawRes attributionResource: Int,
) {
	LocalAppBarTitleSlot.current.provide(title)

	val license = rememberRawText(licenseResource)
	val attribution = rememberRawText(attributionResource)
	ScreenLayout {
		LazyColumn(
			modifier = Modifier.fillMaxSize(),
			contentPadding = mainNavigationBarContentPadding(),
			verticalArrangement = Arrangement.spacedBy(16.dp),
		) {
			item {
				LicenseDetails(
					listOf(
						LicenseDetail(title, description),
						LicenseDetail(stringResource(R.string.licenses_source), source, url = source),
						LicenseDetail(licenseName, licenseUrl, url = licenseUrl),
					),
				)
			}
			if (attribution != null) {
				items(attribution.split("\n\n")) { paragraph -> LicenseParagraph(text = paragraph) }
			}
			if (license != null) {
				items(license.split("\n\n")) { paragraph -> LicenseParagraph(text = paragraph) }
			}
		}
	}
}

@Composable
private fun rememberRawText(
	@RawRes resource: Int,
): String? {
	val context = LocalContext.current
	val text by produceState<String?>(null, context, resource) {
		value =
			withContext(Dispatchers.IO) {
				context.resources
					.openRawResource(resource)
					.bufferedReader()
					.use { it.readText() }
			}
	}
	return text
}

@Composable
private fun RawLicenseScreen(
	title: String,
	@RawRes resource: Int,
) {
	LocalAppBarTitleSlot.current.provide(title)

	val text = rememberRawText(resource)
	ScreenLayout {
		if (text == null) {
			LicenseLoadingIndicator()
		} else {
			LazyColumn(
				modifier = Modifier.fillMaxSize(),
				contentPadding = mainNavigationBarContentPadding(),
				verticalArrangement = Arrangement.spacedBy(12.dp),
			) {
				items(text.split("\n\n")) { paragraph -> LicenseParagraph(text = paragraph) }
			}
		}
	}
}

@Composable
private fun LicenseParagraph(text: String) {
	SelectionContainer {
		Text(text = text, style = MaterialTheme.typography.bodySmall)
	}
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun LicenseLoadingIndicator() {
	Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
		LoadingIndicator()
	}
}

private data class DatasetEntry(
	val id: String,
	val name: String,
	val description: String,
)

private data class LicenseDetail(
	val label: String,
	val description: String?,
	val url: String? = null,
)

@Composable
private fun LicenseDetails(details: List<LicenseDetail>) {
	val uriHandler = LocalUriHandler.current
	SegmentedListGroup {
		details.forEachIndexed { index, detail ->
			SegmentedRow(
				label = detail.label,
				description = detail.description,
				index = index,
				count = details.size,
				onClick = detail.url?.let { url -> { uriHandler.openUri(url) } },
			)
		}
	}
}
