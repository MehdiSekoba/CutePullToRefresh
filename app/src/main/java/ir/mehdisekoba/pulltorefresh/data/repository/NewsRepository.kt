package ir.mehdisekoba.pulltorefresh.data.repository


import ir.mehdisekoba.pulltorefresh.data.model.News
import ir.mehdisekoba.pulltorefresh.data.parser.RssParser
import ir.mehdisekoba.pulltorefresh.data.remote.ZoomitApiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class NewsRepository(
    private val api: ZoomitApiService,
    private val parser: RssParser
) {
    suspend fun getNews(): Result<List<News>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val xml = api.getFeed().use { response ->
                    response.string()
                }

                parser.parse(xml)
            }
        }
}