package com.dinesh.arc.ui.news

import androidx.compose.ui.graphics.RectangleShape
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dinesh.arc.ui.theme.PhosphorIcons
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import com.dinesh.arc.ui.theme.LocalContentFontFamily
import com.dinesh.arc.ui.theme.LocalPulseColors
import com.dinesh.arc.ui.theme.LocalTextScale
import com.dinesh.arc.ui.theme.PulseColors

/**
 * Structural representation of a Markdown document section.
 */
data class MarkdownSection(
    val title: String,
    val level: Int,
    val blocks: List<MarkdownBlock>
)

/**
 * Individual block element inside a section.
 */
sealed interface MarkdownBlock {
    data class Paragraph(val text: String) : MarkdownBlock
    data class SubHeader(val text: String, val level: Int) : MarkdownBlock
    data class BulletItem(val text: String) : MarkdownBlock
    data class NumberedItem(val number: String, val text: String) : MarkdownBlock
    data class Blockquote(val text: String) : MarkdownBlock
    data class CodeBlock(val code: String, val language: String = "") : MarkdownBlock
    object Divider : MarkdownBlock

    /** A bold bullet that introduces a distinct news story inside a section. */
    data class StoryHeadline(val text: String) : MarkdownBlock

    /** Source / published-time detail belonging to the preceding story. */
    data class MetaItem(val label: String, val value: String) : MarkdownBlock
}

private val metaLineRegex = Regex(
    """^(source|publication\s*time|published|updated)\*{0,2}\s*:\s*(.+)$""",
    RegexOption.IGNORE_CASE
)

/**
 * AI feeds arrive as a flat list of bullets. Classify them so the reader can
 * distinguish a story headline, its body and its source metadata.
 */
private fun classifyBullet(content: String): MarkdownBlock {
    val metaCandidate = content.trim().trim('*', '_').trim()
    val meta = metaLineRegex.find(metaCandidate)
    if (meta != null) {
        val label = if (meta.groupValues[1].startsWith("source", ignoreCase = true)) {
            "SOURCE"
        } else {
            "PUBLISHED"
        }
        return MarkdownBlock.MetaItem(label, meta.groupValues[2].trim())
    }

    val boldWrapped = (content.startsWith("**") && content.endsWith("**") && content.length >= 4) ||
        (content.startsWith("__") && content.endsWith("__") && content.length >= 4)
    if (boldWrapped) {
        return MarkdownBlock.StoryHeadline(content.substring(2, content.length - 2).trim())
    }

    return MarkdownBlock.BulletItem(content)
}

/**
 * Parses raw markdown into structured sections and blocks.
 */
/** Removes markdown emphasis and a trailing colon from a heading, so **India** reads as India. */
private fun stripHeadingMarks(raw: String): String =
    raw.trim()
        .replace("**", "")
        .replace("__", "")
        .trim('*', '_', ' ')
        .removeSuffix(":")
        .trim()

