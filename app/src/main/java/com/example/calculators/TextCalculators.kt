package com.example.calculators

import kotlin.math.ceil

data class WordFrequency(
    val word: String,
    val count: Int,
)

data class WordCountOutput(
    val words: Int,
    val charactersWithSpaces: Int,
    val charactersWithoutSpaces: Int,
    val sentences: Int,
    val paragraphs: Int,
    val readingTimeLabel: String,
    val speakingTimeLabel: String,
    val averageWordLength: Double,
    val topWords: List<WordFrequency>,
)

object WordCounter {
    private val WORD_REGEX = Regex("""[\p{L}\p{N}]+(?:['’-][\p{L}\p{N}]+)*""")
    private val SENTENCE_REGEX = Regex("""[^.!?]+[.!?]+|[^.!?\s][^.!?]*$""")

    fun analyze(text: String): WordCountOutput {
        val charsWithSpaces = text.length
        val charsWithoutSpaces = text.count { !it.isWhitespace() }

        val matches = WORD_REGEX.findAll(text).map { it.value }.toList()
        val wordCount = matches.size

        val paragraphs = if (text.isBlank()) {
            0
        } else {
            text.split(Regex("""\r?\n\s*\r?\n|\r?\n"""))
                .count { it.isNotBlank() }
        }

        val sentences = if (text.isBlank()) {
            0
        } else {
            SENTENCE_REGEX.findAll(text.trim()).count { it.value.isNotBlank() }
        }

        val avgWordLength = if (wordCount == 0) {
            0.0
        } else {
            matches.sumOf { it.length }.toDouble() / wordCount.toDouble()
        }

        val topWords = matches
            .groupingBy { it.lowercase() }
            .eachCount()
            .entries
            .sortedWith(compareByDescending<Map.Entry<String, Int>> { it.value }.thenBy { it.key })
            .take(5)
            .map { WordFrequency(it.key, it.value) }

        return WordCountOutput(
            words = wordCount,
            charactersWithSpaces = charsWithSpaces,
            charactersWithoutSpaces = charsWithoutSpaces,
            sentences = sentences,
            paragraphs = paragraphs,
            readingTimeLabel = formatDurationFromWords(wordCount, wordsPerMinute = 200),
            speakingTimeLabel = formatDurationFromWords(wordCount, wordsPerMinute = 130),
            averageWordLength = avgWordLength,
            topWords = topWords,
        )
    }

    private fun formatDurationFromWords(words: Int, wordsPerMinute: Int): String {
        if (words == 0) return "0 sec"
        val totalSeconds = ceil((words.toDouble() / wordsPerMinute.toDouble()) * 60.0).toInt()
        return if (totalSeconds < 60) {
            "$totalSeconds sec"
        } else {
            val mins = totalSeconds / 60
            val secs = totalSeconds % 60
            if (secs == 0) "$mins min" else "$mins min $secs sec"
        }
    }
}

data class CharacterCountOutput(
    val totalCharacters: Int,
    val charactersWithoutSpaces: Int,
    val letters: Int,
    val digits: Int,
    val spaces: Int,
    val punctuationAndSymbols: Int,
    val lines: Int,
    val limit: Int?,
    val remaining: Int?,
    val isOverLimit: Boolean,
)

object CharacterCounter {
    fun analyze(text: String, limit: Int? = null): CharacterCountOutput {
        val total = text.length
        var withoutSpaces = 0
        var letters = 0
        var digits = 0
        var spaces = 0
        var punctuation = 0

        for (ch in text) {
            if (ch.isWhitespace()) {
                spaces++
            } else {
                withoutSpaces++
                when {
                    ch.isLetter() -> letters++
                    ch.isDigit() -> digits++
                    else -> punctuation++
                }
            }
        }

        val lines = if (text.isEmpty()) 0 else text.split(Regex("""\r?\n""")).size
        val validLimit = limit?.takeIf { it > 0 }
        val remaining = validLimit?.let { it - total }
        val isOver = remaining != null && remaining < 0

        return CharacterCountOutput(
            totalCharacters = total,
            charactersWithoutSpaces = withoutSpaces,
            letters = letters,
            digits = digits,
            spaces = spaces,
            punctuationAndSymbols = punctuation,
            lines = lines,
            limit = validLimit,
            remaining = remaining,
            isOverLimit = isOver,
        )
    }
}
