package com.pageglow.app

import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModelProvider
import com.pageglow.app.domain.BookGenreCache
import com.pageglow.app.domain.CardRenderer
import com.pageglow.app.domain.GenreLookupService
import com.pageglow.app.domain.ImageExporter
import com.pageglow.app.ui.editor.EditorScreen
import com.pageglow.app.ui.theme.PageGlowTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by lazy {
        ViewModelProvider(this)[MainViewModel::class.java]
    }
    private val genreCache: BookGenreCache by lazy {
        BookGenreCache(applicationContext)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        handleIncomingIntent(intent)

        setContent {
            val uiState by viewModel.uiState.collectAsState()
            val snackbarHostState = remember { SnackbarHostState() }
            val scope = rememberCoroutineScope()
            var isExporting by remember { mutableStateOf(false) }

            PageGlowTheme {
                EditorScreen(
                    uiState = uiState,
                    isExporting = isExporting,
                    snackbarHostState = snackbarHostState,
                    onQuoteChange = viewModel::onQuoteChanged,
                    onBookTitleChange = viewModel::onBookTitleChanged,
                    onAuthorChange = viewModel::onAuthorChanged,
                    onPasteFromClipboard = ::pasteFromClipboard,
                    onClear = viewModel::onClear,
                    onTemplateSelect = viewModel::onTemplateSelected,
                    onTypographySelect = viewModel::onTypographySelected,
                    onAlignmentSelect = viewModel::onAlignmentSelected,
                    onAspectRatioSelect = viewModel::onAspectRatioSelected,
                    onIconSelect = viewModel::onIconSelected,
                    onIconPlacementSelect = viewModel::onIconPlacementSelected,
                    onIncreaseFontSize = viewModel::onIncreaseFontSize,
                    onDecreaseFontSize = viewModel::onDecreaseFontSize,
                    onRandomizeStyle = { viewModel.onRandomizeStyle() },
                    onMatchGenreClick = {
                        val draft = uiState.draft
                        if (draft.bookTitle.isBlank() || uiState.isMatchingGenre) return@EditorScreen
                        val cached = genreCache.get(draft.bookTitle, draft.author)
                        if (cached != null) {
                            viewModel.onGenreApplied(cached)
                            scope.launch {
                                snackbarHostState.showSnackbar("Matched from saved book: ${cached.displayName}")
                            }
                            return@EditorScreen
                        }

                        viewModel.setMatchingGenre(true)
                        scope.launch {
                            val result = withContext(Dispatchers.IO) {
                                runCatching {
                                    GenreLookupService.lookupGenre(draft.bookTitle, draft.author)
                                }
                            }
                            viewModel.setMatchingGenre(false)
                            result.onSuccess { genre ->
                                if (genre != null) {
                                    genreCache.put(draft.bookTitle, draft.author, genre)
                                    viewModel.onGenreApplied(genre)
                                    snackbarHostState.showSnackbar("Matched genre: ${genre.displayName}")
                                } else {
                                    snackbarHostState.showSnackbar("No genre found — pick one below to save for this book")
                                }
                            }.onFailure {
                                snackbarHostState.showSnackbar("Lookup failed — check internet or pick a genre below")
                            }
                        }
                    },
                    onGenreSelect = { genre ->
                        val draft = uiState.draft
                        if (draft.bookTitle.isNotBlank()) {
                            genreCache.put(draft.bookTitle, draft.author, genre)
                        }
                        viewModel.onGenreApplied(genre)
                    },
                    onSaveClick = {
                        if (isExporting) return@EditorScreen
                        isExporting = true
                        scope.launch {
                            val result = withContext(Dispatchers.Default) {
                                runCatching {
                                    val bitmap = CardRenderer.render(this@MainActivity, uiState.draft, uiState.style)
                                    try {
                                        withContext(Dispatchers.IO) {
                                            ImageExporter.saveToGallery(this@MainActivity, bitmap)
                                        }
                                    } finally {
                                        bitmap.recycle()
                                    }
                                }
                            }
                            isExporting = false
                            result.onSuccess {
                                snackbarHostState.showSnackbar("Saved to Pictures/PageGlow")
                            }.onFailure { error ->
                                snackbarHostState.showSnackbar(
                                    error.localizedMessage ?: "Failed to save image"
                                )
                            }
                        }
                    },
                    onShareClick = {
                        if (isExporting) return@EditorScreen
                        isExporting = true
                        scope.launch {
                            val result = withContext(Dispatchers.Default) {
                                runCatching {
                                    val bitmap = CardRenderer.render(this@MainActivity, uiState.draft, uiState.style)
                                    try {
                                        withContext(Dispatchers.IO) {
                                            ImageExporter.createShareUri(this@MainActivity, bitmap)
                                        }
                                    } finally {
                                        bitmap.recycle()
                                    }
                                }
                            }
                            isExporting = false
                            result.onSuccess { uri ->
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "image/png"
                                    putExtra(Intent.EXTRA_STREAM, uri)
                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                }
                                startActivity(Intent.createChooser(shareIntent, "Share Quote Card"))
                            }.onFailure { error ->
                                snackbarHostState.showSnackbar(
                                    error.localizedMessage ?: "Failed to share image"
                                )
                            }
                        }
                    }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingIntent(intent)
    }

    private fun handleIncomingIntent(intent: Intent?) {
        if (intent?.action == Intent.ACTION_SEND && intent.type == "text/plain") {
            val sharedText = intent.getStringExtra(Intent.EXTRA_TEXT)
            val subject = intent.getStringExtra(Intent.EXTRA_SUBJECT)
            viewModel.onSharedTextReceived(sharedText, subject)
            applyCachedGenreIfAvailable()
        }
    }

    private fun pasteFromClipboard() {
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        val clipText = clipboard?.primaryClip
            ?.takeIf { it.itemCount > 0 }
            ?.getItemAt(0)
            ?.coerceToText(this)
            ?.toString()
            .orEmpty()

        viewModel.onPastedText(clipText)
        applyCachedGenreIfAvailable()
    }

    private fun applyCachedGenreIfAvailable() {
        val draft = viewModel.uiState.value.draft
        if (draft.bookTitle.isNotBlank()) {
            genreCache.get(draft.bookTitle, draft.author)?.let { cached ->
                viewModel.onGenreApplied(cached)
            }
        }
    }
}
