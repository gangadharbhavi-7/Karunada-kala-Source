package com.mindmatrix.karunadakala.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

data class SeedUiState(
    val isSeeding: Boolean = false,
    val isDone: Boolean = false,
    val error: String? = null
)

class SeedViewModel : ViewModel() {

    private val firestore = FirebaseFirestore.getInstance()

    private val _uiState = MutableStateFlow(SeedUiState())
    val uiState: StateFlow<SeedUiState> = _uiState

    fun seedData() {
        viewModelScope.launch {
            _uiState.value = SeedUiState(isSeeding = true)
            try {
                clearExistingData()
                seedArtForms()
                seedArtisans()
                seedEvents()
                _uiState.value = SeedUiState(isDone = true)
            } catch (e: Exception) {
                Log.e("SeedViewModel", "Error seeding data", e)
                _uiState.value = SeedUiState(error = e.message ?: "Unknown error")
            }
        }
    }

    private suspend fun clearExistingData() {
        try {
            val artForms = firestore.collection("artForms").get().await()
            for (doc in artForms.documents) {
                firestore.collection("artForms").document(doc.id).delete().await()
            }

            val events = firestore.collection("events").get().await()
            for (doc in events.documents) {
                firestore.collection("events").document(doc.id).delete().await()
            }

            val artisans = firestore.collection("artisans").get().await()
            for (doc in artisans.documents) {
                firestore.collection("artisans").document(doc.id).delete().await()
            }
        } catch (e: Exception) {
            Log.w("SeedViewModel", "Error clearing data (might be first time)", e)
        }
    }

    private suspend fun seedArtForms() {
        val artForms = listOf(
            mapOf(
                "name" to "Yakshagana",
                "district" to "Dakshina Kannada",
                "history" to "Yakshagana is a traditional theater form of Karnataka that combines dance, music, dialogue, costume, make-up, and stage techniques with a unique style and form. It is believed to have originated in the 11th century and is traditionally performed during night hours.",
                "category" to "Performing Arts",
                "imageUrl" to "https://upload.wikimedia.org/wikipedia/commons/thumb/4/4c/Yakshagana_Artist.jpg/800px-Yakshagana_Artist.jpg",
                "thumbnailUrl" to "https://upload.wikimedia.org/wikipedia/commons/thumb/4/4c/Yakshagana_Artist.jpg/400px-Yakshagana_Artist.jpg"
            ),
            mapOf(
                "name" to "Dollu Kunitha",
                "district" to "North Karnataka",
                "history" to "Dollu Kunitha is a famous drum dance of Karnataka. It is primarily performed by the shepherd community. The dance is characterized by vigorous drum beats, rhythmic movements, and colorful costumes. It is often performed during festivals and celebrations.",
                "category" to "Performing Arts",
                "imageUrl" to "https://upload.wikimedia.org/wikipedia/commons/thumb/1/1c/Dollu_Kunitha.jpg/800px-Dollu_Kunitha.jpg",
                "thumbnailUrl" to "https://upload.wikimedia.org/wikipedia/commons/thumb/1/1c/Dollu_Kunitha.jpg/400px-Dollu_Kunitha.jpg"
            ),
            mapOf(
                "name" to "Kamsale",
                "district" to "Mysore region",
                "history" to "Kamsale is a folk art dedicated to Lord Shiva, performed with cymbals. It combines rhythmic steps, powerful vocals, and instrumental accompaniment. The art form is deeply rooted in the Bhakti movement.",
                "category" to "Performing Arts",
                "imageUrl" to "",
                "thumbnailUrl" to ""
            )
        )

        for (artForm in artForms) {
            firestore.collection("artForms").add(artForm).await()
        }
    }

    private suspend fun seedArtisans() {
        val artisans = listOf(
            mapOf(
                "name" to "Shivappa",
                "artFormId" to "",
                "artFormName" to "Yakshagana",
                "district" to "Dakshina Kannada",
                "type" to "performance",
                "phone" to "+91 98765 43210",
                "bio" to "Expert Yakshagana artist with 20+ years of experience. Known for his powerful performance and unique style.",
                "photoUrl" to "",
                "latitude" to 12.871,
                "longitude" to 74.838
            ),
            mapOf(
                "name" to "Basavaraj",
                "artFormId" to "",
                "artFormName" to "Dollu Kunitha",
                "district" to "Dharwad",
                "type" to "workshop",
                "phone" to "+91 98765 43211",
                "bio" to "Dollu Kunitha performer and teacher. Conducts workshops for beginners and advanced students.",
                "photoUrl" to "",
                "latitude" to 15.458,
                "longitude" to 75.008
            )
        )

        for (artisan in artisans) {
            firestore.collection("artisans").add(artisan).await()
        }
    }

    private suspend fun seedEvents() {
        val events = listOf(
            mapOf(
                "title" to "Yakshagana Mahotsava 2025",
                "artFormId" to "",
                "artFormName" to "Yakshagana",
                "date" to Timestamp.now(),
                "venue" to "Ravindra Kalakshetra, Bengaluru",
                "district" to "Bengaluru",
                "imageUrl" to "https://upload.wikimedia.org/wikipedia/commons/thumb/4/4c/Yakshagana_Artist.jpg/800px-Yakshagana_Artist.jpg"
            ),
            mapOf(
                "title" to "Dollu Kunitha Workshop",
                "artFormId" to "",
                "artFormName" to "Dollu Kunitha",
                "date" to Timestamp.now(),
                "venue" to "Mysore Palace Grounds, Mysore",
                "district" to "Mysore",
                "imageUrl" to "https://upload.wikimedia.org/wikipedia/commons/thumb/1/1c/Dollu_Kunitha.jpg/800px-Dollu_Kunitha.jpg"
            )
        )

        for (event in events) {
            firestore.collection("events").add(event).await()
        }
    }
}