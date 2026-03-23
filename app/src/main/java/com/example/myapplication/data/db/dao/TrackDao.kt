package com.example.myapplication.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.myapplication.data.db.entity.TrackEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TrackDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTrack(track: TrackEntity)

    @Query("SELECT EXISTS(SELECT 1 FROM tracks WHERE trackId = :trackId AND playlistId = :playlistId)")
    suspend fun isTrackInPlaylist(trackId: Long, playlistId: Long): Boolean

    @Query("SELECT * FROM tracks WHERE trackName = :name AND artistName = :artist")
    fun getTrackByNameAndArtist(name: String, artist: String): Flow<TrackEntity?>
    @Query("SELECT * FROM tracks WHERE favorite = 1 AND playlistId = 0 ORDER BY id DESC")
    fun getFavoriteTracks(): Flow<List<TrackEntity>>

    @Query("DELETE FROM tracks WHERE trackId = :trackId")
    suspend fun deleteTrack(trackId: Long)

    @Query("DELETE FROM tracks WHERE trackId = :trackId AND playlistId = :playlistId")
    suspend fun deleteTrackFromPlaylist(trackId: Long, playlistId: Long)

    @Query("DELETE FROM tracks WHERE trackId = :trackId AND favorite = 1 AND playlistId = 0")
    suspend fun deleteTrackFromFavorites(trackId: Long)

    @Query("DELETE FROM tracks WHERE playlistId = :playlistId")
    suspend fun deleteTracksInPlaylist(playlistId: Long)
}