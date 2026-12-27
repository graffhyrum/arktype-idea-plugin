package com.github.niklaswortmann.arktypeideaplugin.language

import com.intellij.psi.tree.IElementType

/**
 * Token types for ArkType language.
 */
class ArkTypeTokenType(debugName: String) : IElementType(debugName, ArkTypeLanguage.INSTANCE) {
    companion object {
        val KEYWORD = ArkTypeTokenType("KEYWORD")
        val SUBTYPE = ArkTypeTokenType("SUBTYPE")
        val STRING = ArkTypeTokenType("STRING")
        val NUMBER = ArkTypeTokenType("NUMBER")
        val OPERATOR = ArkTypeTokenType("OPERATOR")
        val IDENTIFIER = ArkTypeTokenType("IDENTIFIER")
        val DOT = ArkTypeTokenType("DOT")
    }
}
