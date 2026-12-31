package com.dinesh.arc.ui.news

import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.foundation.layout.fillMaxWidth
import com.dinesh.arc.ui.components.arcListPadding
import com.dinesh.arc.ui.components.arcTopBlur
import com.dinesh.arc.ui.theme.bouncyClick
import com.dinesh.arc.ui.theme.popOnChange
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.ui.res.painterResource
import com.dinesh.arc.ui.theme.PhosphorIcons
import com.dinesh.arc.ui.theme.floating
import com.dinesh.arc.ui.news.components.ExpressiveScallopShape
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.dinesh.arc.data.news.BriefingCacheEntity
import com.dinesh.arc.data.news.AiProvider
import com.dinesh.arc.ui.news.components.ExpressivePrimaryButton
import com.dinesh.arc.ui.news.components.ExpressiveRefreshButton
import com.dinesh.arc.ui.news.components.ExpressiveThemeToggleButton
import com.dinesh.arc.ui.news.components.ExpressiveTonalButton
import com.dinesh.arc.ui.news.components.PulseExpressiveLoading
import com.dinesh.arc.ui.news.components.PulseTopBar
import com.dinesh.arc.ui.news.components.WavyExpressiveDivider
import com.dinesh.arc.ui.theme.PulseMotion
import com.dinesh.arc.ui.theme.ThemeMode
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewsHomeScreen(
    viewModel: NewsViewModel,
    modifier: Modifier = Modifier,
    themeMode: ThemeMode = ThemeMode.DARK,
    onToggleTheme: () -> Unit = {},
    onNavigateToSettings: () -> Unit = {},
    onOpenLink: (String) -> Unit = {},
    headingFont: androidx.compose.ui.text.font.FontFamily? = null,
    hazeState: HazeState? = null
) {
    val uiState by viewModel.uiState.collectAsState()
    val isRefreshing by viewModel.isRefreshing.collectAsState()
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val today = remember {
        java.text.SimpleDateFormat("EEEE, d MMMM", java.util.Locale.getDefault()).format(java.util.Date())
    }

    // Links in the summary open in Arc's reader instead of the browser.
    val onUrlClick: (String) -> Unit = remember(context, onOpenLink) {
        { url ->
            PulseHaptics.tick(context, haptics)
            onOpenLink(url)
        }
    }

    val background = MaterialTheme.colorScheme.background
    val busy = isRefreshing || uiState is HomeUiState.Loading
    Scaffold(
        modifier = modifier,
        topBar = {
            Box(modifier = Modifier.fillMaxWidth().arcTopBlur(hazeState, background, MaterialTheme.colorScheme.primary)) {
                com.dinesh.arc.ui.components.ArcScreenHeader(
                    title = "Today",
                    eyebrow = today,
                    headingFontFamily = headingFont,
                    modifier = Modifier.statusBarsPadding()
                ) {
                    Box(
                        modifier = Modifier
                            .bouncyClick(enabled = !busy, pressedScale = 0.86f) {
                                PulseHaptics.tick(context, haptics)
                                viewModel.manualRefresh()
                            }
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                        contentAlignment = Alignment.Center
                    ) {
                        if (busy) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        } else {
                            Icon(
                                painter = painterResource(id = PhosphorIcons.RefreshCw),
                                contentDescription = "Refresh",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .bouncyClick(pressedScale = 0.86f) {
                                PulseHaptics.tick(context, haptics)
                                onToggleTheme()
                            }
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(
                                id = when (themeMode) {
                                    ThemeMode.LIGHT -> PhosphorIcons.Sun
                                    ThemeMode.DARK -> PhosphorIcons.Moon
                                    ThemeMode.AMOLED -> PhosphorIcons.Eclipse
                                }
                            ),
                            contentDescription = "Theme: ${themeMode.displayName}. Tap to change.",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier
                                .size(21.dp)
                                .popOnChange(themeMode)
                        )
                    }
                }
            }
        },
        containerColor = background
    ) { innerPadding ->
        val listPadding = arcListPadding(innerPadding, horizontal = 16.dp, top = 4.dp)
        Box(modifier = Modifier.fillMaxSize()) {
            AnimatedContent(
                targetState = uiState,
                transitionSpec = {
                    fadeIn(PulseMotion.effectsDefault()) togetherWith fadeOut(PulseMotion.effectsDefault())
                },
                contentKey = { it::class },
                label = "home_content_transition",
                modifier = Modifier.fillMaxSize()
            ) { state ->
                when (state) {
                    is HomeUiState.Idle -> Box(modifier = Modifier.fillMaxSize())

                    is HomeUiState.Loading -> PulseExpressiveLoading(
                        message = "Writing your news summary...",
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(listPadding)
                    )

                    is HomeUiState.NeedsApiKey -> Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(listPadding),
                        contentAlignment = Alignment.Center
                    ) {
                        NeedsApiKeyCard(
                            provider = state.provider,
                            onNavigateToSettings = {
                                PulseHaptics.tick(context, haptics)
                                onNavigateToSettings()
                            }
                        )
                    }

                    is HomeUiState.Error -> {
                        val sections = remember(state.fallbackData) {
                            state.fallbackData?.let { parseMarkdownDocument(it.text) }.orEmpty()
                        }
                        BriefingList(listPadding, hazeState) {
                            item(key = "error") {
                                ErrorCard(
                                    state = state,
                                    onRetry = {
                                        PulseHaptics.tick(context, haptics)
                                        viewModel.loadData(forceRefresh = true)
                                    },
                                    onSettings = {
                                        PulseHaptics.tick(context, haptics)
                                        onNavigateToSettings()
                                    }
                                )
                            }
                            state.fallbackData?.let {
                                articleItems(it, sections, "Offline cached briefing", false, onUrlClick)
                            }
                        }
                    }

                    is HomeUiState.Success -> {
                        val sections = remember(state.data.text) { parseMarkdownDocument(state.data.text) }
                        val updatedText = if (state.cacheAgeMinutes < 1) {
                            "Updated just now"
                        } else {
                            "Updated ${state.cacheAgeMinutes}m ago"
                        }
                        LaunchedEffect(state.shouldAnimateEntrance) {
                            if (state.shouldAnimateEntrance) {
                                delay(MAX_STAGGERED_ITEMS * STAGGER_MS + 400L)
                                viewModel.onEntranceAnimationCompleted()
                            }
                        }
                        BriefingList(listPadding, hazeState) {
                            articleItems(state.data, sections, updatedText, state.shouldAnimateEntrance, onUrlClick)
                        }
                    }
                }
            }
        }
    }
}

