package com.pageglow.app

import com.pageglow.app.model.QuoteSource
import org.junit.Assert.assertEquals
import org.junit.Test

class MainViewModelTest {

    @Test
    fun initialStateHasSampleQuote() {
        val viewModel = MainViewModel()
        assertEquals(QuoteSource.SAMPLE, viewModel.uiState.value.draft.source)
    }

    @Test
    fun sharedTextUpdatesDraftAndSource() {
        val viewModel = MainViewModel()
        val shared = """
            I thought of you when I read this quote from "Dune" by Frank Herbert -

            "Fear is the mind-killer."

            Start reading this book for free: https://read.amazon.com/kp/kshare?asin=TEST
        """.trimIndent()

        viewModel.onSharedTextReceived(shared, subject = null)

        val draft = viewModel.uiState.value.draft
        assertEquals("Fear is the mind-killer.", draft.quote)
        assertEquals("Dune", draft.bookTitle)
        assertEquals("Frank Herbert", draft.author)
        assertEquals(QuoteSource.SHARED, draft.source)
    }

    @Test
    fun editingFieldsPreservesOtherFields() {
        val viewModel = MainViewModel()
        viewModel.onQuoteChanged("Updated quote")
        viewModel.onBookTitleChanged("Updated book")
        viewModel.onAuthorChanged("Updated author")

        val draft = viewModel.uiState.value.draft
        assertEquals("Updated quote", draft.quote)
        assertEquals("Updated book", draft.bookTitle)
        assertEquals("Updated author", draft.author)
    }

    @Test
    fun clearResetsDraftToEmptyManualState() {
        val viewModel = MainViewModel()
        viewModel.onClear()

        val draft = viewModel.uiState.value.draft
        assertEquals("", draft.quote)
        assertEquals("", draft.bookTitle)
        assertEquals("", draft.author)
        assertEquals(QuoteSource.PASTED, draft.source)
    }
}
