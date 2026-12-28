plugins {
	id("com.mikepenz.aboutlibraries.plugin.android") version "15.3.0" apply false
	id("com.android.application") version "9.4.1" apply false
	id("com.android.test") version "9.4.1" apply false
	id("org.jlleitschuh.gradle.ktlint") version "14.2.0" apply false
	id("org.jetbrains.kotlin.plugin.compose") version "2.4.10" apply false
	id("org.jetbrains.kotlin.plugin.serialization") version "2.4.10" apply false
}

// Setup environment variables from .env files
rootProject.file(".env").takeIf { it.exists() }?.readLines()?.forEach { line ->
	if (line.isNotBlank()) {
		val splits = line.split("=")
		val env = splits[0] to splits.subList(1, splits.size).joinToString("")
		System.setProperty(env.first, env.second)
	}
}

allprojects {
	apply(plugin = "org.jlleitschuh.gradle.ktlint")
}

tasks.register("fmt") {
	dependsOn("ktlintFormat", ":app:ktlintFormat", ":e2e:ktlintFormat")
}

tasks.register("fmtCheck") {
	dependsOn("ktlintCheck", ":app:ktlintCheck", ":e2e:ktlintCheck")
}
