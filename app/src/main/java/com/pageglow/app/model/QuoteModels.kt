package com.pageglow.app.model

enum class QuoteSource {
    SHARED,
    PASTED,
    SAMPLE
}

data class QuoteDraft(
    val quote: String = "",
    val bookTitle: String = "",
    val author: String = "",
    val source: QuoteSource = QuoteSource.SAMPLE
)

data class ShareParseResult(
    val quote: String,
    val bookTitle: String,
    val author: String,
    val wasMetadataExtracted: Boolean
)
