package me.amrbashir.hijriwidget.preference_activity.screens.settings

import android.net.Uri
import androidx.annotation.RawRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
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
import me.amrbashir.hijriwidget.preference_activity.LocalAppBarTitle
import me.amrbashir.hijriwidget.preference_activity.LocalNavController
import me.amrbashir.hijriwidget.preference_activity.composables.ScreenLayout
import me.amrbashir.hijriwidget.preference_activity.composables.mainNavigationBarPadding
import me.amrbashir.hijriwidget.preference_activity.composables.ui.Item
import me.amrbashir.hijriwidget.preference_activity.composables.ui.ItemGroup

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
	LocalAppBarTitle.current.value = stringResource(R.string.licenses_title)
	val libraries = rememberLibraries()
	val navController = LocalNavController.current
	ScreenLayout {
		LazyColumn(
			modifier = Modifier.fillMaxSize().mainNavigationBarPadding(),
			verticalArrangement = Arrangement.spacedBy(16.dp),
		) {
			item {
				Text(
					text = stringResource(R.string.licenses_description),
					style = MaterialTheme.typography.bodyMedium,
				)
			}
			item {
				ItemGroup(label = stringResource(R.string.licenses_datasets)) {
					LicenseItem(
						name = "GeoNames",
						description = stringResource(R.string.licenses_geonames_description),
						onClick = { navController.navigateToLicenseDetails("geonames") },
					)
					LicenseItem(
						name = stringResource(R.string.licenses_iana_title),
						description = stringResource(R.string.licenses_iana_description),
						onClick = { navController.navigateToLicenseDetails("iana") },
					)
				}
			}
			item {
				ItemGroup {
					LicenseItem(
						name = stringResource(R.string.licenses_notices),
						description = stringResource(R.string.licenses_notices_description),
						onClick = { navController.navigateToLicenseDetails("notices") },
					)
				}
			}
			item {
				Text(
					text = stringResource(R.string.licenses_libraries),
					style = MaterialTheme.typography.labelLarge,
					color = MaterialTheme.colorScheme.primary,
				)
			}
			if (libraries == null) {
				item { LicenseLoadingIndicator() }
			} else {
				items(libraries.libraries, key = { it.uniqueId }) { library ->
					ItemGroup {
						LicenseItem(
							name = library.name,
							description =
								listOfNotNull(
									library.artifactVersion,
									library.licenses
										.joinToString {
											it.name
										},
								).joinToString(" · "),
							onClick = { navController.navigateToLicenseDetails(library.uniqueId) },
						)
					}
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
) {
	Item(
		label = name,
		description = description,
		onClick = onClick,
		endContent = {
			Icon(
				Icons.AutoMirrored.Outlined.KeyboardArrowRight,
				contentDescription = null,
			)
		},
	)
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
	LocalAppBarTitle.current.value = library.name
	val uriHandler = LocalUriHandler.current
	ScreenLayout {
		LazyColumn(
			modifier = Modifier.fillMaxSize().mainNavigationBarPadding(),
			verticalArrangement = Arrangement.spacedBy(16.dp),
		) {
			item {
				ItemGroup {
					Item(
						label = library.name,
						description =
							listOfNotNull(
								library.artifactVersion,
								library.uniqueId,
								library.developers.mapNotNull { it.name }.joinToString(),
							).joinToString("\n"),
					)
					val source =
						listOfNotNull(library.website, library.scm?.url).firstOrNull {
							it.startsWith("https://") ||
								it.startsWith("http://")
						}
					if (source != null) {
						Item(
							label =
								stringResource(
									R.string.licenses_source,
								),
							description = source,
							onClick = {
								uriHandler.openUri(source)
							},
						)
					}
				}
			}
			library.licenses.forEach { license ->
				item {
					ItemGroup {
						Item(
							label = license.name,
							description = license.url,
							onClick =
								license.url
									?.let {
										{ uriHandler.openUri(it) }
									},
						)
					}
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
	LocalAppBarTitle.current.value = title
	val license = rememberRawText(licenseResource)
	val attribution = rememberRawText(attributionResource)
	val uriHandler = LocalUriHandler.current
	ScreenLayout {
		LazyColumn(
			modifier = Modifier.fillMaxSize().mainNavigationBarPadding(),
			verticalArrangement = Arrangement.spacedBy(16.dp),
		) {
			item {
				ItemGroup {
					Item(label = title, description = description)
					Item(
						label =
							stringResource(
								R.string.licenses_source,
							),
						description = source,
						onClick = {
							uriHandler.openUri(source)
						},
					)
					Item(
						label = licenseName,
						description = licenseUrl,
						onClick = { uriHandler.openUri(licenseUrl) },
					)
				}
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
	LocalAppBarTitle.current.value = title
	val text = rememberRawText(resource)
	ScreenLayout {
		if (text == null) {
			LicenseLoadingIndicator()
		} else {
			LazyColumn(
				modifier = Modifier.fillMaxSize().mainNavigationBarPadding(),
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

@Composable
private fun LicenseLoadingIndicator() {
	Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
		CircularProgressIndicator()
	}
}
