package com.dinesh.arc.ui.navigation

import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.Spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.res.painterResource
import com.dinesh.arc.ui.theme.PhosphorIcons
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.dinesh.arc.ui.MainViewModel
import com.dinesh.arc.ui.components.NavigationTab
import android.content.Intent
import android.net.Uri
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.collectAsState
import com.dinesh.arc.data.model.AppThemeMode
import com.dinesh.arc.ui.components.ArcBottomNav
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.fillMaxSize
import androidx.navigation.compose.currentBackStackEntryAsState
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import androidx.compose.runtime.LaunchedEffect
import com.dinesh.arc.ui.news.NewsHomeScreen
import com.dinesh.arc.ui.news.NewsViewModel
import com.dinesh.arc.ui.theme.ThemeMode
import com.dinesh.arc.ui.screens.home.HomeScreen
import com.dinesh.arc.ui.screens.reader.ArticleReaderScreen
import com.dinesh.arc.ui.screens.settings.SettingsScreen
import com.dinesh.arc.util.HapticHelper

object Destinations {
    const val HOME = "home"
    const val LIBRARY = "library"
    const val SETTINGS = "settings"
    const val READER = "reader/{articleId}"

    fun readerRoute(articleId: String) = "reader/$articleId"
}

@Composable
fun ArcNavGraph(
    navController: NavHostController,
    viewModel: MainViewModel,
    newsViewModel: NewsViewModel,
    headingFont: FontFamily
) {
    val settings by viewModel.settings.collectAsState()
    val goToTab: (NavigationTab) -> Unit = { tab ->
        val route = when (tab) {
            NavigationTab.HOME -> Destinations.HOME
            NavigationTab.READER -> Destinations.LIBRARY
            NavigationTab.SETTINGS -> Destinations.SETTINGS
        }
        if (route == Destinations.HOME) {
            navController.navigate(Destinations.HOME) {
                popUpTo(Destinations.HOME) { inclusive = true }
                launchSingleTop = true
            }
        } else {
            navController.navigate(route) {
                popUpTo(Destinations.HOME)
                launchSingleTop = true
            }
        }
    }
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    var showMenuDialog by remember { mutableStateOf(false) }

    if (showMenuDialog) {
        AlertDialog(
            onDismissRequest = { showMenuDialog = false },
            title = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(id = PhosphorIcons.BookOpen),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .size(28.dp)
                                .padding(top = 2.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Arc",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontFamily = headingFont
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )
                }
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Arc gives you a short AI news summary on Home and a distraction-free reader for any article. Share links from your browser or paste them in the Reader tab to read offline with your own typography and colours.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        lineHeight = 20.sp
                    )

                    // Quick Nav Shortcuts in Menu
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RectangleShape)
                                .clickable {
                                    HapticHelper.trigger(context, haptic)
                                    showMenuDialog = false
                                    goToTab(NavigationTab.READER)
                                }
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Icon(
                                painter = painterResource(id = PhosphorIcons.BookOpen),
                                contentDescription = "Reader",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .size(24.dp)
                                    .padding(top = 2.dp)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Reader",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RectangleShape)
                                .clickable {
                                    HapticHelper.trigger(context, haptic)
                                    showMenuDialog = false
                                    navController.navigate(Destinations.SETTINGS) {
                                        popUpTo(Destinations.HOME)
                                        launchSingleTop = true
                                    }
                                }
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Icon(
                                painter = painterResource(id = PhosphorIcons.Settings),
                                contentDescription = "Settings",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .size(24.dp)
                                    .padding(top = 2.dp)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Settings",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        HapticHelper.trigger(context, haptic)
                        showMenuDialog = false
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "Close",
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RectangleShape
        )
    }

    val hazeState = remember { HazeState() }
    // The navigation pill blurs whatever the NavHost draws, so it follows tab changes exactly.
    val navHaze = remember { HazeState() }
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentTab = when (backStackEntry?.destination?.route) {
        Destinations.HOME -> NavigationTab.HOME
        Destinations.LIBRARY -> NavigationTab.READER
        Destinations.SETTINGS -> NavigationTab.SETTINGS
        else -> null
    }
    var lastTab by remember { mutableStateOf(NavigationTab.HOME) }
    LaunchedEffect(currentTab) { if (currentTab != null) lastTab = currentTab }
    val navTab = currentTab ?: lastTab

    Box(modifier = Modifier.fillMaxSize()) {
    NavHost(
        modifier = Modifier
            .fillMaxSize()
            .hazeSource(navHaze),
        navController = navController,
        startDestination = Destinations.HOME,
        enterTransition = {
            fadeIn(animationSpec = tween(220, easing = LinearOutSlowInEasing)) +
                scaleIn(initialScale = 0.94f, animationSpec = spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMediumLow))
        },
        exitTransition = {
            fadeOut(animationSpec = tween(120, easing = FastOutLinearInEasing))
        },
        popEnterTransition = {
            fadeIn(animationSpec = tween(220, easing = LinearOutSlowInEasing)) +
                scaleIn(initialScale = 0.94f, animationSpec = spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMediumLow))
        },
        popExitTransition = {
            fadeOut(animationSpec = tween(120, easing = FastOutLinearInEasing))
        }
    ) {
        composable(
            route = Destinations.HOME,
            exitTransition = {
                if (targetState.destination.route?.startsWith("reader") == true) {
                    slideOutOfContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.Start,
                        targetOffset = { (it * 0.12f).toInt() },
                        animationSpec = tween(280, easing = FastOutSlowInEasing)
                    ) + fadeOut(animationSpec = tween(180, easing = FastOutLinearInEasing))
                } else {
                    fadeOut(animationSpec = tween(120, easing = FastOutLinearInEasing))
                }
            },
            popEnterTransition = {
                if (initialState.destination.route?.startsWith("reader") == true) {
                    slideIntoContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.End,
                        initialOffset = { -(it * 0.12f).toInt() },
                        animationSpec = tween(260, easing = FastOutSlowInEasing)
                    ) + fadeIn(animationSpec = tween(200, easing = LinearOutSlowInEasing))
                } else {
                    fadeIn(animationSpec = tween(150, easing = LinearOutSlowInEasing))
                }
            }
        ) {
            run {
                NewsHomeScreen(
                    viewModel = newsViewModel,
                    hazeState = hazeState,
                    headingFont = headingFont,
                    themeMode = when (settings.themeMode) {
                        AppThemeMode.LIGHT, AppThemeMode.SEPIA -> ThemeMode.LIGHT
                        AppThemeMode.BLACK -> ThemeMode.AMOLED
                        else -> ThemeMode.DARK
                    },
                    onToggleTheme = {
                        viewModel.setThemeMode(
                            when (settings.themeMode) {
                                AppThemeMode.LIGHT, AppThemeMode.SEPIA -> AppThemeMode.DARK
                                AppThemeMode.DARK -> AppThemeMode.BLACK
                                else -> AppThemeMode.LIGHT
                            }
                        )
                    },
                    onNavigateToSettings = { goToTab(NavigationTab.SETTINGS) },
                    onOpenLink = { url ->
                        viewModel.openLinkInReader(
                            url = url,
                            onOpened = { articleId ->
                                navController.navigate(Destinations.readerRoute(articleId))
                            },
                            onFailed = {
                                runCatching {
                                    context.startActivity(
                                        Intent(Intent.ACTION_VIEW, Uri.parse(url))
                                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    )
                                }
                            }
                        )
                    }
                )
            }
        }

        composable(
            route = Destinations.LIBRARY,
            exitTransition = {
                if (targetState.destination.route?.startsWith("reader") == true) {
                    slideOutOfContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.Start,
                        targetOffset = { (it * 0.12f).toInt() },
                        animationSpec = tween(280, easing = FastOutSlowInEasing)
                    ) + fadeOut(animationSpec = tween(180, easing = FastOutLinearInEasing))
                } else {
                    fadeOut(animationSpec = tween(120, easing = FastOutLinearInEasing))
                }
            },
            popEnterTransition = {
                if (initialState.destination.route?.startsWith("reader") == true) {
                    slideIntoContainer(
                        towards = AnimatedContentTransitionScope.SlideDirection.End,
                        initialOffset = { -(it * 0.12f).toInt() },
                        animationSpec = tween(260, easing = FastOutSlowInEasing)
                    ) + fadeIn(animationSpec = tween(200, easing = LinearOutSlowInEasing))
                } else {
                    fadeIn(animationSpec = tween(150, easing = LinearOutSlowInEasing))
                }
            }
        ) {
            HomeScreen(
                viewModel = viewModel,
                hazeState = hazeState,
                headingFont = headingFont,
                onNavigateToTab = goToTab,
                onOpenArticle = { articleId ->
                    navController.navigate(Destinations.readerRoute(articleId))
                },
                onOpenMenu = { showMenuDialog = true }
            )
        }

        composable(Destinations.SETTINGS) {
            SettingsScreen(
                viewModel = viewModel,
                hazeState = hazeState,
                headingFont = headingFont,
                onNavigateToTab = goToTab,
                onOpenMenu = {}
            )
        }

        composable(
            route = Destinations.READER,
            arguments = listOf(navArgument("articleId") { type = NavType.StringType }),
            enterTransition = {
                slideIntoContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Start,
                    animationSpec = tween(280, easing = FastOutSlowInEasing)
                ) + fadeIn(animationSpec = tween(220, easing = LinearOutSlowInEasing))
            },
            exitTransition = {
                slideOutOfContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.End,
                    animationSpec = tween(240, easing = FastOutSlowInEasing)
                ) + fadeOut(animationSpec = tween(180, easing = FastOutLinearInEasing))
            },
            popEnterTransition = {
                fadeIn(animationSpec = tween(200, easing = LinearOutSlowInEasing))
            },
            popExitTransition = {
                slideOutOfContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.End,
                    animationSpec = tween(240, easing = FastOutSlowInEasing)
                ) + fadeOut(animationSpec = tween(180, easing = FastOutLinearInEasing))
            }
        ) { backStackEntry ->
            val articleId = backStackEntry.arguments?.getString("articleId") ?: ""
            ArticleReaderScreen(
                articleId = articleId,
                viewModel = viewModel,
                onBack = {
                    if (!navController.popBackStack()) {
                        navController.navigate(Destinations.HOME) {
                            launchSingleTop = true
                        }
                    }
                }
            )
        }
    }

    AnimatedVisibility(
        visible = currentTab != null,
        modifier = Modifier.align(Alignment.BottomCenter),
        enter = slideInVertically(spring(dampingRatio = 1f, stiffness = Spring.StiffnessMediumLow)) { it } + fadeIn(),
        exit = slideOutVertically(tween(180)) { it } + fadeOut(tween(120))
    ) {
        ArcBottomNav(
            currentTab = navTab,
            onTabSelected = goToTab,
            hazeState = navHaze
        )
    }
    }
}
