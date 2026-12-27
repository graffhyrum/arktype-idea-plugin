package com.github.niklaswortmann.arktypeideaplugin.language

import com.intellij.lang.injection.MultiHostInjector
import com.intellij.lang.injection.MultiHostRegistrar
import com.intellij.lang.javascript.psi.JSLiteralExpression
import com.intellij.psi.PsiElement

/**
 * Language injector for ArkType expressions in JavaScript/TypeScript files.
 * Host eligibility lives here; fragment registration lives in ArkTypeInjection.
 */
class ArkTypeLanguageInjector : MultiHostInjector {
    override fun elementsToInjectIn(): List<Class<out PsiElement>> {
        return listOf(JSLiteralExpression::class.java)
    }

    override fun getLanguagesToInject(registrar: MultiHostRegistrar, host: PsiElement) {
        if (host !is JSLiteralExpression) {
            return
        }

        val language = host.containingFile?.language?.id
        if (language != "JavaScript" && language != "TypeScript" && language != "TypeScript JSX" && language != "JavaScript JSX") {
            return
        }

        if (!ArkTypeExpressionRecognizer.isArkTypeExpression(host)) {
            return
        }

        ArkTypeInjection.inject(registrar, host)
    }
}