fun parseMarkdownDocument(text: String): List<MarkdownSection> {
    if (text.isBlank()) return emptyList()

    val lines = text.split("\n")
    val sections = mutableListOf<MarkdownSection>()

    var currentTitle = ""
    var currentLevel = 0
    var currentBlocks = mutableListOf<MarkdownBlock>()

    var inCodeBlock = false
    val codeLines = mutableListOf<String>()
    var codeLang = ""

    fun flushSection() {
        if (currentTitle.isNotBlank() || currentBlocks.isNotEmpty()) {
            sections.add(
                MarkdownSection(
                    title = currentTitle.trim(),
                    level = currentLevel,
                    blocks = currentBlocks.toList()
                )
            )
            currentTitle = ""
            currentLevel = 0
            currentBlocks = mutableListOf()
        }
    }

    var i = 0
    while (i < lines.size) {
        val line = lines[i]
        val trimmed = line.trim()

        // Code block fence (```)
        if (trimmed.startsWith("```")) {
            if (inCodeBlock) {
                currentBlocks.add(
                    MarkdownBlock.CodeBlock(
                        code = codeLines.joinToString("\n"),
                        language = codeLang
                    )
                )
                codeLines.clear()
                codeLang = ""
                inCodeBlock = false
            } else {
                inCodeBlock = true
                codeLang = trimmed.removePrefix("```").trim()
            }
            i++
            continue
        }

        if (inCodeBlock) {
            codeLines.add(line)
            i++
            continue
        }

        // Header check (# Heading, ## Heading, ### Heading, #### Heading)
        val headerMatch = Regex("""^(#{1,6})\s+(.+)$""").find(trimmed)
        if (headerMatch != null) {
            val level = headerMatch.groupValues[1].length
            val headerText = stripHeadingMarks(headerMatch.groupValues[2])

            // Level 1-3 start a top-level section card
            if (level <= 3) {
                flushSection()
                currentTitle = headerText
                currentLevel = level
            } else {
                currentBlocks.add(MarkdownBlock.SubHeader(headerText, level))
            }
            i++
            continue
        }

        // A line that is only bold text, like **India**, is a section heading.
        val boldLine = Regex("""^(\*\*|__)(.+?)(\*\*|__):?$""").find(trimmed)
        if (boldLine != null && !boldLine.groupValues[2].contains("**")) {
            flushSection()
            currentTitle = stripHeadingMarks(boldLine.groupValues[2])
            currentLevel = 3
            i++
            continue
        }

        // Divider (---, ***, ___)
        if (Regex("""^(-{3,}|\*{3,}|_{3,})$""").matches(trimmed)) {
            currentBlocks.add(MarkdownBlock.Divider)
            i++
            continue
        }

        // Blockquote (> Quote)
        if (trimmed.startsWith(">")) {
            val quoteText = trimmed.removePrefix(">").trim()
            currentBlocks.add(MarkdownBlock.Blockquote(quoteText))
            i++
            continue
        }

        // Bullet list item (- Item, * Item, + Item, • Item)
        val bulletMatch = Regex("""^([-*+•])\s+(.+)$""").find(trimmed)
        if (bulletMatch != null) {
            currentBlocks.add(classifyBullet(bulletMatch.groupValues[2].trim()))
            i++
            continue
        }

        // Numbered list item (1. Item)
        val numberedMatch = Regex("""^(\d+)\.\s+(.+)$""").find(trimmed)
        if (numberedMatch != null) {
            currentBlocks.add(
                MarkdownBlock.NumberedItem(
                    number = numberedMatch.groupValues[1],
                    text = numberedMatch.groupValues[2].trim()
                )
            )
            i++
            continue
        }

        // Blank line
        if (trimmed.isBlank()) {
            i++
            continue
        }

        // Multi-line paragraph: collect lines until blank line or next block
        val paraLines = mutableListOf(trimmed)
        i++
        while (i < lines.size) {
            val nextLine = lines[i].trim()
            if (nextLine.isBlank()) break
            if (nextLine.startsWith("#") ||
                nextLine.startsWith("- ") ||
                nextLine.startsWith("* ") ||
                nextLine.startsWith("+ ") ||
                nextLine.startsWith("• ") ||
                Regex("""^\d+\.\s+""").containsMatchIn(nextLine) ||
                nextLine.startsWith(">") ||
                nextLine.startsWith("```") ||
                Regex("""^(-{3,}|\*{3,}|_{3,})$""").matches(nextLine)
            ) {
                break
            }
            paraLines.add(nextLine)
            i++
        }
        currentBlocks.add(MarkdownBlock.Paragraph(paraLines.joinToString(" ")))
    }

    if (inCodeBlock && codeLines.isNotEmpty()) {
        currentBlocks.add(
            MarkdownBlock.CodeBlock(
                code = codeLines.joinToString("\n"),
                language = codeLang
            )
        )
    }

    flushSection()
    return sections
}

