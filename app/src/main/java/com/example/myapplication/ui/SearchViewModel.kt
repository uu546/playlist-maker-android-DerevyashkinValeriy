package com.example.myapplication.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.myapplication.R
import com.example.myapplication.creator.Creator
import com.example.myapplication.domain.models.Track
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed class SearchState {
    object Initial : SearchState()
    object Loading : SearchState()
    data class Content(val tracks: List<Track>) : SearchState()
    data class Empty(val message: String = "") : SearchState()
    data class Error(val message: String) : SearchState()
}

class SearchViewModel(application: Application) : AndroidViewModel(application) {

    private val tracksRepository = Creator.getTracksRepository(application, viewModelScope)
    private val searchHistoryPreferences = Creator.getSearchHistoryPreferences(application)

    private val _searchState = MutableStateFlow<SearchState>(SearchState.Initial)
    val searchState = _searchState.asStateFlow()

    private val _searchText = MutableStateFlow("")
    val searchText = _searchText.asStateFlow()

    private val _historyList = MutableStateFlow<List<String>>(emptyList())
    val historyList = _historyList.asStateFlow()

    init {
        viewModelScope.launch {
            searchHistoryPreferences.getHistory().collect { history ->
                _historyList.value = history
            }
        }
    }

    fun onSearchTextChanged(text: String) {
        _searchText.value = text
        if (text.isEmpty()) {
            _searchState.update { SearchState.Initial }
        }
    }

    fun search(query: String) {
        if (query.isBlank()) return

        searchHistoryPreferences.addEntry(query)

        viewModelScope.launch(Dispatchers.IO) {
            try {
                _searchState.update { SearchState.Loading }
                val list = tracksRepository.searchTracks(expression = query)

                if (list.isEmpty()) {
                    _searchState.update { SearchState.Empty() }
                } else {
                    _searchState.update { SearchState.Content(tracks = list) }
                }
            } catch (e: Exception) {
                _searchState.update {
                    SearchState.Error(
                        getApplication<Application>().getString(R.string.connection_error_message)
                    )
                }
            }
        }
    }

    fun refreshSearch() {
        search(_searchText.value)
    }

    fun clearHistory() {
        searchHistoryPreferences.clear()
    }

    fun clearSearchText() {
        _searchText.value = ""
        _searchState.update { SearchState.Initial }
    }

    fun onHistoryItemClick(query: String) {
        onSearchTextChanged(query)
        search(query)
    }

    companion object {
        fun getViewModelFactory(): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = this[APPLICATION_KEY] as Application
                SearchViewModel(application)
            }
        }
    }
}