package com.github.niklaswortmann.arktypeideaplugin.language

import com.intellij.lang.injection.MultiHostInjector
import com.intellij.lang.injection.MultiHostRegistrar
import com.intellij.openapi.util.TextRange
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiLanguageInjectionHost
import com.intellij.lang.javascript.psi.*
import com.intellij.lang.javascript.psi.impl.JSLiteralExpressionImpl

/**
 * Language injector for ArkType expressions in JavaScript/TypeScript files.
 * Handles complex type expressions including:
 * - Array type expressions with bounds (e.g., "0 < string[] <= 10")
 * - Date expressions (e.g., "Date < d'2000-01-01'")
 * - Optional properties (e.g., "optionalKey?": "number[]")
 * - Computed property names (e.g., [symbolicKey]: "string?")
 * - Template literals (e.g., `Date < ${Date.now()}`)
 */
class ArkTypeLanguageInjector : MultiHostInjector {
    override fun elementsToInjectIn(): List<Class<out PsiElement>> {
        // Return JSLiteralExpression to target string literals in JavaScript/TypeScript files
        return listOf(JSLiteralExpression::class.java)
    }

    override fun getLanguagesToInject(registrar: MultiHostRegistrar, host: PsiElement) {
        if (host !is JSLiteralExpression) {
            return
        }

        // Check if the element is in a JavaScript or TypeScript file
        val language = host.containingFile?.language?.id
        if (language != "JavaScript" && language != "TypeScript" && language != "TypeScript JSX" && language != "JavaScript JSX") {
            return
        }

        // Check if this string is inside an ArkType function call or chained method
        if (!ArkTypeExpressionRecognizer.isArkTypeExpression(host)) {
            return
        }

        // Handle different types of literals
        when (host) {
            is JSLiteralExpressionImpl -> {
                val text = host.text
                when {
                    // Handle regular string literals (single or double quotes)
                    host.isStringLiteral -> {
                        injectIntoStringLiteral(registrar, host)
                    }

                    // Handle template literals (backtick strings)
                    text.startsWith("`") && text.endsWith("`") -> {
                        injectIntoTemplateLiteral(registrar, host, text)
                    }
                }
            }
            else -> {
                // Handle other types of literals if needed
            }
        }
    }

    private fun injectIntoStringLiteral(registrar: MultiHostRegistrar, host: JSLiteralExpression) {
        val content = host.text
        // Skip if not a proper string literal
        if (content.length < 2) return

        // Remove quotes from the string content
        val unquotedContent = content.substring(1, content.length - 1)

        // Use our custom ArkType language for injection
        registrar.startInjecting(ArkTypeLanguage.INSTANCE)

        // For ArkType, we need a more flexible context that can handle all the complex expressions
        // Instead of trying to determine the specific type of expression, we'll use a more general approach
        // that can handle all the examples from the issue description
        val prefix = "type ArkType = "
        val suffix = ";"

        registrar.addPlace(
            prefix, 
            suffix, 
            host as PsiLanguageInjectionHost, 
            TextRange(1, content.length - 1)
        )

        registrar.doneInjecting()
    }

    private fun injectIntoTemplateLiteral(registrar: MultiHostRegistrar, host: JSLiteralExpression, content: String) {
        // Skip if not a proper template literal
        if (content.length < 2) return

        // Remove backticks from the template literal content
        val unquotedContent = content.substring(1, content.length - 1)

        // Use our custom ArkType language for injection
        registrar.startInjecting(ArkTypeLanguage.INSTANCE)

        // For ArkType, we need a more flexible context that can handle all the complex expressions
        // Use the same approach as for string literals for consistency
        val prefix = "type ArkType = "
        val suffix = ";"

        registrar.addPlace(
            prefix, 
            suffix, 
            host as PsiLanguageInjectionHost, 
            TextRange(1, content.length - 1)
        )

        registrar.doneInjecting()
    }
}
