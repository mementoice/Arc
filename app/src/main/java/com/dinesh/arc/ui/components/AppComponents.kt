package com.dinesh.arc.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import dev.chrisbanes.haze.HazeState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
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
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.dinesh.arc.data.model.Article
import com.dinesh.arc.ui.news.components.ExpressiveScallopShape
import com.dinesh.arc.ui.theme.ArcMotion
import com.dinesh.arc.ui.theme.PhosphorIcons
import com.dinesh.arc.ui.theme.bouncyClick
import com.dinesh.arc.ui.theme.floating
import com.dinesh.arc.ui.theme.popOnChange
import com.dinesh.arc.util.HapticHelper

enum class NavigationTab {
    HOME,
    READER,
    SETTINGS
}

/** Round icon button that squishes on press. Tonal by default, plain when [tonal] is false. */
@Composable
fun ArcRoundIconButton(
    @DrawableRes icon: Int,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tonal: Boolean = true,
    size: Int = 44,
    tint: Color = MaterialTheme.colorScheme.onSurface,
    testTag: String? = null
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    Box(
        modifier = modifier
            .bouncyClick(pressedScale = 0.86f) {
                HapticHelper.trigger(context, haptic)
                onClick()
            }
            .size(size.dp)
            .clip(CircleShape)
            .background(if (tonal) MaterialTheme.colorScheme.surfaceContainerHigh else Color.Transparent)
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(id = icon),
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size((size * 0.48f).dp)
        )
    }
}

/** Large left-aligned screen title with a small line above it, shared by every tab. */
@Composable
fun ArcScreenHeader(
    title: String,
    eyebrow: String?,
    headingFontFamily: FontFamily?,
    modifier: Modifier = Modifier,
    actions: @Composable RowScope.() -> Unit = {}
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 14.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            if (!eyebrow.isNullOrBlank()) {
                Text(
                    text = eyebrow,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.2.sp
                    ),
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.displaySmall.copy(
                    fontFamily = headingFontFamily,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-1).sp
                ),
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            content = actions
        )
    }
}