/**
 * Builds an AnnotatedString from markdown text, supporting:
 * - [Link Text](https://...) -> renders "Link Text" in accent color with underline & clickable URL
 * - [1], [2], [^1] -> numeric citations mapped to sources list
 * - `code` -> monospace text
 * - ***bold italic***, **bold**, *italic*
 * - ~~strikethrough~~
 * - Bare URLs (https://...)
 */
fun buildMarkdownAnnotatedString(
    markdown: String,
    sources: List<String>,
    colors: PulseColors,
    onUrlClick: ((String) -> Unit)? = null
): AnnotatedString {
    return buildAnnotatedString {
        val pattern = Regex(
            """(\[(?<linkText>[^\]]+)\]\((?<linkUrl>[^)]+)\))|""" +
            """(\[(?<citeNum>\^?\d+)\])|""" +
            """(`(?<codeText>[^`]+)`)|""" +
            """(\*\*\*(?<bi1Text>[^*]+)\*\*\*|___(?<bi2Text>[^_]+)___)|""" +
            """(\*\*(?<b1Text>[^*]+)\*\*|__(?<b2Text>[^_]+)__)|""" +
            """(\*(?<i1Text>[^*]+)\*|_(?<i2Text>[^_]+)_)|""" +
            """(~~(?<strikeText>[^~]+)~~)|""" +
            """(?<bareUrl>https?://[^\s]+)"""
        )

        var lastIndex = 0
        for (match in pattern.findAll(markdown)) {
            val range = match.range
            if (range.first > lastIndex) {
                append(markdown.substring(lastIndex, range.first))
            }

            val linkText = match.groups["linkText"]?.value
            val linkUrl = match.groups["linkUrl"]?.value
            val citeNum = match.groups["citeNum"]?.value
            val codeText = match.groups["codeText"]?.value
            val biText = match.groups["bi1Text"]?.value ?: match.groups["bi2Text"]?.value
            val bText = match.groups["b1Text"]?.value ?: match.groups["b2Text"]?.value
            val iText = match.groups["i1Text"]?.value ?: match.groups["i2Text"]?.value
            val strikeText = match.groups["strikeText"]?.value
            val bareUrl = match.groups["bareUrl"]?.value

            when {
                linkText != null && linkUrl != null -> {
                    val cleanText = linkText.trim()
                    val isBold = cleanText.startsWith("**") && cleanText.endsWith("**") && cleanText.length >= 4
                    val displayText = if (isBold) cleanText.removeSurrounding("**") else cleanText
                    val finalUrl = linkUrl.trim()

                    val linkAnnotation = LinkAnnotation.Url(
                        url = finalUrl,
                        styles = TextLinkStyles(
                            style = SpanStyle(
                                color = colors.accent,
                                textDecoration = TextDecoration.Underline,
                                fontWeight = if (isBold) FontWeight.SemiBold else FontWeight.Medium
                            )
                        ),
                        linkInteractionListener = if (onUrlClick != null) {
                            { annotation ->
                                if (annotation is LinkAnnotation.Url) {
                                    onUrlClick(annotation.url)
                                }
                            }
                        } else null
                    )

                    withLink(linkAnnotation) {
                        append(displayText)
                    }
                }

                citeNum != null -> {
                    val num = citeNum.trimStart('^').toIntOrNull()
                    val sourceUrl = if (num != null && num > 0 && num <= sources.size) {
                        sources[num - 1]
                    } else ""

                    if (sourceUrl.isNotBlank()) {
                        val linkAnnotation = LinkAnnotation.Url(
                            url = sourceUrl,
                            styles = TextLinkStyles(
                                style = SpanStyle(
                                    color = colors.accent,
                                    fontWeight = FontWeight.SemiBold,
                                    textDecoration = TextDecoration.Underline
                                )
                            ),
                            linkInteractionListener = if (onUrlClick != null) {
                                { annotation ->
                                    if (annotation is LinkAnnotation.Url) {
                                        onUrlClick(annotation.url)
                                    }
                                }
                            } else null
                        )
                        withLink(linkAnnotation) {
                            append("[$citeNum]")
                        }
                    } else {
                        withStyle(
                            SpanStyle(
                                color = colors.textMuted,
                                fontWeight = FontWeight.SemiBold
                            )
                        ) {
                            append("[$citeNum]")
                        }
                    }
                }

                codeText != null -> {
                    withStyle(
                        SpanStyle(
                            fontFamily = FontFamily.Monospace,
                            background = colors.surfaceVariant,
                            color = colors.textPrimary
                        )
                    ) {
                        append(" $codeText ")
                    }
                }

                biText != null -> {
                    withStyle(
                        SpanStyle(
                            fontWeight = FontWeight.SemiBold,
                            fontStyle = FontStyle.Italic
                        )
                    ) {
                        append(biText)
                    }
                }

                bText != null -> {
                    withStyle(
                        SpanStyle(
                            fontWeight = FontWeight.SemiBold
                        )
                    ) {
                        append(bText)
                    }
                }

                iText != null -> {
                    withStyle(
                        SpanStyle(
                            fontStyle = FontStyle.Italic
                        )
                    ) {
                        append(iText)
                    }
                }

                strikeText != null -> {
                    withStyle(
                        SpanStyle(
                            textDecoration = TextDecoration.LineThrough
                        )
                    ) {
                        append(strikeText)
                    }
                }

                bareUrl != null -> {
                    val cleanBareUrl = bareUrl.trimEnd('.', ',', ';', ':', ')')
                    val trailingPunct = bareUrl.substring(cleanBareUrl.length)

                    val linkAnnotation = LinkAnnotation.Url(
                        url = cleanBareUrl,
                        styles = TextLinkStyles(
                            style = SpanStyle(
                                color = colors.accent,
                                textDecoration = TextDecoration.Underline,
                                fontWeight = FontWeight.Medium
                            )
                        ),
                        linkInteractionListener = if (onUrlClick != null) {
                            { annotation ->
                                if (annotation is LinkAnnotation.Url) {
                                    onUrlClick(annotation.url)
                                }
                            }
                        } else null
                    )

                    withLink(linkAnnotation) {
                        append(cleanBareUrl)
                    }
                    if (trailingPunct.isNotEmpty()) {
                        append(trailingPunct)
                    }
                }
            }
            lastIndex = range.last + 1
        }

        if (lastIndex < markdown.length) {
            append(markdown.substring(lastIndex))
        }
    }
}

