package com.example.myapplication.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.myapplication.creator.Creator
import com.example.myapplication.domain.models.Track
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed class SearchState {
    object Initial : SearchState()
    object Searching : SearchState()
    data class Success(val foundList: List<Track>) : SearchState()
    data class Fail(val error: String) : SearchState()
}

class SearchViewModel : ViewModel() {
    private val tracksRepository = Creator.getTracksRepository(viewModelScope)

    private val _searchScreenState = MutableStateFlow<SearchState>(SearchState.Initial)
    val searchScreenState = _searchScreenState.asStateFlow()

    private val _historyList = MutableStateFlow<List<String>>(emptyList())
    val historyList = _historyList.asStateFlow()

    fun search(whatSearch: String) {
        if (whatSearch.isBlank()) return
        saveQueryToHistory(whatSearch)

        viewModelScope.launch(Dispatchers.IO) {
            try {
                _searchScreenState.update { SearchState.Searching }
                val list = tracksRepository.searchTracks(expression = whatSearch)

                if (list.isEmpty()) {
                    _searchScreenState.update { SearchState.Success(foundList = emptyList()) }
                } else {
                    _searchScreenState.update { SearchState.Success(foundList = list) }
                }
            } catch (e: Exception) {
                _searchScreenState.update { SearchState.Fail(e.message.toString()) }
            }
        }
    }

    private fun saveQueryToHistory(query: String) {
        val currentHistory = _historyList.value.toMutableList()
        currentHistory.removeIf { it.equals(query, ignoreCase = true) }
        currentHistory.add(0, query)
        if (currentHistory.size > 10) {
            currentHistory.removeAt(currentHistory.lastIndex)
        }
        _historyList.value = currentHistory
    }

    fun clearHistory() {
        _historyList.value = emptyList()
    }

    fun clearSearchResults() {
        _searchScreenState.update { SearchState.Initial }
    }

    companion object {
        fun getViewModelFactory(): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                SearchViewModel()
            }
        }
    }
}