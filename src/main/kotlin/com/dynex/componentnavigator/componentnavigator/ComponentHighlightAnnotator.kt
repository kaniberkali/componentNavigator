package com.dynex.componentNavigator

import com.intellij.lang.annotation.AnnotationHolder
import com.intellij.lang.annotation.Annotator
import com.intellij.lang.annotation.HighlightSeverity
import com.intellij.openapi.editor.markup.EffectType
import com.intellij.openapi.editor.markup.TextAttributes
import com.intellij.psi.PsiElement
import com.intellij.psi.xml.XmlTag
import com.intellij.psi.xml.XmlToken
import com.intellij.psi.xml.XmlTokenType
import com.intellij.ui.JBColor
import java.awt.Font

class ComponentHighlightAnnotator : Annotator {

    private val multipleComponentAttributes = TextAttributes().apply {
        foregroundColor = JBColor(0xCC0000, 0xFF6B6B)
        effectType = EffectType.BOLD_LINE_UNDERSCORE
        effectColor = JBColor(0xCC0000, 0xFF6B6B)
        fontType = Font.BOLD
    }

    private val unknownComponentAttributes = TextAttributes().apply {
        effectType = EffectType.WAVE_UNDERSCORE
        effectColor = JBColor(0xCC0000, 0xFF6B6B)
    }

    override fun annotate(element: PsiElement, holder: AnnotationHolder) {
        if (element !is XmlToken || element.tokenType != XmlTokenType.XML_NAME) {
            return
        }
        val xmlTag = element.parent as? XmlTag ?: return
        val tagName = xmlTag.name
        val project = element.project
        val files = ComponentFileLocator.findAllComponentFiles(project, tagName)

        if (files.isEmpty()) {
            holder.newSilentAnnotation(HighlightSeverity.WARNING)
                .range(element.textRange)
                .enforcedTextAttributes(unknownComponentAttributes)
                .tooltip("Unknown component: $tagName")
                .create()
            return
        }

        if (files.size > 1) {
            val filePaths = files.joinToString("<br>• ") {
                getRelativePath(it.path)
            }
            val message = "<html><b>⚠ Multiple component files (${files.size}):</b><br>• $filePaths<br><br>" +
                         "<i>Click to see all options</i></html>"

            holder.newAnnotation(HighlightSeverity.INFORMATION, "Multiple components")
                .range(element.textRange)
                .enforcedTextAttributes(multipleComponentAttributes)
                .tooltip(message)
                .create()
        } else {
            val file = files.first()
            val relativePath = getRelativePath(file.path)

            holder.newSilentAnnotation(HighlightSeverity.INFORMATION)
                .range(element.textRange)
                .tooltip("Component: $relativePath")
                .create()
        }
    }

    private fun getRelativePath(fullPath: String): String {
        val normalized = fullPath.replace('\\', '/')
        val componentsIndex = normalized.lastIndexOf("components/")
        if (componentsIndex != -1) {
            return normalized.substring(componentsIndex)
        }
        val layoutsIndex = normalized.lastIndexOf("layouts/")
        if (layoutsIndex != -1) {
            return normalized.substring(layoutsIndex)
        }
        return normalized.substringAfterLast('/')
    }
}
