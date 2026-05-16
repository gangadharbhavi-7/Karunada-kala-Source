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

data class ProfileUiState(
    val isLoading: Boolean = true,
    val artisan: Artisan? = null,
    val error: String? = null
)

class ProfileViewModel : ViewModel() {

    private val firestore = FirebaseFirestore.getInstance()

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState

    fun loadArtisan(artisanId: String) {
        viewModelScope.launch {
            _uiState.value = ProfileUiState(isLoading = true)
            try {
                val doc = firestore.collection("artisans").document(artisanId).get().await()
                val artisan = doc.toObject<Artisan>()?.copy(id = doc.id)
                _uiState.value = ProfileUiState(
                    isLoading = false,
                    artisan = artisan
                )
            } catch (e: Exception) {
                _uiState.value = ProfileUiState(
                    isLoading = false,
                    error = e.message ?: "Failed to load artisan"
                )
            }
        }
    }
}