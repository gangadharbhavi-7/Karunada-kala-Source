package com.mindmatrix.karunadakala.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.toObject
import com.mindmatrix.karunadakala.data.model.Event
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

data class EventsUiState(
    val isLoading: Boolean = true,
    val events: List<Event> = emptyList(),
    val error: String? = null
)

class EventsViewModel : ViewModel() {

    private val firestore = FirebaseFirestore.getInstance()

    private val _uiState = MutableStateFlow(EventsUiState())
    val uiState: StateFlow<EventsUiState> = _uiState

    init {
        loadEvents()
    }

    fun loadEvents() {
        viewModelScope.launch {
            _uiState.value = EventsUiState(isLoading = true)
            try {
                val snapshot = firestore.collection("events")
                    .orderBy("date")
                    .get()
                    .await()
                val events = snapshot.documents.mapNotNull { doc ->
                    doc.toObject<Event>()?.copy(id = doc.id)
                }
                _uiState.value = EventsUiState(
                    isLoading = false,
                    events = events
                )
            } catch (e: Exception) {
                _uiState.value = EventsUiState(
                    isLoading = false,
                    error = e.message ?: "Failed to load events"
                )
            }
        }
    }
}