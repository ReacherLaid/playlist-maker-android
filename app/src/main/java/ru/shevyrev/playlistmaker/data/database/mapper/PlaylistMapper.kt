package ru.shevyrev.playlistmaker.data.database.mapper

import ru.shevyrev.playlistmaker.data.database.entity.PlaylistEntity
import ru.shevyrev.playlistmaker.domain.Playlist
import ru.shevyrev.playlistmaker.domain.Track

object PlaylistMapper {
    fun PlaylistEntity.toPlaylist(tracks: List<Track> = emptyList()): Playlist {
        return Playlist(
            id = this.id,
            name = this.name,
            description = this.description,
            coverImageUri = this.coverImageUri,
            tracks = tracks
        )
    }

    fun Playlist.toEntity(): PlaylistEntity {
        return PlaylistEntity(
            id = this.id,
            name = this.name,
            description = this.description,
            coverImageUri = this.coverImageUri
        )
    }
}
