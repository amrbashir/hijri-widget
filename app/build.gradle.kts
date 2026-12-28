import com.mikepenz.aboutlibraries.plugin.StrictMode
import me.amrbashir.hijriwidget.build.GenerateChangelogTask
import me.amrbashir.hijriwidget.build.GenerateContributorsTask
import me.amrbashir.hijriwidget.build.GenerateThirdPartyNoticesTask
import org.jlleitschuh.gradle.ktlint.KtlintExtension

plugins {
	id("com.android.application")
	id("com.mikepenz.aboutlibraries.plugin.android")
	id("org.jetbrains.kotlin.plugin.compose")
	id("org.jetbrains.kotlin.plugin.serialization")
}

val gitSha = "git rev-parse --short HEAD".executeCommand()
val keystoreFilePath = System.getProperty("KEYSTORE_FILE_PATH")
val hasSigningConfig =
	listOf(
		keystoreFilePath,
		System.getProperty("KEYSTORE_PASSWORD"),
		System.getProperty("KEY_ALIAS"),
		System.getProperty("KEY_PASSWORD"),
	).all { !it.isNullOrBlank() }

android {
	namespace = "me.amrbashir.hijriwidget"
	compileSdk {
		version = release(37) { minorApiLevel = 2 }
	}

	defaultConfig {

		applicationId = "me.amrbashir.hijriwidget"
		minSdk = 26
		targetSdk = 36
		versionCode = 28
		versionName = "2.1.0"
		buildConfigField("String", "GIT_SHA", "\"$gitSha\"")
	}

	signingConfigs {
		create("config") {
			if (hasSigningConfig) {
				storeFile = rootProject.file(keystoreFilePath!!)
				storePassword = System.getProperty("KEYSTORE_PASSWORD")
				keyAlias = System.getProperty("KEY_ALIAS")
				keyPassword = System.getProperty("KEY_PASSWORD")
			}
		}
	}

	buildTypes {
		debug {
			applicationIdSuffix = ".debug"
		}

		release {
			isMinifyEnabled = true
			isShrinkResources = true
			if (hasSigningConfig) {
				signingConfig = signingConfigs.getByName("config")
			}
			proguardFiles(
				getDefaultProguardFile("proguard-android-optimize.txt"),
				"proguard-rules.pro",
			)
		}

		// Minified like release, installable next to it, used by the :e2e tests
		create("e2e") {
			initWith(getByName("release"))
			applicationIdSuffix = ".e2e"
			signingConfig = signingConfigs.getByName("debug")
			matchingFallbacks += "release"
		}
	}
	compileOptions {
		sourceCompatibility = JavaVersion.VERSION_21
		targetCompatibility = JavaVersion.VERSION_21
	}
	buildFeatures {
		compose = true
		buildConfig = true
	}

	sourceSets.getByName("main") {
		kotlin.directories.addAll(
			listOf("build/generated/source/changelog", "build/generated/source/contributors"),
		)
		res.directories.add("build/generated/resources")
	}
}

aboutLibraries {
	collect {
		configPath = file("third-party")
		includePlatform = false
	}
	library {
		requireLicense = true
	}
	license {
		strictMode = StrictMode.FAIL
		allowedLicenses.addAll("Apache-2.0", "MIT", "BSD-2-Clause", "BSD-3-Clause")
	}
}

// Keep formatting checks independent of the changelog and contributor generators.
configure<KtlintExtension> {
	val generatedSources = layout.buildDirectory.dir("generated/source")
	filter {
		exclude { it.file.toPath().startsWith(generatedSources.get().asFile.toPath()) }
	}
}

dependencies {
	implementation("com.mikepenz:aboutlibraries-core:15.3.0")
	implementation(platform("androidx.compose:compose-bom-alpha:2026.12.01"))
	implementation("androidx.core:core-ktx:1.17.0")
	implementation("com.google.android.material:material:1.13.0")
	implementation("androidx.compose.material3:material3")
	implementation("androidx.compose.material:material-icons-extended:1.7.8")
	implementation("androidx.activity:activity-ktx:1.11.0")
	implementation("androidx.activity:activity-compose:1.11.0")
	implementation("androidx.glance:glance-appwidget:1.2.0-beta01")
	implementation("androidx.glance:glance-material3:1.2.0-beta01")
	implementation("androidx.navigation:navigation-compose:2.9.5")
	implementation("com.github.jeziellago:compose-markdown:0.5.7")
	implementation("com.mohamedrejeb.dnd:compose-dnd:0.4.0")
	implementation("androidx.compose.ui:ui")
	implementation("androidx.compose.foundation:foundation")
	implementation("androidx.compose.animation:animation")
	implementation("com.godaddy.android.colorpicker:compose-color-picker:0.7.0")
	implementation("dev.jamesyox:kastro:0.6.0")

	debugImplementation("androidx.compose.ui:ui-tooling")
}

tasks.register<GenerateContributorsTask>("generateGitHubContributors") {
	packageName.set("me.amrbashir.hijriwidget")
	outputFile.set(
		layout.buildDirectory.file(
			"generated/source/contributors/me/amrbashir/hijriwidget/Contributors.kt",
		),
	)
	resOutputDir.set(layout.buildDirectory.dir("generated/resources/drawable"))
}

tasks.register<GenerateChangelogTask>("generateChangelogFile") {
	changelogFile.set(rootProject.file("CHANGELOG.md"))
	packageName.set("me.amrbashir.hijriwidget")
	outputFile.set(
		layout.buildDirectory.file("generated/source/changelog/me/amrbashir/hijriwidget/Changelog.kt"),
	)
}

val generateThirdPartyNotices =
	tasks.register<GenerateThirdPartyNoticesTask>("generateThirdPartyNotices") {
		artifacts.from(configurations.named("releaseRuntimeClasspath"))
		additionalNotices.set(layout.projectDirectory.dir("third-party/notices"))
		outputFile.set(layout.buildDirectory.file("generated/resources/raw/third_party_notices.txt"))
	}

tasks.named("preBuild") {
	dependsOn("generateGitHubContributors", "generateChangelogFile", generateThirdPartyNotices)
}

// Utilities
fun String.executeCommand(workingDir: File = project.rootDir): String {
	val process =
		ProcessBuilder(*this.split(" ").toTypedArray())
			.directory(workingDir)
			.redirectErrorStream(true)
			.start()
	return process.inputStream
		.bufferedReader()
		.readText()
		.trim()
}
