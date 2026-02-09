package com.example.myapplication.data.repository

import com.example.myapplication.creator.DatabaseMock
import com.example.myapplication.data.dto.TracksSearchRequest
import com.example.myapplication.data.dto.TracksSearchResponse
import com.example.myapplication.domain.NetworkClient
import com.example.myapplication.domain.TracksRepository
import com.example.myapplication.domain.models.Track
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Locale

class TracksRepositoryImpl(
    private val scope: CoroutineScope,
    private val database: DatabaseMock,
    private val networkClient: NetworkClient
) : TracksRepository {

    override suspend fun searchTracks(expression: String): List<Track> {
        val response = networkClient.doRequest(TracksSearchRequest(expression))

        if (response.resultCode == 200) {
            val dateFormat = SimpleDateFormat("mm:ss", Locale.getDefault())
            return (response as TracksSearchResponse).results.map { dto ->
                val isFavorite = database.isFavorite(dto.trackId)

                Track(
                    id = dto.trackId,
                    trackName = dto.trackName,
                    artistName = dto.artistName,
                    trackTime = dateFormat.format(dto.trackTimeMillis),
                    artworkUrl = dto.artworkUrl100 ?: "",
                    favorite = isFavorite
                )
            }
        } else {
            throw IOException(response.resultCode.toString())
        }
    }

    override fun getTrackByNameAndArtist(track: Track): Flow<Track?> = flow {
        val found = database.searchTracks(track.trackName)
            .find { it.artistName == track.artistName }
        emit(found)
    }

    override suspend fun insertTrackToPlaylist(track: Track, playlistId: Long) {
        database.insertTrackToPlaylist(track, playlistId)
    }

    override suspend fun deleteTrackFromPlaylist(track: Track) {
        database.insertTrackToPlaylist(track, -1)
    }

    override suspend fun updateTrackFavoriteStatus(track: Track, isFavorite: Boolean) {
        database.updateTrackFavorite(track, isFavorite)
    }

    override fun getFavoriteTracks(): Flow<List<Track>> {
        return database.getFavoriteTracks()
    }
}