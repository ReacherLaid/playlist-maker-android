package ru.shevyrev.playlistmaker.di

import ru.shevyrev.playlistmaker.data.database.AppDatabase
import ru.shevyrev.playlistmaker.data.network.PlaylistsRepositoryImpl
import ru.shevyrev.playlistmaker.data.network.RetrofitNetworkClient
import ru.shevyrev.playlistmaker.data.network.SearchHistoryRepositoryImpl
import ru.shevyrev.playlistmaker.data.network.TracksRepositoryImpl
import ru.shevyrev.playlistmaker.data.preferences.SearchHistoryPreferences
import ru.shevyrev.playlistmaker.data.preferences.ThemePreferences
import ru.shevyrev.playlistmaker.data.preferences.searchHistoryDataStore
import ru.shevyrev.playlistmaker.data.preferences.themeSettingsDataStore
import ru.shevyrev.playlistmaker.domain.NetworkClient
import ru.shevyrev.playlistmaker.domain.PlaylistsRepository
import ru.shevyrev.playlistmaker.domain.SearchHistoryRepository
import ru.shevyrev.playlistmaker.domain.TracksRepository
import ru.shevyrev.playlistmaker.domain.Track
import ru.shevyrev.playlistmaker.ui.view_model.FavoritesViewModel
import ru.shevyrev.playlistmaker.ui.view_model.NewPlaylistViewModel
import ru.shevyrev.playlistmaker.ui.view_model.PlaylistDetailsViewModel
import ru.shevyrev.playlistmaker.ui.view_model.PlaylistsViewModel
import ru.shevyrev.playlistmaker.ui.view_model.SearchViewModel
import ru.shevyrev.playlistmaker.ui.view_model.TrackDetailsViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val appModule = module {

    single<NetworkClient> { RetrofitNetworkClient() }

    single { AppDatabase.getInstance(androidContext()) }

    single<TracksRepository> {
        TracksRepositoryImpl(
            networkClient = get(),
            database = get()
        )
    }

    single<PlaylistsRepository> {
        PlaylistsRepositoryImpl(
            database = get()
        )
    }

    single {
        SearchHistoryPreferences(
            dataStore = androidContext().searchHistoryDataStore
        )
    }

    single {
        ThemePreferences(
            dataStore = androidContext().themeSettingsDataStore
        )
    }

    single<SearchHistoryRepository> {
        SearchHistoryRepositoryImpl(
            preferences = get()
        )
    }

    viewModel { PlaylistsViewModel(playlistsRepository = get()) }

    viewModel { (playlistId: Long) ->
        PlaylistDetailsViewModel(
            playlistId = playlistId,
            playlistsRepository = get()
        )
    }

    viewModel {
        SearchViewModel(
            tracksRepository = get(),
            searchHistoryRepository = get()
        )
    }

    viewModel { (track: Track) ->
        TrackDetailsViewModel(
            track = track,
            tracksRepository = get(),
            playlistsRepository = get()
        )
    }

    viewModel {
        FavoritesViewModel(
            tracksRepository = get()
        )
    }

    viewModel {
        NewPlaylistViewModel(
            playlistsRepository = get()
        )
    }
}
