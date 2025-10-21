package com.dynex.componentNavigator

import com.intellij.lang.annotation.AnnotationHolder
import com.intellij.lang.annotation.ExternalAnnotator
import com.intellij.psi.PsiFile
import com.intellij.psi.xml.XmlFile
import com.intellij.psi.xml.XmlTag

class ComponentTagAnnotator : ExternalAnnotator<PsiFile, List<XmlTag>>() {
    override fun collectInformation(file: PsiFile): PsiFile? {
        return if (file is XmlFile) file else null
    }

    override fun doAnnotate(file: PsiFile?): List<XmlTag>? {
        if (file !is XmlFile) return null

        val tags = mutableListOf<XmlTag>()
        file.accept(object : com.intellij.psi.XmlRecursiveElementVisitor() {
            override fun visitXmlTag(tag: XmlTag) {
                super.visitXmlTag(tag)
                if (isComponentTag(tag)) {
                    tags.add(tag)
                }
            }
        })

        return tags
    }

    override fun apply(file: PsiFile, annotationResult: List<XmlTag>?, holder: AnnotationHolder) {
    }

    private fun isComponentTag(tag: XmlTag): Boolean {
        val tagName = tag.name
        val project = tag.project
        val files = ComponentFileLocator.findAllComponentFiles(project, tagName)
        return files.isNotEmpty()
    }
}

