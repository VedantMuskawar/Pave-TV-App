package com.pave.tvdashboard

import android.app.Application
import com.google.firebase.FirebaseApp

/**
 * Custom Application class for Firebase initialization
 * This ensures Firebase is initialized when the app starts
 */
class FirebaseInit : Application() {
    
    override fun onCreate() {
        super.onCreate()
        
        // Initialize Firebase
        FirebaseApp.initializeApp(this)
        
        // You can add additional Firebase initialization here
        // For example:
        // FirebaseAuth.getInstance()
        // FirebaseFirestore.getInstance()
    }
}
