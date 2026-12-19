package com.dinesh.arc.ui.screens.reader

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.shape.CircleShape
import com.dinesh.arc.ui.components.arcGlass
import com.dinesh.arc.ui.components.arcTopBlur
import com.dinesh.arc.ui.theme.bouncyClick
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import com.dinesh.arc.ui.theme.popOnChange
import android.app.Activity
import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.annotation.DrawableRes
import androidx.compose.ui.res.painterResource
import com.dinesh.arc.ui.theme.PhosphorIcons
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.dinesh.arc.data.model.AppThemeMode
import com.dinesh.arc.data.model.Article
import com.dinesh.arc.data.repository.UserReaderSettings
import com.dinesh.arc.ui.MainViewModel
import com.dinesh.arc.ui.screens.settings.GoogleFontPickerContent
import com.dinesh.arc.ui.theme.FontProvider
import com.dinesh.arc.util.HapticHelper
import com.dinesh.arc.util.HapticType

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ArticleReaderScreen(
    articleId: String,
    viewModel: MainViewModel,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val articleFlow = remember(articleId) { viewModel.getArticleFlow(articleId) }
    val article by articleFlow.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current

    val headingFontFamily = remember(settings.headingFont) {
        FontProvider.getFontFamily(settings.headingFont)
    }
    val readingFontFamily = remember(settings.readingFont) {
        FontProvider.getFontFamily(
            settings.readingFont,
            fallbackToSerif = settings.readingFont.contains("Serif") || settings.readingFont == "Lora" || settings.readingFont == "Merriweather"
        )
    }

    val listState = rememberLazyListState()
    var showDisplaySettingsSheet by remember { mutableStateOf(false) }
    var showFontPickerSheet by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    val bottomSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    // Base colors resolved from current theme mode
    val defaultBgColor = when (settings.themeMode) {
        AppThemeMode.LIGHT -> Color(0xFFFAFAFA)
        AppThemeMode.SEPIA -> Color(0xFFF7F0DF)
        AppThemeMode.DARK -> Color(0xFF121212)
        AppThemeMode.BLACK -> Color(0xFF000000)
        AppThemeMode.SYSTEM -> MaterialTheme.colorScheme.background
    }
    val defaultTextColor = when (settings.themeMode) {
        AppThemeMode.LIGHT -> Color(0xFF1A1A1A)
        AppThemeMode.SEPIA -> Color(0xFF3E2C1C)
        AppThemeMode.DARK -> Color(0xFFE8E8E8)
        AppThemeMode.BLACK -> Color(0xFFE3E3E6)
        AppThemeMode.SYSTEM -> MaterialTheme.colorScheme.onBackground
    }

    // Effective background & font colors supporting custom overrides
    val effectiveBgColor = remember(settings.customBackgroundColorHex, settings.themeMode) {
        parseHexColor(settings.customBackgroundColorHex, defaultBgColor)
    }
    val effectiveTextColor = remember(settings.customFontColorHex, settings.themeMode) {
        parseHexColor(settings.customFontColorHex, defaultTextColor)
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        val isLightBg = (effectiveBgColor.red * 0.299 + effectiveBgColor.green * 0.587 + effectiveBgColor.blue * 0.114) > 0.5
        DisposableEffect(isLightBg) {
            try {
                val window = (view.context as? Activity)?.window
                if (window != null) {
                    val insetsController = WindowCompat.getInsetsController(window, view)
                    insetsController.isAppearanceLightStatusBars = isLightBg
                    insetsController.isAppearanceLightNavigationBars = isLightBg
                }
            } catch (_: Exception) {
            }
            onDispose { }
        }
    }

    if (showDeleteDialog && article != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = {
                Text(
                    text = "Delete Article",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            text = {
                Text(
                    text = "Are you sure you want to delete \"${article!!.title}\"? This action cannot be undone.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        HapticHelper.trigger(context, haptic, HapticType.ACTION)
                        showDeleteDialog = false
                        viewModel.deleteArticle(article!!.id)
                        onBack()
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            },
            containerColor = MaterialTheme.colorScheme.surface
        )
    }

    if (article == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(effectiveBgColor),
            contentAlignment = Alignment.Center
        ) {
            Text("Loading article...", color = effectiveTextColor.copy(alpha = 0.7f))
        }
        return
    }

    val currentArticle = article!!
    val hasLeadImage = remember(currentArticle.leadImageUrl) { currentArticle.leadImageUrl.isNotBlank() }

    // Google Fonts Picker Sheet from inside reader
    if (showFontPickerSheet) {
        ModalBottomSheet(
            onDismissRequest = { showFontPickerSheet = false },
            sheetState = bottomSheetState,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            GoogleFontPickerContent(
                title = "Choose Reading Font",
                currentFont = settings.readingFont,
                fonts = FontProvider.availableReadingFonts,
                onSelectFont = {
                    HapticHelper.trigger(context, haptic)
                    viewModel.setReadingFont(it.name)
                    showFontPickerSheet = false
                }
            )
        }
    }

    // Typography & Display Settings Drawer / Bottom Sheet
    if (showDisplaySettingsSheet) {
        ModalBottomSheet(
            onDismissRequest = { showDisplaySettingsSheet = false },
            sheetState = bottomSheetState,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            DisplaySettingsSheetContent(
                settings = settings,
                onFontSizeChange = { viewModel.setFontSize(it) },
                onLineSpacingChange = { viewModel.setLineSpacing(it) },
                onLetterSpacingChange = { viewModel.setLetterSpacing(it) },
                onThemeChange = {
                    HapticHelper.trigger(context, haptic)
                    viewModel.setThemeMode(it)
                },
                onReadingFontChange = {
                    HapticHelper.trigger(context, haptic)
                    viewModel.setReadingFont(it)
                },
                onOpenGoogleFonts = {
                    HapticHelper.trigger(context, haptic)
                    showDisplaySettingsSheet = false
                    showFontPickerSheet = true
                },
                onCustomFontColorChange = { hex ->
                    viewModel.setCustomFontColor(hex ?: "")
                },
                onCustomBackgroundColorChange = { hex ->
                    viewModel.setCustomBackgroundColor(hex ?: "")
                },
                onResetCustomColors = {
                    viewModel.resetCustomColors()
                },
                onClose = { showDisplaySettingsSheet = false }
            )
        }
    }

    val readerHaze = remember { HazeState() }
    Scaffold(
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .arcTopBlur(readerHaze, effectiveBgColor)
                    .statusBarsPadding()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Back, in its own round glass button
                    Box(
                        modifier = Modifier
                            .bouncyClick(pressedScale = 0.86f) {
                                HapticHelper.trigger(context, haptic)
                                onBack()
                            }
                            .size(48.dp)
                            .clip(CircleShape)
                            .arcGlass(readerHaze, effectiveBgColor)
                            .border(1.dp, effectiveTextColor.copy(alpha = 0.08f), CircleShape)
                            .testTag("reader_back_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(id = PhosphorIcons.ArrowLeft),
                            contentDescription = "Back",
                            tint = effectiveTextColor,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    // Actions, grouped in a glass pill like the navigation bar
                    Row(
                        modifier = Modifier
                            .height(48.dp)
                            .clip(CircleShape)
                            .arcGlass(readerHaze, effectiveBgColor)
                            .border(1.dp, effectiveTextColor.copy(alpha = 0.08f), CircleShape)
                            .padding(horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ReaderPillIcon(
                            icon = PhosphorIcons.Share,
                            contentDescription = "Share",
                            tint = effectiveTextColor,
                            testTag = "reader_share_btn"
                        ) {
                            HapticHelper.trigger(context, haptic)
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, currentArticle.title)
                                putExtra(Intent.EXTRA_TEXT, "${currentArticle.title}\n\n${currentArticle.url}")
                            }
                            context.startActivity(Intent.createChooser(shareIntent, "Share Article"))
                        }
                        ReaderPillIcon(
                            icon = if (currentArticle.isFavourite) PhosphorIcons.BookmarkFilled else PhosphorIcons.Bookmark,
                            contentDescription = "Toggle Favourite",
                            tint = if (currentArticle.isFavourite) MaterialTheme.colorScheme.primary else effectiveTextColor,
                            testTag = "reader_favourite_btn",
                            popKey = currentArticle.isFavourite
                        ) {
                            HapticHelper.trigger(context, haptic)
                            viewModel.toggleFavourite(currentArticle.id, currentArticle.isFavourite)
                        }
                        ReaderPillIcon(
                            icon = PhosphorIcons.Trash2,
                            contentDescription = "Delete Article",
                            tint = effectiveTextColor,
                            testTag = "reader_delete_btn"
                        ) {
                            HapticHelper.trigger(context, haptic, HapticType.ACTION)
                            showDeleteDialog = true
                        }
                        ReaderPillIcon(
                            icon = PhosphorIcons.Type,
                            contentDescription = "Reader Display Settings",
                            tint = effectiveTextColor,
                            testTag = "reader_typography_btn"
                        ) {
                            HapticHelper.trigger(context, haptic)
                            showDisplaySettingsSheet = true
                        }
                    }
                }

                // Reading progress indicator bar (smooth progress without recomposing outer screen)
                ReaderProgressBar(
                    listState = listState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = effectiveTextColor.copy(alpha = 0.1f)
                )
            }
        },
        containerColor = effectiveBgColor
    ) { innerPadding ->
        val paragraphs = remember(currentArticle.content) {
            currentArticle.content.split("\n\n").filter { it.isNotBlank() }
        }

        val bodyTextStyle = remember(readingFontFamily, settings.fontSize, settings.lineSpacingMultiplier, settings.letterSpacingSp) {
            TextStyle(
                fontFamily = readingFontFamily,
                fontSize = settings.fontSize.sp,
                lineHeight = (settings.fontSize * settings.lineSpacingMultiplier).sp,
                letterSpacing = settings.letterSpacingSp.sp
            )
        }
        val quoteTextStyle = remember(readingFontFamily, settings.fontSize, settings.lineSpacingMultiplier, settings.letterSpacingSp) {
            TextStyle(
                fontFamily = readingFontFamily,
                fontStyle = FontStyle.Italic,
                fontWeight = FontWeight.Medium,
                fontSize = (settings.fontSize * 1.1f).sp,
                lineHeight = (settings.fontSize * settings.lineSpacingMultiplier * 1.05f).sp,
                letterSpacing = settings.letterSpacingSp.sp
            )
        }
        val headerTextStyle = remember(headingFontFamily, settings.fontSize) {
            TextStyle(
                fontFamily = headingFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = (settings.fontSize * 1.3f).sp,
                lineHeight = (settings.fontSize * 1.55f).sp
            )
        }
        val subheadTextStyle = remember(headingFontFamily, settings.fontSize) {
            TextStyle(
                fontFamily = headingFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = (settings.fontSize * 1.15f).sp,
                lineHeight = (settings.fontSize * 1.4f).sp
            )
        }
        val monoFamily = remember { FontProvider.getFontFamily("IBM Plex Mono") }

        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .hazeSource(readerHaze),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = innerPadding.calculateTopPadding(),
                bottom = innerPadding.calculateBottomPadding() + 24.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Reading Time & Source Header
            item(key = "header_category_time") {
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (currentArticle.source.isNotBlank() && currentArticle.source != "Web") {
                        Text(
                            text = currentArticle.source,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = headingFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 0.6.sp
                            ),
                            color = MaterialTheme.colorScheme.primary
                        )

                        Text(
                            text = "•",
                            style = MaterialTheme.typography.bodySmall,
                            color = effectiveTextColor.copy(alpha = 0.5f)
                        )
                    }

                    Text(
                        text = "${currentArticle.readTimeMinutes} min read",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Medium,
                            letterSpacing = 0.2.sp
                        ),
                        color = effectiveTextColor.copy(alpha = 0.7f)
                    )
                }
            }

            // Article Main Title
            item(key = "header_title") {
                SelectionContainer {
                    Text(
                        text = currentArticle.title,
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontFamily = headingFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 28.sp,
                            lineHeight = 36.sp,
                            letterSpacing = (-0.5).sp
                        ),
                        color = effectiveTextColor
                    )
                }
            }

                // Metadata Row: Author Avatar, Name, Source, Published Date
                item(key = "header_author_source") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(effectiveTextColor.copy(alpha = 0.05f))
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (!currentArticle.authorAvatarUrl.isNullOrBlank()) {
                            AsyncImage(
                                model = ImageRequest.Builder(context)
                                    .data(currentArticle.authorAvatarUrl ?: "")
                                    .crossfade(150)
                                    .size(96, 96)
                                    .build(),
                                contentDescription = currentArticle.author,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .border(1.dp, effectiveTextColor.copy(alpha = 0.2f), CircleShape)
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = currentArticle.author.take(1).uppercase().ifBlank { "A" },
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = currentArticle.author.ifBlank { "Unknown Author" },
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = effectiveTextColor
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = currentArticle.source,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                if (currentArticle.publishedDate.isNotBlank()) {
                                    Text(
                                        text = "•",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = effectiveTextColor.copy(alpha = 0.4f)
                                    )
                                    Text(
                                        text = currentArticle.publishedDate,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = effectiveTextColor.copy(alpha = 0.6f)
                                    )
                                }
                            }
                        }
                    }
                }

                // Lead Hero Image
                if (hasLeadImage) {
                    item(key = "header_lead_image") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(effectiveTextColor.copy(alpha = 0.04f))
                                .border(1.dp, effectiveTextColor.copy(alpha = 0.1f), RoundedCornerShape(16.dp))
                        ) {
                            AsyncImage(
                                model = ImageRequest.Builder(context)
                                    .data(currentArticle.leadImageUrl)
                                    .crossfade(true)
                                    .build(),
                                contentDescription = currentArticle.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(16f / 9f)
                            )
                            if (currentArticle.imageCaption.isNotBlank()) {
                                Text(
                                    text = currentArticle.imageCaption,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontStyle = FontStyle.Italic,
                                        fontSize = 12.sp
                                    ),
                                    color = effectiveTextColor.copy(alpha = 0.7f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }

                // Article Body Content Blocks with clickable inline links & copy support
                itemsIndexed(
                    items = paragraphs,
                    key = { index, _ -> "para_$index" },
                    contentType = { _, para ->
                        when {
                            para.startsWith("HEADER:") -> "header"
                            para.startsWith("HEADER3:") -> "subhead"
                            para.startsWith("QUOTE:") -> "quote"
                            para.startsWith("CODE:") -> "code"
                            para.startsWith("LISTITEM:") -> "list_item"
                            para.startsWith("IMAGE:") -> "image"
                            else -> "text"
                        }
                    }
                ) { _, paragraph ->
                    SelectionContainer {
                        when {
                            paragraph.startsWith("QUOTE:") -> {
                                val quoteText = paragraph.removePrefix("QUOTE:").trim()
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp)
                                        .background(effectiveTextColor.copy(alpha = 0.05f), RoundedCornerShape(8.dp))
                                        .border(
                                            width = 3.dp,
                                            color = MaterialTheme.colorScheme.primary,
                                            shape = RoundedCornerShape(topStart = 4.dp, bottomStart = 4.dp)
                                        )
                                        .padding(start = 16.dp, top = 12.dp, bottom = 12.dp, end = 16.dp)
                                ) {
                                    LinkedText(
                                        text = quoteText,
                                        style = quoteTextStyle,
                                        color = effectiveTextColor
                                    )
                                }
                            }
                            paragraph.startsWith("HEADER:") -> {
                                val headerText = paragraph.removePrefix("HEADER:").trim()
                                LinkedText(
                                    text = headerText,
                                    style = headerTextStyle,
                                    color = effectiveTextColor,
                                    modifier = Modifier.padding(top = 10.dp, bottom = 2.dp)
                                )
                            }
                            paragraph.startsWith("HEADER3:") -> {
                                val subheadText = paragraph.removePrefix("HEADER3:").trim()
                                LinkedText(
                                    text = subheadText,
                                    style = subheadTextStyle,
                                    color = effectiveTextColor,
                                    modifier = Modifier.padding(top = 8.dp, bottom = 2.dp)
                                )
                            }
                            paragraph.startsWith("CODE:") -> {
                                val codeText = paragraph.removePrefix("CODE:").trim()
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(effectiveTextColor.copy(alpha = 0.08f))
                                        .border(1.dp, effectiveTextColor.copy(alpha = 0.12f), RoundedCornerShape(8.dp))
                                        .padding(12.dp)
                                        .horizontalScroll(rememberScrollState())
                                ) {
                                    Text(
                                        text = codeText,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontFamily = monoFamily,
                                            fontSize = (settings.fontSize * 0.85f).sp,
                                            lineHeight = (settings.fontSize * 1.3f).sp
                                        ),
                                        color = effectiveTextColor
                                    )
                                }
                            }
                            paragraph.startsWith("LISTITEM:") -> {
                                val itemText = paragraph.removePrefix("LISTITEM:").trim()
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Text(
                                        text = "•",
                                        style = MaterialTheme.typography.bodyLarge.copy(
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = settings.fontSize.sp
                                        ),
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(top = 2.dp)
                                    )
                                    LinkedText(
                                        text = itemText,
                                        style = bodyTextStyle,
                                        color = effectiveTextColor,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                            paragraph.startsWith("IMAGE:") -> {
                                val payload = paragraph.removePrefix("IMAGE:").trim()
                                val parts = payload.split("|")
                                val imgSrc = parts[0]
                                val caption = if (parts.size > 1) parts[1] else ""
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 6.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(effectiveTextColor.copy(alpha = 0.04f))
                                        .border(1.dp, effectiveTextColor.copy(alpha = 0.1f), RoundedCornerShape(12.dp))
                                ) {
                                    AsyncImage(
                                        model = ImageRequest.Builder(context)
                                            .data(imgSrc)
                                            .crossfade(true)
                                            .build(),
                                        contentDescription = caption.ifBlank { "Article image" },
                                        contentScale = ContentScale.FillWidth,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    if (caption.isNotBlank()) {
                                        Text(
                                            text = caption,
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontStyle = FontStyle.Italic,
                                                fontSize = 12.sp
                                            ),
                                            color = effectiveTextColor.copy(alpha = 0.7f),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 12.dp, vertical = 6.dp),
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                            else -> {
                                LinkedText(
                                    text = paragraph,
                                    style = bodyTextStyle,
                                    color = effectiveTextColor
                                )
                            }
                        }
                    }
                }

                // Tags & Category Chips at Bottom
                item(key = "footer_tags") {
                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = effectiveTextColor.copy(alpha = 0.12f))
                    Spacer(modifier = Modifier.height(12.dp))

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        currentArticle.tags.forEach { tag ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(100.dp))
                                    .background(effectiveTextColor.copy(alpha = 0.08f))
                                    .padding(horizontal = 14.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = tag.uppercase(),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = headingFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        letterSpacing = 1.sp,
                                        fontSize = 11.sp
                                    ),
                                    color = effectiveTextColor
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(48.dp))
                }
            }
    }
}

