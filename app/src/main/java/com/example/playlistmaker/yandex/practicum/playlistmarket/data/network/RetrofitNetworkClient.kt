package com.example.playlistmaker.yandex.practicum.playlistmarket.data.network

import Storage
import com.example.playlistmaker.yandex.practicum.playlistmarket.data.dto.TracksSearchRequest
import com.example.playlistmaker.yandex.practicum.playlistmarket.data.dto.TracksSearchResponse
import com.example.playlistmaker.yandex.practicum.playlistmarket.domain.NetworkClient

class RetrofitNetworkClient(private val storage: Storage) : NetworkClient {

    override fun doRequest(request: Any): TracksSearchResponse {
        val searchList = storage.search((request as TracksSearchRequest).expression)
        return TracksSearchResponse(searchList).apply { resultCode = 200 }
    }
}