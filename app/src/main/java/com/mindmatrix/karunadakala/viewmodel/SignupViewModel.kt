package com.mindmatrix.karunadakala.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import com.mindmatrix.karunadakala.data.model.WorkshopSignup
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

data class SignupUiState(
    val name: String = "",
    val phone: String = "",
    val artFormInterest: String = "",
    val isSubmitting: Boolean = false,
    val isSuccess: Boolean = false,
    val error: String? = null
)

class SignupViewModel : ViewModel() {

    private val firestore = FirebaseFirestore.getInstance()

    private val _uiState = MutableStateFlow(SignupUiState())
    val uiState: StateFlow<SignupUiState> = _uiState

    fun onNameChange(name: String) {
        _uiState.value = _uiState.value.copy(name = name, error = null)
    }

    fun onPhoneChange(phone: String) {
        _uiState.value = _uiState.value.copy(phone = phone, error = null)
    }

    fun onArtFormChange(artForm: String) {
        _uiState.value = _uiState.value.copy(artFormInterest = artForm, error = null)
    }

    fun submit() {
        viewModelScope.launch {
            val state = _uiState.value

            if (state.name.isBlank() || state.phone.isBlank() || state.artFormInterest.isBlank()) {
                _uiState.value = state.copy(error = "All fields are required")
                return@launch
            }

            if (state.phone.length < 10) {
                _uiState.value = state.copy(error = "Please enter a valid phone number")
                return@launch
            }

            _uiState.value = state.copy(isSubmitting = true, error = null)

            try {
                val signup = WorkshopSignup(
                    name = state.name,
                    phone = state.phone,
                    artFormInterest = state.artFormInterest,
                    timestamp = Timestamp.now()
                )

                firestore.collection("signups").add(signup).await()

                _uiState.value = state.copy(
                    isSubmitting = false,
                    isSuccess = true
                )
            } catch (e: Exception) {
                _uiState.value = state.copy(
                    isSubmitting = false,
                    error = e.message ?: "Failed to submit"
                )
            }
        }
    }
}