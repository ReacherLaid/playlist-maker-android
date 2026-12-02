package ru.shevyrev.playlistmaker.data.network

import ru.shevyrev.playlistmaker.data.database.AppDatabase
import ru.shevyrev.playlistmaker.data.database.mapper.PlaylistMapper.toEntity
import ru.shevyrev.playlistmaker.data.database.mapper.PlaylistMapper.toPlaylist
import ru.shevyrev.playlistmaker.data.database.mapper.TrackMapper.toEntity
import ru.shevyrev.playlistmaker.data.database.mapper.TrackMapper.toTrack
import ru.shevyrev.playlistmaker.domain.Playlist
import ru.shevyrev.playlistmaker.domain.PlaylistsRepository
import ru.shevyrev.playlistmaker.domain.Track
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class PlaylistsRepositoryImpl(
    database: AppDatabase
) : PlaylistsRepository {
    private val playlistsDao = database.playlistsDao()
    private val tracksDao = database.tracksDao()

    override fun getPlaylist(playlistId: Long): Flow<Playlist?> {
        return playlistsDao.getPlaylistById(playlistId)
            .combine(tracksDao.getTracksByPlaylistId(playlistId)) { playlistEntity, trackEntities ->
                playlistEntity?.let { entity ->
                    entity.toPlaylist(
                        trackEntities.map { trackEntity -> trackEntity.toTrack() }
                    )
                }
            }
    }

    override fun getAllPlaylists(): Flow<List<Playlist>> {
        return combine(
            playlistsDao.getAllPlaylists(),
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
        playlistsDao.insertPlaylist(
            playlist.toEntity()
        )
    }

    override suspend fun removeTrackFromPlaylist(track: Track) {
        if (track.favorite) {
            tracksDao.insertTrack(
                track.copy(playlistId = 0).toEntity()
            )
        } else {
            tracksDao.removeTrackFromPlaylist(track.id, track.playlistId)

            val newTrack = track.copy(playlistId = 0)
            tracksDao.insertTrack(newTrack.toEntity())
            tracksDao.deleteTrack(track.id)
        }
    }
}