/**
 * Dedicated isolated reading progress bar.
 * Reads LazyListState layoutInfo only inside the LinearProgressIndicator drawing lambda,
 * preventing ArticleReaderScreen from recomposing on scroll frames and eliminating frame stutter.
 */
@Composable
private fun ReaderProgressBar(
    listState: LazyListState,
    color: Color,
    trackColor: Color,
    modifier: Modifier = Modifier
) {
    val progress by remember(listState) {
        derivedStateOf {
            val layoutInfo = listState.layoutInfo
            val totalItems = layoutInfo.totalItemsCount
            if (totalItems <= 1) return@derivedStateOf 0f
            val visibleItems = layoutInfo.visibleItemsInfo
            if (visibleItems.isEmpty()) return@derivedStateOf 0f

            val first = visibleItems.first()
            val last = visibleItems.last()

            // If user reached the end of the article
            if (last.index == totalItems - 1 && (last.offset + last.size) <= layoutInfo.viewportEndOffset + 20) {
                return@derivedStateOf 1f
            }

            val firstItemSize = first.size.toFloat().coerceAtLeast(1f)
            val firstItemFraction = (-first.offset.toFloat() / firstItemSize).coerceIn(0f, 1f)
            val continuousFirst = first.index.toFloat() + firstItemFraction

            val itemsInView = visibleItems.size.toFloat().coerceAtLeast(1f)
            val maxScrollIndex = (totalItems - itemsInView + 0.5f).coerceAtLeast(1f)

            (continuousFirst / maxScrollIndex).coerceIn(0f, 1f)
        }
    }

    LinearProgressIndicator(
        progress = { progress },
        modifier = modifier,
        color = color,
        trackColor = trackColor
    )
}

