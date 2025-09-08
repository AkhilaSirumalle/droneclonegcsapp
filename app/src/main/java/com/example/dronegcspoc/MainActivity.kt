package com.example.dronegcspoc

import android.Manifest
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import com.example.dronegcspoc.ui.theme.DRONEGCSPOCTheme
import com.example.dronegcspoc.ui.GcsMap
import com.google.android.gms.maps.MapsInitializer

class MainActivity : ComponentActivity() {

    private val hasPermission = mutableStateOf(false)

    private val requestLocation = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val fine = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true
        val coarse = grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        hasPermission.value = fine || coarse
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // ✅ Initialize Maps SDK
        MapsInitializer.initialize(applicationContext)

        setContent {
            DRONEGCSPOCTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    if (hasPermission.value) {
                        // ✅ Call simplified GcsMap (no predefined points)
                        GcsMap()
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        askLocationPermissions()
    }

    private fun askLocationPermissions() {
        requestLocation.launch(
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        )
    }
}
