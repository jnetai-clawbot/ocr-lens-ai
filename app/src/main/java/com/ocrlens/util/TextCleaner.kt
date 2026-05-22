package com.ocrlens.util

import com.ocrlens.data.model.CleanedText

object TextCleaner {
    private val urlPattern = Regex(
        "https?://[\\w\\-]+(\\.[\\w\\-]+)+[/#?]?.*|www\\.[\\w\\-]+(\\.[\\w\\-]+)+[/#?]?.*"
    )
    private val emailPattern = Regex("[a-zA-Z0-9._%+\\-]+@[a-zA-Z0-9.\\-]+\\.[a-zA-Z]{2,}")
    private val phonePattern = Regex(
        "\\+?[\\d\\-() ]{7,}|\\d{3}[\\-.]?\\d{3}[\\-.]?\\d{4}"
    )

    fun clean(rawText: String): CleanedText {
        if (rawText.isBlank()) return CleanedText("")

        var cleaned = rawText
            .replace(Regex("[ \\t]+"), " ")
            .replace(Regex("(?m)^[ \\t]+"), "")
            .replace(Regex("(?m)[ \\t]+$"), "")

        cleaned = Regex("(?m)\\n{3,}").replace(cleaned, "\n\n")

        cleaned = Regex("(?m)^([a-z])\\.\\s+").replace(cleaned) { match ->
            val start = match.groupValues[1].uppercase() + ". "
            start
        }

        cleaned = Regex("\\b(the the|is is|in in|a a|an an|and and|of of|to to|for for)\\b",
            RegexOption.IGNORE_CASE).replace(cleaned) { match ->
            match.value.split(" ").first()
        }

        val urls = urlPattern.findAll(cleaned).map { it.value }.toList()
        val emails = emailPattern.findAll(cleaned).map { it.value }.toList()
        val phones = phonePattern.findAll(cleaned).map { it.value }.toList()

        return CleanedText(
            text = cleaned.trim(),
            detectedUrls = urls,
            detectedEmails = emails,
            detectedPhones = phones
        )
    }

    fun quickFormat(text: String): String {
        return text
            .replace(Regex("[ \\t]+"), " ")
            .trim()
    }
}