private val LINK_PATTERN = Regex("\\[([^\\]]+)\\]\\((https?://[^\\)]+)\\)|(https?://[^\\s\\)\\]]+)")

/**
 * Clickable inline link text component supporting markdown links [title](url) and plain URLs.
 * Uses Compose LinkAnnotation.Url so text is fully selectable and copyable via SelectionContainer
 * while links remain tap-interactive.
 */
@Composable
private fun LinkedText(
    text: String,
    style: TextStyle,
    color: Color,
    linkColor: Color = MaterialTheme.colorScheme.primary,
    modifier: Modifier = Modifier
) {
    // Fast path for normal text without markdown or web links
    val hasLinkSyntax = text.contains("http://") || text.contains("https://") || (text.contains("[") && text.contains("]("))
    if (!hasLinkSyntax) {
        Text(
            text = text,
            style = style.copy(color = color),
            modifier = modifier
        )
        return
    }

    val uriHandler = LocalUriHandler.current

    val annotatedString = remember(text, color, linkColor) {
        buildAnnotatedString {
            var lastIndex = 0
            val matches = LINK_PATTERN.findAll(text).toList()

            if (matches.isEmpty()) {
                append(text)
            } else {
                for (match in matches) {
                    val start = match.range.first
                    val end = match.range.last + 1

                    if (start > lastIndex) {
                        append(text.substring(lastIndex, start))
                    }

                    val markdownText = match.groups[1]?.value
                    val markdownUrl = match.groups[2]?.value
                    val rawUrl = match.groups[3]?.value

                    val display = markdownText ?: rawUrl ?: ""
                    val url = markdownUrl ?: rawUrl ?: ""

                    val link = LinkAnnotation.Url(
                        url = url,
                        styles = TextLinkStyles(
                            style = SpanStyle(
                                color = linkColor,
                                textDecoration = TextDecoration.Underline,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    ) {
                        try {
                            uriHandler.openUri(url)
                        } catch (_: Exception) {}
                    }

                    pushLink(link)
                    append(display)
                    pop()

                    lastIndex = end
                }

                if (lastIndex < text.length) {
                    append(text.substring(lastIndex))
                }
            }
        }
    }

    Text(
        text = annotatedString,
        style = style.copy(color = color),
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DisplaySettingsSheetContent(
    settings: UserReaderSettings,
    onFontSizeChange: (Float) -> Unit,
    onLineSpacingChange: (Float) -> Unit,
    onLetterSpacingChange: (Float) -> Unit,
    onThemeChange: (AppThemeMode) -> Unit,
    onReadingFontChange: (String) -> Unit,
    onOpenGoogleFonts: () -> Unit,
    onCustomFontColorChange: (String?) -> Unit,
    onCustomBackgroundColorChange: (String?) -> Unit,
    onResetCustomColors: () -> Unit,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    var customHexFontInput by remember { mutableStateOf(settings.customFontColorHex) }
    var customHexBgInput by remember { mutableStateOf(settings.customBackgroundColorHex) }

    var showFontColorPicker by remember { mutableStateOf(false) }
    var showBgColorPicker by remember { mutableStateOf(false) }

    var expandedSectionIndex by remember { mutableStateOf<Int?>(null) }

    if (showFontColorPicker) {
        VisualColorPickerDialog(
            title = "Font Color Picker",
            initialHex = if (settings.customFontColorHex.isNotBlank()) settings.customFontColorHex else "#1A1A1A",
            isFontColor = true,
            contrastColorHex = if (settings.customBackgroundColorHex.isNotBlank()) settings.customBackgroundColorHex else "#FFFFFF",
            onDismiss = { showFontColorPicker = false },
            onColorSelected = { hex ->
                showFontColorPicker = false
                customHexFontInput = hex
                onCustomFontColorChange(hex)
            }
        )
    }

    if (showBgColorPicker) {
        VisualColorPickerDialog(
            title = "Background Color Picker",
            initialHex = if (settings.customBackgroundColorHex.isNotBlank()) settings.customBackgroundColorHex else "#FAFAFA",
            isFontColor = false,
            contrastColorHex = if (settings.customFontColorHex.isNotBlank()) settings.customFontColorHex else "#1A1A1A",
            onDismiss = { showBgColorPicker = false },
            onColorSelected = { hex ->
                showBgColorPicker = false
                customHexBgInput = hex
                onCustomBackgroundColorChange(hex)
            }
        )
    }

    val fontColorPalette = remember {
        listOf(
            "#1A1A1A" to "Charcoal",
            "#000000" to "Black",
            "#2C3E50" to "Navy",
            "#2D3748" to "Slate",
            "#3E2723" to "Espresso",
            "#1B4332" to "Forest",
            "#5D4037" to "Warm Brown",
            "#E0E0E0" to "Off-White",
            "#FFFFFF" to "White",
            "#D4AF37" to "Gold"
        )
    }

    val bgColorPalette = remember {
        listOf(
            "#FAFAFA" to "Pure Light",
            "#F7F0DF" to "Warm Sepia",
            "#F4ECD8" to "Classic Paper",
            "#EAE6DF" to "Soft Sand",
            "#E8F0FE" to "Cool Ice",
            "#E6F4EA" to "Sage Mint",
            "#1E1E1E" to "Deep Charcoal",
            "#121212" to "OLED Black",
            "#0D1B2A" to "Midnight",
            "#1A2327" to "Dark Slate"
        )
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Sheet Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    painter = painterResource(id = PhosphorIcons.Palette),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = "Reader Settings",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            IconButton(onClick = {
                HapticHelper.trigger(context, haptic)
                onClose()
            }) {
                Icon(
                    painter = painterResource(id = PhosphorIcons.X),
                    contentDescription = "Close",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // SECTION 1: TYPOGRAPHY & SPACING (Collapsible)
        CollapsibleSettingsSection(
            title = "Typography & Spacing",
            iconRes = PhosphorIcons.Type,
            isExpanded = expandedSectionIndex == 0,
            onToggle = { expandedSectionIndex = if (expandedSectionIndex == 0) null else 0 },
            summary = "${settings.fontSize.toInt()}sp • ${String.format("%.1fx", settings.lineSpacingMultiplier)} spacing"
        ) {
            // FONT SIZE SLIDER
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "TEXT SIZE",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 1.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${settings.fontSize.toInt()} sp",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 14.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        painter = painterResource(id = PhosphorIcons.ZoomOut),
                        contentDescription = "Smaller",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(16.dp)
                    )
                    Slider(
                        value = settings.fontSize,
                        onValueChange = onFontSizeChange,
                        valueRange = 14f..28f,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("font_size_slider"),
                        colors = SliderDefaults.colors(
                            thumbColor = MaterialTheme.colorScheme.primary,
                            activeTrackColor = MaterialTheme.colorScheme.primary,
                            inactiveTrackColor = MaterialTheme.colorScheme.outline
                        )
                    )
                    Icon(
                        painter = painterResource(id = PhosphorIcons.ZoomIn),
                        contentDescription = "Larger",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            // LINE SPACING SLIDER
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "LINE SPACING",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 1.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = String.format("%.1fx", settings.lineSpacingMultiplier),
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 14.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        painter = painterResource(id = PhosphorIcons.ArrowUpDown),
                        contentDescription = "Tighter",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(16.dp)
                    )
                    Slider(
                        value = settings.lineSpacingMultiplier,
                        onValueChange = onLineSpacingChange,
                        valueRange = 1.2f..2.2f,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("line_spacing_slider"),
                        colors = SliderDefaults.colors(
                            thumbColor = MaterialTheme.colorScheme.primary,
                            activeTrackColor = MaterialTheme.colorScheme.primary,
                            inactiveTrackColor = MaterialTheme.colorScheme.outline
                        )
                    )
                    Icon(
                        painter = painterResource(id = PhosphorIcons.ArrowUpDown),
                        contentDescription = "Spacious",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            // CHARACTER SPACING SLIDER
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "CHARACTER SPACING",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 1.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = String.format("%.1f sp", settings.letterSpacingSp),
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 14.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        painter = painterResource(id = PhosphorIcons.Baseline),
                        contentDescription = "Tighter letter spacing",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(18.dp)
                    )
                    Slider(
                        value = settings.letterSpacingSp,
                        onValueChange = onLetterSpacingChange,
                        valueRange = -1.0f..2.0f,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("char_spacing_slider"),
                        colors = SliderDefaults.colors(
                            thumbColor = MaterialTheme.colorScheme.primary,
                            activeTrackColor = MaterialTheme.colorScheme.primary,
                            inactiveTrackColor = MaterialTheme.colorScheme.outline
                        )
                    )
                    Icon(
                        painter = painterResource(id = PhosphorIcons.Space),
                        contentDescription = "Wider letter spacing",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // SECTION 2: TYPEFACE & FONTS (Collapsible)
        CollapsibleSettingsSection(
            title = "Typeface & Fonts",
            iconRes = PhosphorIcons.CaseSensitive,
            isExpanded = expandedSectionIndex == 1,
            onToggle = { expandedSectionIndex = if (expandedSectionIndex == 1) null else 1 },
            summary = settings.readingFont
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "QUICK TYPEFACES",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("Google Sans", "IBM Plex Sans", "Space Grotesk", "IBM Plex Mono").forEach { fontName ->
                        val isSelected = settings.readingFont.equals(fontName, ignoreCase = true)
                        val fontFam = remember(fontName) { FontProvider.getFontFamily(fontName) }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (isSelected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.surface
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .clickable {
                                    HapticHelper.trigger(context, haptic)
                                    onReadingFontChange(fontName)
                                }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = when (fontName) {
                                    "IBM Plex Mono" -> "Mono"
                                    "IBM Plex Sans" -> "Plex"
                                    "Google Sans" -> "Sans"
                                    "Space Grotesk" -> "Grotesk"
                                    else -> fontName
                                },
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = fontFam,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                                ),
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                OutlinedButton(
                    onClick = onOpenGoogleFonts,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("choose_google_fonts_btn"),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(
                        painter = painterResource(id = PhosphorIcons.Download),
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Change Reading Font (${settings.readingFont})")
                }
            }
        }

        // SECTION 3: THEMES & COLOR PICKER (Collapsible)
        CollapsibleSettingsSection(
            title = "Theme & Custom Colors",
            iconRes = PhosphorIcons.Palette,
            isExpanded = expandedSectionIndex == 2,
            onToggle = { expandedSectionIndex = if (expandedSectionIndex == 2) null else 2 },
            summary = when {
                settings.customBackgroundColorHex.isNotBlank() -> "Custom Colors (${settings.customBackgroundColorHex})"
                else -> "${settings.themeMode.name.lowercase().replaceFirstChar { it.uppercase() }} Mode"
            }
        ) {
            // BASE THEME PRESETS
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "THEME PRESET",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ThemeOptionButton(
                        label = "Light",
                        isSelected = settings.themeMode == AppThemeMode.LIGHT && settings.customBackgroundColorHex.isBlank(),
                        backgroundColor = Color.White,
                        textColor = Color(0xFF171717),
                        indicatorColor = Color.White,
                        onClick = {
                            onThemeChange(AppThemeMode.LIGHT)
                            onResetCustomColors()
                        },
                        modifier = Modifier.weight(1f)
                    )

                    ThemeOptionButton(
                        label = "Sepia",
                        isSelected = settings.themeMode == AppThemeMode.SEPIA && settings.customBackgroundColorHex.isBlank(),
                        backgroundColor = Color(0xFFF4ECD8),
                        textColor = Color(0xFF433422),
                        indicatorColor = Color(0xFFF4ECD8),
                        onClick = {
                            onThemeChange(AppThemeMode.SEPIA)
                            onResetCustomColors()
                        },
                        modifier = Modifier.weight(1f)
                    )

                    ThemeOptionButton(
                        label = "Dark",
                        isSelected = settings.themeMode == AppThemeMode.DARK && settings.customBackgroundColorHex.isBlank(),
                        backgroundColor = Color(0xFF171717),
                        textColor = Color.White,
                        indicatorColor = Color(0xFF171717),
                        onClick = {
                            onThemeChange(AppThemeMode.DARK)
                            onResetCustomColors()
                        },
                        modifier = Modifier.weight(1f)
                    )

                    ThemeOptionButton(
                        label = "Black",
                        isSelected = settings.themeMode == AppThemeMode.BLACK && settings.customBackgroundColorHex.isBlank(),
                        backgroundColor = Color.Black,
                        textColor = Color.White,
                        indicatorColor = Color.Black,
                        onClick = {
                            onThemeChange(AppThemeMode.BLACK)
                            onResetCustomColors()
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // FONT COLOR PICKER
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            painter = painterResource(id = PhosphorIcons.Type),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "FONT COLOR",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 1.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                HapticHelper.trigger(context, haptic)
                                showFontColorPicker = true
                            },
                            modifier = Modifier.height(28.dp),
                            shape = RoundedCornerShape(6.dp),
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Icon(
                                painter = painterResource(id = PhosphorIcons.Palette),
                                contentDescription = null,
                                modifier = Modifier.size(14.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Color Picker", style = MaterialTheme.typography.labelSmall)
                        }

                        if (settings.customFontColorHex.isNotBlank()) {
                            TextButton(
                                onClick = {
                                    HapticHelper.trigger(context, haptic)
                                    onCustomFontColorChange(null)
                                    customHexFontInput = ""
                                },
                                modifier = Modifier.height(28.dp),
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 6.dp)
                            ) {
                                Text("Reset", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }

                // Swatches Palette
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    fontColorPalette.forEach { (hex, name) ->
                        val color = parseHexColor(hex, Color.Black)
                        val isSelected = settings.customFontColorHex.equals(hex, ignoreCase = true)
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(color)
                                .border(
                                    width = if (isSelected) 2.5.dp else 1.dp,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Gray.copy(alpha = 0.3f),
                                    shape = CircleShape
                                )
                                .clickable {
                                    HapticHelper.trigger(context, haptic)
                                    customHexFontInput = hex
                                    onCustomFontColorChange(hex)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSelected) {
                                Icon(
                                    painter = painterResource(id = PhosphorIcons.Check),
                                    contentDescription = name,
                                    tint = if (color == Color.White || hex == "#E0E0E0") Color.Black else Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                // Custom Hex Input
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = customHexFontInput,
                        onValueChange = { customHexFontInput = it },
                        placeholder = { Text("Custom Hex, e.g. #2D3748", fontSize = 12.sp) },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(8.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface
                        )
                    )
                    Button(
                        onClick = {
                            if (customHexFontInput.isNotBlank()) {
                                HapticHelper.trigger(context, haptic)
                                val cleanHex = if (customHexFontInput.startsWith("#")) customHexFontInput else "#$customHexFontInput"
                                onCustomFontColorChange(cleanHex)
                            }
                        },
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Text("Apply", fontSize = 12.sp)
                    }
                }
            }

            // BACKGROUND COLOR PICKER
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            painter = painterResource(id = PhosphorIcons.Paintbrush),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "BACKGROUND COLOR",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 1.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                HapticHelper.trigger(context, haptic)
                                showBgColorPicker = true
                            },
                            modifier = Modifier.height(28.dp),
                            shape = RoundedCornerShape(6.dp),
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Icon(
                                painter = painterResource(id = PhosphorIcons.Palette),
                                contentDescription = null,
                                modifier = Modifier.size(14.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Color Picker", style = MaterialTheme.typography.labelSmall)
                        }

                        if (settings.customBackgroundColorHex.isNotBlank()) {
                            TextButton(
                                onClick = {
                                    HapticHelper.trigger(context, haptic)
                                    onCustomBackgroundColorChange(null)
                                    customHexBgInput = ""
                                },
                                modifier = Modifier.height(28.dp),
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 6.dp)
                            ) {
                                Text("Reset", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }

                // Background Swatches Palette
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    bgColorPalette.forEach { (hex, name) ->
                        val color = parseHexColor(hex, Color.White)
                        val isSelected = settings.customBackgroundColorHex.equals(hex, ignoreCase = true)
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(color)
                                .border(
                                    width = if (isSelected) 2.5.dp else 1.dp,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Gray.copy(alpha = 0.3f),
                                    shape = CircleShape
                                )
                                .clickable {
                                    HapticHelper.trigger(context, haptic)
                                    customHexBgInput = hex
                                    onCustomBackgroundColorChange(hex)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSelected) {
                                Icon(
                                    painter = painterResource(id = PhosphorIcons.Check),
                                    contentDescription = name,
                                    tint = if (hex.contains("#1E") || hex.contains("#12") || hex.contains("#0D") || hex.contains("#1A")) Color.White else Color.Black,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                // Custom Background Hex Input
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = customHexBgInput,
                        onValueChange = { customHexBgInput = it },
                        placeholder = { Text("Custom Hex, e.g. #F4ECD8", fontSize = 12.sp) },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(8.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface
                        )
                    )
                    Button(
                        onClick = {
                            if (customHexBgInput.isNotBlank()) {
                                HapticHelper.trigger(context, haptic)
                                val cleanHex = if (customHexBgInput.startsWith("#")) customHexBgInput else "#$customHexBgInput"
                                onCustomBackgroundColorChange(cleanHex)
                            }
                        },
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Text("Apply", fontSize = 12.sp)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun CollapsibleSettingsSection(
    title: String,
    @DrawableRes iconRes: Int,
    isExpanded: Boolean,
    onToggle: () -> Unit,
    summary: String? = null,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f), RoundedCornerShape(14.dp))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    HapticHelper.trigger(context, haptic)
                    onToggle()
                }
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    painter = painterResource(id = iconRes),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (!summary.isNullOrBlank()) {
                        Text(
                            text = summary,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Icon(
                painter = painterResource(id = if (isExpanded) PhosphorIcons.ChevronUp else PhosphorIcons.ChevronDown),
                contentDescription = if (isExpanded) "Collapse" else "Expand",
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        AnimatedVisibility(
            visible = isExpanded,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                content()
            }
        }
    }
}

@Composable
private fun ThemeOptionButton(
    label: String,
    isSelected: Boolean,
    backgroundColor: Color,
    textColor: Color,
    indicatorColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(backgroundColor)
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Black.copy(alpha = 0.1f),
                shape = RoundedCornerShape(8.dp)
            )
            .clickable {
                HapticHelper.trigger(context, haptic)
                onClick()
            }
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(indicatorColor)
                    .border(1.dp, Color.Black.copy(alpha = 0.2f), CircleShape)
            )
            Text(
                text = label,
                fontSize = 13.sp,
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                color = textColor
            )
        }
    }
}

private fun parseHexColor(hex: String?, fallback: Color): Color {
    if (hex.isNullOrBlank()) return fallback
    return try {
        val clean = if (hex.startsWith("#")) hex else "#$hex"
        Color(android.graphics.Color.parseColor(clean))
    } catch (_: Exception) {
        fallback
    }
}

private fun colorToHex(color: Color): String {
    val red = (color.red * 255).toInt().coerceIn(0, 255)
    val green = (color.green * 255).toInt().coerceIn(0, 255)
    val blue = (color.blue * 255).toInt().coerceIn(0, 255)
    return String.format("#%02X%02X%02X", red, green, blue)
}

@Composable
fun VisualColorPickerDialog(
    title: String,
    initialHex: String,
    onDismiss: () -> Unit,
    onColorSelected: (String) -> Unit,
    isFontColor: Boolean = true,
    contrastColorHex: String = "#FFFFFF"
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val initialColor = remember(initialHex) {
        parseHexColor(initialHex, if (isFontColor) Color(0xFF1A1A1A) else Color(0xFFFAFAFA))
    }
    val initialHsv = remember(initialColor) {
        val hsv = FloatArray(3)
        val r = (initialColor.red * 255).toInt()
        val g = (initialColor.green * 255).toInt()
        val b = (initialColor.blue * 255).toInt()
        android.graphics.Color.RGBToHSV(r, g, b, hsv)
        hsv
    }

    var hue by remember { mutableStateOf(initialHsv[0]) }
    var saturation by remember { mutableStateOf(initialHsv[1]) }
    var value by remember { mutableStateOf(initialHsv[2]) }
    var hexInput by remember { mutableStateOf(colorToHex(initialColor)) }

    val currentColor = remember(hue, saturation, value) {
        val hsv = floatArrayOf(hue, saturation, value)
        Color(android.graphics.Color.HSVToColor(hsv))
    }

    LaunchedEffect(currentColor) {
        hexInput = colorToHex(currentColor)
    }

    val contrastColor = remember(contrastColorHex) {
        parseHexColor(contrastColorHex, if (isFontColor) Color.White else Color.Black)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    painter = painterResource(id = PhosphorIcons.Palette),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Live Contrast & Preview Card
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isFontColor) contrastColor else currentColor)
                        .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                        .padding(14.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "LIVE PREVIEW",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 1.sp,
                                fontSize = 10.sp
                            ),
                            color = (if (isFontColor) currentColor else contrastColor).copy(alpha = 0.7f)
                        )
                        Text(
                            text = "The quick brown fox jumps over the lazy dog.",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.sp
                            ),
                            color = if (isFontColor) currentColor else contrastColor
                        )
                        Text(
                            text = "Color Hex: ${colorToHex(currentColor)}",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                            color = (if (isFontColor) currentColor else contrastColor).copy(alpha = 0.8f)
                        )
                    }
                }

                // HUE SLIDER
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "HUE",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${hue.toInt()}°",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(28.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        Color.Red,
                                        Color.Yellow,
                                        Color.Green,
                                        Color.Cyan,
                                        Color.Blue,
                                        Color.Magenta,
                                        Color.Red
                                    )
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Slider(
                            value = hue,
                            onValueChange = {
                                hue = it
                            },
                            valueRange = 0f..360f,
                            modifier = Modifier.fillMaxWidth(),
                            colors = SliderDefaults.colors(
                                thumbColor = Color.White,
                                activeTrackColor = Color.Transparent,
                                inactiveTrackColor = Color.Transparent
                            )
                        )
                    }
                }

                // SATURATION SLIDER
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "SATURATION",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${(saturation * 100).toInt()}%",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    val pureHueColor = remember(hue) {
                        Color(android.graphics.Color.HSVToColor(floatArrayOf(hue, 1f, 1f)))
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(28.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color.Gray, pureHueColor)
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Slider(
                            value = saturation,
                            onValueChange = {
                                saturation = it
                            },
                            valueRange = 0f..1f,
                            modifier = Modifier.fillMaxWidth(),
                            colors = SliderDefaults.colors(
                                thumbColor = Color.White,
                                activeTrackColor = Color.Transparent,
                                inactiveTrackColor = Color.Transparent
                            )
                        )
                    }
                }

                // BRIGHTNESS / LIGHTNESS SLIDER
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "BRIGHTNESS",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${(value * 100).toInt()}%",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    val baseColor = remember(hue, saturation) {
                        Color(android.graphics.Color.HSVToColor(floatArrayOf(hue, saturation, 1f)))
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(28.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color.Black, baseColor)
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Slider(
                            value = value,
                            onValueChange = {
                                value = it
                            },
                            valueRange = 0f..1f,
                            modifier = Modifier.fillMaxWidth(),
                            colors = SliderDefaults.colors(
                                thumbColor = Color.White,
                                activeTrackColor = Color.Transparent,
                                inactiveTrackColor = Color.Transparent
                            )
                        )
                    }
                }

                // DIRECT HEX INPUT
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = hexInput,
                        onValueChange = { newHex ->
                            hexInput = newHex
                            if (newHex.matches(Regex("^#?[0-9a-fA-F]{6}$"))) {
                                val clean = if (newHex.startsWith("#")) newHex else "#$newHex"
                                try {
                                    val parsed = parseHexColor(clean, currentColor)
                                    val hsv = FloatArray(3)
                                    android.graphics.Color.RGBToHSV(
                                        (parsed.red * 255).toInt(),
                                        (parsed.green * 255).toInt(),
                                        (parsed.blue * 255).toInt(),
                                        hsv
                                    )
                                    hue = hsv[0]
                                    saturation = hsv[1]
                                    value = hsv[2]
                                } catch (_: Exception) {}
                            }
                        },
                        label = { Text("Hex Code", fontSize = 11.sp) },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(8.dp)
                    )

                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(currentColor)
                            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp))
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    HapticHelper.trigger(context, haptic)
                    val cleanHex = if (hexInput.startsWith("#")) hexInput else "#$hexInput"
                    onColorSelected(cleanHex)
                },
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text("Apply Color")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        },
        containerColor = MaterialTheme.colorScheme.surface
    )
}

@Composable
private fun ReaderPillIcon(
    @androidx.annotation.DrawableRes icon: Int,
    contentDescription: String,
    tint: Color,
    testTag: String,
    popKey: Any? = null,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .bouncyClick(pressedScale = 0.82f, onClick = onClick)
            .size(44.dp)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(id = icon),
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier
                .size(21.dp)
                .popOnChange(popKey, from = 0.4f)
        )
    }
}

