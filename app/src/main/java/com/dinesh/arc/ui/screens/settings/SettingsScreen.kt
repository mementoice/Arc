package com.dinesh.arc.ui.screens.settings

import androidx.compose.animation.fadeOut
import androidx.compose.animation.fadeIn
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.expandVertically
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.animation.AnimatedVisibility
import com.dinesh.arc.data.model.AppAccent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.res.painterResource
import com.dinesh.arc.ui.theme.PhosphorIcons
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dinesh.arc.data.model.AppThemeMode
import com.dinesh.arc.data.model.AppColorStyle
import com.dinesh.arc.data.news.AiProvider
import android.widget.Toast
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import com.dinesh.arc.data.model.GoogleFontItem
import com.dinesh.arc.ui.MainViewModel
import com.dinesh.arc.ui.components.arcListPadding
import dev.chrisbanes.haze.HazeState
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.ui.graphics.StrokeCap
import com.dinesh.arc.util.AppUpdater
import com.dinesh.arc.util.UpdateState
import com.dinesh.arc.util.UpdateNotes
import com.dinesh.arc.util.ui
import dev.chrisbanes.haze.hazeSource
import com.dinesh.arc.ui.components.ArcTopBar
import com.dinesh.arc.ui.components.NavigationTab
import com.dinesh.arc.ui.theme.FontProvider
import com.dinesh.arc.ui.theme.bouncyClick
import com.dinesh.arc.ui.theme.popOnChange
import com.dinesh.arc.util.HapticHelper
import com.dinesh.arc.util.HapticType

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: MainViewModel,
    hazeState: HazeState? = null,
    headingFont: FontFamily,
    onNavigateToTab: (NavigationTab) -> Unit,
    onOpenMenu: () -> Unit
) {
    val context = LocalContext.current
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val haptic = LocalHapticFeedback.current
    var showAllFontsSheet by remember { mutableStateOf(false) }
    val bottomSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val currentAppFontFamily = remember(settings.appFont) {
        FontProvider.getFontFamily(settings.appFont)
    }

    if (showAllFontsSheet) {
        ModalBottomSheet(
            onDismissRequest = { showAllFontsSheet = false },
            sheetState = bottomSheetState,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            GoogleFontPickerContent(
                title = "Change App Font",
                currentFont = settings.appFont,
                fonts = FontProvider.availableAppFonts,
                onSelectFont = {
                    HapticHelper.trigger(context, haptic)
                    viewModel.setAppFont(it.name)
                    showAllFontsSheet = false
                }
            )
        }
    }

    Scaffold(
        topBar = {
            ArcTopBar(
                title = "Settings",
                eyebrow = "Make it yours",
                headingFontFamily = headingFont,
                hazeState = hazeState
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .then(if (hazeState != null) Modifier.hazeSource(hazeState) else Modifier),
            contentPadding = arcListPadding(innerPadding, top = 8.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // THEME APPEARANCE SECTION
            item(key = "theme_appearance_card") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceContainerLow)
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RectangleShape)
                        .padding(18.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                painter = painterResource(id = PhosphorIcons.Palette),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "THEME & APPEARANCE",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    letterSpacing = 1.1.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }


                        val themeOptions = listOf(
                            Triple(AppThemeMode.SYSTEM, "System", PhosphorIcons.Monitor),
                            Triple(AppThemeMode.LIGHT, "Light", PhosphorIcons.Sun),
                            Triple(AppThemeMode.DARK, "Dark", PhosphorIcons.Moon),
                            Triple(AppThemeMode.BLACK, "Black", PhosphorIcons.Eclipse),
                            Triple(AppThemeMode.SEPIA, "Sepia", PhosphorIcons.Coffee)
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            themeOptions.chunked(2).forEach { rowOptions ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    rowOptions.forEach { (mode, label, iconRes) ->
                                        val isSelected = settings.themeMode == mode
                                        Box(
                                            modifier = Modifier
                                                .bouncyClick(pressedScale = 0.95f) {
                                                    HapticHelper.trigger(context, haptic)
                                                    viewModel.setThemeMode(mode)
                                                }
                                                .weight(1f)
                                                .clip(RectangleShape)
                                                .background(
                                                    if (isSelected) Color.Transparent
                                                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                                )
                                                .border(
                                                    1.dp,
                                                    if (isSelected) MaterialTheme.colorScheme.primary
                                                    else MaterialTheme.colorScheme.outline,
                                                    RectangleShape
                                                )
                                                .padding(horizontal = 12.dp, vertical = 12.dp)
                                                .testTag("theme_picker_${label.lowercase()}")
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    Icon(
                                                        painter = painterResource(id = iconRes),
                                                        contentDescription = null,
                                                        tint = if (isSelected) MaterialTheme.colorScheme.onSurface
                                                        else MaterialTheme.colorScheme.onSurfaceVariant,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                    Text(
                                                        text = label,
                                                        style = MaterialTheme.typography.bodyMedium.copy(
                                                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                                                        ),
                                                        color = MaterialTheme.colorScheme.onSurface
                                                    )
                                                }

                                                if (isSelected) {
                                                    Icon(
                                                        painter = painterResource(id = PhosphorIcons.Check),
                                                        contentDescription = "Selected",
                                                        tint = MaterialTheme.colorScheme.onSurface,
                                                        modifier = Modifier
                                                            .size(16.dp)
                                                            .popOnChange(isSelected, from = 0.2f)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // COLOUR STYLE SECTION
            item(key = "colour_style_card") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceContainerLow)
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RectangleShape)
                        .padding(18.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                painter = painterResource(id = PhosphorIcons.Paintbrush),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "COLOUR STYLE",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    letterSpacing = 1.1.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            AppColorStyle.entries.chunked(2).forEach { rowStyles ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    rowStyles.forEach { style ->
                                        val isSelected = settings.colorStyle == style
                                        Column(
                                            modifier = Modifier
                                                .bouncyClick(pressedScale = 0.95f) {
                                                    HapticHelper.trigger(context, haptic)
                                                    viewModel.setColorStyle(style)
                                                }
                                                .weight(1f)
                                                .clip(RectangleShape)
                                                .background(
                                                    if (isSelected) Color.Transparent
                                                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                                )
                                                .border(
                                                    1.dp,
                                                    if (isSelected) MaterialTheme.colorScheme.primary
                                                    else MaterialTheme.colorScheme.outline,
                                                    RectangleShape
                                                )
                                                .padding(vertical = 10.dp, horizontal = 6.dp)
                                                .testTag("colour_style_${style.name.lowercase()}"),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(22.dp)
                                                    .clip(CircleShape)
                                                    .background(Color(style.swatch))
                                            )
                                            Text(
                                                text = style.title,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                                                ),
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        AnimatedVisibility(visible = settings.colorStyle == AppColorStyle.NEUTRAL) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(
                                    text = "POP ACCENT",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        letterSpacing = 1.1.sp
                                    ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    val darkPalette = MaterialTheme.colorScheme.background.luminance() < 0.5f
                                    AppAccent.entries.forEach { accent ->
                                        val isSelected = settings.accent == accent
                                        val swatch = Color(if (darkPalette) accent.dark else accent.light)
                                        Column(
                                            modifier = Modifier
                                                .weight(1f)
                                                .bouncyClick(pressedScale = 0.92f) {
                                                    HapticHelper.trigger(context, haptic)
                                                    viewModel.setAccent(accent)
                                                }
                                                .border(
                                                    1.dp,
                                                    if (isSelected) swatch else MaterialTheme.colorScheme.outlineVariant,
                                                    RectangleShape
                                                )
                                                .padding(vertical = 10.dp)
                                                .testTag("accent_${accent.name.lowercase()}"),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(if (isSelected) 26.dp else 22.dp)
                                                    .clip(CircleShape)
                                                    .background(swatch),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                if (isSelected) {
                                                    Icon(
                                                        painter = painterResource(id = PhosphorIcons.Check),
                                                        contentDescription = null,
                                                        tint = Color(if (darkPalette) accent.onDark else accent.onLight),
                                                        modifier = Modifier
                                                            .size(14.dp)
                                                            .popOnChange(isSelected, from = 0.2f)
                                                    )
                                                }
                                            }
                                            Text(
                                                text = accent.title,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                                                ),
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // AI SETTINGS SECTION
            item(key = "ai_settings_card") {
                var apiKey by rememberSaveable { mutableStateOf(settings.geminiApiKey) }
                var model by rememberSaveable { mutableStateOf(settings.geminiModel) }
                var prompt by rememberSaveable { mutableStateOf(settings.geminiPrompt) }
                var showKey by remember { mutableStateOf(false) }
                var aiExpanded by rememberSaveable { mutableStateOf(false) }
                LaunchedEffect(settings.geminiApiKey, settings.geminiModel, settings.geminiPrompt) {
                    apiKey = settings.geminiApiKey
                    model = settings.geminiModel
                    prompt = settings.geminiPrompt
                }
                val fieldColors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceContainerLow)
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RectangleShape)
                        .padding(18.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .bouncyClick(pressedScale = 0.98f) {
                                    HapticHelper.trigger(context, haptic)
                                    aiExpanded = !aiExpanded
                                }
                                .testTag("ai_settings_header"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                painter = painterResource(id = PhosphorIcons.Sparkles),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "AI SETTINGS",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    letterSpacing = 1.1.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f)
                            )
                            val caretRotation by animateFloatAsState(
                                targetValue = if (aiExpanded) 180f else 0f,
                                label = "ai_caret"
                            )
                            Icon(
                                painter = painterResource(id = PhosphorIcons.ChevronDown),
                                contentDescription = if (aiExpanded) "Collapse" else "Expand",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier
                                    .size(18.dp)
                                    .graphicsLayer { rotationZ = caretRotation }
                            )
                        }

                        AnimatedVisibility(
                            visible = aiExpanded,
                            enter = expandVertically() + fadeIn(),
                            exit = shrinkVertically() + fadeOut()
                        ) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {

                        OutlinedTextField(
                            value = apiKey,
                            onValueChange = { apiKey = it },
                            label = { Text("Gemini API key", style = MaterialTheme.typography.labelMedium) },
                            textStyle = MaterialTheme.typography.bodySmall,
                            singleLine = true,
                            visualTransformation = if (showKey) VisualTransformation.None else PasswordVisualTransformation(),
                            trailingIcon = {
                                TextButton(onClick = { showKey = !showKey }) {
                                    Text(if (showKey) "Hide" else "Show", style = MaterialTheme.typography.labelSmall)
                                }
                            },
                            shape = RectangleShape,
                            colors = fieldColors,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("gemini_api_key_input")
                        )
                        OutlinedTextField(
                            value = model,
                            onValueChange = { model = it },
                            label = { Text("Model", style = MaterialTheme.typography.labelMedium) },
                            textStyle = MaterialTheme.typography.bodySmall,
                            singleLine = true,
                            shape = RectangleShape,
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = prompt,
                            onValueChange = { prompt = it },
                            label = { Text("News summary prompt", style = MaterialTheme.typography.labelMedium) },
                            textStyle = MaterialTheme.typography.bodySmall,
                            minLines = 3,
                            maxLines = 8,
                            shape = RectangleShape,
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(onClick = {
                                HapticHelper.trigger(context, haptic)
                                prompt = AiProvider.GEMINI.defaultPrompt
                            }) {
                                Text("Reset prompt")
                            }
                            Button(
                                onClick = {
                                    HapticHelper.trigger(context, haptic, HapticType.ACTION)
                                    viewModel.saveGeminiSettings(apiKey, model, prompt)
                                    Toast.makeText(context, "AI settings saved", Toast.LENGTH_SHORT).show()
                                },
                                shape = RectangleShape,
                                modifier = Modifier.testTag("save_ai_settings_btn")
                            ) {
                                Text("Save")
                            }
                        }
                        }
                        }
                    }
                }
            }

            // APP FONT SECTION
            item(key = "change_app_font_card") {
                Box(
                    modifier = Modifier
                        .bouncyClick(pressedScale = 0.95f) {
                            HapticHelper.trigger(context, haptic)
                            showAllFontsSheet = true
                        }
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceContainerLow)
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RectangleShape)
                        .padding(18.dp)
                        .testTag("change_app_font_btn")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RectangleShape)
                                .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(id = PhosphorIcons.Type),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = "Change App Font",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = currentAppFontFamily,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Active typeface: ${settings.appFont}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // APP SCALING SLIDER CARD
            item(key = "app_scaling_slider") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceContainerLow)
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RectangleShape)
                        .padding(18.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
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
                                    painter = painterResource(id = PhosphorIcons.ZoomIn),
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "DISPLAY SCALING",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        letterSpacing = 1.1.sp
                                    ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "${(settings.appScale * 100).toInt()}%",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (settings.appScale != 1.0f) {
                                    TextButton(
                                        onClick = {
                                            HapticHelper.trigger(context, haptic)
                                            viewModel.setAppScale(1.0f)
                                        },
                                        modifier = Modifier.height(28.dp)
                                    ) {
                                        Text("Reset", style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }


                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RectangleShape)
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .padding(horizontal = 14.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                painter = painterResource(id = PhosphorIcons.ZoomOut),
                                contentDescription = "Smaller scaling",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                            Slider(
                                value = settings.appScale,
                                onValueChange = { newScale ->
                                    viewModel.setAppScale(newScale)
                                },
                                valueRange = 0.80f..1.30f,
                                steps = 9, // 0.85, 0.90, 0.95, 1.00, 1.05, 1.10, 1.15, 1.20, 1.25
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("app_scale_slider"),
                                colors = SliderDefaults.colors(
                                    thumbColor = MaterialTheme.colorScheme.primary,
                                    activeTrackColor = MaterialTheme.colorScheme.primary,
                                    inactiveTrackColor = MaterialTheme.colorScheme.outline
                                )
                            )
                            Icon(
                                painter = painterResource(id = PhosphorIcons.ZoomIn),
                                contentDescription = "Larger scaling",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }

            // APP UPDATES CARD
            item(key = "app_updates_card") {
                AppUpdatesCard()
            }

            item(key = "bottom_space") {
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

/** Check for updates: finds the newest released version on GitHub, downloads it and opens the installer. */
@Composable
private fun AppUpdatesCard() {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val state by AppUpdater.state.collectAsStateWithLifecycle()
    val installed = remember { AppUpdater.installed(context) }
    val ui = state.ui(installed)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RectangleShape)
            .padding(18.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    painter = painterResource(id = PhosphorIcons.Download),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "APP UPDATES",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.1.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = ui.summary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = {
                        HapticHelper.trigger(context, haptic, HapticType.ACTION)
                        ui.onClick(context)
                    },
                    enabled = ui.enabled,
                    shape = RectangleShape,
                    modifier = Modifier.testTag("check_for_updates_btn")
                ) {
                    Text(ui.button)
                }
            }
            val downloading = state as? UpdateState.Downloading
            if (downloading != null) {
                LinearProgressIndicator(
                    progress = { downloading.progress },
                    strokeCap = StrokeCap.Butt,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            UpdateNotes(state, installed)
        }
    }
}

@Composable
fun GoogleFontPickerContent(
    title: String,
    currentFont: String,
    fonts: List<GoogleFontItem>,
    onSelectFont: (GoogleFontItem) -> Unit
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    var previewFontName by remember { mutableStateOf(currentFont) }

    val categories = listOf("All", "Sans Serif", "Serif", "Monospace")

    val filteredFonts = remember(searchQuery, selectedCategory, fonts) {
        fonts.filter { fontItem ->
            val matchesCategory = when (selectedCategory) {
                "Sans Serif" -> !fontItem.isSerif && !fontItem.name.contains("Mono", ignoreCase = true)
                "Serif" -> fontItem.isSerif
                "Monospace" -> fontItem.name.contains("Mono", ignoreCase = true)
                else -> true
            }
            val matchesSearch = if (searchQuery.isBlank()) true else {
                fontItem.name.contains(searchQuery, ignoreCase = true) ||
                fontItem.displayName.contains(searchQuery, ignoreCase = true) ||
                fontItem.sampleText.contains(searchQuery, ignoreCase = true)
            }
            matchesCategory && matchesSearch
        }
    }

    val previewFamily = remember(previewFontName) {
        FontProvider.getFontFamily(previewFontName)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface
        )

        // Live Interactive Typeface Preview Box
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RectangleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                .border(1.dp, MaterialTheme.colorScheme.outline, RectangleShape)
                .padding(14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "LIVE PREVIEW",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold, letterSpacing = 1.sp),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = previewFontName,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "The quick brown fox jumps over the lazy dog.",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = previewFamily,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        // Font Catalog List with Live Previews
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 380.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(
                items = filteredFonts,
                key = { it.name }
            ) { fontItem ->
                val isSelected = fontItem.name.equals(currentFont, ignoreCase = true)
                val isPreviewing = fontItem.name.equals(previewFontName, ignoreCase = true)
                val fontFamily = remember(fontItem.name) {
                    FontProvider.getFontFamily(fontItem.name, fontItem.isSerif)
                }

                Row(
                    modifier = Modifier
                        .bouncyClick(pressedScale = 0.95f) {
                            HapticHelper.trigger(context, haptic)
                            previewFontName = fontItem.name
                            onSelectFont(fontItem)
                        }
                        .fillMaxWidth()
                        .clip(RectangleShape)
                        .background(
                            if (isSelected) Color.Transparent
                            else if (isPreviewing) MaterialTheme.colorScheme.surfaceVariant
                            else MaterialTheme.colorScheme.surface
                        )
                        .border(
                            1.5.dp,
                            if (isSelected) MaterialTheme.colorScheme.primary
                            else if (isPreviewing) MaterialTheme.colorScheme.secondary
                            else MaterialTheme.colorScheme.outline,
                            RectangleShape
                        )
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = fontItem.name,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = fontFamily,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            val badgeLabel = when {
                                fontItem.name.contains("Mono", ignoreCase = true) -> "MONO"
                                fontItem.isSerif -> "SERIF"
                                else -> "SANS"
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RectangleShape)
                                    .background(
                                        if (isSelected) MaterialTheme.colorScheme.surfaceContainerHigh
                                        else MaterialTheme.colorScheme.surfaceVariant
                                    )
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = badgeLabel,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isSelected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = fontItem.sampleText,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = fontFamily,
                                fontSize = 13.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }

                    RadioButton(
                        selected = isSelected,
                        onClick = {
                            HapticHelper.trigger(context, haptic)
                            previewFontName = fontItem.name
                            onSelectFont(fontItem)
                        },
                        colors = RadioButtonDefaults.colors(
                            selectedColor = MaterialTheme.colorScheme.primary
                        )
                    )
                }
            }
        }
    }
}
