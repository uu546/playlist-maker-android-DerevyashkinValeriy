package com.example.myapplication.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.myapplication.data.db.dao.PlaylistDao
import com.example.myapplication.data.db.dao.TrackDao
import com.example.myapplication.data.db.entity.PlaylistEntity
import com.example.myapplication.data.db.entity.TrackEntity

@Database(
    entities = [PlaylistEntity::class, TrackEntity::class],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun playlistDao(): PlaylistDao
    abstract fun trackDao(): TrackDao
}