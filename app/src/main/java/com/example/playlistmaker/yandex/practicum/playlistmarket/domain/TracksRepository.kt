package com.example.playlistmaker.yandex.practicum.playlistmarket.domain

import com.example.playlistmaker.yandex.practicum.playlistmarket.data.network.Track

interface TracksRepository {
    suspend fun searchTracks(expression: String): List<Track>
}