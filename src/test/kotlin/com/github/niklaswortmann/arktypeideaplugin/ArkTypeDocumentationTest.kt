package com.github.niklaswortmann.arktypeideaplugin

import com.github.niklaswortmann.arktypeideaplugin.language.ArkTypeDocumentationProvider
import com.github.niklaswortmann.arktypeideaplugin.language.ArkTypeFileType
import com.intellij.lang.documentation.DocumentationMarkup
import com.intellij.testFramework.fixtures.BasePlatformTestCase

/**
 * Tests the real documentation interface through host and injected PSI elements.
 */
class ArkTypeDocumentationTest : BasePlatformTestCase() {

    private val provider = ArkTypeDocumentationProvider()

    fun testKeywordInTypeScriptTypeCall() {
        myFixture.configureByText("Keywords.ts", """const t = type("str<caret>ing")""")

        assertEquals(
            expectedDoc("string", "Validates that a value is a string."),
            docAtCaret()
        )
    }

    fun testSubtypeInTypeScriptScope() {
        myFixture.configureByText(
            "Subtypes.ts",
            """const s = scope({ count: "inte<caret>ger" })"""
        )

        assertEquals(
            expectedDoc("integer", "Validates that a number is an integer."),
            docAtCaret()
        )
    }

    fun testKeywordInJavaScriptTypeCall() {
        myFixture.configureByText("Keywords.js", """const t = type("bo<caret>olean")""")

        assertEquals(
            expectedDoc("boolean", "Validates that a value is a boolean."),
            docAtCaret()
        )
    }

    fun testLiteralOutsideArkTypeCallHasNoDocumentation() {
        myFixture.configureByText("Plain.ts", """const s = "str<caret>ing"""")
        assertNull(docAtCaret())

        myFixture.configureByText("Log.js", """console.log("num<caret>ber")""")
        assertNull(docAtCaret())
    }

    fun testUnknownWordInsideArkTypeCallHasNoDocumentation() {
        myFixture.configureByText("Unknown.ts", """const t = type("customIdent<caret>ifier")""")
        assertNull(docAtCaret())
    }

    fun testArkTypeLanguageToken() {
        myFixture.configureByText(ArkTypeFileType.INSTANCE, "str<caret>ing")
        val element = myFixture.file.findElementAt(myFixture.caretOffset)
        assertNotNull(element)

        assertEquals(
            expectedDoc("string", "Validates that a value is a string."),
            provider.generateDoc(element, element)
        )
        assertEquals(
            expectedDoc("string", "Validates that a value is a string."),
            provider.generateDoc(null, element)
        )

        myFixture.configureByText(ArkTypeFileType.INSTANCE, "customIdent<caret>ifier")
        val unknown = myFixture.file.findElementAt(myFixture.caretOffset)
        assertNull(provider.generateDoc(unknown, unknown))
    }

    private fun docAtCaret(): String? {
        val element = myFixture.file.findElementAt(myFixture.caretOffset)
        assertNotNull("No PSI element at caret", element)
        return provider.generateDoc(element, element)
    }

    private fun expectedDoc(word: String, description: String): String =
        DocumentationMarkup.DEFINITION_START +
            word +
            DocumentationMarkup.DEFINITION_END +
            DocumentationMarkup.CONTENT_START +
            description +
            DocumentationMarkup.CONTENT_END
}
