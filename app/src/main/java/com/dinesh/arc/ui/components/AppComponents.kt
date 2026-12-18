package com.dinesh.arc.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.res.painterResource
import com.dinesh.arc.ui.theme.LucideIcons
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.dinesh.arc.data.model.Article
import com.dinesh.arc.util.HapticHelper
import com.dinesh.arc.util.HapticType

enum class NavigationTab {
    HOME,
    FAVOURITES,
    SETTINGS
}

@Composable
fun ArcTopBar(
    title: String? = null,
    headingFontFamily: FontFamily? = null,
    onMenuClick: () -> Unit = {},
    actionIcon: @Composable (() -> Unit)? = null,
    searchQuery: String? = null,
    onSearchQueryChange: ((String) -> Unit)? = null,
    isSearchActive: Boolean = false,
    onToggleSearch: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current

    Surface(
        color = MaterialTheme.colorScheme.background,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 8.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = {
                        HapticHelper.trigger(context, haptic)
                        onMenuClick()
                    },
                    modifier = Modifier.testTag("top_bar_menu_btn")
                ) {
                    Icon(
                        painter = painterResource(id = LucideIcons.Menu),
                        contentDescription = "Menu",
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }

                if (!title.isNullOrBlank()) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = headingFontFamily,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = (-0.5).sp
                        ),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                } else {
                    Spacer(modifier = Modifier.weight(1f))
                }

                Box(
                    contentAlignment = Alignment.Center
                ) {
                    if (onToggleSearch != null) {
                        IconButton(
                            onClick = {
                                HapticHelper.trigger(context, haptic)
                                onToggleSearch()
                            },
                            modifier = Modifier.testTag("top_bar_search_btn")
                        ) {
                            Icon(
                                painter = painterResource(id = if (isSearchActive) LucideIcons.X else LucideIcons.Search),
                                contentDescription = if (isSearchActive) "Close Search" else "Search",
                                tint = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    } else if (actionIcon != null) {
                        actionIcon()
                    } else {
                        Spacer(modifier = Modifier.size(48.dp))
                    }
                }
            }

            // Inline Search Field when active
            AnimatedVisibility(
                visible = isSearchActive && onSearchQueryChange != null,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                OutlinedTextField(
                    value = searchQuery ?: "",
                    onValueChange = { onSearchQueryChange?.invoke(it) },
                    placeholder = {
                        Text(
                            "Search articles by title, author, or topic...",
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                        .testTag("inline_search_input"),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    ),
                    leadingIcon = {
                        Icon(
                            painter = painterResource(id = LucideIcons.Search),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                    trailingIcon = {
                        if (!searchQuery.isNullOrBlank()) {
                            IconButton(onClick = {
                                HapticHelper.trigger(context, haptic)
                                onSearchQueryChange?.invoke("")
                            }) {
                                Icon(
                                    painter = painterResource(id = LucideIcons.X),
                                    contentDescription = "Clear search",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun ArcBottomNav(
    currentTab: NavigationTab,
    onTabSelected: (NavigationTab) -> Unit
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current

    Surface(
        color = MaterialTheme.colorScheme.background,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .height(58.dp)
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Home Tab
            BottomNavItem(
                label = "Home",
                isSelected = currentTab == NavigationTab.HOME,
                selectedIconRes = LucideIcons.HouseFilled,
                unselectedIconRes = LucideIcons.House,
                onClick = {
                    if (currentTab != NavigationTab.HOME) {
                        HapticHelper.trigger(context, haptic)
                        onTabSelected(NavigationTab.HOME)
                    }
                },
                testTag = "nav_tab_home",
                modifier = Modifier.weight(1f)
            )

            // Favourites Tab
            BottomNavItem(
                label = "Favourites",
                isSelected = currentTab == NavigationTab.FAVOURITES,
                selectedIconRes = LucideIcons.BookmarkFilled,
                unselectedIconRes = LucideIcons.Bookmark,
                onClick = {
                    if (currentTab != NavigationTab.FAVOURITES) {
                        HapticHelper.trigger(context, haptic)
                        onTabSelected(NavigationTab.FAVOURITES)
                    }
                },
                testTag = "nav_tab_favourites",
                modifier = Modifier.weight(1f)
            )

            // Settings Tab
            BottomNavItem(
                label = "Settings",
                isSelected = currentTab == NavigationTab.SETTINGS,
                selectedIconRes = LucideIcons.SettingsFilled,
                unselectedIconRes = LucideIcons.Settings,
                onClick = {
                    if (currentTab != NavigationTab.SETTINGS) {
                        HapticHelper.trigger(context, haptic)
                        onTabSelected(NavigationTab.SETTINGS)
                    }
                },
                testTag = "nav_tab_settings",
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun BottomNavItem(
    label: String,
    isSelected: Boolean,
    @androidx.annotation.DrawableRes selectedIconRes: Int,
    @androidx.annotation.DrawableRes unselectedIconRes: Int,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val activeColor = MaterialTheme.colorScheme.primary
    val inactiveColor = MaterialTheme.colorScheme.onSurfaceVariant

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            painter = painterResource(id = if (isSelected) selectedIconRes else unselectedIconRes),
            contentDescription = label,
            tint = if (isSelected) activeColor else inactiveColor,
            modifier = Modifier
                .padding(top = 4.dp)
                .size(22.dp)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = if (isSelected) activeColor else inactiveColor,
            letterSpacing = 0.4.sp
        )
    }
}

@Composable
fun RecentArticleCard(
    article: Article,
    headingFontFamily: FontFamily,
    onClick: () -> Unit,
    onDelete: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val hasImage = remember(article.leadImageUrl) { article.leadImageUrl.isNotBlank() }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
            .clickable {
                HapticHelper.trigger(context, haptic)
                onClick()
            }
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .testTag("article_card_${article.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Compact Thumbnail Image only if present
            if (hasImage) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    AsyncImage(
                        model = ImageRequest.Builder(context)
                            .data(article.leadImageUrl)
                            .crossfade(120)
                            .size(120, 120)
                            .build(),
                        contentDescription = article.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.matchParentSize()
                    )
                }
            }

            // Text Content
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 2.dp)
            ) {
                if (article.source.isNotBlank() && article.source != "Web") {
                    Text(
                        text = article.source,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 10.sp,
                            letterSpacing = 0.5.sp
                        ),
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                }

                Text(
                    text = article.title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = headingFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        lineHeight = 18.5.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        painter = painterResource(id = LucideIcons.Clock),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = "${article.readTimeMinutes} min read",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (article.publishedDate.isNotBlank()) {
                        Text(
                            text = "•",
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = article.publishedDate,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            if (onDelete != null) {
                IconButton(
                    onClick = {
                        HapticHelper.trigger(context, haptic)
                        onDelete()
                    },
                    modifier = Modifier
                        .size(32.dp)
                        .testTag("delete_article_${article.id}")
                ) {
                    Icon(
                        painter = painterResource(id = LucideIcons.Trash),
                        contentDescription = "Delete Article",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun FavouriteArticleCard(
    article: Article,
    headingFontFamily: FontFamily,
    onClick: () -> Unit,
    onToggleFavourite: () -> Unit,
    onDelete: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val hasImage = remember(article.leadImageUrl) { article.leadImageUrl.isNotBlank() }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
            .clickable {
                HapticHelper.trigger(context, haptic)
                onClick()
            }
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .testTag("favourite_card_${article.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Compact Thumbnail Image only if available
            if (hasImage) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    AsyncImage(
                        model = ImageRequest.Builder(context)
                            .data(article.leadImageUrl)
                            .crossfade(120)
                            .size(120, 120)
                            .build(),
                        contentDescription = article.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.matchParentSize()
                    )
                }
            }

            // Details
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 2.dp)
            ) {
                if (article.source.isNotBlank() && article.source != "Web") {
                    Text(
                        text = article.source,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 10.sp,
                            letterSpacing = 0.5.sp
                        ),
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                }

                Text(
                    text = article.title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = headingFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        lineHeight = 18.5.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        painter = painterResource(id = LucideIcons.Clock),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = "${article.readTimeMinutes} min read",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (article.publishedDate.isNotBlank()) {
                        Text(
                            text = "•",
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = article.publishedDate,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                // Bookmark Toggle Button
                IconButton(
                    onClick = {
                        HapticHelper.trigger(context, haptic)
                        onToggleFavourite()
                    },
                    modifier = Modifier
                        .size(32.dp)
                        .testTag("favourite_toggle_btn_${article.id}")
                ) {
                    Icon(
                        painter = painterResource(id = LucideIcons.BookmarkFilled),
                        contentDescription = "Remove Favourite",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(19.dp)
                    )
                }

                if (onDelete != null) {
                    IconButton(
                        onClick = {
                            HapticHelper.trigger(context, haptic)
                            onDelete()
                        },
                        modifier = Modifier
                            .size(32.dp)
                            .testTag("delete_favourite_${article.id}")
                    ) {
                        Icon(
                            painter = painterResource(id = LucideIcons.Trash),
                            contentDescription = "Delete Article",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}
