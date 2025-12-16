package com.example.playlistmaker.yandex.practicum.playlistmarket.ui.view_model

import Storage
import com.example.playlistmaker.yandex.practicum.playlistmarket.data.network.RetrofitNetworkClient
import com.example.playlistmaker.yandex.practicum.playlistmarket.data.network.TracksRepositoryImpl
import com.example.playlistmaker.yandex.practicum.playlistmarket.domain.TracksRepository

object Creator {
    fun getTracksRepository(): TracksRepository {
        return TracksRepositoryImpl(RetrofitNetworkClient(Storage()))
    }
}