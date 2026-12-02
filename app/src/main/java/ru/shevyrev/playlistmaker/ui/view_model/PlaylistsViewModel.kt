package ru.shevyrev.playlistmaker.ui.view_model

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ru.shevyrev.playlistmaker.domain.Playlist
import ru.shevyrev.playlistmaker.domain.PlaylistsRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class PlaylistsViewModel(
    private val playlistsRepository: PlaylistsRepository
) : ViewModel() {

    private val _playlists = MutableStateFlow<List<Playlist>>(emptyList())
    val playlists: StateFlow<List<Playlist>> = _playlists.asStateFlow()

    init {
        loadPlaylists()
    }

    private fun loadPlaylists() {
        viewModelScope.launch {
            playlistsRepository.getAllPlaylists().collect { playlists ->
                _playlists.value = playlists
            }
        }
    }
}
