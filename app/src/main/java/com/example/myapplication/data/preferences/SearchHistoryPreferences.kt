package com.example.myapplication.data.preferences

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.CoroutineName
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class SearchHistoryPreferences(
    private val dataStore: DataStore<Preferences>,
    private val coroutineScope: CoroutineScope = CoroutineScope(CoroutineName("search-history-preferences") + SupervisorJob())
) {
    private val preferencesKey = stringPreferencesKey("search_history_key")
    private val MAX_ENTRIES = 10
    private val SEPARATOR = ","

    fun addEntry(word: String) {
        if (word.isEmpty()) return

        coroutineScope.launch {
            dataStore.edit { preferences ->
                val historyString = preferences[preferencesKey].orEmpty()
                val history = if (historyString.isNotEmpty()) {
                    historyString.split(SEPARATOR).toMutableList()
                } else {
                    mutableListOf()
                }
                val existingIndex = history.indexOfFirst { it.equals(word, ignoreCase = true) }
                if (existingIndex != -1) {
                    history.removeAt(existingIndex)
                }
                history.add(0, word)

                val subList = if (history.size > MAX_ENTRIES) history.subList(0, MAX_ENTRIES) else history
                val updatedString = subList.joinToString(SEPARATOR)

                preferences[preferencesKey] = updatedString
            }
        }
    }

    fun getHistory(): Flow<List<String>> {
        return dataStore.data.map { preferences ->
            val historyString = preferences[preferencesKey] ?: ""
            if (historyString.isEmpty()) {
                emptyList()
            } else {
                historyString.split(SEPARATOR)
            }
        }
    }

    fun clear() {
        coroutineScope.launch {
            dataStore.edit { preferences ->
                preferences.remove(preferencesKey)
            }
        }
    }
}