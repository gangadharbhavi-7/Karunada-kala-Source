package com.mindmatrix.karunadakala.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.toObject
import com.mindmatrix.karunadakala.data.model.ArtForm
import com.mindmatrix.karunadakala.data.model.Artisan
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

data class ArtFormDetailUiState(
    val isLoading: Boolean = true,
    val artForm: ArtForm? = null,
    val relatedArtisans: List<Artisan> = emptyList(),
    val error: String? = null
)

class ArtFormDetailViewModel(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) : ViewModel() {

    private val _uiState = MutableStateFlow(ArtFormDetailUiState())
    val uiState: StateFlow<ArtFormDetailUiState> = _uiState

    fun loadArtForm(artFormId: String) {
        viewModelScope.launch {
            _uiState.value = ArtFormDetailUiState(isLoading = true)
            try {
                val artFormDoc = firestore.collection("artForms").document(artFormId).get().await()
                val artForm = artFormDoc.toObject<ArtForm>()?.copy(id = artFormDoc.id)

                val artisansSnapshot = firestore.collection("artisans")
                    .whereEqualTo("artFormName", artForm?.name)
                    .get()
                    .await()
                val relatedArtisans = artisansSnapshot.documents.mapNotNull {
                    it.toObject<Artisan>()?.copy(id = it.id)
                }

                _uiState.value = ArtFormDetailUiState(
                    isLoading = false,
                    artForm = artForm,
                    relatedArtisans = relatedArtisans
                )
            } catch (e: Exception) {
                _uiState.value = ArtFormDetailUiState(
                    isLoading = false,
                    error = e.message ?: "Failed to load art form"
                )
            }
        }
    }
}