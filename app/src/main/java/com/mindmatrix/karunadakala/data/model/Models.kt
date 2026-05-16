package com.mindmatrix.karunadakala.data.model

import com.google.firebase.firestore.DocumentId
import com.google.firebase.Timestamp

data class ArtForm(
    @DocumentId val id: String = "",
    val name: String = "",
    val district: String = "",
    val history: String = "",
    val imageUrl: String = "",
    val thumbnailUrl: String = "",
    val category: String = ""
)

data class Artisan(
    @DocumentId val id: String = "",
    val name: String = "",
    val artFormId: String = "",
    val artFormName: String = "",
    val district: String = "",
    val type: String = "",
    val phone: String = "",
    val bio: String = "",
    val photoUrl: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val location: String = "",
    val experience: String = "",
    val artForm: String = ""
)

data class Event(
    @DocumentId val id: String = "",
    val title: String = "",
    val artFormId: String = "",
    val artFormName: String = "",
    val date: Timestamp? = null,
    val venue: String = "",
    val district: String = "",
    val imageUrl: String = ""
)

data class WorkshopSignup(
    val name: String = "",
    val phone: String = "",
    val artFormInterest: String = "",
    val timestamp: Timestamp? = null
)