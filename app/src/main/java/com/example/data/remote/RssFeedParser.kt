package com.example.data.remote

import android.util.Xml
import com.example.data.local.NewsEntity
import com.example.data.model.NewsCategory
import com.example.util.DateUtils
import com.example.util.UrlUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.Request
import org.xmlpull.v1.XmlPullParser
import java.io.StringReader
import java.security.MessageDigest
import java.util.regex.Pattern

data class FeedSource(
    val name: String,
    val url: String,
    val defaultCategory: NewsCategory,
    val defaultPlatformTags: String,
    val sourceLanguage: String,
    val maxItems: Int = 10
)

object RssFeedParser {

    val officialSources = listOf(
        // Brazil / Portuguese
        FeedSource(
            name = "PlayStation Blog BR",
            url = "https://blog.br.playstation.com/feed/",
            defaultCategory = NewsCategory.PLAYSTATION,
            defaultPlatformTags = "PlayStation,PS5,PS4",
            sourceLanguage = "pt-BR",
            maxItems = 10
        ),
        FeedSource(
            name = "Xbox Wire BR",
            url = "https://news.xbox.com/pt-br/feed/",
            defaultCategory = NewsCategory.XBOX,
            defaultPlatformTags = "Xbox,Game Pass,PC",
            sourceLanguage = "pt-BR",
            maxItems = 10
        ),
        FeedSource(
            name = "IGN Brasil",
            url = "https://br.ign.com/feed.xml",
            defaultCategory = NewsCategory.UPDATES,
            defaultPlatformTags = "Multiplataforma",
            sourceLanguage = "pt-BR",
            maxItems = 12
        ),
        FeedSource(
            name = "Eurogamer PT",
            url = "https://www.eurogamer.pt/feed",
            defaultCategory = NewsCategory.UPDATES,
            defaultPlatformTags = "Multiplataforma",
            sourceLanguage = "pt-BR",
            maxItems = 10
        ),
        // English / International
        FeedSource(
            name = "Nintendo Life",
            url = "https://www.nintendolife.com/feeds/latest",
            defaultCategory = NewsCategory.NINTENDO,
            defaultPlatformTags = "Nintendo,Switch",
            sourceLanguage = "en",
            maxItems = 10
        ),
        FeedSource(
            name = "PC Gamer",
            url = "https://www.pcgamer.com/rss/",
            defaultCategory = NewsCategory.PC,
            defaultPlatformTags = "PC,Steam",
            sourceLanguage = "en",
            maxItems = 10
        ),
        FeedSource(
            name = "Pocket Gamer",
            url = "https://www.pocketgamer.com/news/index.rss",
            defaultCategory = NewsCategory.MOBILE,
            defaultPlatformTags = "Android,iOS,Mobile",
            sourceLanguage = "en",
            maxItems = 10
        ),
        // Regional international feeds (Spain, France, Germany, Italy, Japan)
        FeedSource(
            name = "IGN España",
            url = "https://es.ign.com/feed.xml",
            defaultCategory = NewsCategory.UPDATES,
            defaultPlatformTags = "Multiplataforma",
            sourceLanguage = "es",
            maxItems = 6
        ),
        FeedSource(
            name = "IGN France",
            url = "https://fr.ign.com/feed.xml",
            defaultCategory = NewsCategory.UPDATES,
            defaultPlatformTags = "Multiplataforma",
            sourceLanguage = "fr",
            maxItems = 6
        ),
        FeedSource(
            name = "IGN Deutschland",
            url = "https://de.ign.com/feed.xml",
            defaultCategory = NewsCategory.UPDATES,
            defaultPlatformTags = "Multiplataforma",
            sourceLanguage = "de",
            maxItems = 6
        ),
        FeedSource(
            name = "IGN Italia",
            url = "https://it.ign.com/feed.xml",
            defaultCategory = NewsCategory.UPDATES,
            defaultPlatformTags = "Multiplataforma",
            sourceLanguage = "it",
            maxItems = 6
        ),
        FeedSource(
            name = "IGN Japan",
            url = "https://jp.ign.com/feed.xml",
            defaultCategory = NewsCategory.UPDATES,
            defaultPlatformTags = "PlayStation,Nintendo,PC",
            sourceLanguage = "ja",
            maxItems = 6
        ),
        FeedSource(
            name = "Rock Paper Shotgun",
            url = "https://www.rockpapershotgun.com/feed",
            defaultCategory = NewsCategory.INDIE,
            defaultPlatformTags = "PC,Steam,Indie",
            sourceLanguage = "en",
            maxItems = 10
        )
    )

