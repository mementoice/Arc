package com.dinesh.arc.ui.screens.home

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.res.painterResource
import com.dinesh.arc.ui.theme.LucideIcons
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dinesh.arc.ui.MainViewModel
import com.dinesh.arc.ui.UrlLoadState
import com.dinesh.arc.ui.components.ArcBottomNav
import com.dinesh.arc.ui.components.ArcTopBar
import com.dinesh.arc.ui.components.NavigationTab
import com.dinesh.arc.ui.components.RecentArticleCard
import com.dinesh.arc.ui.components.FavouriteArticleCard
import androidx.compose.foundation.clickable
import androidx.compose.runtime.saveable.rememberSaveable
import com.dinesh.arc.util.HapticHelper
import com.dinesh.arc.util.HapticType

@Composable
fun HomeScreen(
    viewModel: MainViewModel,
    headingFont: FontFamily,
    onNavigateToTab: (NavigationTab) -> Unit,
    onOpenArticle: (String) -> Unit,
    onOpenMenu: () -> Unit
) {
    val articles by viewModel.articles.collectAsStateWithLifecycle()
    val favourites by viewModel.favourites.collectAsStateWithLifecycle()
    var showBookmarks by rememberSaveable { mutableStateOf(false) }
    val shownArticles = if (showBookmarks) favourites else articles
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val urlLoadState by viewModel.urlLoadState.collectAsStateWithLifecycle()
    val clipboardManager = LocalClipboardManager.current
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current

    var inputUrl by remember { mutableStateOf("") }
    var isSearchActive by remember { mutableStateOf(false) }
    var articleToDelete by remember { mutableStateOf<com.dinesh.arc.data.model.Article?>(null) }

    if (articleToDelete != null) {
        val article = articleToDelete!!
        AlertDialog(
            onDismissRequest = { articleToDelete = null },
            title = {
                Text(
                    text = "Delete Article",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            text = {
                Text(
                    text = "Are you sure you want to delete \"${article.title}\"? This action cannot be undone.",
                    style = MaterialTheme.typography.bodyMedium,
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
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { articleToDelete = null }) {
                    Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            },
            containerColor = MaterialTheme.colorScheme.surface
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
                title = null,
                headingFontFamily = headingFont,
                onMenuClick = onOpenMenu,
                searchQuery = searchQuery,
                onSearchQueryChange = { viewModel.setSearchQuery(it) },
                isSearchActive = isSearchActive,
                onToggleSearch = {
                    isSearchActive = !isSearchActive
                    if (!isSearchActive) {
                        viewModel.setSearchQuery("")
                    }
                }
            )
        },
        bottomBar = {
            ArcBottomNav(
                currentTab = NavigationTab.READER,
                onTabSelected = onNavigateToTab
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // URL Input Section
            item(key = "header_input") {
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = inputUrl,
                        onValueChange = { inputUrl = it },
                        placeholder = {
                            Text(
                                "Paste article link here...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(60.dp)
                            .testTag("paste_url_input"),
                        shape = RoundedCornerShape(10.dp),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Uri,
                            imeAction = ImeAction.Go
                        ),
                        keyboardActions = KeyboardActions(
                            onGo = {
                                if (inputUrl.isNotBlank()) {
                                    HapticHelper.trigger(context, haptic)
                                    viewModel.loadArticleFromUrl(inputUrl)
                                }
                            }
                        ),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline
                        ),
                        trailingIcon = {
                            if (inputUrl.isNotBlank()) {
                                IconButton(onClick = {
                                    HapticHelper.trigger(context, haptic)
                                    inputUrl = ""
                                }) {
                                    Icon(
                                        painter = painterResource(id = LucideIcons.X),
                                        contentDescription = "Clear input",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            } else {
                                IconButton(
                                    onClick = {
                                        HapticHelper.trigger(context, haptic)
                                        val clipText = clipboardManager.getText()?.text
                                        if (!clipText.isNullOrBlank()) {
                                            inputUrl = clipText
                                            Toast.makeText(context, "Pasted from clipboard", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                ) {
                                    Icon(
                                        painter = painterResource(id = LucideIcons.Clipboard),
                                        contentDescription = "Paste from clipboard",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    )

                    // Load Pill Button
                    Button(
                        onClick = {
                            if (inputUrl.isNotBlank()) {
                                HapticHelper.trigger(context, haptic)
                                viewModel.loadArticleFromUrl(inputUrl)
                            }
                        },
                        modifier = Modifier
                            .height(60.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .testTag("load_article_btn"),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        enabled = urlLoadState !is UrlLoadState.Loading
                    ) {
                        if (urlLoadState is UrlLoadState.Loading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(
                                text = "Load",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = headingFont,
                                    fontWeight = FontWeight.SemiBold,
                                    letterSpacing = 1.sp
                                )
                            )
                        }
                    }
                }
            }

            // Error banner if URL load failed
            if (urlLoadState is UrlLoadState.Error) {
                item(key = "error_banner") {
                    val errorMsg = (urlLoadState as UrlLoadState.Error).message
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.error.copy(alpha = 0.1f))
                            .border(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.3f), RoundedCornerShape(10.dp))
                            .padding(14.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                painter = painterResource(id = LucideIcons.AlertCircle),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error
                            )
                            Text(
                                text = errorMsg,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = {
                                    HapticHelper.trigger(context, haptic)
                                    viewModel.clearUrlLoadState()
                                },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(
                                    painter = painterResource(id = LucideIcons.X),
                                    contentDescription = "Dismiss",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }

            // Recent / Bookmarks tabs
            item(key = "reader_tabs") {
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(MaterialTheme.colorScheme.surface)
                            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(50))
                            .padding(3.dp),
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        listOf(false to "Recent", true to "Bookmarks").forEach { (isBookmarks, label) ->
                            val selected = showBookmarks == isBookmarks
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface)
                                    .clickable {
                                        if (!selected) {
                                            HapticHelper.trigger(context, haptic)
                                            showBookmarks = isBookmarks
                                        }
                                    }
                                    .padding(horizontal = 16.dp, vertical = 8.dp)
                                    .testTag(if (isBookmarks) "tab_bookmarks" else "tab_recent")
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontFamily = headingFont,
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                    if (shownArticles.isNotEmpty()) {
                        Text(
                            text = "${shownArticles.size} ${if (shownArticles.size == 1) "article" else "articles"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Articles List
            if (shownArticles.isEmpty()) {
                item(key = "empty_state") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(MaterialTheme.colorScheme.surface)
                            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                            .padding(28.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    painter = painterResource(id = LucideIcons.Newspaper),
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(28.dp)
                                )
                            }

                            Text(
                                text = if (showBookmarks) "No bookmarks yet" else if (searchQuery.isNotBlank()) "No articles match '$searchQuery'" else "Your Reading Queue is Empty",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = headingFont,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            Text(
                                text = if (showBookmarks) "Tap the bookmark on any article to keep it here." else if (searchQuery.isNotBlank()) "Try searching for a different keyword or author." else "Paste an article link above or share any web page from your browser to read distraction-free.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                lineHeight = 20.sp
                            )
                        }
                    }
                }
            } else {
                items(
                    items = shownArticles,
                    key = { (if (showBookmarks) "b_" else "r_") + it.id },
                    contentType = { "article_card" }
                ) { article ->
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

            item(key = "bottom_spacer") {
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
