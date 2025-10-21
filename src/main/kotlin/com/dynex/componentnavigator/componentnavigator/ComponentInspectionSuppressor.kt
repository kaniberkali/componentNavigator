package com.dynex.componentNavigator

import com.intellij.codeInspection.InspectionSuppressor
import com.intellij.codeInspection.SuppressQuickFix
import com.intellij.psi.PsiElement
import com.intellij.psi.xml.XmlTag

class ComponentInspectionSuppressor : InspectionSuppressor {

    companion object {
        private val SUPPRESSED_INSPECTIONS = setOf(
            "HtmlUnknownTag",
            "CheckEmptyScriptTag",
            "HtmlExtraClosingTag",
            "XmlUnusedNamespaceDeclaration"
        )
    }

    override fun isSuppressedFor(element: PsiElement, toolId: String): Boolean {
        if (!SUPPRESSED_INSPECTIONS.contains(toolId)) {
            return false
        }
        val xmlTag = findXmlTag(element) ?: return false
        return isComponentTag(xmlTag)
    }

    override fun getSuppressActions(element: PsiElement?, toolId: String): Array<SuppressQuickFix> {
        return emptyArray()
    }

    private fun findXmlTag(element: PsiElement): XmlTag? {
        var current: PsiElement? = element
        while (current != null) {
            if (current is XmlTag) {
                return current
            }
            current = current.parent
        }
        return null
    }

    private fun isComponentTag(tag: XmlTag): Boolean {
        val tagName = tag.name
        val project = tag.project
        val files = ComponentFileLocator.findAllComponentFiles(project, tagName)
        return files.isNotEmpty()
    }
}

