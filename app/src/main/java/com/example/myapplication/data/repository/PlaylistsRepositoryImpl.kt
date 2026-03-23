package com.example.myapplication.data.repository

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Environment
import com.example.myapplication.data.db.AppDatabase
import com.example.myapplication.data.db.entity.PlaylistEntity
import com.example.myapplication.data.db.entity.PlaylistWithTracks
import com.example.myapplication.data.db.entity.TrackEntity
import com.example.myapplication.domain.PlaylistsRepository
import com.example.myapplication.domain.models.Playlist
import com.example.myapplication.domain.models.Track
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.io.File
import java.io.FileOutputStream

class PlaylistsRepositoryImpl(
    private val scope: CoroutineScope,
    private val database: AppDatabase,
    private val context: Context
) : PlaylistsRepository {

    private val dao = database.playlistDao()
    private val trackDao = database.trackDao()

    override fun getPlaylist(playlistId: Long): Flow<Playlist?> {
        return dao.getPlaylist(playlistId).map { playlistWithTracks ->
            playlistWithTracks?.let { mapToDomain(it) }
        }
    }

    override fun getAllPlaylists(): Flow<List<Playlist>> {
        return dao.getPlaylists().map { list ->
            list.map { mapToDomain(it) }
        }
    }

    override suspend fun addNewPlaylist(name: String, description: String, coverImageUri: String?) {
        val privateImagePath = coverImageUri?.let { saveImageToPrivateStorage(Uri.parse(it)) }

        dao.insertPlaylist(
            PlaylistEntity(
                name = name,
                description = description,
                coverImageUri = privateImagePath
            )
        )
    }

    override suspend fun deletePlaylist(playlist: Playlist) {
        trackDao.deleteTracksInPlaylist(playlist.id)
        dao.deletePlaylist(playlist.id)
    }

    private fun saveImageToPrivateStorage(uri: Uri): String {
        val filePath = File(context.getExternalFilesDir(Environment.DIRECTORY_PICTURES), "playlist_covers")
        if (!filePath.exists()) {
            filePath.mkdirs()
        }
        val file = File(filePath, "cover_${System.currentTimeMillis()}.jpg")
        val inputStream = context.contentResolver.openInputStream(uri)
        val outputStream = FileOutputStream(file)
        BitmapFactory.decodeStream(inputStream)
            .compress(Bitmap.CompressFormat.JPEG, 30, outputStream)
        return file.absolutePath
    }

    private fun mapToDomain(playlistWithTracks: PlaylistWithTracks): Playlist {
        val coverUri = playlistWithTracks.playlist.coverImageUri?.let { path ->
            Uri.fromFile(File(path)).toString()
        }

        return Playlist(
            id = playlistWithTracks.playlist.id,
            name = playlistWithTracks.playlist.name,
            description = playlistWithTracks.playlist.description,
            coverImageUri = coverUri,
            tracks = playlistWithTracks.tracks.map { it.toTrack() }
        )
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
}