    private val imgRegex = Pattern.compile("<img[^>]+src\\s*=\\s*['\"]([^'\"]+)['\"]", Pattern.CASE_INSENSITIVE)
    private val htmlTagRegex = Pattern.compile("<[^>]*>")
    private val whitespaceRegex = Pattern.compile("\\s+")

    suspend fun fetchFeed(source: FeedSource): List<NewsEntity> = withContext(Dispatchers.IO) {
        val request = Request.Builder().url(source.url).get().build()
        NetworkClient.okHttpClient.newCall(request).execute().use { response ->
            if (!response.isSuccessful) return@withContext emptyList()
            val body = response.body?.string() ?: return@withContext emptyList()
            parseXml(body, source)
        }
    }

    private fun parseXml(xml: String, source: FeedSource): List<NewsEntity> {
        val results = mutableListOf<NewsEntity>()
        try {
            val parser = Xml.newPullParser()
            parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
            parser.setInput(StringReader(xml))

            var eventType = parser.eventType
            var insideItem = false
            var title = ""
            var link = ""
            var description = ""
            var contentEncoded = ""
            var pubDate = ""
            var imageUrl: String? = null

            while (eventType != XmlPullParser.END_DOCUMENT && results.size < source.maxItems) {
                val tag = parser.name?.lowercase() ?: ""
                when (eventType) {
                    XmlPullParser.START_TAG -> {
                        when (tag) {
                            "item", "entry" -> {
                                insideItem = true
                                title = ""
                                link = ""
                                description = ""
                                contentEncoded = ""
                                pubDate = ""
                                imageUrl = null
                            }
                            "title" -> if (insideItem) title = safeNextText(parser)
                            "link" -> if (insideItem) {
                                val href = parser.getAttributeValue(null, "href")
                                val text = safeNextText(parser)
                                link = if (!href.isNullOrBlank()) href else text
                            }
                            "description", "summary" -> if (insideItem) {
                                val raw = safeNextText(parser)
                                if (description.isBlank()) description = raw
                                if (imageUrl == null) imageUrl = extractImageFromHtml(raw)
                            }
                            "content:encoded", "content" -> if (insideItem) {
                                val raw = safeNextText(parser)
                                contentEncoded = raw
                                if (imageUrl == null) imageUrl = extractImageFromHtml(raw)
                            }
                            "pubdate", "published", "updated", "dc:date" -> if (insideItem && pubDate.isBlank()) {
                                pubDate = safeNextText(parser)
                            }
                            "media:content", "media:thumbnail", "enclosure" -> if (insideItem && imageUrl == null) {
                                val mediaType = parser.getAttributeValue(null, "type") ?: ""
                                val candidate = parser.getAttributeValue(null, "url")
                                if (!candidate.isNullOrBlank() && (mediaType.isBlank() || mediaType.startsWith("image"))) {
                                    imageUrl = UrlUtils.sanitizeHttpsUrl(candidate)
                                }
                            }
                        }
                    }
                    XmlPullParser.END_TAG -> {
                        if ((tag == "item" || tag == "entry") && insideItem) {
                            insideItem = false
                            val safeLink = UrlUtils.sanitizeHttpsUrl(link)
                            val cleanTitle = cleanHtml(title).take(180)
                            val cleanDesc = cleanHtml(description.ifBlank { contentEncoded }).take(380)
                            if (safeLink != null && cleanTitle.isNotBlank()) {
                                val classified = classifyCategory(cleanTitle, cleanDesc, source.defaultCategory)
                                val flags = detectFlags(cleanTitle, cleanDesc)
                                val parsedMillis = DateUtils.parseToMillis(pubDate).let {
                                    if (it > 0L) it else System.currentTimeMillis()
                                }
                                results.add(
                                    NewsEntity(
                                        id = hashId("${source.name}:$safeLink"),
                                        title = cleanTitle,
                                        description = cleanDesc.ifBlank { source.name },
                                        imageUrl = UrlUtils.sanitizeHttpsUrl(imageUrl),
                                        articleUrl = safeLink,
                                        sourceName = source.name,
                                        category = classified.key,
                                        platformTags = detectPlatforms(cleanTitle, cleanDesc, source.defaultPlatformTags),
                                        publishedAt = parsedMillis,
                                        isRelease = flags.first,
                                        isUpdate = flags.second,
                                        sourceLanguage = source.sourceLanguage,
                                        cachedAt = System.currentTimeMillis()
                                    )
                                )
                            }
                        }
                    }
                }
                eventType = parser.next()
            }
        } catch (_: Exception) {
            // Keep valid parsed items
        }
        return results
    }

