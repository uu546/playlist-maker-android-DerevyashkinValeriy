package com.example.playlistmaker.yandex.practicum.playlistmarket.domain

import com.example.playlistmaker.yandex.practicum.playlistmarket.data.dto.BaseResponse

interface NetworkClient {
    fun doRequest(dto: Any): BaseResponse
}