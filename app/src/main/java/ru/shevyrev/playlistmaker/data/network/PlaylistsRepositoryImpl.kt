package ru.shevyrev.playlistmaker.data.network

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import ru.shevyrev.playlistmaker.data.database.AppDatabase
import ru.shevyrev.playlistmaker.data.database.mapper.PlaylistMapper.toEntity
import ru.shevyrev.playlistmaker.data.database.mapper.PlaylistMapper.toPlaylist
import ru.shevyrev.playlistmaker.data.database.mapper.TrackMapper.toTrack
import ru.shevyrev.playlistmaker.data.database.mapper.TrackMapper.toEntity
import ru.shevyrev.playlistmaker.domain.Playlist
import ru.shevyrev.playlistmaker.domain.PlaylistsRepository
import ru.shevyrev.playlistmaker.domain.Track

class PlaylistsRepositoryImpl(
    database: AppDatabase
) : PlaylistsRepository {
    private val playlistDao = database.playlistDao()
    private val tracksDao = database.tracksDao()

    override fun getPlaylist(playlistId: Long): Flow<Playlist?> {
        return playlistDao.getPlaylistById(playlistId)
            .combine(tracksDao.getTracksByPlaylistId(playlistId)) { playlistEntity, trackEntities ->
                playlistEntity?.toPlaylist(
                    trackEntities.map { it.toTrack() }
                )
            }
    }

    override fun getAllPlaylists(): Flow<List<Playlist>> {
        return combine(
            playlistDao.getAllPlaylists(),
            tracksDao.getAllTracks()
        ) { playlistEntities, trackEntities ->
            playlistEntities.map { playlist ->
                val tracks = trackEntities
                    .filter { it.playlistId == playlist.id }
                    .map { it.toTrack() }
                playlist.toPlaylist(tracks)
            }
        }
    }

    override suspend fun addNewPlaylist(name: String, description: String, coverImageUri: String?) {
        val playlist = Playlist(
            name = name,
            description = description,
            coverImageUri = coverImageUri,
            tracks = emptyList()
        )
        playlistDao.insertPlaylist(playlist.toEntity())
    }

    override suspend fun removeTrackFromPlaylist(track: Track) {
        if (track.favorite) {
            tracksDao.insertTrack(track.copy(playlistId = 0L).toEntity())
        } else {
            tracksDao.deleteTrack(track.id)
        }
    }
}
