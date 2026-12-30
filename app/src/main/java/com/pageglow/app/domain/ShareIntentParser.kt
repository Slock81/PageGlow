package com.pageglow.app.domain

import com.pageglow.app.model.ShareParseResult

/**
 * Best-effort parser for text shared via Android ACTION_SEND (Kindle, reading apps, or clipboard).
 * Conservative by design: strips known Kindle header/footer boilerplate and extracts book metadata
 * only when the attribution pattern is unambiguous, preserving the full quote text otherwise.
 */
object ShareIntentParser {

    private val kindleHeaderRegex = Regex(
        pattern = """^i thought of you when i read this quote from\s+(.+?)\s+by\s+(.+?)\s*[-–—]?\s*$""",
        option = RegexOption.IGNORE_CASE
    )

    private val kindleFooterRegex = Regex(
        pattern = """^(?:start reading this book(?:\s+for free)?:?\s*https?://\S+|this material may be protected by copyright\.?|copyright notice.*)$""",
        option = RegexOption.IGNORE_CASE
    )

    private val trailingUrlRegex = Regex(
        pattern = """^https?://\S+$""",
        option = RegexOption.IGNORE_CASE
    )

    private val kindleSubjectPrefixRegex = Regex(
        pattern = """^(?:interesting\s+)?quote\s+from\s+(.+)$""",
        option = RegexOption.IGNORE_CASE
    )

    private val attributionDashRegex = Regex("""^[—–\-]\s*(.+)$""")
    private val titleByAuthorRegex = Regex("""^(.+?)\s+by\s+(.+)$""", RegexOption.IGNORE_CASE)

    fun parse(sharedText: String?, subject: String? = null): ShareParseResult {
        val raw = sharedText?.trim().orEmpty()
        if (raw.isEmpty()) {
            return ShareParseResult(
                quote = "",
                bookTitle = cleanSubject(subject),
                author = "",
                wasMetadataExtracted = false
            )
        }

        val lines = raw.lines()
            .map { it.trimEnd() }
            .dropWhile { it.isBlank() }
            .dropLastWhile { it.isBlank() }
            .toMutableList()

        var extractedAuthor = ""
        var extractedTitle = ""
        var metadataExtracted = false

        // Pattern 0 (Kindle Android share header):
        //   I thought of you when I read this quote from "<Book Title>" by <Author> -
        if (lines.isNotEmpty()) {
            val headerMatch = kindleHeaderRegex.matchEntire(lines.first().trim())
            if (headerMatch != null) {
                extractedTitle = unwrapOuterQuotes(headerMatch.groupValues[1].trim())
                extractedAuthor = headerMatch.groupValues[2].trim()
                lines.removeAt(0)
                while (lines.isNotEmpty() && lines.first().isBlank()) {
                    lines.removeAt(0)
                }
                metadataExtracted = true
            }
        }

        // Strip trailing Kindle copyright notices, "Start reading this book..." links, and store URLs.
        while (lines.isNotEmpty()) {
            val last = lines.last().trim()
            if (last.isEmpty() || kindleFooterRegex.matches(last) || trailingUrlRegex.matches(last)) {
                lines.removeAt(lines.lastIndex)
            } else {
                break
            }
        }

        // Pattern 1:
        //   "Quote"
        //   — Author Name
        //   Book Title
        if (!metadataExtracted && lines.size >= 3) {
            val maybeDashAuthor = attributionDashRegex.matchEntire(lines[lines.lastIndex - 1].trim())
            val maybeTitle = lines.last().trim()
            if (maybeDashAuthor != null && maybeTitle.isNotEmpty() && !attributionDashRegex.matches(maybeTitle)) {
                extractedAuthor = maybeDashAuthor.groupValues[1].trim()
                extractedTitle = unwrapOuterQuotes(maybeTitle)
                lines.removeAt(lines.lastIndex)
                lines.removeAt(lines.lastIndex)
                metadataExtracted = true
            }
        }

        // Pattern 2:
        //   "Quote"
        //   — Book Title by Author Name   (or — Author Name)
        if (!metadataExtracted && lines.size >= 2) {
            val maybeDashLine = attributionDashRegex.matchEntire(lines.last().trim())
            if (maybeDashLine != null) {
                val attribution = maybeDashLine.groupValues[1].trim()
                val byMatch = titleByAuthorRegex.matchEntire(attribution)
                if (byMatch != null) {
                    extractedTitle = unwrapOuterQuotes(byMatch.groupValues[1].trim())
                    extractedAuthor = byMatch.groupValues[2].trim()
                } else {
                    extractedAuthor = attribution
                }
                lines.removeAt(lines.lastIndex)
                metadataExtracted = true
            }
        }

        if (extractedTitle.isEmpty()) {
            val subjectTitle = cleanSubject(subject)
            if (subjectTitle.isNotEmpty()) {
                extractedTitle = subjectTitle
                metadataExtracted = true
            }
        }

        val quoteBody = unwrapOuterQuotes(
            lines.joinToString("\n").trim()
        )

        return ShareParseResult(
            quote = quoteBody,
            bookTitle = extractedTitle,
            author = extractedAuthor,
            wasMetadataExtracted = metadataExtracted
        )
    }

    private fun cleanSubject(subject: String?): String {
        val trimmed = subject?.trim().orEmpty()
        if (trimmed.isEmpty()) return ""
        val match = kindleSubjectPrefixRegex.matchEntire(trimmed)
        val rawTitle = match?.groupValues?.get(1)?.trim() ?: trimmed
        return unwrapOuterQuotes(rawTitle)
    }

    private fun unwrapOuterQuotes(text: String): String {
        var current = text.trim()
        val pairs = listOf(
            '"' to '"',
            '\u201C' to '\u201D',
            '\'' to '\'',
            '\u2018' to '\u2019'
        )
        var changed = true
        while (changed && current.length >= 2) {
            changed = false
            for ((open, close) in pairs) {
                if (current.first() == open && current.last() == close) {
                    val inner = current.substring(1, current.length - 1)
                    // Only unwrap if the same quote characters don't appear internally (e.g. dialogue).
                    if (!inner.contains(open) && !inner.contains(close)) {
                        current = inner.trim()
                        changed = true
                    }
                    break
                }
            }
        }
        return current
    }
}
