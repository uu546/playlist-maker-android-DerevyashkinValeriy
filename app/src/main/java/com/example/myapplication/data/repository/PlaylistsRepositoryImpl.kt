package com.example.myapplication.data.repository

import com.example.myapplication.data.db.AppDatabase
import com.example.myapplication.data.db.entity.PlaylistEntity
import com.example.myapplication.domain.PlaylistsRepository
import com.example.myapplication.domain.models.Playlist
import com.example.myapplication.domain.models.Track
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class PlaylistsRepositoryImpl(
    private val scope: CoroutineScope,
    private val database: AppDatabase
) : PlaylistsRepository {

    private val dao = database.playlistDao()
    private val gson = Gson()

    override fun getPlaylist(playlistId: Long): Flow<Playlist?> {
        return dao.getPlaylist(playlistId).map { entity ->
            entity?.let { mapEntityToDomain(it) }
        }
    }

    override fun getAllPlaylists(): Flow<List<Playlist>> {
        return dao.getAllPlaylists().map { entities ->
            entities.map { mapEntityToDomain(it) }
        }
    }

    override suspend fun addNewPlaylist(name: String, description: String) {
        dao.insertPlaylist(
            PlaylistEntity(
                name = name,
                description = description,
                tracksJson = "[]"
            )
        )
    }

    private fun mapEntityToDomain(entity: PlaylistEntity): Playlist {
        val typeToken = object : TypeToken<List<Track>>() {}.type
        val tracks: List<Track> = gson.fromJson(entity.tracksJson, typeToken) ?: emptyList()
        return Playlist(
            id = entity.id,
            name = entity.name,
            description = entity.description,
            tracks = tracks
        )
    }
}