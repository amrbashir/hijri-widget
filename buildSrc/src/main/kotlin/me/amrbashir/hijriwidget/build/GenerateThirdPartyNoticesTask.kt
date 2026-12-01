package me.amrbashir.hijriwidget.build

import org.gradle.api.DefaultTask
import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.tasks.CacheableTask
import org.gradle.api.tasks.InputDirectory
import org.gradle.api.tasks.InputFiles
import org.gradle.api.tasks.OutputFile
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction
import java.io.InputStream
import java.util.zip.ZipInputStream

/** Retains copyright and NOTICE files distributed inside runtime artifacts. */
@CacheableTask
abstract class GenerateThirdPartyNoticesTask : DefaultTask() {
	@get:InputFiles
	@get:PathSensitive(PathSensitivity.NAME_ONLY)
	abstract val artifacts: ConfigurableFileCollection

	@get:InputDirectory
	@get:PathSensitive(PathSensitivity.RELATIVE)
	abstract val additionalNotices: DirectoryProperty

	@get:OutputFile
	abstract val outputFile: RegularFileProperty

	@TaskAction
	fun generate() {
		val notices = linkedMapOf<String, MutableList<String>>()

		fun addNotice(
			source: String,
			content: String,
		) {
			val text = content.trim().replace("\r\n", "\n")
			if (text.isNotEmpty()) notices.getOrPut(text) { mutableListOf() }.add(source)
		}
		artifacts.files.sortedBy { it.name }.forEach { artifact ->
			artifact.inputStream().use { stream ->
				readNotices(stream, artifact.name, ::addNotice)
			}
		}
		additionalNotices
			.get()
			.asFile
			.walkTopDown()
			.filter { it.isFile }
			.sortedBy { it.name }
			.forEach { file ->
				addNotice(file.name, file.readText())
			}
		val text =
			notices.entries.joinToString(
				"\n\n============================================================\n\n",
			) { (content, sources) ->
				sources.distinct().joinToString("\n") + "\n\n" + content
			}
		outputFile.get().asFile.apply {
			parentFile.mkdirs()
			writeText(text + "\n")
		}
	}

	private fun readNotices(
		stream: InputStream,
		source: String,
		addNotice: (String, String) -> Unit,
	) {
		ZipInputStream(stream).use { zip ->
			var entry = zip.nextEntry
			while (entry != null) {
				val name = entry.name
				val basename = name.substringAfterLast('/').uppercase()
				if (!entry.isDirectory) {
					val isTextFile =
						!basename.contains('.') ||
							basename.substringAfterLast('.') in setOf("TXT", "MD", "HTML", "HTM")
					if (isTextFile &&
						basename.matches(Regex("(LICENSE|NOTICE|COPYING)([._-].*)?"))
					) {
						addNotice("$source / $name", zip.readBytes().toString(Charsets.UTF_8))
					} else if (name.endsWith(".jar")) {
						readNotices(zip.readBytes().inputStream(), "$source / $name", addNotice)
					}
				}
				entry = zip.nextEntry
			}
		}
	}
}
