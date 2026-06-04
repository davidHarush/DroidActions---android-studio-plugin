package com.droidactions.plugin.project

import com.droidactions.plugin.adb.AdbException
import com.intellij.openapi.project.Project
import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.extension
import kotlin.io.path.isRegularFile
import kotlin.io.path.name
import kotlin.streams.asSequence

object AndroidProjectLocator {
    fun detectPackageName(project: Project): String {
        val basePath = project.basePath ?: throw AdbException("Project base path is unavailable.")
        val root = Path.of(basePath)

        findApplicationId(root)?.let { return it }
        findManifestPackage(root)?.let { return it }

        throw AdbException("Could not detect applicationId/package name from the open Android project.")
    }

    private fun findApplicationId(root: Path): String? =
        Files.walk(root).use { paths ->
            paths.asSequence()
                .filter(Path::isRegularFile)
                .filter { it.name == "build.gradle" || it.name == "build.gradle.kts" }
                .mapNotNull(::extractApplicationId)
                .firstOrNull()
        }

    private fun findManifestPackage(root: Path): String? =
        Files.walk(root).use { paths ->
            paths.asSequence()
                .filter(Path::isRegularFile)
                .filter { it.name == "AndroidManifest.xml" }
                .mapNotNull(::extractManifestPackage)
                .firstOrNull()
        }

    private fun extractApplicationId(file: Path): String? {
        val text = Files.readString(file)
        val regex = Regex("""applicationId\s*[= ]\s*["']([^"']+)["']""")
        return regex.find(text)?.groupValues?.get(1)
    }

    private fun extractManifestPackage(file: Path): String? {
        val text = Files.readString(file)
        val regex = Regex("""package\s*=\s*["']([^"']+)["']""")
        return regex.find(text)?.groupValues?.get(1)
    }
}
