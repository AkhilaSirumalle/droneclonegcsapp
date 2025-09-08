//////////package com.example.dronegcspoc.ui
//////////
//////////import androidx.compose.foundation.layout.fillMaxSize
//////////import androidx.compose.runtime.Composable
//////////import androidx.compose.runtime.MutableState
//////////import androidx.compose.runtime.mutableStateOf
//////////import androidx.compose.runtime.remember
//////////import androidx.compose.ui.Modifier
//////////import androidx.compose.ui.graphics.Color
//////////import com.google.android.gms.maps.CameraUpdateFactory
//////////import com.google.android.gms.maps.model.CameraPosition
//////////import com.google.android.gms.maps.model.LatLng
//////////import com.google.maps.android.compose.GoogleMap
//////////import com.google.maps.android.compose.Marker
//////////import com.google.maps.android.compose.MarkerState
//////////import com.google.maps.android.compose.Polygon
//////////import com.google.maps.android.compose.rememberCameraPositionState
//////////import kotlinx.coroutines.CoroutineScope
//////////import kotlinx.coroutines.Dispatchers
//////////import kotlinx.coroutines.launch
//////////import androidx.compose.runtime.getValue
//////////import androidx.compose.runtime.setValue
//////////
//////////
//////////
//////////@Composable
//////////fun GcsMap(
//////////    drone: MutableState<`DronePose`>,
//////////    waypoints: MutableState<List<LatLng>>,
//////////    geofence: MutableState<List<LatLng>>,
//////////    hasLocationPermission: Boolean
//////////) {
//////////    val cameraPositionState = rememberCameraPositionState {
//////////        position = CameraPosition.fromLatLngZoom(LatLng(drone.value.lat, drone.value.lng), 16f)
//////////    }
//////////
//////////    var markerPosition by remember { mutableStateOf<LatLng?>(null) }
//////////
//////////    GoogleMap(
//////////        modifier = Modifier.fillMaxSize(),
//////////        cameraPositionState = cameraPositionState,
//////////        onMapClick = { latLng ->
//////////            markerPosition = latLng
//////////
//////////            // Animate camera to clicked point
//////////            CoroutineScope(Dispatchers.Main).launch {
//////////                cameraPositionState.animate(
//////////                    CameraUpdateFactory.newLatLngZoom(latLng, 18f),
//////////                    1000
//////////                )
//////////            }
//////////        }
//////////    ) {
//////////        // Drone marker
//////////        Marker(
//////////            state = MarkerState(position = LatLng(drone.value.lat, drone.value.lng)),
//////////            title = "Drone"
//////////        )
//////////
//////////        // User clicked marker
//////////        markerPosition?.let {
//////////            Marker(
//////////                state = MarkerState(position = it),
//////////                title = "Clicked Point"
//////////            )
//////////        }
//////////
//////////        // Waypoints
//////////        waypoints.value.forEachIndexed { idx, wp ->
//////////            Marker(
//////////                state = MarkerState(position = wp),
//////////                title = "WP ${idx + 1}"
//////////            )
//////////        }
//////////
//////////        // Geofence Polygon
//////////        if (geofence.value.isNotEmpty()) {
//////////            Polygon(
//////////                points = geofence.value,
//////////                strokeColor = Color.Red,
//////////                fillColor = Color(0x2200FF00)
//////////            )
//////////        }
//////////    }
//////////}
////////package com.example.dronegcspoc.ui
////////
////////import androidx.compose.foundation.layout.fillMaxSize
////////import androidx.compose.runtime.*
////////import androidx.compose.ui.Modifier
////////import com.google.android.gms.maps.model.CameraPosition
////////import com.google.android.gms.maps.model.LatLng
////////import com.google.maps.android.compose.*
////////
////////@Composable
////////fun GcsMap() {
////////    // Store all clicked points
////////    var points by remember { mutableStateOf(listOf<LatLng>()) }
////////
////////    val cameraPositionState = rememberCameraPositionState {
////////        position = CameraPosition.fromLatLngZoom(LatLng(17.385, 78.486), 14f)
////////    }
////////
////////    GoogleMap(
////////        modifier = Modifier.fillMaxSize(),
////////        cameraPositionState = cameraPositionState,
////////        onMapClick = { latLng ->
////////            // Add the new point to the list
////////            points = points + latLng
////////        }
////////    ) {
////////        // Draw all markers
////////        points.forEach { point ->
////////            Marker(
////////                state = MarkerState(position = point),
////////                title = "Marker"
////////            )
////////        }
////////
////////        // Draw line between consecutive points
////////        if (points.size > 1) {
////////            Polyline(points = points)
////////        }
////////    }
////////}
//////package com.example.dronegcspoc.ui
//////
//////import androidx.compose.foundation.layout.fillMaxSize
//////import androidx.compose.runtime.*
//////import androidx.compose.ui.Modifier
//////import com.google.android.gms.maps.model.CameraPosition
//////import com.google.android.gms.maps.model.LatLng
//////import com.google.maps.android.compose.*
//////
//////@Composable
//////fun GcsMap() {
//////    var points by remember { mutableStateOf(listOf<LatLng>()) }
//////
//////    val cameraPositionState = rememberCameraPositionState {
//////        position = CameraPosition.fromLatLngZoom(LatLng(17.385, 78.486), 14f)
//////    }
//////
//////    GoogleMap(
//////        modifier = Modifier.fillMaxSize(),
//////        cameraPositionState = cameraPositionState,
//////        onMapClick = { latLng ->
//////            // Check if click is near an existing marker
//////            val existingMarker = points.find { isNear(it, latLng) }
//////
//////            if (existingMarker != null) {
//////                // Close loop by connecting last marker to this one
//////                points = points + existingMarker
//////            } else {
//////                // Add new marker
//////                points = points + latLng
//////            }
//////        }
//////    ) {
//////        // Draw markers
//////        points.distinct().forEach { point ->
//////            Marker(
//////                state = MarkerState(position = point),
//////                title = "Marker"
//////            )
//////        }
//////
//////        // Draw polyline (connect markers in order)
//////        if (points.size > 1) {
//////            Polyline(points = points)
//////        }
//////    }
//////}
//////
///////**
////// * Helper: check if two LatLng are close enough (within ~15 meters)
////// */
//////private fun isNear(p1: LatLng, p2: LatLng): Boolean {
//////    val threshold = 0.00015  // ~15 meters tolerance
//////    return (kotlin.math.abs(p1.latitude - p2.latitude) < threshold &&
//////            kotlin.math.abs(p1.longitude - p2.longitude) < threshold)
//////}
//////
////package com.example.dronegcspoc.ui
////
////import androidx.compose.foundation.layout.fillMaxSize
////import androidx.compose.runtime.*
////import androidx.compose.ui.Modifier
////import com.google.android.gms.maps.model.CameraPosition
////import com.google.android.gms.maps.model.LatLng
////import com.google.maps.android.compose.*
////
////@Composable
////fun GcsMap() {
////    var points by remember { mutableStateOf(listOf<LatLng>()) }
////    var polygonClosed by remember { mutableStateOf(false) }
////
////    val cameraPositionState = rememberCameraPositionState {
////        position = CameraPosition.fromLatLngZoom(LatLng(17.385, 78.486), 14f)
////    }
////
////    GoogleMap(
////        modifier = Modifier.fillMaxSize(),
////        cameraPositionState = cameraPositionState,
////        onMapClick = { latLng ->
////            if (polygonClosed) return@GoogleMap // ignore taps once closed
////
////            // Check if user tapped near first point to close shape
////            if (points.isNotEmpty() && isNear(points.first(), latLng) && points.size > 2) {
////                // Close polygon by repeating first point
////                points = points + points.first()
////                polygonClosed = true
////            } else {
////                // Add new waypoint
////                points = points + latLng
////            }
////        }
////    ) {
////        // Markers
////        points.distinct().forEach { point ->
////            Marker(
////                state = MarkerState(position = point),
////                title = "Marker"
////            )
////        }
////
////        // Path lines while planning
////        if (points.size > 1 && !polygonClosed) {
////            Polyline(points = points)
////        }
////
////        // Closed polygon
////        if (polygonClosed && points.size > 2) {
////            Polygon(
////                points = points,
//////                fillColor = 0x3300FF00,   // semi-transparent green fill
//////                strokeColor = 0xFF00FF00.toInt(), // green border
//////                strokeWidth = 4f
////            )
////        }
////    }
////}
////
/////**
//// * Helper to check if two points are "close" (~15 meters)
//// */
////private fun isNear(p1: LatLng, p2: LatLng): Boolean {
////    val threshold = 0.00015 // ~15 meters
////    return (kotlin.math.abs(p1.latitude - p2.latitude) < threshold &&
////            kotlin.math.abs(p1.longitude - p2.longitude) < threshold)
////}
////
//package com.example.dronegcspoc.ui
//
//import androidx.compose.foundation.layout.fillMaxSize
//import androidx.compose.runtime.*
//import androidx.compose.ui.Modifier
//import com.google.android.gms.maps.model.CameraPosition
//import com.google.android.gms.maps.model.LatLng
//import com.google.maps.android.compose.*
//
//@Composable
//fun GcsMap() {
//    var points by remember { mutableStateOf(listOf<LatLng>()) }
//    var polygonClosed by remember { mutableStateOf(false) }
//
//    val cameraPositionState = rememberCameraPositionState {
//        position = CameraPosition.fromLatLngZoom(LatLng(17.385, 78.486), 14f)
//    }
//
//    GoogleMap(
//        modifier = Modifier.fillMaxSize(),
//        cameraPositionState = cameraPositionState,
//        onMapClick = { latLng ->
//            if (!polygonClosed) {
//                points = points + latLng
//            }
//        }
//    ) {
//        // Markers
//        points.forEachIndexed { index, point ->
//            Marker(
//                state = MarkerState(position = point),
//                title = "Marker ${index + 1}",
//                onClick = {
//                    if (points.size > 1 && !polygonClosed) {
//                        val last = points.last()
//
//                        // If clicked marker = first point → close polygon
//                        if (point == points.first() && points.size > 2) {
//                            points = points + point
//                            polygonClosed = true
//                        } else if (point != last) {
//                            // Otherwise connect to clicked marker
//                            points = points + point
//                        }
//                    }
//                    true
//                }
//            )
//        }
//
//        // Draw polyline (path)
//        if (points.size > 1 && !polygonClosed) {
//            Polyline(points = points)
//        }
//
//        // Draw polygon once closed
//        if (polygonClosed && points.size > 2) {
//            Polygon(
//                points = points,
////                fillColor = 0x3300FF00,   // semi-transparent green
////                strokeColor = 0xFF00FF00.toInt(),
////                strokeWidth = 4f
//            )
//        }
//    }
//}
//
package com.example.dronegcspoc.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*

@Composable
fun GcsMap() {
    var points by remember { mutableStateOf(listOf<LatLng>()) }
    var polygonClosed by remember { mutableStateOf(false) }

    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(LatLng(17.385, 78.486), 14f)
    }

    GoogleMap(
        modifier = Modifier.fillMaxSize(),
        cameraPositionState = cameraPositionState,
        onMapClick = { latLng ->
            if (!polygonClosed) {
                points = points + latLng
            }
        }
    ) {
        // Markers
        points.forEachIndexed { index, point ->
            Marker(
                state = MarkerState(position = point),
                title = "Marker ${index + 1}",
                onClick = {
                    if (points.size > 1 && !polygonClosed) {
                        val last = points.last()

                        // If clicked marker = first point → close polygon
                        if (point == points.first() && points.size > 2) {
                            points = points + point
                            polygonClosed = true
                        } else if (point != last) {
                            // Otherwise connect to clicked marker
                            points = points + point
                        }
                    }
                    true
                }
            )
        }

        // Always draw polyline (whether open or closed)
        if (points.size > 1) {
            Polyline(
                points = points,
//                color = 0xFF000000.toInt(), // black outline
                width = 4f
            )
        }
    }
}