    private fun safeNextText(parser: XmlPullParser): String {
        return try {
            parser.nextText()?.trim() ?: ""
        } catch (_: Exception) {
            ""
        }
    }

    private fun extractImageFromHtml(html: String): String? {
        val matcher = imgRegex.matcher(html)
        return if (matcher.find()) {
            UrlUtils.sanitizeHttpsUrl(matcher.group(1))
        } else null
    }

    fun cleanHtml(raw: String): String {
        if (raw.isBlank()) return ""
        val decoded = raw
            .replace("&amp;", "&")
            .replace("&quot;", "\"")
            .replace("&#39;", "'")
            .replace("&#039;", "'")
            .replace("&apos;", "'")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&nbsp;", " ")
            .replace("&#8217;", "'")
            .replace("&#8216;", "'")
            .replace("&#8220;", "\"")
            .replace("&#8221;", "\"")
            .replace("&#8211;", "–")
            .replace("&#8212;", "—")
            .replace("&#8230;", "…")
            .replace("[&#8230;]", "…")
        val noTags = htmlTagRegex.matcher(decoded).replaceAll(" ")
        return whitespaceRegex.matcher(noTags).replaceAll(" ").trim()
    }

    private fun classifyCategory(title: String, desc: String, fallback: NewsCategory): NewsCategory {
        val text = "$title $desc".lowercase()
        return when {
            text.contains("resident evil") || text.contains("biohazard") || text.contains("バイオハザード") || text.contains("raccoon city") || text.contains("leon kennedy") || text.contains("jill valentine") -> NewsCategory.RESIDENT_EVIL
            fallback == NewsCategory.PLAYSTATION || text.contains("playstation") || text.contains("ps5") || text.contains("ps4") || text.contains("ps plus") -> NewsCategory.PLAYSTATION
            fallback == NewsCategory.XBOX || text.contains("xbox") || text.contains("game pass") -> NewsCategory.XBOX
            fallback == NewsCategory.NINTENDO || text.contains("nintendo") || text.contains("switch") || text.contains("zelda") || text.contains("mario") || text.contains("任天堂") -> NewsCategory.NINTENDO
            fallback == NewsCategory.MOBILE || text.contains("android") || text.contains("ios") || text.contains("iphone") || text.contains("google play") || text.contains("app store") -> NewsCategory.MOBILE
            text.contains("indie") || text.contains("independente") || text.contains("indé") || text.contains("インディー") || text.contains("roguelike") || text.contains("metroidvania") -> NewsCategory.INDIE
            fallback == NewsCategory.PC || text.contains("steam") || text.contains("epic games") || text.contains("pc gamer") || text.contains("rtx") -> NewsCategory.PC
            else -> fallback
        }
    }

    private fun detectFlags(title: String, desc: String): Pair<Boolean, Boolean> {
        val text = "$title $desc".lowercase()
        val isRelease = listOf(
            "lança", "lançamento", "release", "out now", "available now", "já disponível", "anunciado",
            "announced", "lanzamiento", "sortie", "veröffentlichung", "発売", "출시", "uscita", "релиз", "发售"
        ).any { text.contains(it) }
        val isUpdate = listOf(
            "atualização", "update", "patch", "temporada", "season", "dlc", "expansão", "expansion",
            "hotfix", "roadmap", "actualización", "mise à jour", "aggiornamento", "アップデート", "업데이트", "обновление", "更新"
        ).any { text.contains(it) }
        return Pair(isRelease, isUpdate)
    }

    private fun detectPlatforms(title: String, desc: String, defaultTags: String): String {
        val text = "$title $desc".lowercase()
        val tags = mutableSetOf<String>()
        if (text.contains("ps5") || text.contains("ps4") || text.contains("playstation")) tags.add("PlayStation")
        if (text.contains("xbox") || text.contains("game pass")) tags.add("Xbox")
        if (text.contains("pc") || text.contains("steam") || text.contains("epic games")) tags.add("PC")
        if (text.contains("nintendo") || text.contains("switch")) tags.add("Nintendo")
        if (text.contains("android") || text.contains("ios") || text.contains("mobile")) tags.add("Mobile")
        return if (tags.isEmpty()) defaultTags else tags.joinToString(",")
    }

    fun hashId(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray())
        return digest.take(12).joinToString("") { "%02x".format(it) }
    }
}