/**
 * Clickable Markdown text that renders formatted spans and triggers [onUrlClick] when links are tapped.
 */
@Composable
fun MarkdownText(
    text: String,
    sources: List<String> = emptyList(),
    style: TextStyle = TextStyle.Default,
    modifier: Modifier = Modifier,
    onUrlClick: (String) -> Unit = {}
) {
    val colors = LocalPulseColors.current
    val annotatedString = remember(text, sources, colors) {
        buildMarkdownAnnotatedString(
            markdown = text,
            sources = sources,
            colors = colors,
            onUrlClick = onUrlClick
        )
    }

    Text(
        text = annotatedString,
        style = style,
        modifier = modifier
    )
}

/**
 * Renders an elevated card containing a markdown section (title + blocks).
 */
@Composable
fun MarkdownSectionCard(
    section: MarkdownSection,
    sources: List<String>,
    onUrlClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalPulseColors.current
    val contentFont = LocalContentFontFamily.current
    val textScale = LocalTextScale.current

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = colors.surface)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            // Section Title — accent marker gives the card an editorial anchor
            if (section.title.isNotBlank()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(bottom = 14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(RoundedCornerShape(50))
                            .background(colors.textMuted)
                    )
                    Spacer(modifier = Modifier.width(9.dp))
                    Text(
                        text = section.title,
                        fontSize = (18 * textScale).sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.textPrimary,
                        fontFamily = contentFont,
                        lineHeight = (25 * textScale).sp
                    )
                }
            }

            // Section Blocks
            var storyActive = false
            section.blocks.forEachIndexed { blockIndex, block ->
                when (block) {
                    is MarkdownBlock.Paragraph -> {
                        storyActive = false
                        MarkdownText(
                            text = block.text,
                            sources = sources,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontSize = (15 * textScale).sp,
                                lineHeight = (23 * textScale).sp,
                                fontFamily = contentFont,
                                color = colors.textPrimary.copy(alpha = 0.92f)
                            ),
                            modifier = Modifier.padding(
                                bottom = if (blockIndex == section.blocks.lastIndex) 0.dp else 12.dp
                            ),
                            onUrlClick = onUrlClick
                        )
                    }

                    is MarkdownBlock.SubHeader -> {
                        storyActive = false
                        Text(
                            text = block.text,
                            fontSize = (15 * textScale).sp,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.textPrimary,
                            fontFamily = contentFont,
                            lineHeight = (22 * textScale).sp,
                            modifier = Modifier.padding(top = 6.dp, bottom = 8.dp)
                        )
                    }

                    // A bold bullet starts a new story: accent rule + clear headline.
                    is MarkdownBlock.StoryHeadline -> {
                        storyActive = true
                        Column(
                            modifier = Modifier.padding(
                                top = if (blockIndex == 0) 2.dp else 18.dp
                            )
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(24.dp)
                                    .height(2.dp)
                                    .background(colors.divider)
                            )
                            Spacer(modifier = Modifier.height(9.dp))
                            Text(
                                text = block.text,
                                fontSize = (16 * textScale).sp,
                                lineHeight = (22 * textScale).sp,
                                fontWeight = FontWeight.SemiBold,
                                fontFamily = contentFont,
                                color = colors.textPrimary,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                        }
                    }

                    is MarkdownBlock.MetaItem -> {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Text(
                                text = block.label,
                                fontSize = (10 * textScale).sp,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.textMuted,
                                letterSpacing = (0.8 * textScale).sp,
                                modifier = Modifier.width((62 * textScale).dp)
                            )
                            MarkdownText(
                                text = block.value,
                                sources = sources,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontSize = (12.5f * textScale).sp,
                                    lineHeight = (18 * textScale).sp,
                                    fontStyle = FontStyle.Italic,
                                    fontFamily = contentFont,
                                    color = colors.textMuted
                                ),
                                onUrlClick = onUrlClick
                            )
                        }
                    }

                    is MarkdownBlock.BulletItem -> {
                        // Inside a story these are body copy, not list items — drop the dot.
                        if (storyActive) {
                            MarkdownText(
                                text = block.text,
                                sources = sources,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontSize = (14.5f * textScale).sp,
                                    lineHeight = (21 * textScale).sp,
                                    fontFamily = contentFont,
                                    color = colors.textPrimary.copy(alpha = 0.86f)
                                ),
                                modifier = Modifier.padding(bottom = 10.dp),
                                onUrlClick = onUrlClick
                            )
                        } else {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Text(
                                    text = "•",
                                    color = colors.textMuted,
                                    fontSize = (16 * textScale).sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(end = 10.dp, top = 1.dp)
                                )
                                MarkdownText(
                                    text = block.text,
                                    sources = sources,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontSize = (15 * textScale).sp,
                                        lineHeight = (23 * textScale).sp,
                                        fontFamily = contentFont,
                                        color = colors.textPrimary.copy(alpha = 0.92f)
                                    ),
                                    onUrlClick = onUrlClick
                                )
                            }
                        }
                    }

                    is MarkdownBlock.NumberedItem -> {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Text(
                                text = "${block.number}.",
                                color = colors.textMuted,
                                fontSize = (14 * textScale).sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(end = 8.dp, top = 1.dp)
                            )
                            MarkdownText(
                                text = block.text,
                                sources = sources,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontSize = (15 * textScale).sp,
                                    lineHeight = (23 * textScale).sp,
                                    fontFamily = contentFont,
                                    color = colors.textPrimary.copy(alpha = 0.92f)
                                ),
                                onUrlClick = onUrlClick
                            )
                        }
                    }

                    is MarkdownBlock.Blockquote -> {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp)
                                .background(
                                    colors.surfaceVariant.copy(alpha = 0.5f),
                                    RectangleShape
                                )
                                .drawBehind {
                                    drawLine(
                                        color = colors.divider,
                                        start = Offset(0f, 0f),
                                        end = Offset(0f, size.height),
                                        strokeWidth = 3.dp.toPx()
                                    )
                                }
                                .padding(start = 12.dp, top = 8.dp, bottom = 8.dp, end = 10.dp)
                        ) {
                            MarkdownText(
                                text = block.text,
                                sources = sources,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontSize = (14 * textScale).sp,
                                    fontStyle = FontStyle.Italic,
                                    lineHeight = (21 * textScale).sp,
                                    fontFamily = contentFont,
                                    color = colors.textMuted
                                ),
                                onUrlClick = onUrlClick
                            )
                        }
                    }

                    is MarkdownBlock.CodeBlock -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp)
                                .background(colors.surfaceVariant, RectangleShape)
                                .border(1.dp, colors.border, RectangleShape)
                                .horizontalScroll(rememberScrollState())
                                .padding(12.dp)
                        ) {
                            Text(
                                text = block.code,
                                fontFamily = FontFamily.Monospace,
                                fontSize = (13 * textScale).sp,
                                color = colors.textPrimary
                            )
                        }
                    }

                    is MarkdownBlock.Divider -> {
                        storyActive = false
                        HorizontalDivider(
                            color = colors.divider,
                            thickness = 1.dp,
                            modifier = Modifier.padding(vertical = 12.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Clean card showing dedicated source pills at the bottom of the article.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SourcesCard(
    sources: List<String>,
    onUrlClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    if (sources.isEmpty()) return

    val colors = LocalPulseColors.current
    val textScale = LocalTextScale.current

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = colors.surface)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 12.dp)
            ) {
                Icon(
                    imageVector = ImageVector.vectorResource(PhosphorIcons.ExternalLink),
                    contentDescription = null,
                    tint = colors.textMuted,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Sources & References",
                    fontSize = (14 * textScale).sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.textMuted
                )
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                sources.distinct().forEach { url ->
                    val domainName = extractDomainTitle(url)
                    Surface(
                        onClick = { onUrlClick(url) },
                        shape = MaterialTheme.shapes.extraSmall,
                        color = colors.surfaceVariant
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = domainName,
                                fontSize = (12 * textScale).sp,
                                fontWeight = FontWeight.Medium,
                                color = colors.textPrimary
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "↗",
                                fontSize = (11 * textScale).sp,
                                color = colors.textMuted
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Extracts a readable publisher / domain title from a URL.
 */
fun extractDomainTitle(url: String): String {
    return try {
        val host = Uri.parse(url).host?.removePrefix("www.") ?: url
        val parts = host.split(".")
        if (parts.size >= 2) {
            when (val name = parts[0].lowercase()) {
                "bbc" -> "BBC News"
                "nytimes" -> "The New York Times"
                "cnn" -> "CNN"
                "apnews" -> "AP News"
                "reuters" -> "Reuters"
                "theverge" -> "The Verge"
                "techcrunch" -> "TechCrunch"
                "bloomberg" -> "Bloomberg"
                "wsj" -> "Wall Street Journal"
                "arstechnica" -> "Ars Technica"
                "wired" -> "Wired"
                else -> name.replaceFirstChar { it.uppercase() }
            }
        } else {
            host
        }
    } catch (e: Exception) {
        "Source"
    }
}
