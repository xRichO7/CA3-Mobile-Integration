package com.example.marsphotos

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.marsphotos.ui.MarsPhotosApp

private const val TAG = "SmartPantry"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(TAG, "onCreate: Smart Pantry & Meal Prep Manager started")
        enableEdgeToEdge()
        setContent {
            MarsPhotosApp()
        }
    }

    override fun onResume() {
        super.onResume()
        Log.d(TAG, "onResume: Pantry UI active")
    }
}