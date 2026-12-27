package com.github.niklaswortmann.arktypeideaplugin

import com.github.niklaswortmann.arktypeideaplugin.language.ArkTypeLanguage
import com.github.niklaswortmann.arktypeideaplugin.language.ArkTypeSyntaxHighlighter
import com.github.niklaswortmann.arktypeideaplugin.language.ArkTypeTokenType
import com.intellij.openapi.editor.colors.TextAttributesKey
import com.intellij.psi.TokenType
import com.intellij.psi.tree.IElementType
import com.intellij.testFramework.fixtures.BasePlatformTestCase

/**
 * Tests the public highlighting interface: getHighlightingLexer() and getTokenHighlights().
 */
class ArkTypeHighlightingTest : BasePlatformTestCase() {

    private val sample = """string.date number.integer > 0 "hello" myType @"""

    private data class HighlightedToken(
        val type: IElementType,
        val text: String,
        val attributes: List<TextAttributesKey>
    )

    private fun expectedTokens(): List<HighlightedToken> = listOf(
        HighlightedToken(ArkTypeTokenType.KEYWORD, "string", listOf(ArkTypeSyntaxHighlighter.KEYWORD)),
        HighlightedToken(ArkTypeTokenType.DOT, ".", listOf(ArkTypeSyntaxHighlighter.DOT)),
        HighlightedToken(ArkTypeTokenType.SUBTYPE, "date", listOf(ArkTypeSyntaxHighlighter.SUBTYPE)),
        HighlightedToken(TokenType.WHITE_SPACE, " ", emptyList()),
        HighlightedToken(ArkTypeTokenType.KEYWORD, "number", listOf(ArkTypeSyntaxHighlighter.KEYWORD)),
        HighlightedToken(ArkTypeTokenType.DOT, ".", listOf(ArkTypeSyntaxHighlighter.DOT)),
        HighlightedToken(ArkTypeTokenType.SUBTYPE, "integer", listOf(ArkTypeSyntaxHighlighter.SUBTYPE)),
        HighlightedToken(TokenType.WHITE_SPACE, " ", emptyList()),
        HighlightedToken(ArkTypeTokenType.OPERATOR, ">", listOf(ArkTypeSyntaxHighlighter.OPERATOR)),
        HighlightedToken(TokenType.WHITE_SPACE, " ", emptyList()),
        HighlightedToken(ArkTypeTokenType.NUMBER, "0", listOf(ArkTypeSyntaxHighlighter.NUMBER)),
        HighlightedToken(TokenType.WHITE_SPACE, " ", emptyList()),
        HighlightedToken(ArkTypeTokenType.STRING, "\"hello\"", listOf(ArkTypeSyntaxHighlighter.STRING)),
        HighlightedToken(TokenType.WHITE_SPACE, " ", emptyList()),
        HighlightedToken(ArkTypeTokenType.IDENTIFIER, "myType", listOf(ArkTypeSyntaxHighlighter.IDENTIFIER)),
        HighlightedToken(TokenType.WHITE_SPACE, " ", emptyList()),
        HighlightedToken(TokenType.BAD_CHARACTER, "@", listOf(ArkTypeSyntaxHighlighter.BAD_CHARACTER))
    )

    fun testHighlightingLexerTokenStreamAndAttributes() {
        val highlighter = ArkTypeSyntaxHighlighter()
        val lexer = highlighter.getHighlightingLexer()
        lexer.start(sample)

        val actual = mutableListOf<HighlightedToken>()
        while (true) {
            val type = lexer.tokenType ?: break
            actual.add(
                HighlightedToken(
                    type,
                    sample.substring(lexer.tokenStart, lexer.tokenEnd),
                    highlighter.getTokenHighlights(type).toList()
                )
            )
            lexer.advance()
        }

        assertEquals(expectedTokens(), actual)
    }

    fun testPrivateAliasAndDollarLexAsIdentifiers() {
        val highlighter = ArkTypeSyntaxHighlighter()
        val lexer = highlighter.getHighlightingLexer()
        val text = "#alias ${'$'}value ${'$'}"
        val actual = mutableListOf<Pair<IElementType, String>>()
        lexer.start(text)

        while (true) {
            val type = lexer.tokenType ?: break
            actual.add(type to text.substring(lexer.tokenStart, lexer.tokenEnd))
            lexer.advance()
        }

        assertEquals(
            listOf(
                ArkTypeTokenType.IDENTIFIER to "#alias",
                TokenType.WHITE_SPACE to " ",
                ArkTypeTokenType.IDENTIFIER to "${'$'}value",
                TokenType.WHITE_SPACE to " ",
                ArkTypeTokenType.IDENTIFIER to "${'$'}"
            ),
            actual
        )
    }

    fun testTokenHighlightsIncludeBadCharacterAndUnknownToken() {
        val highlighter = ArkTypeSyntaxHighlighter()
        val expected = mapOf(
            ArkTypeTokenType.KEYWORD to ArkTypeSyntaxHighlighter.KEYWORD,
            ArkTypeTokenType.SUBTYPE to ArkTypeSyntaxHighlighter.SUBTYPE,
            ArkTypeTokenType.STRING to ArkTypeSyntaxHighlighter.STRING,
            ArkTypeTokenType.NUMBER to ArkTypeSyntaxHighlighter.NUMBER,
            ArkTypeTokenType.OPERATOR to ArkTypeSyntaxHighlighter.OPERATOR,
            ArkTypeTokenType.IDENTIFIER to ArkTypeSyntaxHighlighter.IDENTIFIER,
            ArkTypeTokenType.DOT to ArkTypeSyntaxHighlighter.DOT,
            TokenType.BAD_CHARACTER to ArkTypeSyntaxHighlighter.BAD_CHARACTER
        )

        for ((tokenType, key) in expected) {
            assertEquals("Highlights for $tokenType", listOf(key), highlighter.getTokenHighlights(tokenType).toList())
        }

        assertTrue("Whitespace has no highlights", highlighter.getTokenHighlights(TokenType.WHITE_SPACE).isEmpty())
        val unknown = IElementType("UNKNOWN", ArkTypeLanguage.INSTANCE)
        assertTrue("Unknown token has no highlights", highlighter.getTokenHighlights(unknown).isEmpty())
    }
}
