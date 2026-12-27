package com.github.niklaswortmann.arktypeideaplugin

import com.github.niklaswortmann.arktypeideaplugin.language.ArkTypeLexer
import com.github.niklaswortmann.arktypeideaplugin.language.ArkTypeTokenType
import com.github.niklaswortmann.arktypeideaplugin.language.ArkTypeVocabulary
import com.github.niklaswortmann.arktypeideaplugin.language.ArkTypeWordKind
import com.intellij.lang.documentation.DocumentationMarkup
import com.intellij.psi.TokenType
import junit.framework.TestCase

/**
 * Crosses the vocabulary interface used by the lexer, highlighter, and documentation provider.
 */
class ArkTypeVocabularyTest : TestCase() {

    private val expectedDescriptions: Map<String, String> = mapOf(
        "string" to "Validates that a value is a string.",
        "number" to "Validates that a value is a number.",
        "boolean" to "Validates that a value is a boolean.",
        "object" to "Validates that a value is an object.",
        "array" to "Validates that a value is an array.",
        "Date" to "Validates that a value is a Date object.",
        "null" to "Validates that a value is null.",
        "undefined" to "Validates that a value is undefined.",
        "Record" to "Creates a type with specified keys and values.",
        "Partial" to "Makes all properties in a type optional.",
        "Required" to "Makes all properties in a type required.",
        "Pick" to "Constructs a type by picking the specified properties from a type.",
        "Omit" to "Constructs a type by omitting the specified properties from a type.",
        "Exclude" to "Constructs a type by excluding from a union type all types that are assignable to the specified type.",
        "Extract" to "Constructs a type by extracting from a union type all types that are assignable to the specified type.",

        "date" to "Validates that a string is a valid date format.",
        "iso" to "Validates that a string is in ISO date format.",
        "parse" to "Transforms a string into a Date object.",
        "root" to "Gets the base type of a subtyped module.",
        "integer" to "Validates that a number is an integer.",
        "positive" to "Validates that a number is positive.",
        "negative" to "Validates that a number is negative.",
        "min" to "Validates that a number is greater than or equal to a minimum value.",
        "max" to "Validates that a number is less than or equal to a maximum value.",
        "range" to "Validates that a number is within a specified range.",
        "true" to "Validates that a boolean is true.",
        "false" to "Validates that a boolean is false.",
        "keys" to "Gets the keys of an object type.",
        "values" to "Gets the values of an object type.",
        "entries" to "Gets the entries of an object type.",
        "length" to "Validates the length of an array.",
        "items" to "Validates the items of an array."
    )

    fun testCatalogSizeAndClassification() {
        assertEquals(15, ArkTypeVocabulary.keywords.size)
        assertEquals(17, ArkTypeVocabulary.subtypes.size)
        assertEquals(32, expectedDescriptions.size)
        assertEquals(expectedDescriptions.keys, ArkTypeVocabulary.keywords + ArkTypeVocabulary.subtypes)

        for (keyword in ArkTypeVocabulary.keywords) {
            assertEquals("kindOf($keyword)", ArkTypeWordKind.KEYWORD, ArkTypeVocabulary.kindOf(keyword))
        }
        for (subtype in ArkTypeVocabulary.subtypes) {
            assertEquals("kindOf($subtype)", ArkTypeWordKind.SUBTYPE, ArkTypeVocabulary.kindOf(subtype))
        }
        assertEquals(ArkTypeWordKind.IDENTIFIER, ArkTypeVocabulary.kindOf("customIdentifier"))
        assertEquals(ArkTypeWordKind.IDENTIFIER, ArkTypeVocabulary.kindOf("string.date"))
    }

    fun testDocumentationForEveryTermAndUnknownWords() {
        for ((word, description) in expectedDescriptions) {
            val expected = DocumentationMarkup.DEFINITION_START +
                word +
                DocumentationMarkup.DEFINITION_END +
                DocumentationMarkup.CONTENT_START +
                description +
                DocumentationMarkup.CONTENT_END
            assertEquals("documentationFor($word)", expected, ArkTypeVocabulary.documentationFor(word))
        }

        assertNull(ArkTypeVocabulary.documentationFor("customIdentifier"))
        assertNull(ArkTypeVocabulary.documentationFor(""))
        assertNull(ArkTypeVocabulary.documentationFor("string.date"))
    }

    fun testLexerClassifiesThroughVocabulary() {
        val lexer = ArkTypeLexer().apply { start("string date customIdentifier") }
        val tokens = mutableListOf<com.intellij.psi.tree.IElementType>()
        while (true) {
            val token = lexer.tokenType ?: break
            tokens.add(token)
            lexer.advance()
        }
        assertEquals(
            listOf(
                ArkTypeTokenType.KEYWORD,
                TokenType.WHITE_SPACE,
                ArkTypeTokenType.SUBTYPE,
                TokenType.WHITE_SPACE,
                ArkTypeTokenType.IDENTIFIER
            ),
            tokens
        )
    }
}
