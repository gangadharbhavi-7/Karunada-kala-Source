package com.mindmatrix.karunadakala.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.toObject
import com.mindmatrix.karunadakala.data.model.ArtForm
import com.mindmatrix.karunadakala.data.model.Event
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

data class HomeUiState(
    val isLoading: Boolean = true,
    val events: List<Event> = emptyList(),
    val featuredArtForms: List<ArtForm> = emptyList(),
    val error: String? = null
)

class HomeViewModel : ViewModel() {

    private val firestore = FirebaseFirestore.getInstance()

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState

    init {
        loadHomeData()
    }

    fun loadHomeData() {
        viewModelScope.launch {
            _uiState.value = HomeUiState(isLoading = true)
            try {
                val eventsSnapshot = firestore.collection("events")
                    .orderBy("date")
                    .limit(5)
                    .get()
                    .await()
                val events = eventsSnapshot.documents.mapNotNull { doc ->
                    doc.toObject<Event>()?.copy(id = doc.id)
                }

                val artFormsSnapshot = firestore.collection("artForms").get().await()
                val artForms = artFormsSnapshot.documents.mapNotNull { doc ->
                    doc.toObject<ArtForm>()?.copy(id = doc.id)
                }

                _uiState.value = HomeUiState(
                    isLoading = false,
                    events = events,
                    featuredArtForms = artForms.take(6)
                )
            } catch (e: Exception) {
                _uiState.value = HomeUiState(
                    isLoading = false,
                    error = e.message ?: "Failed to load data"
                )
            }
        }
    }

