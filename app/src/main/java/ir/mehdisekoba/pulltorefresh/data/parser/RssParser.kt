package ir.mehdisekoba.pulltorefresh.data.parser


import android.util.Xml
import ir.mehdisekoba.pulltorefresh.data.model.News
import org.xmlpull.v1.XmlPullParser
import java.io.StringReader

class RssParser {

    fun parse(xml: String): List<News> {
        val parser = Xml.newPullParser().apply {
            setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, true)
            setInput(StringReader(xml))
        }

        val newsList = mutableListOf<News>()
        var currentNews: NewsBuilder? = null

        var eventType = parser.eventType

        while (eventType != XmlPullParser.END_DOCUMENT) {

            when (eventType) {

                XmlPullParser.START_TAG -> {
                    val tag = parser.name

                    if (tag == "item") {
                        currentNews = NewsBuilder()
                    } else {
                        currentNews?.let { news ->

                            when (tag) {
                                "title" -> {
                                    news.title = parser.nextText().trim()
                                }

                                "creator" -> {
                                    news.author = parser.nextText().trim()
                                }

                                "pubDate" -> {
                                    news.publishedAt = parser.nextText().trim()
                                }

                                "description" -> {
                                    news.description =
                                        cleanHtml(parser.nextText())
                                }

                                "category" -> {
                                    parser.nextText()
                                        .trim()
                                        .takeIf { it.isNotBlank() }
                                        ?.let(news.categories::add)
                                }

                                "content" -> {
                                    val url = parser.getAttributeValue(
                                        null,
                                        "url"
                                    )

                                    if (!url.isNullOrBlank()) {
                                        news.imageUrl = url
                                    }
                                }

                                "thumbnail" -> {
                                    val url = parser.getAttributeValue(
                                        null,
                                        "url"
                                    )

                                    if (!url.isNullOrBlank()) {
                                        news.thumbnailUrl = url
                                    }
                                }
                            }
                        }
                    }
                }

                XmlPullParser.END_TAG -> {
                    if (parser.name == "item") {
                        currentNews?.build()?.let(newsList::add)
                        currentNews = null
                    }
                }
            }

            eventType = parser.next()
        }

        return newsList
    }

    private fun cleanHtml(value: String): String {
        return value
            .replace(Regex("<br\\s*/?>", RegexOption.IGNORE_CASE), "\n")
            .replace(Regex("<[^>]*>"), "")
            .replace("&nbsp;", " ")
            .replace("&amp;", "&")
            .replace("&quot;", "\"")
            .replace("&#39;", "'")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .trim()
    }

    private class NewsBuilder {
        var title: String = ""
        var author: String? = null
        var publishedAt: String? = null
        var description: String? = null
        val categories = mutableListOf<String>()
        var imageUrl: String? = null
        var thumbnailUrl: String? = null

        fun build(): News? {
            if (title.isBlank()) return null

            return News(
                title = title,
                author = author,
                publishedAt = publishedAt,
                description = description,
                categories = categories.distinct(),
                imageUrl = imageUrl,
                thumbnailUrl = thumbnailUrl
            )
        }
    }
}