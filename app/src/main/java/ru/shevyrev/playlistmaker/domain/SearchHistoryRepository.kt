package ru.shevyrev.playlistmaker.domain

import kotlinx.coroutines.flow.Flow

interface SearchHistoryRepository {
    suspend fun addToHistory(query: SearchQuery)
    fun getHistory(): Flow<List<SearchQuery>>
}