    fun seedData() {
        viewModelScope.launch {
            try {
                // Clear existing data
                val existingArtForms = firestore.collection("artForms").get().await()
                for (doc in existingArtForms.documents) {
                    firestore.collection("artForms").document(doc.id).delete().await()
                }

                val existingEvents = firestore.collection("events").get().await()
                for (doc in existingEvents.documents) {
                    firestore.collection("events").document(doc.id).delete().await()
                }

                val existingArtisans = firestore.collection("artisans").get().await()
                for (doc in existingArtisans.documents) {
                    firestore.collection("artisans").document(doc.id).delete().await()
                }

                // Seed Art Forms - ALL using local Android resources
                val artForms = listOf(
                    mapOf(
                        "name" to "Yakshagana",
                        "district" to "Dakshina Kannada",
                        "category" to "Performing Arts",
                        "history" to "Yakshagana is a traditional theater form of Karnataka that combines dance, music, dialogue, costume, make-up, and stage techniques with a unique style and form. It is believed to have originated in the 11th century and is traditionally performed during night hours.",
                        "imageUrl" to "android.resource://com.mindmatrix.karunadakala/drawable/yakshagana",
                        "thumbnailUrl" to "android.resource://com.mindmatrix.karunadakala/drawable/yakshagana"
                    ),
                    mapOf(
                        "name" to "Dollu Kunitha",
                        "district" to "North Karnataka",
                        "category" to "Performing Arts",
                        "history" to "Dollu Kunitha is a famous drum dance of Karnataka. It is primarily performed by the shepherd community. The dance is characterized by vigorous drum beats, rhythmic movements, and colorful costumes. It is often performed during festivals and celebrations.",
                        "imageUrl" to "android.resource://com.mindmatrix.karunadakala/drawable/dollu_kunitha",
                        "thumbnailUrl" to "android.resource://com.mindmatrix.karunadakala/drawable/dollu_kunitha"
                    ),
                    mapOf(
                        "name" to "Kamsale",
                        "district" to "Mysore Region",
                        "category" to "Performing Arts",
                        "history" to "Kamsale is a folk art dedicated to Lord Shiva, performed with cymbals. It combines rhythmic steps, powerful vocals, and instrumental accompaniment. The art form is deeply rooted in the Bhakti movement.",
                        "imageUrl" to "android.resource://com.mindmatrix.karunadakala/drawable/kamsale",
                        "thumbnailUrl" to "android.resource://com.mindmatrix.karunadakala/drawable/kamsale"
                    ),
                    mapOf(
                        "name" to "Mysore Silk Saree",
                        "district" to "Mysore",
                        "category" to "Textile Arts",
                        "history" to "Mysore Silk Saree is a traditional silk weaving art known for its quality, intricate designs, and rich texture. It is produced at the Karnataka Silk Industries Corporation (KSIC) and is a prized possession in every Kannadiga household.",
                        "imageUrl" to "android.resource://com.mindmatrix.karunadakala/drawable/mysore_silk",
                        "thumbnailUrl" to "android.resource://com.mindmatrix.karunadakala/drawable/mysore_silk"
                    ),
                    mapOf(
                        "name" to "Bidriware",
                        "district" to "Bidar",
                        "category" to "Craft Arts",
                        "history" to "Bidriware is a metal handicraft from Bidar, Karnataka. It involves casting an alloy of zinc and copper, then inlaying it with pure silver. The blackened surface contrasts strikingly with the bright silver inlay patterns.",
                        "imageUrl" to "android.resource://com.mindmatrix.karunadakala/drawable/bidriware",
                        "thumbnailUrl" to "android.resource://com.mindmatrix.karunadakala/drawable/bidriware"
                    ),
                    mapOf(
                        "name" to "Channapatna Toys",
                        "district" to "Channapatna",
                        "category" to "Craft Arts",
                        "history" to "Channapatna toys are hand-crafted wooden toys made in the village of Channapatna in Karnataka. The toys are made from soft white wood, painted in bright natural colours, and are known for their distinctive style.",
                        "imageUrl" to "android.resource://com.mindmatrix.karunadakala/drawable/channapatna_toys",
                        "thumbnailUrl" to "android.resource://com.mindmatrix.karunadakala/drawable/channapatna_toys"
                    )
                )

                for (artForm in artForms) {
                    firestore.collection("artForms").add(artForm).await()
                }

                // Seed Events - using local images
                val events = listOf(
                    mapOf(
                        "title" to "Yakshagana Festival 2025",
                        "artFormName" to "Yakshagana",
                        "venue" to "Ravindra Kalakshetra, Bengaluru",
                        "district" to "Bengaluru",
                        "date" to Timestamp.now(),
                        "imageUrl" to "android.resource://com.mindmatrix.karunadakala/drawable/yakshagana"
                    ),
                    mapOf(
                        "title" to "Dollu Kunitha Workshop",
                        "artFormName" to "Dollu Kunitha",
                        "venue" to "Mysore Palace Grounds, Mysore",
                        "district" to "Mysore",
                        "date" to Timestamp.now(),
                        "imageUrl" to "android.resource://com.mindmatrix.karunadakala/drawable/dollu_kunitha"
                    ),
                    mapOf(
                        "title" to "Kamsale Performance",
                        "artFormName" to "Kamsale",
                        "venue" to "Sri Chamundeshwari Temple, Mysore",
                        "district" to "Mysore",
                        "date" to Timestamp.now(),
                        "imageUrl" to "android.resource://com.mindmatrix.karunadakala/drawable/kamsale"
                    ),
                    mapOf(
                        "title" to "Bidriware Exhibition",
                        "artFormName" to "Bidriware",
                        "venue" to "Karnataka Chitrakala Parishath, Bengaluru",
                        "district" to "Bengaluru",
                        "date" to Timestamp.now(),
                        "imageUrl" to "android.resource://com.mindmatrix.karunadakala/drawable/bidriware"
                    )
                )

                for (event in events) {
                    firestore.collection("events").add(event).await()
                }

                // Seed Artisans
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
                        "longitude" to 74.838,
                        "location" to "Dakshina Kannada",
                        "experience" to "20 years",
                        "artForm" to "Yakshagana"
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
                        "longitude" to 75.008,
                        "location" to "Dharwad",
                        "experience" to "15 years",
                        "artForm" to "Dollu Kunitha"
                    ),
                    mapOf(
                        "name" to "Mahadevi",
                        "artFormId" to "",
                        "artFormName" to "Mysore Silk Saree",
                        "district" to "Mysore",
                        "type" to "workshop",
                        "phone" to "+91 98765 43212",
                        "bio" to "Master weaver specializing in traditional Mysore silk sarees. Runs a workshop teaching silk weaving techniques.",
                        "photoUrl" to "",
                        "latitude" to 12.308,
                        "longitude" to 76.653,
                        "location" to "Mysore",
                        "experience" to "25 years",
                        "artForm" to "Mysore Silk Saree"
                    ),
                    mapOf(
                        "name" to "Karim Khan",
                        "artFormId" to "",
                        "artFormName" to "Bidriware",
                        "district" to "Bidar",
                        "type" to "workshop",
                        "phone" to "+91 98765 43213",
                        "bio" to "Master Bidriware craftsman. Trains students in the traditional silver inlay technique.",
                        "photoUrl" to "",
                        "latitude" to 17.914,
                        "longitude" to 77.530,
                        "location" to "Bidar",
                        "experience" to "30 years",
                        "artForm" to "Bidriware"
                    )
                )

                for (artisan in artisans) {
                    firestore.collection("artisans").add(artisan).await()
                }

                // Reload data
                loadHomeData()

                android.util.Log.d("HomeViewModel", "Data seeded successfully!")
            } catch (e: Exception) {
                android.util.Log.e("HomeViewModel", "Error seeding data: ${e.message}", e)
            }
        }
    }
}