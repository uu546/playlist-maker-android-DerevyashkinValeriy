package com.example.myapplication.creator

import com.example.myapplication.domain.models.Playlist
import com.example.myapplication.domain.models.Track
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale

class DatabaseMock(
    private val scope: CoroutineScope,
) {
    private val historyList = mutableListOf<String>()
    private val _historyUpdates = MutableSharedFlow<Unit>()
    private val _favoritesUpdates = MutableSharedFlow<List<Track>>(replay = 1)
    private val playlists = mutableListOf<Playlist>()
    private val tracks = mutableListOf<Track>()

    companion object {
        private const val DATE_PATTERN = "mm:ss"
    }

    init {
        val sourceTracks = Storage().getTracks()
        val dateFormat = SimpleDateFormat(DATE_PATTERN, Locale.getDefault())

        tracks.addAll(
            sourceTracks.map { dto ->
                Track(
                    id = dto.trackId,
                    trackName = dto.trackName,
                    artistName = dto.artistName,
                    trackTime = dateFormat.format(dto.trackTimeMillis),
                    favorite = false,
                    playlistId = -1
                )
            }
        )

        scope.launch {
            _favoritesUpdates.emit(tracks.filter { it.favorite })
        }
    }

    fun isFavorite(id: Long): Boolean {
        return tracks.find { it.id == id }?.favorite ?: false
    }

    fun searchTracks(expression: String): List<Track> {
        return tracks.filter {
            it.trackName.contains(expression, true) ||
                    it.artistName.contains(expression, true)
        }
    }

    fun getHistory(): List<String> = historyList.toList()

    fun addToHistory(word: String) {
        historyList.add(word)
        notifyHistoryChanged()
    }

    private fun notifyHistoryChanged() {
        scope.launch(Dispatchers.IO) { _historyUpdates.emit(Unit) }
    }

    fun getAllPlaylists(): Flow<List<Playlist>> = flow {
        delay(100)
        val filteredPlaylists = mutableListOf<Playlist>()
        playlists.forEach { playlist ->
            val playlistTracks = tracks.filter { track -> track.playlistId == playlist.id }
            filteredPlaylists.add(playlist.copy(tracks = playlistTracks))
        }
        emit(filteredPlaylists.toList())
    }

    fun addNewPlaylist(name: String, description: String) {
        playlists.add(
            Playlist(
                id = System.currentTimeMillis(),
                name = name,
                description = description,
                tracks = emptyList()
            )
        )
    }

    fun insertTrack(track: Track) {
        val index = tracks.indexOfFirst { it.id == track.id }
        if (index != -1) {
            tracks[index] = track
        } else {
            tracks.add(track)
        }
    }

    fun updateTrackFavorite(track: Track, isFavorite: Boolean) {
        val index = tracks.indexOfFirst { it.id == track.id }
        if (index != -1) {
            tracks[index] = tracks[index].copy(favorite = isFavorite)
        } else {
            tracks.add(track.copy(favorite = isFavorite))
        }
        scope.launch {
            _favoritesUpdates.emit(tracks.filter { it.favorite })
        }
    }

    fun getFavoriteTracks(): Flow<List<Track>> = _favoritesUpdates.asSharedFlow()

    fun insertTrackToPlaylist(track: Track, playlistId: Long) {
        val index = tracks.indexOfFirst { it.id == track.id }
        if (index != -1) {
            tracks[index] = tracks[index].copy(playlistId = playlistId)
        } else {
            tracks.add(track.copy(playlistId = playlistId))
        }
    }

    fun getPlaylist(id: Long): Flow<Playlist?> = flow {
        emit(playlists.find { it.id == id })
    }
}