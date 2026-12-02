package ru.shevyrev.playlistmaker.data.network

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import ru.shevyrev.playlistmaker.data.preferences.SearchHistoryPreferences
import ru.shevyrev.playlistmaker.domain.SearchHistoryRepository
import ru.shevyrev.playlistmaker.domain.SearchQuery

class SearchHistoryRepositoryImpl(
    private val preferences: SearchHistoryPreferences
) : SearchHistoryRepository {

    override suspend fun addToHistory(query: SearchQuery) {
        preferences.addEntry(query.text)
    }

    override fun getHistory(): Flow<List<SearchQuery>> = flow {
        val entries = preferences.getEntries()
        emit(entries.map { SearchQuery(it) })
    }
}
