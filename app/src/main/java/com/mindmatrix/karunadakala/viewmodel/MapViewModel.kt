package com.mindmatrix.karunadakala.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.toObject
import com.mindmatrix.karunadakala.data.model.Artisan
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

data class MapUiState(
    val isLoading: Boolean = true,
    val artisans: List<Artisan> = emptyList(),
    val error: String? = null
)

class MapViewModel : ViewModel() {

    private val firestore = FirebaseFirestore.getInstance()

    private val _uiState = MutableStateFlow(MapUiState())
    val uiState: StateFlow<MapUiState> = _uiState

    init {
        loadArtisans()
    }

    fun loadArtisans() {
        viewModelScope.launch {
            _uiState.value = MapUiState(isLoading = true)
            try {
                val snapshot = firestore.collection("artisans").get().await()
                val artisans = snapshot.documents.mapNotNull { doc ->
                    doc.toObject<Artisan>()?.copy(id = doc.id)
                }
                _uiState.value = MapUiState(
                    isLoading = false,
                    artisans = artisans
                )
            } catch (e: Exception) {
                _uiState.value = MapUiState(
                    isLoading = false,
                    error = e.message ?: "Failed to load artisans"
                )
            }
        }
    }
}