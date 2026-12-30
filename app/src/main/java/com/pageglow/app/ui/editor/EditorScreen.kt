package com.pageglow.app.ui.editor

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pageglow.app.EditorUiState
import com.pageglow.app.model.QuoteSource
import com.pageglow.app.ui.components.QuoteCardPreview

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorScreen(
    uiState: EditorUiState,
    onQuoteChange: (String) -> Unit,
    onBookTitleChange: (String) -> Unit,
    onAuthorChange: (String) -> Unit,
    onPasteFromClipboard: () -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier
) {
    val draft = uiState.draft

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("PageGlow") },
                actions = {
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
                modifier = Modifier.widthIn(max = 360.dp)
            )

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
                value = draft.quote,
                onValueChange = onQuoteChange,
                label = { Text("Quote") },
                minLines = 3,
                maxLines = 8,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = draft.bookTitle,
                onValueChange = onBookTitleChange,
                label = { Text("Book Title (optional)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = draft.author,
                onValueChange = onAuthorChange,
                label = { Text("Author (optional)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
