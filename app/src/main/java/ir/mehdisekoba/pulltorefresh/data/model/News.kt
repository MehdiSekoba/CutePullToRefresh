package ir.mehdisekoba.pulltorefresh.data.model

data class News(
    val title: String,
    val author: String?,
    val publishedAt: String?,
    val description: String?,
    val categories: List<String>,
    val imageUrl: String?,
    val thumbnailUrl: String?
)
