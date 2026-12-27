package com.github.niklaswortmann.arktypeideaplugin

import com.github.niklaswortmann.arktypeideaplugin.language.ArkTypeLanguage
import com.intellij.lang.injection.InjectedLanguageManager
import com.intellij.lang.javascript.psi.JSLiteralExpression
import com.intellij.psi.PsiFile
import com.intellij.psi.util.PsiTreeUtil
import com.intellij.testFramework.fixtures.BasePlatformTestCase

/**
 * Crosses the real multi-host injection seam for ArkType fragments in TypeScript literals.
 */
class ArkTypeInjectionTest : BasePlatformTestCase() {

    fun testStringLiteralIsInjected() {
        val file = configure("InjectionString.ts", """const t = type("string")""")
        assertInjectedFragments(file, "string")
    }

    fun testTemplateLiteralWithInterpolationIsInjected() {
        val file = configure(
            "InjectionTemplate.ts",
            """const t = type(`string < ${'$'}{Date.now()}`)"""
        )
        assertInjectedFragments(file, "string < ${'$'}{Date.now()}")
    }

    fun testChainedCallLiteralsAreInjected() {
        val file = configure(
            "InjectionChained.ts",
            """const t = type("string").and("number > 0")"""
        )
        assertInjectedFragments(file, "string", "number > 0")
    }

    fun testUnrelatedStringLiteralIsNotInjected() {
        val file = configure("InjectionUnrelated.ts", """const plain = "plainLiteral"""")
        assertInjectedFragments(file)
    }

    private fun configure(fileName: String, content: String): PsiFile =
        myFixture.configureByText(fileName, content)

    private fun assertInjectedFragments(file: PsiFile, vararg expectedFragments: String) {
        val manager = InjectedLanguageManager.getInstance(project)
        val hosts = PsiTreeUtil.findChildrenOfType(file, JSLiteralExpression::class.java)
        val injected = hosts
            .flatMap { host -> manager.getInjectedPsiFiles(host).orEmpty().mapNotNull { it.first as? PsiFile } }
            .filter { it.language == ArkTypeLanguage.INSTANCE }
        assertEquals("Injected ArkType file count", expectedFragments.size, injected.size)
        val actualTexts = injected.map { it.text }.toSet()
        for (fragment in expectedFragments) {
            assertTrue(
                "Missing injected fragment '$fragment' in $actualTexts",
                actualTexts.contains("type ArkType = $fragment;")
            )
        }
    }
}
