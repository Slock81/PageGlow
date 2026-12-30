package com.pageglow.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ShareIntentParserTest {

    @Test
    fun parsesStandardKindleShareWithCopyright() {
        val text = """
            "You do not rise to the level of your goals. You fall to the level of your systems."
            — James Clear
            Atomic Habits
            This material may be protected by copyright.
        """.trimIndent()

        val result = ShareIntentParser.parse(text, subject = "Atomic Habits")

        assertEquals(
            "You do not rise to the level of your goals. You fall to the level of your systems.",
            result.quote
        )
        assertEquals("James Clear", result.author)
        assertEquals("Atomic Habits", result.bookTitle)
        assertTrue(result.wasMetadataExtracted)
    }

    @Test
    fun parsesKindleShareWithTitleByAuthorAndUrl() {
        val text = """
            “The only way to do great work is to love what you do.”
            — Meditations by Marcus Aurelius
            https://a.co/d/example123
        """.trimIndent()

        val result = ShareIntentParser.parse(text)

        assertEquals("The only way to do great work is to love what you do.", result.quote)
        assertEquals("Meditations", result.bookTitle)
        assertEquals("Marcus Aurelius", result.author)
        assertTrue(result.wasMetadataExtracted)
    }

    @Test
    fun parsesAttributionWithOnlyAuthorAndUsesSubjectForTitle() {
        val text = """
            "Simplicity is about subtracting the obvious and adding the meaningful."
            — John Maeda
        """.trimIndent()

        val result = ShareIntentParser.parse(text, subject = "Quote from The Laws of Simplicity")

        assertEquals(
            "Simplicity is about subtracting the obvious and adding the meaningful.",
            result.quote
        )
        assertEquals("John Maeda", result.author)
        assertEquals("The Laws of Simplicity", result.bookTitle)
        assertTrue(result.wasMetadataExtracted)
    }

    @Test
    fun preservesPlainSharedTextWithoutMetadata() {
        val text = "Not all those who wander are lost.\nEven in dark times."

        val result = ShareIntentParser.parse(text)

        assertEquals("Not all those who wander are lost.\nEven in dark times.", result.quote)
        assertEquals("", result.bookTitle)
        assertEquals("", result.author)
        assertFalse(result.wasMetadataExtracted)
    }

    @Test
    fun parsesRealKindleAndroidShareWithHeaderAndReadForFreeLink() {
        val text = """
            I thought of you when I read this quote from "The Blade Itself (The First Law Trilogy Book 1)" by Joe Abercrombie -

            "“It’s not my fault you’re shit.”"

            Start reading this book for free: https://read.amazon.com/kp/kshare?asin=B00TOT9LDK&ref_=kar_wh_ca
        """.trimIndent()
        val subject = """Interesting quote from "The Blade Itself (The First Law Trilogy Book 1)""""

        val result = ShareIntentParser.parse(text, subject = subject)

        assertEquals("It’s not my fault you’re shit.", result.quote)
        assertEquals("The Blade Itself (The First Law Trilogy Book 1)", result.bookTitle)
        assertEquals("Joe Abercrombie", result.author)
        assertTrue(result.wasMetadataExtracted)
    }

    @Test
    fun preservesMultiParagraphQuoteAndInternalQuotes() {
        val text = """
            I thought of you when I read this quote from "Project Hail Mary" by Andy Weir -

            "“I'm not saying it's a good idea,” he said.

            “I'm saying it's our only idea.”"

            Start reading this book for free: https://read.amazon.com/kp/kshare?asin=B08FHBV4ZX
        """.trimIndent()

        val result = ShareIntentParser.parse(text)

        assertEquals(
            "“I'm not saying it's a good idea,” he said.\n\n“I'm saying it's our only idea.”",
            result.quote
        )
        assertEquals("Project Hail Mary", result.bookTitle)
        assertEquals("Andy Weir", result.author)
        assertTrue(result.wasMetadataExtracted)
    }

    @Test
    fun handlesEmptyOrNullInputGracefully() {
        val result = ShareIntentParser.parse("   ", subject = null)

        assertEquals("", result.quote)
        assertEquals("", result.bookTitle)
        assertEquals("", result.author)
        assertFalse(result.wasMetadataExtracted)
    }
}
