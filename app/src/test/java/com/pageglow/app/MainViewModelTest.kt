package com.pageglow.app

import com.pageglow.app.model.BookGenre
import com.pageglow.app.model.CardAlignment
import com.pageglow.app.model.CardAspectRatio
import com.pageglow.app.model.CardIcon
import com.pageglow.app.model.CardStyle
import com.pageglow.app.model.CardTemplate
import com.pageglow.app.model.CardTypography
import com.pageglow.app.model.IconPlacement
import com.pageglow.app.model.QuoteSource
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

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

    @Test
    fun selectingTemplateUpdatesDefaultsAndAllowsOverrides() {
        val viewModel = MainViewModel()

        viewModel.onTemplateSelected(CardTemplate.SWISS)
        assertEquals(CardTemplate.SWISS, viewModel.uiState.value.style.template)
        assertEquals(CardTypography.SANS, viewModel.uiState.value.style.typography)
        assertEquals(CardAlignment.START, viewModel.uiState.value.style.alignment)

        viewModel.onTypographySelected(CardTypography.MONO)
        viewModel.onAlignmentSelected(CardAlignment.CENTER)
        viewModel.onAspectRatioSelected(CardAspectRatio.SQUARE_1_1)

        assertEquals(CardTypography.MONO, viewModel.uiState.value.style.typography)
        assertEquals(CardAlignment.CENTER, viewModel.uiState.value.style.alignment)
        assertEquals(CardAspectRatio.SQUARE_1_1, viewModel.uiState.value.style.aspectRatio)
    }

    @Test
    fun fontSizeIncreaseAndDecreaseAreClampedToBounds() {
        val viewModel = MainViewModel()

        repeat(20) { viewModel.onIncreaseFontSize() }
        assertEquals(CardStyle.MAX_FONT_OFFSET_SP, viewModel.uiState.value.style.fontSizeOffsetSp)

        repeat(20) { viewModel.onDecreaseFontSize() }
        assertEquals(CardStyle.MIN_FONT_OFFSET_SP, viewModel.uiState.value.style.fontSizeOffsetSp)
    }

    @Test
    fun randomizeStyleChangesAtLeastOneStyleProperty() {
        val viewModel = MainViewModel()
        val before = viewModel.uiState.value.style

        viewModel.onRandomizeStyle(Random(42))
        val after = viewModel.uiState.value.style

        assertTrue(
            after.template != before.template ||
                after.typography != before.typography ||
                after.alignment != before.alignment ||
                after.icon != before.icon
        )
    }

    @Test
    fun selectingIconAndPlacementUpdatesStyle() {
        val viewModel = MainViewModel()

        viewModel.onIconSelected(CardIcon.WAND)
        viewModel.onIconPlacementSelected(IconPlacement.TOP_RIGHT)

        assertEquals(CardIcon.WAND, viewModel.uiState.value.style.icon)
        assertEquals(IconPlacement.TOP_RIGHT, viewModel.uiState.value.style.iconPlacement)
    }

    @Test
    fun applyingGenreUpdatesThemeFontIconAndMatchedGenre() {
        val viewModel = MainViewModel()

        viewModel.onGenreApplied(BookGenre.DARK_FANTASY)

        val state = viewModel.uiState.value
        assertEquals(BookGenre.DARK_FANTASY, state.matchedGenre)
        assertEquals(CardTemplate.DARK_FANTASY, state.style.template)
        assertEquals(CardTypography.DRAMATIC, state.style.typography)
        assertEquals(CardIcon.SWORD, state.style.icon)
    }
}
