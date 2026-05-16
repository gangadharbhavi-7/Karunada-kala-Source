package com.mindmatrix.karunadakala.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.toObject
import com.mindmatrix.karunadakala.data.model.ArtForm
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

data class ArtFormExplorerUiState(
    val isLoading: Boolean = true,
    val artForms: List<ArtForm> = emptyList(),
    val error: String? = null
)

class ArtFormExplorerViewModel : ViewModel() {

    private val firestore = FirebaseFirestore.getInstance()

    private val _uiState = MutableStateFlow(ArtFormExplorerUiState())
    val uiState: StateFlow<ArtFormExplorerUiState> = _uiState

    init {
        loadArtForms()
    }

    fun loadArtForms() {
        viewModelScope.launch {
            _uiState.value = ArtFormExplorerUiState(isLoading = true)
            try {
                val querySnapshot = firestore.collection("artForms").get().await()
                val artForms = querySnapshot.documents.mapNotNull { doc ->
                    doc.toObject<ArtForm>()?.copy(id = doc.id)
                }
                _uiState.value = ArtFormExplorerUiState(
                    isLoading = false,
                    artForms = artForms
                )
            } catch (e: Exception) {
                _uiState.value = ArtFormExplorerUiState(
                    isLoading = false,
                    error = e.message ?: "Failed to load art forms"
                )
            }
        }
    }
}