package ir.mehdisekoba.pulltorefresh.presentation.home


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ir.mehdisekoba.pulltorefresh.data.repository.NewsRepository

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class HomeViewModel(
    private val repository: NewsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState = _uiState.asStateFlow()

    init {
        loadNews()
    }

    fun loadNews() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    error = null
                )
            }

            repository.getNews()
                .onSuccess { news ->
                    _uiState.update {
                        it.copy(
                            news = news,
                            isLoading = false,
                            error = null
                        )
                    }
                }
                .onFailure { throwable ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = throwable.message
                                ?: "دریافت اخبار با مشکل مواجه شد."
                        )
                    }
                }
        }
    }

    fun selectCategory(category: String?) {
        _uiState.update {
            it.copy(selectedCategory = category)
        }
    }
}