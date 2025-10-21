package com.dynex.componentNavigator

import com.intellij.openapi.util.TextRange
import com.intellij.psi.*

class ComponentReference(
    element: PsiElement,
    private val tagName: String
) : PsiReferenceBase<PsiElement>(element, TextRange(0, element.textLength)) {

    override fun resolve(): PsiElement? {
        val project = element.project
        val componentFile = ComponentFileLocator.findComponentFile(project, tagName) ?: return null
        return PsiManager.getInstance(project).findFile(componentFile)
    }

    override fun getVariants(): Array<Any> {
        return emptyArray()
    }
}