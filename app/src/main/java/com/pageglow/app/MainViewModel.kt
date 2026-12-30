package com.pageglow.app

import androidx.lifecycle.ViewModel
import com.pageglow.app.domain.ShareIntentParser
import com.pageglow.app.model.CardAlignment
import com.pageglow.app.model.CardAspectRatio
import com.pageglow.app.model.CardStyle
import com.pageglow.app.model.CardTemplate
import com.pageglow.app.model.CardTypography
import com.pageglow.app.model.QuoteDraft
import com.pageglow.app.model.QuoteSource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class EditorUiState(
    val draft: QuoteDraft = defaultSampleDraft(),
    val style: CardStyle = CardStyle()
) {
    companion object {
        fun defaultSampleDraft(): QuoteDraft = QuoteDraft(
            quote = "A reader lives a thousand lives before he dies. The man who never reads lives only one.",
            bookTitle = "A Dance with Dragons",
            author = "George R.R. Martin",
            source = QuoteSource.SAMPLE
        )
    }
}

class MainViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(EditorUiState())
    val uiState: StateFlow<EditorUiState> = _uiState.asStateFlow()

    fun onSharedTextReceived(sharedText: String?, subject: String?) {
        val parsed = ShareIntentParser.parse(sharedText, subject)
        _uiState.update { state ->
            state.copy(
                draft = QuoteDraft(
                    quote = parsed.quote,
                    bookTitle = parsed.bookTitle,
                    author = parsed.author,
                    source = QuoteSource.SHARED
                )
            )
        }
    }

    fun onPastedText(clipboardText: String) {
        if (clipboardText.isBlank()) return
        val parsed = ShareIntentParser.parse(clipboardText)
        _uiState.update { state ->
            state.copy(
                draft = QuoteDraft(
                    quote = parsed.quote,
                    bookTitle = parsed.bookTitle,
                    author = parsed.author,
                    source = QuoteSource.PASTED
                )
            )
        }
    }

    fun onQuoteChanged(quote: String) {
        _uiState.update { it.copy(draft = it.draft.copy(quote = quote)) }
    }

    fun onBookTitleChanged(bookTitle: String) {
        _uiState.update { it.copy(draft = it.draft.copy(bookTitle = bookTitle)) }
    }

    fun onAuthorChanged(author: String) {
        _uiState.update { it.copy(draft = it.draft.copy(author = author)) }
    }

    fun onClear() {
        _uiState.update { it.copy(draft = QuoteDraft(source = QuoteSource.PASTED)) }
    }

    fun onTemplateSelected(template: CardTemplate) {
        _uiState.update { state ->
            state.copy(
                style = state.style.copy(
                    template = template,
                    typography = template.defaultTypography,
                    alignment = template.defaultAlignment
                )
            )
        }
    }

    fun onTypographySelected(typography: CardTypography) {
        _uiState.update { it.copy(style = it.style.copy(typography = typography)) }
    }

    fun onAlignmentSelected(alignment: CardAlignment) {
        _uiState.update { it.copy(style = it.style.copy(alignment = alignment)) }
    }

    fun onAspectRatioSelected(aspectRatio: CardAspectRatio) {
        _uiState.update { it.copy(style = it.style.copy(aspectRatio = aspectRatio)) }
    }
}
