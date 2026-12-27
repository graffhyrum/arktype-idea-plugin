package com.github.niklaswortmann.arktypeideaplugin

import com.github.niklaswortmann.arktypeideaplugin.language.ArkTypeExpressionRecognizer
import com.intellij.testFramework.fixtures.BasePlatformTestCase

/**
 * Tests the shared ArkType host-context recognition interface.
 */
class ArkTypeExpressionRecognitionTest : BasePlatformTestCase() {


    fun testDefinitionCallsInTypeScript() {
        val content = """
            type("defType")
            generic("defGeneric")
            scope({ defScope: "defScopeValue" })
            define("defDefine")
            match("defMatch", "defMatchCase")
            fn("defFn")
            module("defModule")
            arkType("defArkType")
        """.trimIndent()
        myFixture.configureByText("Definitions.ts", content)

        for (literal in listOf(
            "defType", "defGeneric", "defScopeValue", "defDefine",
            "defMatch", "defMatchCase", "defFn", "defModule", "defArkType"
        )) {
            assertRecognition(content, literal, true)
        }
    }

    fun testChainedMethodsInTypeScript() {
        val content = """
            const a = type("string").and("chainedAnd")
            const b = type("string").to("chainedTo")
            const c = type("string").satisfies("chainedSatisfies")
        """.trimIndent()
        myFixture.configureByText("Chained.ts", content)

        for (literal in listOf("chainedAnd", "chainedTo", "chainedSatisfies")) {
            assertRecognition(content, literal, true)
        }
    }

    fun testDefinitionCallInJavaScript() {
        val content = """const t = type("jsDefinition")"""
        myFixture.configureByText("Definition.js", content)

        assertRecognition(content, "jsDefinition", true)
    }

    fun testUnrelatedCallsAndPlainLiteralsInJavaScript() {
        val content = """
            console.log("unrelatedLog")
            Math.max("unrelatedMax")
            const plain = "plainLiteral"
        """.trimIndent()
        myFixture.configureByText("Unrelated.js", content)

        for (literal in listOf("unrelatedLog", "unrelatedMax", "plainLiteral")) {
            assertRecognition(content, literal, false)
        }
    }

    private fun assertRecognition(content: String, literal: String, expected: Boolean) {
        val quoted = "\"$literal\""
        val index = content.indexOf(quoted)
        assertTrue("Missing literal '$quoted' in fixture", index >= 0)
        val element = myFixture.file.findElementAt(index + 1)
        assertNotNull("No PSI element for '$quoted'", element)
        assertEquals("Recognition for '$quoted'", expected, ArkTypeExpressionRecognizer.isArkTypeExpression(element!!))
    }
}
