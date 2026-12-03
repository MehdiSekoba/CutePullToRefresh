package ir.mehdisekoba.pulltorefresh.presentation.home

import ir.mehdisekoba.pulltorefresh.data.parser.RssParser
import ir.mehdisekoba.pulltorefresh.data.remote.NetworkModule
import ir.mehdisekoba.pulltorefresh.data.repository.NewsRepository


import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider


class HomeViewModelFactory : ViewModelProvider.Factory {

    private val repository by lazy {
        NewsRepository(
            api = NetworkModule.api,
            parser = RssParser()
        )
    }

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {
        if (modelClass.isAssignableFrom(HomeViewModel::class.java)) {
            return HomeViewModel(repository) as T
        }

        throw IllegalArgumentException("Unknown ViewModel class")
    }
}