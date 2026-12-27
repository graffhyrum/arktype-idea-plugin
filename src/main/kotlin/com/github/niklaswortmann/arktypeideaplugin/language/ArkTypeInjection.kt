package com.github.niklaswortmann.arktypeideaplugin.language

import com.intellij.lang.injection.MultiHostRegistrar
import com.intellij.lang.javascript.psi.JSLiteralExpression
import com.intellij.openapi.util.TextRange
import com.intellij.psi.PsiLanguageInjectionHost

/**
 * Owns the ArkType injected fragment: literal unwrapping, context wrapping, and registration.
 */
object ArkTypeInjection {
    private const val PREFIX = "type ArkType = "
    private const val SUFFIX = ";"

    fun inject(registrar: MultiHostRegistrar, host: JSLiteralExpression): Boolean {
        if (host !is PsiLanguageInjectionHost) {
            return false
        }

        val text = host.text
        if (text.length < 2 || !hasMatchingDelimiters(text)) {
            return false
        }

        registrar.startInjecting(ArkTypeLanguage.INSTANCE)
        registrar.addPlace(PREFIX, SUFFIX, host, TextRange(1, text.length - 1))
        registrar.doneInjecting()
        return true
    }

    private fun hasMatchingDelimiters(text: String): Boolean {
        val quote = text.first()
        return quote == text.last() && (quote == '\'' || quote == '"' || quote == '`')
    }
}
