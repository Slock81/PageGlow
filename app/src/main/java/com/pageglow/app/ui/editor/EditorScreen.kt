package com.pageglow.app.ui.editor

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.pageglow.app.EditorUiState
import com.pageglow.app.R
import com.pageglow.app.model.BookGenre
import com.pageglow.app.model.CardAlignment
import com.pageglow.app.model.CardAspectRatio
import com.pageglow.app.model.CardIcon
import com.pageglow.app.model.CardTemplate
import com.pageglow.app.model.CardTypography
import com.pageglow.app.model.IconPlacement
import com.pageglow.app.model.QuoteSource
import com.pageglow.app.ui.components.QuoteCardPreview

private enum class EditorTab(val label: String) {
    STYLE("Style"),
    TEXT("Edit Text")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorScreen(
    uiState: EditorUiState,
    isExporting: Boolean,
    snackbarHostState: SnackbarHostState,
    onQuoteChange: (String) -> Unit,
    onBookTitleChange: (String) -> Unit,
    onAuthorChange: (String) -> Unit,
    onPasteFromClipboard: () -> Unit,
    onClear: () -> Unit,
    onTemplateSelect: (CardTemplate) -> Unit,
    onTypographySelect: (CardTypography) -> Unit,
    onAlignmentSelect: (CardAlignment) -> Unit,
    onAspectRatioSelect: (CardAspectRatio) -> Unit,
    onIconSelect: (CardIcon) -> Unit,
    onIconPlacementSelect: (IconPlacement) -> Unit,
    onIncreaseFontSize: () -> Unit,
    onDecreaseFontSize: () -> Unit,
    onRandomizeStyle: () -> Unit,
    onMatchGenreClick: () -> Unit,
    onGenreSelect: (BookGenre) -> Unit,
    onSaveClick: () -> Unit,
    onShareClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val draft = uiState.draft
    val style = uiState.style
    var activeTab by remember { mutableStateOf(EditorTab.STYLE) }

    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    Brush.linearGradient(
                                        listOf(
                                            Color(0xFF210A4E),
                                            Color(0xFF090724),
                                            Color(0xFF081B5E)
                                        )
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_launcher_foreground),
                                contentDescription = null,
                                modifier = Modifier.size(34.dp)
                            )
                        }
                        Text("PageGlow")
                    }
                },
                actions = {
                    TextButton(onClick = onRandomizeStyle) {
                        Text("Randomize")
                    }
                    AssistChip(
                        onClick = {},
                        label = {
                            val label = when (draft.source) {
                                QuoteSource.SHARED -> "Shared"
                                QuoteSource.PASTED -> "Manual"
                                QuoteSource.SAMPLE -> "Sample"
                            }
                            Text(label)
                        },
                        modifier = Modifier.padding(end = 12.dp)
                    )
                }
            )
        },
        bottomBar = {
            Surface(tonalElevation = 3.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onSaveClick,
                        enabled = !isExporting && draft.quote.isNotBlank(),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Save Image")
                    }
                    Button(
                        onClick = onShareClick,
                        enabled = !isExporting && draft.quote.isNotBlank(),
                        modifier = Modifier.weight(1f)
                    ) {
                        if (isExporting) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        } else {
                            Text("Share Card")
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            QuoteCardPreview(
                draft = draft,
                style = style,
                modifier = Modifier.widthIn(max = 360.dp)
            )

            SingleChoiceSegmentedButtonRow(
                modifier = Modifier.fillMaxWidth()
            ) {
                EditorTab.entries.forEachIndexed { index, tab ->
                    SegmentedButton(
                        selected = activeTab == tab,
                        onClick = { activeTab = tab },
                        shape = SegmentedButtonDefaults.itemShape(
                            index = index,
                            count = EditorTab.entries.size
                        )
                    ) {
                        Text(tab.label)
                    }
                }
            }

            when (activeTab) {
                EditorTab.STYLE -> {
                    StyleControls(
                        selectedTemplate = style.template,
                        selectedTypography = style.typography,
                        selectedAlignment = style.alignment,
                        selectedAspectRatio = style.aspectRatio,
                        selectedIcon = style.icon,
                        selectedIconPlacement = style.iconPlacement,
                        fontSizeOffsetSp = style.fontSizeOffsetSp,
                        matchedGenre = uiState.matchedGenre,
                        isMatchingGenre = uiState.isMatchingGenre,
                        canMatchGenre = draft.bookTitle.isNotBlank(),
                        onTemplateSelect = onTemplateSelect,
                        onTypographySelect = onTypographySelect,
                        onAlignmentSelect = onAlignmentSelect,
                        onAspectRatioSelect = onAspectRatioSelect,
                        onIconSelect = onIconSelect,
                        onIconPlacementSelect = onIconPlacementSelect,
                        onIncreaseFontSize = onIncreaseFontSize,
                        onDecreaseFontSize = onDecreaseFontSize,
                        onMatchGenreClick = onMatchGenreClick,
                        onGenreSelect = onGenreSelect
                    )
                }

                EditorTab.TEXT -> {
                    TextEditControls(
                        quote = draft.quote,
                        bookTitle = draft.bookTitle,
                        author = draft.author,
                        onQuoteChange = onQuoteChange,
                        onBookTitleChange = onBookTitleChange,
                        onAuthorChange = onAuthorChange,
                        onPasteFromClipboard = onPasteFromClipboard,
                        onClear = onClear
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun StyleControls(
    selectedTemplate: CardTemplate,
    selectedTypography: CardTypography,
    selectedAlignment: CardAlignment,
    selectedAspectRatio: CardAspectRatio,
    selectedIcon: CardIcon,
    selectedIconPlacement: IconPlacement,
    fontSizeOffsetSp: Float,
    matchedGenre: BookGenre?,
    isMatchingGenre: Boolean,
    canMatchGenre: Boolean,
    onTemplateSelect: (CardTemplate) -> Unit,
    onTypographySelect: (CardTypography) -> Unit,
    onAlignmentSelect: (CardAlignment) -> Unit,
    onAspectRatioSelect: (CardAspectRatio) -> Unit,
    onIconSelect: (CardIcon) -> Unit,
    onIconPlacementSelect: (IconPlacement) -> Unit,
    onIncreaseFontSize: () -> Unit,
    onDecreaseFontSize: () -> Unit,
    onMatchGenreClick: () -> Unit,
    onGenreSelect: (BookGenre) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Book Genre", style = MaterialTheme.typography.labelLarge)
            FilledTonalButton(
                onClick = onMatchGenreClick,
                enabled = canMatchGenre && !isMatchingGenre
            ) {
                if (isMatchingGenre) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(if (matchedGenre != null) "Re-match Genre" else "Match Genre")
                }
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            BookGenre.entries.forEach { genre ->
                FilterChip(
                    selected = genre == matchedGenre,
                    onClick = { onGenreSelect(genre) },
                    label = { Text(genre.displayName) }
                )
            }
        }

        Text("Theme", style = MaterialTheme.typography.labelLarge)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            CardTemplate.entries.forEach { template ->
                val isSelected = template == selectedTemplate
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onTemplateSelect(template) }
                        .border(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.outlineVariant
                            },
                            shape = RoundedCornerShape(12.dp)
                        )
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    listOf(template.backgroundTop, template.backgroundBottom)
                                )
                            )
                            .border(1.dp, template.accentColor, CircleShape)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = template.displayName,
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Typography", style = MaterialTheme.typography.labelLarge)
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilledTonalButton(
                    onClick = onDecreaseFontSize,
                    enabled = fontSizeOffsetSp > com.pageglow.app.model.CardStyle.MIN_FONT_OFFSET_SP
                ) {
                    Text("A-")
                }
                FilledTonalButton(
                    onClick = onIncreaseFontSize,
                    enabled = fontSizeOffsetSp < com.pageglow.app.model.CardStyle.MAX_FONT_OFFSET_SP
                ) {
                    Text("A+")
                }
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CardTypography.entries.forEach { typography ->
                FilterChip(
                    selected = typography == selectedTypography,
                    onClick = { onTypographySelect(typography) },
                    label = { Text(typography.label) }
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Alignment", style = MaterialTheme.typography.labelLarge)
                Spacer(modifier = Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CardAlignment.entries.forEach { alignment ->
                        FilterChip(
                            selected = alignment == selectedAlignment,
                            onClick = { onAlignmentSelect(alignment) },
                            label = { Text(alignment.label) }
                        )
                    }
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text("Format", style = MaterialTheme.typography.labelLarge)
                Spacer(modifier = Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CardAspectRatio.entries.forEach { ratio ->
                        FilterChip(
                            selected = ratio == selectedAspectRatio,
                            onClick = { onAspectRatioSelect(ratio) },
                            label = { Text(ratio.label.substringBefore(" ")) }
                        )
                    }
                }
            }
        }

        Text("Corner Icon", style = MaterialTheme.typography.labelLarge)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CardIcon.entries.forEach { icon ->
                FilterChip(
                    selected = icon == selectedIcon,
                    onClick = { onIconSelect(icon) },
                    leadingIcon = icon.drawableRes?.let { resId ->
                        {
                            Icon(
                                painter = painterResource(id = resId),
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    },
                    label = { Text(icon.label) }
                )
            }
        }

        if (selectedIcon != CardIcon.NONE) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Placement", style = MaterialTheme.typography.labelMedium)
                IconPlacement.entries.forEach { placement ->
                    FilterChip(
                        selected = placement == selectedIconPlacement,
                        onClick = { onIconPlacementSelect(placement) },
                        label = { Text(placement.label) }
                    )
                }
            }
        }
    }
}

@Composable
private fun TextEditControls(
    quote: String,
    bookTitle: String,
    author: String,
    onQuoteChange: (String) -> Unit,
    onBookTitleChange: (String) -> Unit,
    onAuthorChange: (String) -> Unit,
    onPasteFromClipboard: () -> Unit,
    onClear: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onPasteFromClipboard,
                modifier = Modifier.weight(1f)
            ) {
                Text("Paste from Clipboard")
            }
            OutlinedButton(onClick = onClear) {
                Text("Clear")
            }
        }

        OutlinedTextField(
            value = quote,
            onValueChange = onQuoteChange,
            label = { Text("Quote") },
            minLines = 3,
            maxLines = 8,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = bookTitle,
            onValueChange = onBookTitleChange,
            label = { Text("Book Title (optional)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = author,
            onValueChange = onAuthorChange,
            label = { Text("Author (optional)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
