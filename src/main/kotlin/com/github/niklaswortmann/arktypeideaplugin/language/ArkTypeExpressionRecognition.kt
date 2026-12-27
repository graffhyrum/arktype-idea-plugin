package com.github.niklaswortmann.arktypeideaplugin.language

import com.intellij.lang.javascript.psi.JSCallExpression
import com.intellij.lang.javascript.psi.JSReferenceExpression
import com.intellij.psi.PsiElement

/**
 * Single source of truth for the ArkType host-context rules shared by injection and documentation.
 */
object ArkTypeExpressionRecognizer {
    private val DEFINITION_PATTERN = Regex("(type|generic|scope|define|match|fn|module|[aA]rk[a-zA-Z]*)")
    private val CHAINED_PATTERN = Regex("(and|or|case|in|extends|ifExtends|intersect|merge|exclude|extract|overlaps|subsumes|to|satisfies)")

    fun isArkTypeExpression(element: PsiElement): Boolean {
        var current = element.parent
        while (current != null) {
            if (current is JSCallExpression) {
                val methodExpression = current.methodExpression
                if (methodExpression is JSReferenceExpression) {
                    val methodName = methodExpression.referenceName ?: ""
                    val isDefinition = DEFINITION_PATTERN.matches(methodName)
                    val isChainedMethod = methodExpression.qualifier != null && CHAINED_PATTERN.matches(methodName)
                    if (isDefinition || isChainedMethod) {
                        return true
                    }
                }
            }
            current = current.parent
        }
        return false
    }
}
