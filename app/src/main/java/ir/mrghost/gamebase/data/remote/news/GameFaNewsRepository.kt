package ir.mrghost.gamebase.data.remote.news

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

data class NewsItem(
    val title: String,
    val link: String,
    val pubDate: String,
    val imageUrl: String? = null
)

class GameFaNewsRepository {
    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    suspend fun getGameFaNews(): List<NewsItem> = withContext(Dispatchers.IO) {
        try {
            val request = Request.Builder()
                .url("https://gamefa.com/feed/")
                .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64)")
                .build()
            val response = client.newCall(request).execute()
            val xmlString = response.body?.string() ?: return@withContext emptyList()
            parseRssFeed(xmlString)
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    private fun parseRssFeed(xml: String): List<NewsItem> {
        val items = mutableListOf<NewsItem>()
        val itemRegex = "<item>(.*?)</item>".toRegex(RegexOption.DOT_MATCHES_ALL)
        val titleRegex = "<title>(.*?)</title>".toRegex(RegexOption.DOT_MATCHES_ALL)
        val linkRegex = "<link>(.*?)</link>".toRegex(RegexOption.DOT_MATCHES_ALL)
        val dateRegex = "<pubDate>(.*?)</pubDate>".toRegex(RegexOption.DOT_MATCHES_ALL)
        val imgRegex = "<img[^>]+src=[\"']([^\"']+)[\"']".toRegex(RegexOption.IGNORE_CASE)

        itemRegex.findAll(xml).forEach { match ->
            val itemContent = match.groupValues[1]
            var title = titleRegex.find(itemContent)?.groupValues?.get(1)?.trim() ?: ""
            title = title.replace("<![CDATA[", "").replace("]]>", "").trim()

            val link = linkRegex.find(itemContent)?.groupValues?.get(1)?.trim() ?: ""
            var pubDate = dateRegex.find(itemContent)?.groupValues?.get(1)?.trim() ?: ""
            pubDate = pubDate.replace("<![CDATA[", "").replace("]]>", "").trim()

            val imageUrl = imgRegex.find(itemContent)?.groupValues?.get(1)

            if (title.isNotBlank()) {
                items.add(NewsItem(title = title, link = link, pubDate = pubDate, imageUrl = imageUrl))
            }
        }
        return items
    }
}
