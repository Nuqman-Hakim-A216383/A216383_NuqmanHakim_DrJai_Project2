package com.example.a216383_nuqmanhakim_drjai_project2.data.cloud

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

// ================================================================
// PROJECT 2 - CLOUD (Firebase Firestore)
//
// Room      = PRIVATE full report, only on this phone
// Firestore = PUBLIC anonymous alert, shared with every user
//
// PRIVACY: officer name and badge number are NEVER sent to the cloud.
// Only agency, location, amount and time.
// ================================================================

// One document in the "community_alerts" collection.
// Default values are needed so Firestore can create the object.
//This is the Firestore Database
data class CommunityAlert( //Define the data in here
    val agency: String = "",
    val location: String = "",
    val amount: Long = 0L,
    val timestamp: Long = 0L
)

class KomunitiRepository {

    // lazy = connect to Firebase only when first needed
    private val collection by lazy {
        FirebaseFirestore.getInstance().collection("community_alerts") //Call to the website
    }

    // WRITE: add one anonymous alert
    fun share(
        alert: CommunityAlert,
        onResult: (Boolean) -> Unit
    ) {
        collection.add(alert)
            .addOnSuccessListener { onResult(true) }
            .addOnFailureListener { onResult(false) }
    }

    // READ: real-time listener. Every time ANY user adds an alert,
    // Firestore pushes the new list and the Flow sends it to the ViewModel.
    fun listenAlerts(): Flow<List<CommunityAlert>> = callbackFlow {
        val registration = collection
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .limit(50)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)                     // ViewModel shows the error
                    return@addSnapshotListener
                }
                val alerts = snapshot?.toObjects(CommunityAlert::class.java) ?: emptyList()
                trySend(alerts)
            }
        // when nobody is listening anymore, stop the Firestore listener
        awaitClose { registration.remove() }
    }
}
