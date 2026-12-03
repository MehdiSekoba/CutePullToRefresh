package ir.mehdisekoba.pulltorefresh.presentation.home

import ir.mehdisekoba.pulltorefresh.data.model.News
import kotlin.collections.filter
import kotlin.collections.flatMap


data class HomeUiState(
    val news: List<News> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val selectedCategory: String? = null
) {
    val categories: List<String>
        get() = news.flatMap { it.categories }.distinct()

    val filteredNews: List<News>
        get() = selectedCategory?.let { category ->
            news.filter { category in it.categories }
        } ?: news
}