@Composable
fun ArcTopBar(
    title: String? = null,
    headingFontFamily: FontFamily? = null,
    onMenuClick: (() -> Unit)? = null,
    actionIcon: @Composable (() -> Unit)? = null,
    searchQuery: String? = null,
    onSearchQueryChange: ((String) -> Unit)? = null,
    isSearchActive: Boolean = false,
    onToggleSearch: (() -> Unit)? = null,
    eyebrow: String? = null,
    hazeState: HazeState? = null
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val background = MaterialTheme.colorScheme.background

    Surface(
        color = if (hazeState != null) Color.Transparent else background,
        modifier = Modifier
            .fillMaxWidth()
            .arcTopBlur(hazeState, background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
        ) {
            ArcScreenHeader(
                title = title ?: "",
                eyebrow = eyebrow,
                headingFontFamily = headingFontFamily
            ) {
                if (onToggleSearch != null) {
                    Box(
                        modifier = Modifier
                            .bouncyClick(pressedScale = 0.86f) {
                                HapticHelper.trigger(context, haptic)
                                onToggleSearch()
                            }
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(
                                if (isSearchActive) MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.surfaceContainerHigh
                            )
                            .testTag("top_bar_search_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        AnimatedContent(
                            targetState = isSearchActive,
                            transitionSpec = {
                                (scaleIn(ArcMotion.bouncy(), initialScale = 0.4f) + fadeIn()) togetherWith
                                    (scaleOut(targetScale = 0.4f) + fadeOut())
                            },
                            label = "search_icon"
                        ) { active ->
                            Icon(
                                painter = painterResource(id = if (active) PhosphorIcons.X else PhosphorIcons.Search),
                                contentDescription = if (active) "Close search" else "Search",
                                tint = if (active) MaterialTheme.colorScheme.onPrimaryContainer
                                else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                    }
                } else if (actionIcon != null) {
                    actionIcon()
                }
                if (onMenuClick != null) {
                    ArcRoundIconButton(
                        icon = PhosphorIcons.Menu,
                        contentDescription = "About Arc",
                        onClick = onMenuClick,
                        testTag = "top_bar_menu_btn"
                    )
                }
            }

            AnimatedVisibility(
                visible = isSearchActive && onSearchQueryChange != null,
                enter = expandVertically(ArcMotion.snappy()) + fadeIn(),
                exit = shrinkVertically(ArcMotion.snappy()) + fadeOut()
            ) {
                OutlinedTextField(
                    value = searchQuery ?: "",
                    onValueChange = { onSearchQueryChange?.invoke(it) },
                    placeholder = {
                        Text(
                            "Search titles, authors, topics",
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 20.dp, bottom = 10.dp)
                        .testTag("inline_search_input"),
                    shape = CircleShape,
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = Color.Transparent
                    ),
                    leadingIcon = {
                        Icon(
                            painter = painterResource(id = PhosphorIcons.Search),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    trailingIcon = {
                        if (!searchQuery.isNullOrBlank()) {
                            ArcRoundIconButton(
                                icon = PhosphorIcons.X,
                                contentDescription = "Clear search",
                                onClick = { onSearchQueryChange?.invoke("") },
                                tonal = false,
                                size = 36,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                )
            }
        }
    }
}

/**
 * Floating glass pill spanning the width of the screen. One coloured indicator slides
 * smoothly to the selected tab; there is no bar behind the pill, only a soft blur.
 */
@Composable
fun ArcBottomNav(
    currentTab: NavigationTab,
    onTabSelected: (NavigationTab) -> Unit,
    hazeState: HazeState? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val background = MaterialTheme.colorScheme.background
    val tabs = listOf(
        Triple(NavigationTab.HOME, "Home", PhosphorIcons.House to PhosphorIcons.HouseFilled),
        Triple(NavigationTab.READER, "Reader", PhosphorIcons.BookOpen to PhosphorIcons.BookOpenFilled),
        Triple(NavigationTab.SETTINGS, "Settings", PhosphorIcons.Settings to PhosphorIcons.SettingsFilled)
    )
    val selectedIndex = tabs.indexOfFirst { it.first == currentTab }.coerceAtLeast(0)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .arcBottomBlur(hazeState, background)
            .navigationBarsPadding()
            .padding(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 12.dp)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .shadow(elevation = 8.dp, shape = CircleShape, clip = false)
                .clip(CircleShape)
                .background(
                    if (hazeState != null) Color.Transparent
                    else MaterialTheme.colorScheme.surfaceContainerHigh
                )
                .arcGlass(hazeState, background, MaterialTheme.colorScheme.surfaceContainerHigh)
                .padding(6.dp)
        ) {
            val segment = maxWidth / tabs.size
            val indicatorOffset by animateDpAsState(
                targetValue = segment * selectedIndex,
                animationSpec = spring(dampingRatio = 1f, stiffness = Spring.StiffnessMediumLow),
                label = "nav_indicator"
            )
            Box(
                modifier = Modifier
                    .offset(x = indicatorOffset)
                    .width(segment)
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary)
            )
            Row(modifier = Modifier.fillMaxSize()) {
                tabs.forEach { (tab, label, icons) ->
                    val selected = tab == currentTab
                    val content by animateColorAsState(
                        targetValue = if (selected) MaterialTheme.colorScheme.onPrimary
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        animationSpec = spring(dampingRatio = 1f, stiffness = Spring.StiffnessMediumLow),
                        label = "nav_content"
                    )
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .bouncyClick(pressedScale = 0.94f) {
                                if (!selected) {
                                    HapticHelper.trigger(context, haptic)
                                    onTabSelected(tab)
                                }
                            }
                            .testTag("nav_tab_${tab.name.lowercase()}"),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            painter = painterResource(id = if (selected) icons.second else icons.first),
                            contentDescription = label,
                            tint = content,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(7.dp))
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = content,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun RecentArticleCard(
    article: Article,
    headingFontFamily: FontFamily,
    onClick: () -> Unit,
    onDelete: (() -> Unit)? = null
) {
    ArticleCard(
        article = article,
        headingFontFamily = headingFontFamily,
        onClick = onClick,
        onToggleFavourite = null,
        onDelete = onDelete,
        testTag = "article_card_${article.id}"
    )
}

@Composable
fun FavouriteArticleCard(
    article: Article,
    headingFontFamily: FontFamily,
    onClick: () -> Unit,
    onToggleFavourite: () -> Unit,
    onDelete: (() -> Unit)? = null
) {
    ArticleCard(
        article = article,
        headingFontFamily = headingFontFamily,
        onClick = onClick,
        onToggleFavourite = onToggleFavourite,
        onDelete = onDelete,
        testTag = "favourite_card_${article.id}"
    )
}

@Composable
private fun ArticleCard(
    article: Article,
    headingFontFamily: FontFamily,
    onClick: () -> Unit,
    onToggleFavourite: (() -> Unit)?,
    onDelete: (() -> Unit)?,
    testTag: String
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val hasImage = remember(article.leadImageUrl) { article.leadImageUrl.isNotBlank() }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .bouncyClick(pressedScale = 0.97f) {
                HapticHelper.trigger(context, haptic)
                onClick()
            }
            .clip(RoundedCornerShape(24.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .padding(10.dp)
            .testTag(testTag),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(68.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            if (hasImage) {
                AsyncImage(
                    model = ImageRequest.Builder(context)
                        .data(article.leadImageUrl)
                        .crossfade(160)
                        .size(160, 160)
                        .build(),
                    contentDescription = article.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize()
                )
            } else {
                Text(
                    text = article.title.trim().take(1).uppercase().ifBlank { "A" },
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFamily = headingFontFamily,
                        fontWeight = FontWeight.Black
                    ),
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(vertical = 4.dp)
        ) {
            if (article.source.isNotBlank() && article.source != "Web") {
                Text(
                    text = article.source,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.3.sp
                    ),
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
            }

            Text(
                text = article.title,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = headingFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    lineHeight = 19.sp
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
                    painter = painterResource(id = PhosphorIcons.Clock),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = "${article.readTimeMinutes} min",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (article.publishedDate.isNotBlank()) {
                    Text(
                        text = "·",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = article.publishedDate,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Column(
            verticalArrangement = Arrangement.spacedBy(2.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (onToggleFavourite != null) {
                Box(
                    modifier = Modifier
                        .bouncyClick(pressedScale = 0.8f) {
                            HapticHelper.trigger(context, haptic)
                            onToggleFavourite()
                        }
                        .size(36.dp)
                        .testTag("favourite_toggle_btn_${article.id}"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(
                            id = if (article.isFavourite) PhosphorIcons.BookmarkFilled else PhosphorIcons.Bookmark
                        ),
                        contentDescription = if (article.isFavourite) "Remove bookmark" else "Bookmark",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .size(20.dp)
                            .popOnChange(article.isFavourite)
                    )
                }
            }
            if (onDelete != null) {
                Box(
                    modifier = Modifier
                        .bouncyClick(pressedScale = 0.8f) {
                            HapticHelper.trigger(context, haptic)
                            onDelete()
                        }
                        .size(36.dp)
                        .testTag("delete_article_${article.id}"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = PhosphorIcons.Trash),
                        contentDescription = "Delete article",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        }
    }
}

/** Friendly empty state: a duotone icon floating in a scalloped badge, a title and a hint. */
@Composable
fun ArcEmptyState(
    @DrawableRes icon: Int,
    title: String,
    message: String,
    headingFontFamily: FontFamily?,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 36.dp, horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .floating()
                .size(96.dp)
                .clip(ExpressiveScallopShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(id = icon),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(46.dp)
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge.copy(
                fontFamily = headingFontFamily,
                fontWeight = FontWeight.Bold
            ),
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}
