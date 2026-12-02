package ru.shevyrev.playlistmaker.data.network

import ru.shevyrev.playlistmaker.data.preferences.SearchHistoryPreferences
import ru.shevyrev.playlistmaker.domain.SearchHistoryRepository
import ru.shevyrev.playlistmaker.domain.Word
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class SearchHistoryRepositoryImpl(
    private val preferences: SearchHistoryPreferences
) : SearchHistoryRepository {

    override suspend fun addToHistory(word: Word) {
        preferences.addEntry(word.word)
    }

    override fun getHistory(): Flow<List<Word>> = flow {
        val entries = preferences.getEntries()
        emit(entries.map { Word(it) })
    }
}