private const val STAGGER_MS = 45L
private const val MAX_STAGGERED_ITEMS = 6

@Composable
private fun BriefingList(
    contentPadding: PaddingValues,
    hazeState: HazeState?,
    content: LazyListScope.() -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .then(if (hazeState != null) Modifier.hazeSource(hazeState) else Modifier),
        contentPadding = contentPadding,
        content = content
    )
}

/** Fades and lifts an item in once. The same layout is kept afterwards so nothing is rebuilt. */
@Composable
private fun StaggeredAnimatedItem(
    index: Int,
    animate: Boolean,
    content: @Composable () -> Unit
) {
    val shouldRun = animate && index < MAX_STAGGERED_ITEMS
    val progress = remember { Animatable(if (shouldRun) 0f else 1f) }
    val spec = PulseMotion.spatialExpressive<Float>()
    LaunchedEffect(Unit) {
        if (progress.value < 1f) {
            delay(index * STAGGER_MS)
            progress.animateTo(1f, spec)
        }
    }
    Box(
        modifier = Modifier.graphicsLayer {
            alpha = progress.value.coerceIn(0f, 1f)
            translationY = (1f - progress.value) * 24.dp.toPx()
        }
    ) {
        content()
    }
}

private fun LazyListScope.articleItems(
    data: BriefingCacheEntity,
    sections: List<MarkdownSection>,
    updatedTimeText: String,
    animateEntrance: Boolean,
    onUrlClick: (String) -> Unit
) {
    item(key = "status") {
        StaggeredAnimatedItem(index = 0, animate = animateEntrance) {
            BriefingStatus(updatedTimeText)
        }
    }
    sections.forEachIndexed { i, section ->
        item(key = "section_$i", contentType = "section") {
            StaggeredAnimatedItem(index = i + 1, animate = animateEntrance) {
                MarkdownSectionCard(section = section, sources = data.sources, onUrlClick = onUrlClick)
            }
        }
    }
    item(key = "sources") {
        StaggeredAnimatedItem(index = sections.size + 1, animate = animateEntrance) {
            SourcesCard(sources = data.sources, onUrlClick = onUrlClick)
        }
    }
}

@Composable
private fun BriefingStatus(text: String) {
    Column(modifier = Modifier.padding(bottom = 14.dp)) {
        Surface(shape = CircleShape, color = MaterialTheme.colorScheme.secondaryContainer) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.onSecondaryContainer)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        WavyExpressiveDivider(color = MaterialTheme.colorScheme.outlineVariant)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ErrorCard(
    state: HomeUiState.Error,
    onRetry: () -> Unit,
    onSettings: () -> Unit
) {
    val isServerError = state.message.contains("500") ||
        state.message.contains("server error", ignoreCase = true)
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer,
            contentColor = MaterialTheme.colorScheme.onErrorContainer
        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = if (isServerError) {
                    "${state.provider.displayName} Server Error (500)"
                } else {
                    "Could not reach ${state.provider.displayName}"
                },
                style = MaterialTheme.typography.titleMedium
            )
            Text(text = state.message, style = MaterialTheme.typography.bodyMedium)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ExpressivePrimaryButton(text = "Retry", onClick = onRetry)
                ExpressiveTonalButton(text = "Settings", onClick = onSettings)
            }
        }
    }
}

@Composable
fun NeedsApiKeyCard(
    provider: AiProvider = AiProvider.GEMINI,
    onNavigateToSettings: () -> Unit
) {
    Card(
        shape = RectangleShape,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .floating()
                    .size(88.dp)
                    .clip(ExpressiveScallopShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = PhosphorIcons.Key),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(40.dp)
                )
            }
            Text(
                text = "Add your ${provider.displayName} key",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = "Your daily news summary is written by ${provider.displayName}. Add your API key under AI in Settings and it shows up here.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(4.dp))

            ExpressivePrimaryButton(
                text = "Open Settings",
                onClick = onNavigateToSettings
            )
        }
    }
}
