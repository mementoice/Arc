package com.dinesh.arc.data.service

import com.dinesh.arc.data.model.Article
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import org.jsoup.nodes.Element
import java.net.URI
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import java.util.concurrent.TimeUnit

class ArticleExtractorService {
    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    suspend fun extractArticleFromUrl(url: String): Result<Article> = withContext(Dispatchers.IO) {
        try {
            val cleanUrl = cleanUrlString(url)
            val request = Request.Builder()
                .url(cleanUrl)
                .header("User-Agent", "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/128.0.0.0 Mobile Safari/537.36")
                .header("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8")
                .build()

            val response = client.newCall(request).execute()
            if (!response.isSuccessful) {
                return@withContext Result.failure(Exception("HTTP error ${response.code}: ${response.message}"))
            }

            val html = response.body?.string() ?: return@withContext Result.failure(Exception("Empty response body"))
            val doc = Jsoup.parse(html, cleanUrl)

            // Extract JSON-LD metadata if present
            val jsonLdData = extractJsonLdMetadata(doc)

            // 1. Extract Title
            val title = extractTitle(doc, jsonLdData)

            // 2. Extract Author & Author Avatar
            val author = extractAuthor(doc, jsonLdData, cleanUrl)
            val authorAvatarUrl = extractAuthorAvatar(doc, cleanUrl)

            // 3. Extract Published Date (NO dummy date, empty if not found)
            val publishedDate = extractPublishedDate(doc, jsonLdData)

            // 4. Extract Source
            val source = extractSource(doc, jsonLdData, cleanUrl)

            // 5. Extract Lead Image (NO dummy image, empty if not found)
            val leadImageUrl = extractLeadImage(doc, jsonLdData, cleanUrl)

            // 6. Clean DOM and Extract Semantic Content Blocks
            // Remove noise elements before parsing body
            doc.select(
                "script, style, noscript, nav, header, footer, iframe, aside, form, " +
                ".advertisement, .ads, .sidebar, .comments, .social-share, .cookie-banner, " +
                ".newsletter-signup, .related-posts, .share-buttons, [role=dialog], " +
                "[data-testid='Tweet-User-Avatar'], [data-testid='UserAvatar-Container'], " +
                "[data-testid='like'], [data-testid='retweet'], [data-testid='reply'], " +
                "[data-testid='bookmark'], [data-testid='app-text-transition-container'], " +
                ".css-175oi2r[role='group'], [aria-label*='reactions' i]"
            ).remove()

            val textBlocks = extractContentBlocks(doc, cleanUrl)

            val finalContent = if (textBlocks.isNotEmpty()) {
                textBlocks.joinToString("\n\n")
            } else {
                val metaDesc = doc.select("meta[property=og:description], meta[name=description]").attr("content").trim()
                if (metaDesc.isNotBlank()) metaDesc else "No textual content could be parsed from this page. You can read the original source directly."
            }

            // Word count & read time
            val wordCount = finalContent.split(Regex("\\s+")).filter { it.isNotBlank() }.size
            val readTimeMinutes = maxOf(1, (wordCount / 200))

            // Category & Tags
            val category = guessCategory(title, finalContent)
            val tags = mutableListOf(category.uppercase())
            if (source.isNotBlank() && source != "Web") tags.add(source.uppercase())

            val article = Article(
                id = UUID.randomUUID().toString(),
                url = cleanUrl,
                title = title,
                author = author,
                authorAvatarUrl = authorAvatarUrl,
                publishedDate = publishedDate,
                source = source,
                leadImageUrl = leadImageUrl,
                imageCaption = if (leadImageUrl.isNotBlank() && source.isNotBlank()) "Source: $source" else "",
                content = finalContent,
                readTimeMinutes = readTimeMinutes,
                category = category,
                tags = tags,
                isFavourite = false,
                lastReadAt = System.currentTimeMillis(),
                isDownloadedOffline = true
            )

            Result.success(article)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun extractTitle(doc: Document, jsonLd: Map<String, String>): String {
        return jsonLd["headline"]?.ifBlank { null }
            ?: doc.select("meta[property=og:title]").attr("content").ifBlank { null }
            ?: doc.select("meta[name=twitter:title]").attr("content").ifBlank { null }
            ?: doc.select("h1").firstOrNull()?.text()?.ifBlank { null }
            ?: doc.title().ifBlank { null }
            ?: "Untitled Article"
    }

    private fun extractAuthor(doc: Document, jsonLd: Map<String, String>, cleanUrl: String): String {
        val jsonAuthor = jsonLd["author"]
        if (!jsonAuthor.isNullOrBlank()) return jsonAuthor.take(60)

        val metaAuthor = doc.select("meta[name=author]").attr("content").ifBlank {
            doc.select("meta[property=article:author]").attr("content").ifBlank {
                doc.select("meta[name=twitter:creator]").attr("content").ifBlank {
                    doc.select("meta[name=dc.creator]").attr("content").ifBlank {
                        doc.select("meta[name=sailthru.author]").attr("content").ifBlank { null }
                    }
                }
            }
        }
        if (!metaAuthor.isNullOrBlank()) return metaAuthor.trim().take(60)

        val domAuthor = doc.select("[rel=author], [itemprop=author], [class*='author-name'], [class*='byline'], [class*='author__name']")
            .firstOrNull()?.text()?.trim()
        if (!domAuthor.isNullOrBlank() && domAuthor.length < 60) return domAuthor

        return extractHost(cleanUrl)
    }

    private fun extractAuthorAvatar(doc: Document, cleanUrl: String): String? {
        val avatarEl = doc.select(
            "img[data-testid='Tweet-User-Avatar'], img[src*='profile_images'], img[src*='twimg.com/profile_images'], " +
            "img.author-avatar, img.avatar, [class*='author'] img, [rel=author] img, [itemprop=author] img"
        ).firstOrNull()
        val src = avatarEl?.absUrl("src")?.ifBlank { null }
        return if (src != null && !src.endsWith(".svg") && !src.contains("pixel") && !src.contains("1x1")) {
            src
        } else null
    }

    private fun extractPublishedDate(doc: Document, jsonLd: Map<String, String>): String {
        val rawDate = jsonLd["datePublished"]?.ifBlank { null }
            ?: jsonLd["dateCreated"]?.ifBlank { null }
            ?: doc.select("meta[property=article:published_time]").attr("content").ifBlank { null }
            ?: doc.select("meta[name=article:published_time]").attr("content").ifBlank { null }
            ?: doc.select("meta[name=pubdate]").attr("content").ifBlank { null }
            ?: doc.select("meta[name=publishdate]").attr("content").ifBlank { null }
            ?: doc.select("meta[name=date]").attr("content").ifBlank { null }
            ?: doc.select("meta[name=DC.date.issued]").attr("content").ifBlank { null }
            ?: doc.select("meta[property=og:published_time]").attr("content").ifBlank { null }
            ?: doc.select("meta[name=sailthru.date]").attr("content").ifBlank { null }
            ?: doc.select("meta[name=parsely-pub-date]").attr("content").ifBlank { null }
            ?: doc.select("time[datetime]").firstOrNull()?.attr("datetime")?.ifBlank { null }
            ?: doc.select("[itemprop=datePublished]").firstOrNull()?.attr("content")?.ifBlank { null }
            ?: doc.select("time").firstOrNull()?.text()?.ifBlank { null }
            ?: doc.select("[class*='published'], [class*='post-date'], [class*='entry-date']").firstOrNull()?.text()?.ifBlank { null }

        return if (!rawDate.isNullOrBlank()) {
            formatDateString(rawDate.trim())
        } else {
            "" // Real empty string, never a dummy fallback!
        }
    }

    private fun extractSource(doc: Document, jsonLd: Map<String, String>, cleanUrl: String): String {
        return jsonLd["publisher"]?.ifBlank { null }
            ?: doc.select("meta[property=og:site_name]").attr("content").ifBlank { null }
            ?: doc.select("meta[name=application-name]").attr("content").ifBlank { null }
            ?: extractHost(cleanUrl)
    }

    private fun extractLeadImage(doc: Document, jsonLd: Map<String, String>, cleanUrl: String): String {
        val jsonImg = jsonLd["image"]
        if (!jsonImg.isNullOrBlank() && isValidImageUrl(jsonImg)) return jsonImg

        val metaImg = doc.select("meta[property=og:image:secure_url]").attr("content").ifBlank {
            doc.select("meta[property=og:image]").attr("content").ifBlank {
                doc.select("meta[name=twitter:image:src]").attr("content").ifBlank {
                    doc.select("meta[name=twitter:image]").attr("content").ifBlank {
                        doc.select("link[rel=image_src]").attr("href").ifBlank { null }
                    }
                }
            }
        }
        if (!metaImg.isNullOrBlank() && isValidImageUrl(metaImg)) {
            return if (metaImg.startsWith("http")) metaImg else resolveRelativeUrl(cleanUrl, metaImg)
        }

        // Search for hero image in article
        val heroImg = doc.select("article figure img, article img, main figure img, main img, .post-content img, .entry-content img")
            .firstOrNull { el ->
                val src = el.absUrl("src").ifBlank { el.absUrl("data-src") }
                isValidImageUrl(src)
            }
        val heroSrc = heroImg?.absUrl("src")?.ifBlank { heroImg.absUrl("data-src") }
        if (!heroSrc.isNullOrBlank() && isValidImageUrl(heroSrc)) {
            return heroSrc
        }

        return "" // Real empty string, never a dummy fallback!
    }

    private fun extractContentBlocks(doc: Document, cleanUrl: String): List<String> {
        val isTwitter = cleanUrl.contains("twitter.com") || cleanUrl.contains("x.com") || cleanUrl.contains("t.co")
        val textBlocks = mutableListOf<String>()
        val seenTexts = mutableSetOf<String>()

        if (isTwitter) {
            // Twitter / X tweet text extraction
            val tweetElements = doc.select("[data-testid='tweetText']")
            if (tweetElements.isNotEmpty()) {
                for (tweetEl in tweetElements) {
                    val tweetText = extractTextPreservingLinks(tweetEl)
                    if (tweetText.isNotBlank() && seenTexts.add(tweetText)) {
                        textBlocks.add(tweetText)
                    }
                }
                // Also get attached media / images in tweet (excluding avatars and profile pictures)
                val tweetImgs = doc.select("[data-testid='tweetPhoto'] img, article img")
                for (img in tweetImgs) {
                    if (isArticleContentImage(img)) {
                        val src = img.absUrl("src").ifBlank { img.absUrl("data-src") }
                        val alt = img.attr("alt").trim()
                        if (src.isNotBlank() && seenTexts.add(src)) {
                            textBlocks.add("IMAGE:$src|$alt")
                        }
                    }
                }
                if (textBlocks.isNotEmpty()) return textBlocks
            }
        }

        val mainContentEl = doc.select(
            "article, [itemprop=articleBody], main, [role=main], .post-content, .article-content, " +
            ".entry-content, .story-body, .article__body, #article-body, .c-entry-content"
        ).firstOrNull() ?: doc.body()

        mainContentEl.select("p, h1, h2, h3, h4, h5, h6, blockquote, pre, ul, ol, figure, img").forEach { element ->
            when (element.tagName()) {
                "h1", "h2" -> {
                    val headerText = extractTextPreservingLinks(element)
                    if (headerText.length in 3..250 && seenTexts.add(headerText)) {
                        textBlocks.add("HEADER: $headerText")
                    }
                }
                "h3", "h4", "h5", "h6" -> {
                    val subHeaderText = extractTextPreservingLinks(element)
                    if (subHeaderText.length in 3..250 && seenTexts.add(subHeaderText)) {
                        textBlocks.add("HEADER3: $subHeaderText")
                    }
                }
                "blockquote" -> {
                    val quoteText = extractTextPreservingLinks(element)
                    if (quoteText.length > 8 && seenTexts.add(quoteText)) {
                        textBlocks.add("QUOTE: \"$quoteText\"")
                    }
                }
                "pre" -> {
                    val codeText = element.text().trim()
                    if (codeText.length > 5 && seenTexts.add(codeText)) {
                        textBlocks.add("CODE: $codeText")
                    }
                }
                "ul", "ol" -> {
                    // Check direct children li
                    val items = element.select("> li")
                    val isSocialOrFeed = element.attr("role") == "list" || element.className().contains("tweet") || isTwitter
                    for (item in items) {
                        val itemText = extractTextPreservingLinks(item)
                        if (itemText.length > 3) {
                            // If li contains multiple paragraphs or is an entire huge block (>120 chars) or social feed, treat as paragraphs
                            val childParas = item.select("p")
                            if (childParas.size > 1 || itemText.length > 120 || isSocialOrFeed) {
                                if (childParas.isNotEmpty()) {
                                    for (p in childParas) {
                                        val pText = extractTextPreservingLinks(p)
                                        if (pText.length > 10 && seenTexts.add(pText)) {
                                            textBlocks.add(pText)
                                        }
                                    }
                                } else {
                                    if (seenTexts.add(itemText)) {
                                        textBlocks.add(itemText)
                                    }
                                }
                            } else {
                                if (seenTexts.add(itemText)) {
                                    textBlocks.add("LISTITEM: $itemText")
                                }
                            }
                        }
                    }
                }
                "figure" -> {
                    val img = element.select("img").firstOrNull()
                    if (img != null && isArticleContentImage(img)) {
                        val imgSrc = img.absUrl("src").ifBlank { img.absUrl("data-src") }
                        val caption = element.select("figcaption").text().trim().ifBlank { img.attr("alt").trim() }
                        if (isValidImageUrl(imgSrc) && seenTexts.add(imgSrc)) {
                            textBlocks.add("IMAGE:$imgSrc|$caption")
                        }
                    }
                }
                "img" -> {
                    // Only standalone images outside figure
                    if (element.parents().none { it.tagName() == "figure" } && isArticleContentImage(element)) {
                        val imgSrc = element.absUrl("src").ifBlank { element.absUrl("data-src") }
                        val alt = element.attr("alt").trim()
                        if (isValidImageUrl(imgSrc) && seenTexts.add(imgSrc)) {
                            textBlocks.add("IMAGE:$imgSrc|$alt")
                        }
                    }
                }
                "p" -> {
                    // Avoid double adding if inside blockquote or figure
                    if (element.parents().none { it.tagName() in listOf("blockquote", "figure") }) {
                        val pText = extractTextPreservingLinks(element)
                        if (pText.length > 10 && seenTexts.add(pText)) {
                            textBlocks.add(pText)
                        }
                    }
                }
            }
        }

        return textBlocks
    }

    private fun extractTextPreservingLinks(element: Element): String {
        val clone = element.clone()
        clone.select("a[href]").forEach { a ->
            val href = a.absUrl("href").ifBlank { a.attr("href") }
            val linkText = a.text().trim()
            if (href.startsWith("http") && linkText.isNotBlank()) {
                a.text("[$linkText]($href)")
            }
        }
        return clone.text().trim()
    }

    private fun isArticleContentImage(img: Element): Boolean {
        val src = img.absUrl("src").ifBlank { img.absUrl("data-src") }
        if (!isValidImageUrl(src)) return false

        val srcLower = src.lowercase()
        // Filter out profile images, avatars, twimg avatars, emojis, icons, banners
        if (srcLower.contains("profile_images") ||
            srcLower.contains("default_profile") ||
            srcLower.contains("twimg.com/profile_images") ||
            srcLower.contains("avatar") ||
            srcLower.contains("user_avatar") ||
            srcLower.contains("user-avatar") ||
            srcLower.contains("emoji") ||
            srcLower.contains("favicon") ||
            srcLower.contains("icon") ||
            srcLower.contains("1x1") ||
            srcLower.contains("pixel") ||
            srcLower.endsWith(".svg")
        ) {
            return false
        }

        // Filter out avatars, icons, badges, and user cards from DOM ancestors
        val ancestors = img.parents()
        if (ancestors.any { parent ->
            val cls = parent.className().lowercase()
            val id = parent.id().lowercase()
            val testId = parent.attr("data-testid").lowercase()
            val role = parent.attr("role").lowercase()
            cls.contains("avatar") || cls.contains("author") || cls.contains("profile") ||
            cls.contains("user-pic") || cls.contains("byline") || cls.contains("badge") ||
            cls.contains("reaction") || cls.contains("social") || cls.contains("share") ||
            cls.contains("button") || cls.contains("nav") || cls.contains("header") ||
            id.contains("avatar") || id.contains("profile") || id.contains("author") ||
            testId.contains("avatar") || testId.contains("user") || role == "button"
        }) {
            return false
        }

        // Small icons
        val widthAttr = img.attr("width").toIntOrNull()
        val heightAttr = img.attr("height").toIntOrNull()
        if ((widthAttr != null && widthAttr <= 120) || (heightAttr != null && heightAttr <= 120)) {
            return false
        }

        return true
    }

    private fun extractJsonLdMetadata(doc: Document): Map<String, String> {
        val result = mutableMapOf<String, String>()
        val scriptTags = doc.select("script[type=application/ld+json]")
        for (tag in scriptTags) {
            try {
                val jsonStr = tag.data().trim()
                if (jsonStr.startsWith("{")) {
                    parseJsonObject(JSONObject(jsonStr), result)
                } else if (jsonStr.startsWith("[")) {
                    val array = JSONArray(jsonStr)
                    for (i in 0 until array.length()) {
                        val obj = array.optJSONObject(i)
                        if (obj != null) parseJsonObject(obj, result)
                    }
                }
            } catch (_: Exception) {}
        }
        return result
    }

    private fun parseJsonObject(obj: JSONObject, map: MutableMap<String, String>) {
        if (obj.has("@graph")) {
            val graph = obj.optJSONArray("@graph")
            if (graph != null) {
                for (i in 0 until graph.length()) {
                    val item = graph.optJSONObject(i)
                    if (item != null) parseJsonObject(item, map)
                }
            }
        }

        if (obj.has("headline") && !map.containsKey("headline")) {
            map["headline"] = obj.optString("headline", "")
        }
        if (obj.has("datePublished") && !map.containsKey("datePublished")) {
            map["datePublished"] = obj.optString("datePublished", "")
        }
        if (obj.has("dateCreated") && !map.containsKey("dateCreated")) {
            map["dateCreated"] = obj.optString("dateCreated", "")
        }
        if (obj.has("author")) {
            val authorObj = obj.opt("author")
            when (authorObj) {
                is JSONObject -> map["author"] = authorObj.optString("name", "")
                is JSONArray -> {
                    val first = authorObj.optJSONObject(0)
                    if (first != null) map["author"] = first.optString("name", "")
                }
                is String -> map["author"] = authorObj
            }
        }
        if (obj.has("image")) {
            val imageObj = obj.opt("image")
            when (imageObj) {
                is JSONObject -> map["image"] = imageObj.optString("url", "")
                is JSONArray -> map["image"] = imageObj.optString(0, "")
                is String -> map["image"] = imageObj
            }
        }
        if (obj.has("publisher")) {
            val pubObj = obj.opt("publisher")
            if (pubObj is JSONObject) {
                map["publisher"] = pubObj.optString("name", "")
            } else if (pubObj is String) {
                map["publisher"] = pubObj
            }
        }
    }

    private fun formatDateString(raw: String): String {
        return try {
            val cleaned = raw.replace("Z", "+0000")
            val formats = listOf(
                "yyyy-MM-dd'T'HH:mm:ss.SSSZ",
                "yyyy-MM-dd'T'HH:mm:ssZ",
                "yyyy-MM-dd'T'HH:mm:ss",
                "yyyy-MM-dd",
                "EEE, dd MMM yyyy HH:mm:ss z"
            )
            for (pattern in formats) {
                try {
                    val sdf = SimpleDateFormat(pattern, Locale.US)
                    val date = sdf.parse(cleaned)
                    if (date != null) {
                        return SimpleDateFormat("MMM d, yyyy", Locale.US).format(date)
                    }
                } catch (_: Exception) {}
            }
            // Return raw if it's already reasonably short, e.g. "October 12, 2023"
            if (raw.length <= 30) raw else raw.take(30)
        } catch (_: Exception) {
            if (raw.length <= 30) raw else ""
        }
    }

    private fun isValidImageUrl(url: String): Boolean {
        if (url.isBlank() || !url.startsWith("http")) return false
        val lower = url.lowercase()
        if (lower.endsWith(".svg") || lower.contains("favicon") || lower.contains("1x1") ||
            lower.contains("pixel") || lower.contains("tracker") || lower.contains("spacer.gif") ||
            lower.contains("profile_images") || lower.contains("avatar") || lower.contains("user_icon") ||
            lower.contains("user_photo") || lower.contains("twemoji") || lower.contains("emoji/") ||
            lower.contains("author_photo") || lower.contains("author-image") || lower.contains("gravatar.com") ||
            lower.contains("badge") || lower.contains("emoticon") || lower.contains("spinner") ||
            (lower.contains("logo") && !lower.contains("hero") && !lower.contains("article"))) {
            return false
        }
        return true
    }

    private fun resolveRelativeUrl(baseUrl: String, relativeUrl: String): String {
        return try {
            val base = URI(baseUrl)
            base.resolve(relativeUrl).toString()
        } catch (e: Exception) {
            relativeUrl
        }
    }

    private fun cleanUrlString(input: String): String {
        var trimmed = input.trim()
        val urlRegex = Regex("https?://[^\\s]+")
        val match = urlRegex.find(trimmed)
        if (match != null) {
            trimmed = match.value
        }
        if (!trimmed.startsWith("http://") && !trimmed.startsWith("https://")) {
            trimmed = "https://$trimmed"
        }
        return trimmed
    }

    private fun extractHost(url: String): String {
        return try {
            val uri = URI(url)
            val host = uri.host ?: url
            host.removePrefix("www.").capitalizeFirstLetter()
        } catch (e: Exception) {
            "Web"
        }
    }

    private fun guessCategory(title: String, content: String): String {
        val combined = "$title $content".lowercase()
        return when {
            combined.contains("design") || combined.contains("ui") || combined.contains("typography") || combined.contains("color") -> "Design"
            combined.contains("tech") || combined.contains("code") || combined.contains("ai") || combined.contains("silicon") || combined.contains("software") || combined.contains("developer") -> "Technology"
            combined.contains("architect") || combined.contains("building") || combined.contains("city") || combined.contains("urban") -> "Architecture"
            combined.contains("philosophy") || combined.contains("thought") || combined.contains("mind") || combined.contains("cognit") -> "Philosophy"
            combined.contains("science") || combined.contains("space") || combined.contains("physics") || combined.contains("biology") -> "Science"
            combined.contains("economy") || combined.contains("business") || combined.contains("finance") || combined.contains("market") -> "Business"
            else -> "Culture"
        }
    }

    private fun String.capitalizeFirstLetter(): String {
        return replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }
    }
}
