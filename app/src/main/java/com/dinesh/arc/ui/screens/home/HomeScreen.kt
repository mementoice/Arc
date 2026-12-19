package com.dinesh.arc.ui.screens.home

import androidx.compose.ui.graphics.SolidColor
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.border
import androidx.compose.ui.graphics.RectangleShape
import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dinesh.arc.data.model.Article
import com.dinesh.arc.ui.MainViewModel
import com.dinesh.arc.ui.UrlLoadState
import com.dinesh.arc.ui.components.arcListPadding
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import com.dinesh.arc.ui.components.ArcEmptyState
import com.dinesh.arc.ui.components.ArcRoundIconButton
import com.dinesh.arc.ui.components.ArcTopBar
import com.dinesh.arc.ui.components.FavouriteArticleCard
import com.dinesh.arc.ui.components.NavigationTab
import com.dinesh.arc.ui.components.RecentArticleCard
import com.dinesh.arc.ui.theme.ArcMotion
import com.dinesh.arc.ui.theme.PhosphorIcons
import com.dinesh.arc.ui.theme.bouncyClick
import com.dinesh.arc.ui.theme.enterOnce
import com.dinesh.arc.util.HapticHelper
import com.dinesh.arc.util.HapticType

/** The Reader tab: a link box on top, then Recent and Bookmarks. */
@Composable
fun HomeScreen(
    viewModel: MainViewModel,
    hazeState: HazeState? = null,
    headingFont: FontFamily,
    onNavigateToTab: (NavigationTab) -> Unit,
    onOpenArticle: (String) -> Unit,
    onOpenMenu: () -> Unit
) {
    val articles by viewModel.articles.collectAsStateWithLifecycle()
    val favourites by viewModel.favourites.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val urlLoadState by viewModel.urlLoadState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current

    var showBookmarks by rememberSaveable { mutableStateOf(false) }
    var inputUrl by rememberSaveable { mutableStateOf("") }
    var isSearchActive by remember { mutableStateOf(false) }
    var articleToDelete by remember { mutableStateOf<Article?>(null) }
    val shownArticles = if (showBookmarks) favourites else articles

    articleToDelete?.let { article ->
        AlertDialog(
            onDismissRequest = { articleToDelete = null },
            icon = {
                Icon(
                    painter = painterResource(id = PhosphorIcons.Trash),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error
                )
            },
            title = { Text("Delete this article?") },
            text = {
                Text(
                    text = "\"${article.title}\" will be removed from Arc for good.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        HapticHelper.trigger(context, haptic, HapticType.ACTION)
                        viewModel.deleteArticle(article.id)
                        articleToDelete = null
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { articleToDelete = null }) { Text("Keep it") }
            },
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            shape = RectangleShape
        )
    }

    LaunchedEffect(urlLoadState) {
        if (urlLoadState is UrlLoadState.Success) {
            val article = (urlLoadState as UrlLoadState.Success).article
            viewModel.clearUrlLoadState()
            inputUrl = ""
            onOpenArticle(article.id)
        }
    }

    Scaffold(
        topBar = {
            ArcTopBar(
                title = "Reader",
                eyebrow = "Save now, read later",
                headingFontFamily = headingFont,
                onMenuClick = onOpenMenu,
                searchQuery = searchQuery,
                onSearchQueryChange = { viewModel.setSearchQuery(it) },
                isSearchActive = isSearchActive,
                onToggleSearch = {
                    isSearchActive = !isSearchActive
                    if (!isSearchActive) viewModel.setSearchQuery("")
                },
                hazeState = hazeState
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .then(if (hazeState != null) Modifier.hazeSource(hazeState) else Modifier),
            contentPadding = arcListPadding(innerPadding),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item(key = "link_box") {
                LinkBox(
                    value = inputUrl,
                    onValueChange = { inputUrl = it },
                    isLoading = urlLoadState is UrlLoadState.Loading,
                    onLoad = {
                        if (inputUrl.isNotBlank()) {
                            HapticHelper.trigger(context, haptic, HapticType.ACTION)
                            viewModel.loadArticleFromUrl(inputUrl)
                        }
                    }
                )
            }

            item(key = "error_banner") {
                val error = urlLoadState as? UrlLoadState.Error
                AnimatedVisibility(
                    visible = error != null,
                    enter = expandVertically(ArcMotion.bouncy()) + fadeIn(),
                    exit = shrinkVertically(ArcMotion.snappy()) + fadeOut()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RectangleShape)
                            .background(MaterialTheme.colorScheme.errorContainer)
                            .padding(start = 16.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            painter = painterResource(id = PhosphorIcons.AlertCircle),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = error?.message ?: "",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.weight(1f)
                        )
                        ArcRoundIconButton(
                            icon = PhosphorIcons.X,
                            contentDescription = "Dismiss",
                            onClick = { viewModel.clearUrlLoadState() },
                            tonal = false,
                            size = 36,
                            tint = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            }

            item(key = "reader_tabs") {
                Spacer(modifier = Modifier.height(4.dp))
                SegmentedTabs(
                    showBookmarks = showBookmarks,
                    recentCount = articles.size,
                    bookmarkCount = favourites.size,
                    headingFont = headingFont,
                    onSelect = { bookmarks ->
                        if (bookmarks != showBookmarks) {
                            HapticHelper.trigger(context, haptic)
                            showBookmarks = bookmarks
                        }
                    }
                )
                Spacer(modifier = Modifier.height(4.dp))
            }

            if (shownArticles.isEmpty()) {
                item(key = if (showBookmarks) "empty_bookmarks" else "empty_recent") {
                    ArcEmptyState(
                        icon = when {
                            showBookmarks -> PhosphorIcons.EmptyBookmarks
                            searchQuery.isNotBlank() -> PhosphorIcons.EmptySearch
                            else -> PhosphorIcons.EmptyReading
                        },
                        title = when {
                            showBookmarks -> "No bookmarks yet"
                            searchQuery.isNotBlank() -> "Nothing matches"
                            else -> "Your reading list is empty"
                        },
                        message = when {
                            showBookmarks -> "Tap the bookmark on any article and it lands here."
                            searchQuery.isNotBlank() -> "Try another word, or a name of the author."
                            else -> "Paste a link above, or share any page to Arc from your browser."
                        },
                        headingFontFamily = headingFont,
                        modifier = Modifier
                            .animateItem()
                            .enterOnce(0)
                    )
                }
            } else {
                itemsIndexed(
                    items = shownArticles,
                    key = { _, article -> (if (showBookmarks) "b_" else "r_") + article.id },
                    contentType = { _, _ -> "article_card" }
                ) { index, article ->
                    Box(
                        modifier = Modifier
                            .animateItem()
                            .enterOnce(index)
                    ) {
                        if (showBookmarks) {
                            FavouriteArticleCard(
                                article = article,
                                headingFontFamily = headingFont,
                                onClick = { onOpenArticle(article.id) },
                                onToggleFavourite = { viewModel.toggleFavourite(article.id, article.isFavourite) },
                                onDelete = { articleToDelete = article }
                            )
                        } else {
                            RecentArticleCard(
                                article = article,
                                headingFontFamily = headingFont,
                                onClick = { onOpenArticle(article.id) },
                                onDelete = { articleToDelete = article }
                            )
                        }
                    }
                }
            }
        }
    }
}

/** A pill with a link icon, the text field, a paste shortcut and a round Load button. */
@Composable
private fun LinkBox(
    value: String,
    onValueChange: (String) -> Unit,
    isLoading: Boolean,
    onLoad: () -> Unit
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val clipboardManager = LocalClipboardManager.current
    val focusManager = LocalFocusManager.current
    val hasText = value.isNotBlank()
    val buttonColor by animateColorAsState(
        targetValue = if (hasText || isLoading) MaterialTheme.colorScheme.primary
        else MaterialTheme.colorScheme.surfaceContainerHighest,
        animationSpec = ArcMotion.snappy(),
        label = "load_button"
    )
    val buttonContent by animateColorAsState(
        targetValue = if (hasText || isLoading) MaterialTheme.colorScheme.onPrimary
        else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = ArcMotion.snappy(),
        label = "load_button_content"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RectangleShape)
            .padding(start = 14.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(id = PhosphorIcons.Link),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(19.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurface),
            cursorBrush = SolidColor(MaterialTheme.colorScheme.onSurface),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Go),
            keyboardActions = KeyboardActions(onGo = {
                focusManager.clearFocus()
                onLoad()
            }),
            decorationBox = { inner ->
                Box(contentAlignment = Alignment.CenterStart) {
                    if (value.isEmpty()) {
                        Text(
                            "Paste an article link",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    inner()
                }
            },
            modifier = Modifier
                .weight(1f)
                .testTag("paste_url_input")
        )
        AnimatedContent(
            targetState = hasText,
            transitionSpec = {
                (scaleIn(ArcMotion.bouncy(), initialScale = 0.5f) + fadeIn()) togetherWith
                    (scaleOut(targetScale = 0.5f) + fadeOut())
            },
            label = "link_box_trailing"
        ) { filled ->
            if (filled) {
                ArcRoundIconButton(
                    icon = PhosphorIcons.X,
                    contentDescription = "Clear link",
                    onClick = { onValueChange("") },
                    tonal = false,
                    size = 36,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                ArcRoundIconButton(
                    icon = PhosphorIcons.Clipboard,
                    contentDescription = "Paste from clipboard",
                    onClick = {
                        val clip = clipboardManager.getText()?.text
                        if (!clip.isNullOrBlank()) {
                            onValueChange(clip.trim())
                        } else {
                            Toast.makeText(context, "Clipboard is empty", Toast.LENGTH_SHORT).show()
                        }
                    },
                    tonal = false,
                    size = 36,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Spacer(modifier = Modifier.width(4.dp))
        Box(
            modifier = Modifier
                .bouncyClick(enabled = hasText && !isLoading, pressedScale = 0.85f) {
                    focusManager.clearFocus()
                    onLoad()
                }
                .size(42.dp)
                .clip(CircleShape)
                .background(buttonColor)
                .testTag("load_article_btn"),
            contentAlignment = Alignment.Center
        ) {
            AnimatedContent(
                targetState = isLoading,
                transitionSpec = {
                    (scaleIn(ArcMotion.bouncy(), initialScale = 0.3f) + fadeIn()) togetherWith
                        (scaleOut(targetScale = 0.3f) + fadeOut())
                },
                label = "load_button_state"
            ) { loading ->
                if (loading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = buttonContent,
                        strokeWidth = 2.5.dp
                    )
                } else {
                    Icon(
                        painter = painterResource(id = PhosphorIcons.ArrowRight),
                        contentDescription = "Load article",
                        tint = buttonContent,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        }
    }
}

/** Two-part pill switch with an indicator that springs across. */
@Composable
private fun SegmentedTabs(
    showBookmarks: Boolean,
    recentCount: Int,
    bookmarkCount: Int,
    headingFont: FontFamily,
    onSelect: (Boolean) -> Unit
) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RectangleShape)
            .padding(4.dp)
    ) {
        val half = maxWidth / 2
        val offset by animateDpAsState(
            targetValue = if (showBookmarks) half else 0.dp,
            animationSpec = ArcMotion.bouncy(),
            label = "segment_indicator"
        )
        Box(
            modifier = Modifier
                .offset(x = offset)
                .width(half)
                .fillMaxHeight()
                .border(1.dp, MaterialTheme.colorScheme.primary, RectangleShape)
        )
        Row(modifier = Modifier.fillMaxSize()) {
            listOf(
                Triple(false, "Recent", recentCount),
                Triple(true, "Bookmarks", bookmarkCount)
            ).forEach { (isBookmarks, label, count) ->
                val selected = showBookmarks == isBookmarks
                val textColor by animateColorAsState(
                    targetValue = if (selected) MaterialTheme.colorScheme.onSurface
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                    animationSpec = ArcMotion.snappy(),
                    label = "segment_text"
                )
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .bouncyClick(pressedScale = 0.92f) { onSelect(isBookmarks) }
                        .testTag(if (isBookmarks) "tab_bookmarks" else "tab_recent"),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painter = painterResource(
                            id = when {
                                isBookmarks && selected -> PhosphorIcons.BookmarkFilled
                                isBookmarks -> PhosphorIcons.Bookmark
                                else -> PhosphorIcons.Clock
                            }
                        ),
                        contentDescription = null,
                        tint = textColor,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = headingFont,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = textColor
                    )
                    if (count > 0) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = count.toString(),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = textColor.copy(alpha = 0.75f)
                        )
                    }
                }
            }
        }
    }
}
