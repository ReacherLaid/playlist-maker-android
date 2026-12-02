package ru.shevyrev.playlistmaker.ui.view_model

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import ru.shevyrev.playlistmaker.domain.SearchHistoryRepository
import ru.shevyrev.playlistmaker.domain.SearchQuery
import ru.shevyrev.playlistmaker.domain.Track
import ru.shevyrev.playlistmaker.domain.TracksRepository
import java.io.IOException

@OptIn(FlowPreview::class)
class SearchViewModel(
    private val tracksRepository: TracksRepository,
    private val searchHistoryRepository: SearchHistoryRepository
) : ViewModel() {
    private val _searchScreenState = MutableStateFlow<SearchUiState>(SearchUiState.Idle)
    val searchScreenState = _searchScreenState.asStateFlow()

    private val _history = MutableStateFlow<List<SearchQuery>>(emptyList())
    private val _query = MutableStateFlow("")

    init {
        loadHistory()

        viewModelScope.launch {
            _query
                .debounce(500)
                .distinctUntilChanged()
                .collect { text ->
                    if (text.isBlank()) {
                        clearSearch()
                    } else {
                        search(text)
                    }
                }
        }
    }

    private fun loadHistory() {
        viewModelScope.launch {
            searchHistoryRepository.getHistory().collect { historyList ->
                _history.value = historyList
            }
        }
    }

    fun onQueryChange(text: String) {
        _query.value = text
        if (text.isBlank()) {
            _searchScreenState.value = SearchUiState.Idle
        }
    }

    fun search(query: String) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) {
            clearSearch()
            return
        }

        viewModelScope.launch(Dispatchers.IO) {
            try {
                _searchScreenState.value = SearchUiState.Loading
                searchHistoryRepository.addToHistory(SearchQuery(text = trimmed))

                val tracks = tracksRepository.searchTracks(expression = trimmed)
                _searchScreenState.value = if (tracks.isEmpty()) {
                    SearchUiState.Empty
                } else {
                    SearchUiState.Content(tracks = tracks)
                }
            } catch (e: IOException) {
                _searchScreenState.value = SearchUiState.Error(e.message ?: "network_error")
            }
        }
    }

    fun clearSearch() {
        _query.value = ""
        _searchScreenState.value = SearchUiState.Idle
    }

    suspend fun getHistoryList(): List<SearchQuery> {
        return searchHistoryRepository.getHistory().first()
    }
}

sealed interface SearchUiState {
    data object Idle : SearchUiState
    data object Loading : SearchUiState
    data class Content(val tracks: List<Track>) : SearchUiState
    data object Empty : SearchUiState
    data class Error(val message: String) : SearchUiState
}
