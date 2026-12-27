package com.github.niklaswortmann.arktypeideaplugin.language

import com.intellij.lang.documentation.DocumentationMarkup

/**
 * Classification of an ArkType word known to the vocabulary.
 */
enum class ArkTypeWordKind {
    KEYWORD,
    SUBTYPE,
    IDENTIFIER
}

/**
 * Single source of truth for ArkType keywords, subtypes, and their documentation text.
 *
 * The catalog preserves the existing word sets and descriptions; no new syntax is introduced.
 */
object ArkTypeVocabulary {

    private data class Term(
        val word: String,
        val kind: ArkTypeWordKind,
        val description: String
    )

    private val terms: List<Term> = listOf(
        // TypeScript keywords (excluding 'any' and 'void')
        Term("string", ArkTypeWordKind.KEYWORD, "Validates that a value is a string."),
        Term("number", ArkTypeWordKind.KEYWORD, "Validates that a value is a number."),
        Term("boolean", ArkTypeWordKind.KEYWORD, "Validates that a value is a boolean."),
        Term("object", ArkTypeWordKind.KEYWORD, "Validates that a value is an object."),
        Term("array", ArkTypeWordKind.KEYWORD, "Validates that a value is an array."),
        Term("Date", ArkTypeWordKind.KEYWORD, "Validates that a value is a Date object."),
        Term("null", ArkTypeWordKind.KEYWORD, "Validates that a value is null."),
        Term("undefined", ArkTypeWordKind.KEYWORD, "Validates that a value is undefined."),

        // ArkType utility types
        Term("Record", ArkTypeWordKind.KEYWORD, "Creates a type with specified keys and values."),
        Term("Partial", ArkTypeWordKind.KEYWORD, "Makes all properties in a type optional."),
        Term("Required", ArkTypeWordKind.KEYWORD, "Makes all properties in a type required."),
        Term("Pick", ArkTypeWordKind.KEYWORD, "Constructs a type by picking the specified properties from a type."),
        Term("Omit", ArkTypeWordKind.KEYWORD, "Constructs a type by omitting the specified properties from a type."),
        Term("Exclude", ArkTypeWordKind.KEYWORD, "Constructs a type by excluding from a union type all types that are assignable to the specified type."),
        Term("Extract", ArkTypeWordKind.KEYWORD, "Constructs a type by extracting from a union type all types that are assignable to the specified type."),

        // Subtype keywords
        Term("date", ArkTypeWordKind.SUBTYPE, "Validates that a string is a valid date format."),
        Term("iso", ArkTypeWordKind.SUBTYPE, "Validates that a string is in ISO date format."),
        Term("parse", ArkTypeWordKind.SUBTYPE, "Transforms a string into a Date object."),
        Term("root", ArkTypeWordKind.SUBTYPE, "Gets the base type of a subtyped module."),

        // Number subtypes
        Term("integer", ArkTypeWordKind.SUBTYPE, "Validates that a number is an integer."),
        Term("positive", ArkTypeWordKind.SUBTYPE, "Validates that a number is positive."),
        Term("negative", ArkTypeWordKind.SUBTYPE, "Validates that a number is negative."),
        Term("min", ArkTypeWordKind.SUBTYPE, "Validates that a number is greater than or equal to a minimum value."),
        Term("max", ArkTypeWordKind.SUBTYPE, "Validates that a number is less than or equal to a maximum value."),
        Term("range", ArkTypeWordKind.SUBTYPE, "Validates that a number is within a specified range."),

        // Boolean subtypes
        Term("true", ArkTypeWordKind.SUBTYPE, "Validates that a boolean is true."),
        Term("false", ArkTypeWordKind.SUBTYPE, "Validates that a boolean is false."),

        // Object subtypes
        Term("keys", ArkTypeWordKind.SUBTYPE, "Gets the keys of an object type."),
        Term("values", ArkTypeWordKind.SUBTYPE, "Gets the values of an object type."),
        Term("entries", ArkTypeWordKind.SUBTYPE, "Gets the entries of an object type."),

        // Array subtypes
        Term("length", ArkTypeWordKind.SUBTYPE, "Validates the length of an array."),
        Term("items", ArkTypeWordKind.SUBTYPE, "Validates the items of an array.")
    )

    private val byWord: Map<String, Term> = terms.associateBy { it.word }

    val keywords: Set<String> = terms.filter { it.kind == ArkTypeWordKind.KEYWORD }.map { it.word }.toSet()
    val subtypes: Set<String> = terms.filter { it.kind == ArkTypeWordKind.SUBTYPE }.map { it.word }.toSet()

    fun kindOf(word: String): ArkTypeWordKind = byWord[word]?.kind ?: ArkTypeWordKind.IDENTIFIER

    fun documentationFor(word: String): String? {
        val description = byWord[word]?.description ?: return null
        return documentationMarkup(word, description)
    }

    internal fun documentationMarkup(word: String, description: String): String =
        DocumentationMarkup.DEFINITION_START +
            word +
            DocumentationMarkup.DEFINITION_END +
            DocumentationMarkup.CONTENT_START +
            description +
            DocumentationMarkup.CONTENT_END
}
