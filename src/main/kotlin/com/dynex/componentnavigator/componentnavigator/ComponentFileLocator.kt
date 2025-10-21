package com.dynex.componentNavigator

import com.intellij.openapi.project.Project
import com.intellij.openapi.vfs.VirtualFile
import com.intellij.psi.search.FilenameIndex
import com.intellij.psi.search.GlobalSearchScope

object ComponentFileLocator {
    fun findComponentFile(project: Project, tagName: String): VirtualFile? {
        val files = findAllComponentFiles(project, tagName)
        return files.firstOrNull()
    }

    fun findAllComponentFiles(project: Project, tagName: String): List<VirtualFile> {
        val settings = ComponentNavigatorSettings.getInstance()
        val paths = convertTagToPath(tagName)
        val results = mutableListOf<VirtualFile>()
        val scope = GlobalSearchScope.projectScope(project)

        for (path in paths) {
            val fileName = path.substringAfterLast('/')
            val fileNameVariant = "$fileName.php"
            val files = FilenameIndex.getVirtualFilesByName(fileNameVariant, scope)
            val directories = settings.getDirectoriesArray()

            for (directory in directories) {
                val found = files.filter { file ->
                    val normalizedPath = file.path.replace('\\', '/')
                    val searchPath = "$directory/$path"
                    normalizedPath.contains("/$searchPath.php") ||
                    normalizedPath.endsWith("/$directory/$fileNameVariant")
                }
                results.addAll(found)
            }
        }
        return results.distinctBy { it.path }
    }

    private fun convertTagToPath(tagName: String): List<String> {
        return if (tagName.contains('.')) {
            listOf(tagName.replace('.', '/'))
        } else {
            listOf(tagName)
        }
    }
}

