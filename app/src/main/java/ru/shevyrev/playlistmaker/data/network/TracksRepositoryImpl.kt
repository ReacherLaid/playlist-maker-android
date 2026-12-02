package ru.shevyrev.playlistmaker.data.network

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import ru.shevyrev.playlistmaker.data.database.AppDatabase
import ru.shevyrev.playlistmaker.data.database.mapper.TrackMapper.toEntity
import ru.shevyrev.playlistmaker.data.database.mapper.TrackMapper.toTrack
import ru.shevyrev.playlistmaker.data.dto.TracksSearchRequest
import ru.shevyrev.playlistmaker.data.dto.TracksSearchResponse
import ru.shevyrev.playlistmaker.domain.NetworkClient
import ru.shevyrev.playlistmaker.domain.Track
import ru.shevyrev.playlistmaker.domain.TracksRepository
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Locale

class TracksRepositoryImpl(
    private val networkClient: NetworkClient,
    database: AppDatabase
) : TracksRepository {
    private val tracksDao = database.tracksDao()

    override suspend fun searchTracks(expression: String): List<Track> {
        val response = networkClient.doRequest(TracksSearchRequest(expression))

        return when (response.resultCode) {
            200 -> (response as TracksSearchResponse).results.map { dto ->
                Track(
                    id = dto.trackId,
                    trackName = dto.trackName,
                    artistName = dto.artistName,
                    trackTime = formatDuration(dto.trackTimeMillis),
                    image = dto.artworkUrl100?.replace("100x100bb", "512x512bb")
                )
            }

            -1 -> throw IOException("network_error")
            else -> throw IOException("server_error")
        }
    }

    private fun formatDuration(millis: Long): String {
        return SimpleDateFormat("mm:ss", Locale.getDefault()).format(millis)
    }

    override fun getTrackByNameAndArtist(track: Track): Flow<Track?> {
        return tracksDao.getTrackByNameAndArtist(track.trackName, track.artistName)
            .map { entity -> entity?.toTrack() }
    }

    override fun getFavoriteTracks(): Flow<List<Track>> {
        return tracksDao.getFavoriteTracks()
            .map { entities -> entities.map { it.toTrack() } }
    }

    override suspend fun addTrackToPlaylist(track: Track, playlistId: Long) {
        tracksDao.insertTrack(
            track.copy(playlistId = playlistId).toEntity()
        )
    }

    override suspend fun updateTrackFavoriteStatus(track: Track, isFavorite: Boolean) {
        tracksDao.insertTrack(
            track.copy(favorite = isFavorite).toEntity()
        )
    }

    override suspend fun deleteIfNotFavoriteAndNotInPlaylist(track: Track) {
        if (!track.favorite && track.playlistId == 0L) {
            tracksDao.deleteTrack(track.id)
        }
    }
}
