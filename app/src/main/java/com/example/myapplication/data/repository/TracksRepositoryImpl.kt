package com.example.myapplication.data.repository

import com.example.myapplication.data.db.AppDatabase
import com.example.myapplication.data.db.entity.TrackEntity
import com.example.myapplication.data.dto.TracksSearchRequest
import com.example.myapplication.data.dto.TracksSearchResponse
import com.example.myapplication.domain.NetworkClient
import com.example.myapplication.domain.TracksRepository
import com.example.myapplication.domain.models.Track
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class TracksRepositoryImpl(
    private val networkClient: NetworkClient,
    private val database: AppDatabase
) : TracksRepository {

    private val trackDao = database.trackDao()

    override suspend fun searchTracks(expression: String): Flow<List<Track>> = flow {
        val response = networkClient.doRequest(TracksSearchRequest(expression))
        if (response.resultCode == 200) {
            emit((response as TracksSearchResponse).results.map {
                Track(
                    id = it.trackId,
                    trackName = it.trackName,
                    artistName = it.artistName,
                    trackTime = SimpleDateFormat("mm:ss", Locale.getDefault()).format(Date(it.trackTimeMillis)),
                    artworkUrl = it.artworkUrl100 ?: ""
                )
            })
        } else {
            throw Exception(response.resultCode.toString())
        }
    }

    override fun getTrackByNameAndArtist(track: Track): Flow<Track?> {
        return trackDao.getTrackByNameAndArtist(track.trackName, track.artistName).map { entity ->
            entity?.toTrack()
        }
    }

    override fun getFavoriteTracks(): Flow<List<Track>> {
        return trackDao.getFavoriteTracks().map { list ->
            list.map { it.toTrack() }
        }
    }

    override suspend fun insertTrackToPlaylist(track: Track, playlistId: Long) {
        val isExist = trackDao.isTrackInPlaylist(track.id, playlistId)
        if (!isExist) {
            val trackEntity = track.toEntity().copy(
                playlistId = playlistId,
                id = 0
            )
            trackDao.insertTrack(trackEntity)
        }
    }

    override suspend fun deleteTrackFromPlaylist(track: Track) {
        if (track.playlistId > 0) {
            trackDao.deleteTrackFromPlaylist(track.id, track.playlistId)
        } else {
            trackDao.deleteTrack(track.id)
        }
    }

    override suspend fun updateTrackFavoriteStatus(track: Track, isFavorite: Boolean) {
        if (isFavorite) {
            val trackEntity = track.toEntity().copy(
                favorite = true,
                playlistId = 0,
                id = 0
            )
            trackDao.insertTrack(trackEntity)
        } else {
            trackDao.deleteTrackFromFavorites(track.id)
        }
    }

    private fun TrackEntity.toTrack(): Track {
        return Track(
            id = this.trackId,
            trackName = this.trackName,
            artistName = this.artistName,
            trackTime = this.trackTime,
            artworkUrl = this.artworkUrl,
            favorite = this.favorite,
            playlistId = this.playlistId
        )
    }

    private fun Track.toEntity(): TrackEntity {
        return TrackEntity(
            trackId = this.id,
            trackName = this.trackName,
            artistName = this.artistName,
            trackTime = this.trackTime,
            artworkUrl = this.artworkUrl,
            favorite = this.favorite,
            playlistId = this.playlistId
        )
    }
}