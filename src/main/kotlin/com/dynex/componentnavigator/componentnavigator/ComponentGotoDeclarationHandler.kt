package com.dynex.componentNavigator

import com.intellij.codeInsight.navigation.actions.GotoDeclarationHandler
import com.intellij.openapi.editor.Editor
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiManager
import com.intellij.psi.xml.XmlTag
import com.intellij.psi.xml.XmlToken
import com.intellij.psi.xml.XmlTokenType

class ComponentGotoDeclarationHandler : GotoDeclarationHandler {

    override fun getGotoDeclarationTargets(
        sourceElement: PsiElement?,
        offset: Int,
        editor: Editor?
    ): Array<PsiElement>? {
        if (sourceElement == null) return null
        val tagName = getTagName(sourceElement) ?: return null
        val project = sourceElement.project
        val componentFiles = ComponentFileLocator.findAllComponentFiles(project, tagName)
        if (componentFiles.isEmpty()) return null
        val psiFiles = componentFiles.mapNotNull { file ->
            PsiManager.getInstance(project).findFile(file)
        }
        return if (psiFiles.isNotEmpty()) psiFiles.toTypedArray() else null
    }

    private fun getTagName(element: PsiElement): String? {
        return when (element) {
            is XmlToken -> {
                if (element.tokenType == XmlTokenType.XML_NAME) {
                    element.text
                } else {
                    null
                }
            }
            is XmlTag -> element.name
            else -> {
                element.parent?.let { getTagName(it) }
            }
        }
    }
}