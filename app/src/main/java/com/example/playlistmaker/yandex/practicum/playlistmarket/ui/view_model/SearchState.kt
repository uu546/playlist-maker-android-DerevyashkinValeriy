package com.example.playlistmaker.yandex.practicum.playlistmarket.ui.view_model

import com.example.playlistmaker.yandex.practicum.playlistmarket.data.network.Track

sealed class SearchState {
    object Initial: SearchState() // Первоначальное cостояние экрана
    object Searching: SearchState() // Cостояние экрана при начале поиска
    data class Success(val list: List<Track>) : SearchState() // Параметр 'list', а не 'foundList'
    data class Fail(val error: String): SearchState() // Cостояние экрана, если при запросе к серверу произошла ошибка
}