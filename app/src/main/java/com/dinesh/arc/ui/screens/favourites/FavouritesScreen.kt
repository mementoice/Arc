package com.dinesh.arc.ui.screens.favourites

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.res.painterResource
import com.dinesh.arc.ui.theme.LucideIcons
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dinesh.arc.ui.MainViewModel
import com.dinesh.arc.ui.components.ArcBottomNav
import com.dinesh.arc.ui.components.ArcTopBar
import com.dinesh.arc.ui.components.FavouriteArticleCard
import com.dinesh.arc.ui.components.NavigationTab
import com.dinesh.arc.util.HapticHelper
import com.dinesh.arc.util.HapticType

@Composable
fun FavouritesScreen(
    viewModel: MainViewModel,
    headingFont: FontFamily,
    onNavigateToTab: (NavigationTab) -> Unit,
    onOpenArticle: (String) -> Unit,
    onOpenMenu: () -> Unit
) {
    val context = LocalContext.current
    val favourites by viewModel.favourites.collectAsStateWithLifecycle()
    val haptic = LocalHapticFeedback.current
    var showClearDialog by remember { mutableStateOf(false) }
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

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = {
                Text(
                    text = "Clear All Favourites",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            text = {
                Text(
                    text = "Are you sure you want to remove all saved articles from your favourites?",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        HapticHelper.trigger(context, haptic)
                        viewModel.clearAllFavourites()
                        showClearDialog = false
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Clear All")
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            },
            containerColor = MaterialTheme.colorScheme.surface
        )
    }

    Scaffold(
        topBar = {
            ArcTopBar(
                title = "Favourites",
                headingFontFamily = headingFont,
                onMenuClick = onOpenMenu,
                actionIcon = {
                    if (favourites.isNotEmpty()) {
                        IconButton(
                            onClick = {
                                HapticHelper.trigger(context, haptic)
                                showClearDialog = true
                            },
                            modifier = Modifier.testTag("clear_favourites_btn")
                        ) {
                            Icon(
                                painter = painterResource(id = LucideIcons.Trash2),
                                contentDescription = "Clear Favourites",
                                tint = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    } else {
                        Spacer(modifier = Modifier.size(48.dp))
                    }
                }
            )
        },
        bottomBar = {
            ArcBottomNav(
                currentTab = NavigationTab.FAVOURITES,
                onTabSelected = onNavigateToTab
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        if (favourites.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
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
                                painter = painterResource(id = LucideIcons.Bookmark),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(28.dp)
                            )
                        }

                        Text(
                            text = "No saved articles yet",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = headingFont,
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Text(
                            text = "Articles you bookmark while reading will appear here for fast access and offline reading.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            lineHeight = 20.sp
                        )
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 20.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(
                    items = favourites,
                    key = { it.id },
                    contentType = { "fav_card" }
                ) { article ->
                    FavouriteArticleCard(
                        article = article,
                        headingFontFamily = headingFont,
                        onClick = { onOpenArticle(article.id) },
                        onToggleFavourite = {
                            viewModel.toggleFavourite(article.id, article.isFavourite)
                        },
                        onDelete = { articleToDelete = article }
                    )
                }

                item(key = "fav_bottom_spacer") {
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}
