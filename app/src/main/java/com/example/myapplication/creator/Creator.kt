package com.example.myapplication.creator

import com.example.myapplication.data.repository.PlaylistsRepositoryImpl
import com.example.myapplication.data.repository.TracksRepositoryImpl
import com.example.myapplication.domain.PlaylistsRepository
import com.example.myapplication.domain.TracksRepository
import kotlinx.coroutines.CoroutineScope

object Creator {
    private var database: DatabaseMock? = null

    private fun getDatabase(scope: CoroutineScope): DatabaseMock {
        if (database == null) {
            database = DatabaseMock(scope)
        }
        return database!!
    }

    fun getTracksRepository(scope: CoroutineScope): TracksRepository {
        return TracksRepositoryImpl(scope, getDatabase(scope))
    }
    fun getPlaylistsRepository(scope: CoroutineScope): PlaylistsRepository {
        return PlaylistsRepositoryImpl(scope, getDatabase(scope))
    }
}