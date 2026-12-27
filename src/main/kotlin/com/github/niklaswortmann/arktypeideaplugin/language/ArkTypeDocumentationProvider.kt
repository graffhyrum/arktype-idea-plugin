package com.github.niklaswortmann.arktypeideaplugin.language

import com.intellij.lang.documentation.AbstractDocumentationProvider
import com.intellij.lang.javascript.psi.JSLiteralExpression
import com.intellij.psi.PsiElement
import com.intellij.lang.javascript.psi.JSArgumentList

/**
 * Documentation provider for ArkType keywords.
 * Provides quick documentation for ArkType keywords and subtypes.
 */
class ArkTypeDocumentationProvider : AbstractDocumentationProvider() {

    override fun generateDoc(element: PsiElement?, originalElement: PsiElement?): String? {
        if (element !is JSLiteralExpression || element !is JSArgumentList) return null

        // Check if the element is inside an ArkType function call or chained method
        if (!ArkTypeExpressionRecognizer.isArkTypeExpression(element)) {
            return null
        }

        // Check if the element is a string literal
        if (!element.isStringLiteral) return null

        // Get the text without quotes
        val text = element.text.let {
            if (it.length >= 2) it.substring(1, it.length - 1) else it
        }

        // Check if the text is a keyword or subtype
        return when (ArkTypeVocabulary.kindOf(text)) {
            ArkTypeWordKind.KEYWORD -> generateKeywordDoc(text)
            ArkTypeWordKind.SUBTYPE -> generateSubtypeDoc(text)
            ArkTypeWordKind.IDENTIFIER -> null
        }
    }

    /**
     * Generates documentation for ArkType keywords.
     */
    fun generateKeywordDoc(keyword: String): String =
        ArkTypeVocabulary.documentationFor(keyword)
            ?: ArkTypeVocabulary.documentationMarkup(keyword, "ArkType keyword: $keyword")

    /**
     * Generates documentation for ArkType subtypes.
     */
    fun generateSubtypeDoc(subtype: String): String =
        ArkTypeVocabulary.documentationFor(subtype)
            ?: ArkTypeVocabulary.documentationMarkup(subtype, "ArkType subtype: $subtype")
}
