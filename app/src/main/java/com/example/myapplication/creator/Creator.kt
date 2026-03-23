package com.example.myapplication.creator

import android.content.Context
import androidx.datastore.preferences.preferencesDataStore
import com.example.myapplication.data.db.AppDatabase
import com.example.myapplication.data.network.RetrofitNetworkClient
import com.example.myapplication.data.preferences.SearchHistoryPreferences
import com.example.myapplication.data.repository.PlaylistsRepositoryImpl
import com.example.myapplication.data.repository.TracksRepositoryImpl
import com.example.myapplication.domain.PlaylistsRepository
import com.example.myapplication.domain.TracksRepository
import androidx.room.Room
import kotlinx.coroutines.CoroutineScope

private val Context.dataStore by preferencesDataStore(name = "search_history")

object Creator {
    private var database: AppDatabase? = null
    private var searchHistoryPreferences: SearchHistoryPreferences? = null

    private fun getDatabase(context: Context): AppDatabase {
        if (database == null) {
            database = Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "database.db"
            ).build()
        }
        return database!!
    }

    fun getTracksRepository(context: Context, scope: CoroutineScope): TracksRepository {
        return TracksRepositoryImpl(
            scope = scope,
            database = getDatabase(context),
            networkClient = RetrofitNetworkClient(context)
        )
    }

    fun getPlaylistsRepository(context: Context, scope: CoroutineScope): PlaylistsRepository {
        return PlaylistsRepositoryImpl(scope, getDatabase(context))
    }

    fun getSearchHistoryPreferences(context: Context): SearchHistoryPreferences {
        if (searchHistoryPreferences == null) {
            searchHistoryPreferences = SearchHistoryPreferences(context.dataStore)
        }
        return searchHistoryPreferences!!
    }
}