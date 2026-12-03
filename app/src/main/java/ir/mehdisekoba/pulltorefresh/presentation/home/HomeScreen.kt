package ir.mehdisekoba.pulltorefresh.presentation.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import ir.mehdisekoba.cutepulltorefresh.api.CutePullToRefreshBox
import ir.mehdisekoba.cutepulltorefresh.api.CutePullToRefreshDefaults
import ir.mehdisekoba.cutepulltorefresh.api.rememberCutePullToRefreshState
import ir.mehdisekoba.cutepulltorefresh.model.RefreshPhase
import ir.mehdisekoba.pulltorefresh.presentation.components.NewsCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = viewModel(
        factory = HomeViewModelFactory()
    )
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    var expandedNewsTitle by remember { mutableStateOf<String?>(null) }
    val listState = rememberLazyListState()
    val refreshConfig = remember {
        CutePullToRefreshDefaults.config(
            clothStyle = CutePullToRefreshDefaults.clothStyle(
                clothColor = Color(0xFFFAFAFA),
                shadowColor = Color(0xFF9E9E9E),
                highlightColor = Color(0xFFEEEEEE),
                shadowIntensity = 0.32f,
                highlightIntensity = 0.22f
            )
        )
    }
    val refreshState = rememberCutePullToRefreshState(refreshConfig)
    var refreshRequested by remember { mutableStateOf(false) }

    fun refresh() {
        expandedNewsTitle = null
        refreshRequested = true
        viewModel.loadNews()
    }

    LaunchedEffect(state.isLoading, refreshState.phase) {
        if (!state.isLoading && refreshState.phase == RefreshPhase.IDLE) {
            refreshRequested = false
        }
    }

    CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Rtl
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("زومیت", style = MaterialTheme.typography.titleLarge) },
                    actions = {
                        TextButton(
                            enabled = !refreshRequested,
                            onClick = { refresh() }
                        ) {
                            Text("بروزرسانی",style = MaterialTheme.typography.labelSmall)
                        }
                    }
                )
            }
        ) { padding ->

            CutePullToRefreshBox(
                isRefreshing = refreshRequested,
                onRefresh = { refresh() },
                config = refreshConfig,
                state = refreshState,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)


                ) {

                    if (state.categories.isNotEmpty()) {
                        androidx.compose.foundation.lazy.LazyRow(
                            contentPadding = PaddingValues(
                                horizontal = 16.dp,
                                vertical = 8.dp
                            ),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            item {
                                FilterChip(
                                    selected = state.selectedCategory == null,
                                    onClick = { viewModel.selectCategory(null) },
                                    label = { Text("همه",style = MaterialTheme.typography.labelSmall) }
                                )
                            }

                            items(state.categories) { category ->
                                FilterChip(
                                    selected = state.selectedCategory == category,
                                    onClick = { viewModel.selectCategory(category) },
                                    label = { Text(category,style = MaterialTheme.typography.titleLarge) }
                                )
                            }
                        }
                    }

                    when {
                        state.isLoading && state.news.isEmpty() -> {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator()
                            }
                        }

                        state.error != null && state.news.isEmpty() -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(state.error.orEmpty())

                                    Spacer(Modifier.height(12.dp))

                                    Button(onClick = { refresh() }) {
                                        Text("تلاش مجدد")
                                    }
                                }
                            }
                        }

                        else -> {
                            LazyColumn(
                                state = listState,
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(16.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                items(
                                    items = state.filteredNews,
                                    key = { it.title }
                                ) { news ->
                                    val expanded = expandedNewsTitle == news.title

                                    NewsCard(
                                        news = news,
                                        expanded = expanded,
                                        onClick = {
                                            expandedNewsTitle =
                                                if (expanded) null else news.title
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
