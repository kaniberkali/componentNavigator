package com.dynex.componentNavigator

import com.intellij.patterns.PlatformPatterns
import com.intellij.patterns.XmlPatterns
import com.intellij.psi.*
import com.intellij.psi.xml.XmlTokenType
import com.intellij.util.ProcessingContext

class ComponentReferenceContributor : PsiReferenceContributor() {

    override fun registerReferenceProviders(registrar: PsiReferenceRegistrar) {
        registrar.registerReferenceProvider(
            PlatformPatterns.psiElement(XmlTokenType.XML_NAME)
                .inside(XmlPatterns.xmlTag()),
            ComponentReferenceProvider()
        )
    }
}

class ComponentReferenceProvider : PsiReferenceProvider() {
    override fun getReferencesByElement(
        element: PsiElement,
        context: ProcessingContext
    ): Array<PsiReference> {
        val text = element.text
        return arrayOf(ComponentReference(element, text))
    }
}