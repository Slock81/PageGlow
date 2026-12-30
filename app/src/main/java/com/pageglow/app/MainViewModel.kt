package com.pageglow.app

import androidx.lifecycle.ViewModel
import com.pageglow.app.domain.ShareIntentParser
import com.pageglow.app.model.BookGenre
import com.pageglow.app.model.CardAlignment
import com.pageglow.app.model.CardAspectRatio
import com.pageglow.app.model.CardIcon
import com.pageglow.app.model.CardStyle
import com.pageglow.app.model.CardTemplate
import com.pageglow.app.model.CardTypography
import com.pageglow.app.model.IconPlacement
import com.pageglow.app.model.QuoteDraft
import com.pageglow.app.model.QuoteSource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class EditorUiState(
    val draft: QuoteDraft = defaultSampleDraft(),
    val style: CardStyle = CardStyle(),
    val matchedGenre: BookGenre? = null,
    val isMatchingGenre: Boolean = false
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
                ),
                matchedGenre = null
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
                ),
                matchedGenre = null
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

    fun onIconSelected(icon: CardIcon) {
        _uiState.update { it.copy(style = it.style.copy(icon = icon)) }
    }

    fun onIconPlacementSelected(placement: IconPlacement) {
        _uiState.update { it.copy(style = it.style.copy(iconPlacement = placement)) }
    }

    fun setMatchingGenre(isMatching: Boolean) {
        _uiState.update { it.copy(isMatchingGenre = isMatching) }
    }

    fun onGenreApplied(genre: BookGenre) {
        _uiState.update { state ->
            state.copy(
                matchedGenre = genre,
                style = state.style.copy(
                    template = genre.template,
                    typography = genre.typography,
                    alignment = genre.template.defaultAlignment,
                    icon = genre.icon,
                    iconPlacement = IconPlacement.OPPOSITE_CORNERS
                )
            )
        }
    }

    fun onIncreaseFontSize() {
        _uiState.update { state ->
            val next = (state.style.fontSizeOffsetSp + CardStyle.FONT_STEP_SP)
                .coerceAtMost(CardStyle.MAX_FONT_OFFSET_SP)
            state.copy(style = state.style.copy(fontSizeOffsetSp = next))
        }
    }

    fun onDecreaseFontSize() {
        _uiState.update { state ->
            val next = (state.style.fontSizeOffsetSp - CardStyle.FONT_STEP_SP)
                .coerceAtLeast(CardStyle.MIN_FONT_OFFSET_SP)
            state.copy(style = state.style.copy(fontSizeOffsetSp = next))
        }
    }

    fun onRandomizeStyle(random: kotlin.random.Random = kotlin.random.Random.Default) {
        _uiState.update { state ->
            val current = state.style
            val templates = CardTemplate.entries
            val typographies = CardTypography.entries
            val alignments = CardAlignment.entries
            val icons = CardIcon.entries

            var nextTemplate = templates[random.nextInt(templates.size)]
            val nextTypography = typographies[random.nextInt(typographies.size)]
            val nextAlignment = alignments[random.nextInt(alignments.size)]
            val nextIcon = icons[random.nextInt(icons.size)]

            // Ensure at least one property changes so mashing Randomize always feels responsive.
            if (nextTemplate == current.template &&
                nextTypography == current.typography &&
                nextAlignment == current.alignment &&
                nextIcon == current.icon
            ) {
                nextTemplate = templates.first { it != current.template }
            }

            state.copy(
                style = current.copy(
                    template = nextTemplate,
                    typography = nextTypography,
                    alignment = nextAlignment,
                    icon = nextIcon
                )
            )
        }
    }
}
