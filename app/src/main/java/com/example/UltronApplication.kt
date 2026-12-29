package com.example

import android.app.Application
import com.google.firebase.FirebaseApp

class UltronApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        FirebaseApp.initializeApp(this)
    }
}
