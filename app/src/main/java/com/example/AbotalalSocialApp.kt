package com.example

import android.app.Application
import com.example.data.local.PreferencesRepository
import com.google.firebase.firestore.FirebaseFirestore

class AbotalalSocialApp : Application() {
    val firestoreDatabaseId: String by lazy {
        getString(R.string.firestore_database_id)
    }

    val firestore: FirebaseFirestore by lazy {
        FirebaseFirestore.getInstance(firestoreDatabaseId)
    }

    val preferencesRepository: PreferencesRepository by lazy {
        PreferencesRepository(this)
    }
}
