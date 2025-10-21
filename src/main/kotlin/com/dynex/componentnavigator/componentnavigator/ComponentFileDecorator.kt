package com.dynex.componentNavigator

import com.intellij.ide.projectView.PresentationData
import com.intellij.ide.projectView.ProjectViewNode
import com.intellij.ide.projectView.ProjectViewNodeDecorator
import com.intellij.openapi.project.Project
import com.intellij.openapi.vfs.VirtualFile
import com.intellij.ui.JBColor
import java.awt.Color

class ComponentFileDecorator : ProjectViewNodeDecorator {

    override fun decorate(node: ProjectViewNode<*>, data: PresentationData) {
        try {
            val virtualFile = node.virtualFile ?: return
            val project = node.project ?: return

            if (!virtualFile.isValid || virtualFile.extension != "php") return

            if (hasMultipleLocations(project, virtualFile)) {
                data.forcedTextForeground = JBColor(Color(0xCC0000), Color(0xFF6B6B))
            }
        } catch (_: Exception) {
        }
    }

    private fun hasMultipleLocations(project: Project, file: VirtualFile): Boolean {
        try {
            if (!file.isValid) return false

            val fileName = file.nameWithoutExtension
            val normalizedPath = file.path.replace('\\', '/')

            val settings = ComponentNavigatorSettings.getInstance()
            val directories = settings.getDirectoriesArray()

            for (directory in directories) {
                if (normalizedPath.contains("/$directory/")) {
                    val allFiles = ComponentFileLocator.findAllComponentFiles(project, fileName)
                    return allFiles.size > 1
                }
            }
        } catch (_: Exception) {
        }

        return false
    }
}

