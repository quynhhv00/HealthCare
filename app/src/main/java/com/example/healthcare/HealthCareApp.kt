package com.example.healthcare

import android.app.Application
import com.google.firebase.FirebaseApp

class HealthCareApp : Application() {
    override fun onCreate() {
        super.onCreate()
        FirebaseApp.initializeApp(this)
        println("✅ FirebaseApp đã được khởi tạo thành công!")
    }
}
