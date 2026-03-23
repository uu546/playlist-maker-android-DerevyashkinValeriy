package com.example.myapplication.data.repository

import com.example.myapplication.data.db.AppDatabase
import com.example.myapplication.data.db.entity.TrackEntity
import com.example.myapplication.data.dto.TracksSearchRequest
import com.example.myapplication.data.dto.TracksSearchResponse
import com.example.myapplication.domain.NetworkClient
import com.example.myapplication.domain.TracksRepository
import com.example.myapplication.domain.models.Track
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Locale

class TracksRepositoryImpl(
    private val scope: CoroutineScope,
    private val database: AppDatabase,
    private val networkClient: NetworkClient
) : TracksRepository {

    private val trackDao = database.trackDao()
    private val playlistDao = database.playlistDao()
    private val gson = Gson()

    override suspend fun searchTracks(expression: String): List<Track> {
        val response = networkClient.doRequest(TracksSearchRequest(expression))

        if (response.resultCode == 200) {
            val dateFormat = SimpleDateFormat("mm:ss", Locale.getDefault())
            val favoriteIds = trackDao.getFavoriteTrackIds()

            return (response as TracksSearchResponse).results.map { dto ->
                Track(
                    id = dto.trackId,
                    trackName = dto.trackName,
                    artistName = dto.artistName,
                    trackTime = dateFormat.format(dto.trackTimeMillis),
                    artworkUrl = dto.artworkUrl100 ?: "",
                    favorite = favoriteIds.contains(dto.trackId)
                )
            }
        } else {
            throw IOException(response.resultCode.toString())
        }
    }

    override fun getTrackByNameAndArtist(track: Track): Flow<Track?> = flow {
        emit(null)
    }

    override suspend fun insertTrackToPlaylist(track: Track, playlistId: Long) {
        val playlistEntity = playlistDao.getPlaylistSync(playlistId)
        if (playlistEntity != null) {
            val typeToken = object : TypeToken<MutableList<Track>>() {}.type
            val tracks: MutableList<Track> = gson.fromJson(playlistEntity.tracksJson, typeToken) ?: mutableListOf()
            if (tracks.none { it.id == track.id }) {
                tracks.add(track)
                val updatedJson = gson.toJson(tracks)
                playlistDao.updatePlaylist(playlistEntity.copy(tracksJson = updatedJson))
            }
        }
    }

    override suspend fun deleteTrackFromPlaylist(track: Track) {
    }

    override suspend fun updateTrackFavoriteStatus(track: Track, isFavorite: Boolean) {
        if (isFavorite) {
            trackDao.insertTrack(
                TrackEntity(
                    id = track.id,
                    trackName = track.trackName,
                    artistName = track.artistName,
                    trackTime = track.trackTime,
                    artworkUrl = track.artworkUrl
                )
            )
        } else {
            trackDao.deleteTrack(
                TrackEntity(
                    id = track.id,
                    trackName = track.trackName,
                    artistName = track.artistName,
                    trackTime = track.trackTime,
                    artworkUrl = track.artworkUrl
                )
            )
        }
    }

    override fun getFavoriteTracks(): Flow<List<Track>> {
        return trackDao.getFavoriteTracks().map { entities ->
            entities.map { entity ->
                Track(
                    id = entity.id,
                    trackName = entity.trackName,
                    artistName = entity.artistName,
                    trackTime = entity.trackTime,
                    artworkUrl = entity.artworkUrl,
                    favorite = true
                )
            }
        }
    }
}