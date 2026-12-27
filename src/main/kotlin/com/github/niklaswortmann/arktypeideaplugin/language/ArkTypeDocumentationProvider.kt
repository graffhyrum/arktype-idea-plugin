package com.github.niklaswortmann.arktypeideaplugin.language

import com.intellij.lang.documentation.AbstractDocumentationProvider
import com.intellij.lang.javascript.psi.JSLiteralExpression
import com.intellij.psi.PsiElement
import com.intellij.psi.util.PsiTreeUtil

/**
 * Documentation provider for ArkType vocabulary words in host literals and injected ArkType tokens.
 */
class ArkTypeDocumentationProvider : AbstractDocumentationProvider() {

    override fun generateDoc(element: PsiElement?, originalElement: PsiElement?): String? {
        val candidates = listOfNotNull(element, originalElement)

        // Injected ArkType tokens already carry the host context established by the injector.
        candidates.firstOrNull { it.language == ArkTypeLanguage.INSTANCE }
            ?.let { return ArkTypeVocabulary.documentationFor(it.text) }

        val host = candidates
            .mapNotNull { PsiTreeUtil.getParentOfType(it, JSLiteralExpression::class.java, false) }
            .firstOrNull { it.isStringLiteral && ArkTypeExpressionRecognizer.isArkTypeExpression(it) }
            ?: return null

        val text = host.text
        if (text.length < 2) return null
        return ArkTypeVocabulary.documentationFor(text.substring(1, text.length - 1))
    }
}
