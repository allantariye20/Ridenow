
package com.example.mobiledevelopmentapp

import android.Manifest
import android.location.Geocoder
import android.location.Location
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import java.util.Locale

import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat

import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                TaxiHomeScreen()
            }
        }
    }
}

@Composable
fun TaxiHomeScreen() {

    val context = LocalContext.current

    var pickup by remember { mutableStateOf("") }
    var destination by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    var pickupLatitude by remember { mutableStateOf(0.0) }
    var pickupLongitude by remember { mutableStateOf(0.0) }

    val preferences = remember {
        context.getSharedPreferences(
            "RideNowPrefs",
            android.content.Context.MODE_PRIVATE
        )
    }

    val previousRide = preferences.getString("ride", "") ?: ""
    val previousFare = preferences.getString("fare", "") ?: ""
    val previousStatus = preferences.getString("status", "") ?: ""

    val fusedLocationClient = remember {
        LocationServices.getFusedLocationProviderClient(context)
    }

    // Convert GPS coordinates into a readable address
    fun processLocation(location: Location?) {

        if (location == null) {
            isLoading = false
            message = "Location unavailable. Please enter pickup manually."
            return
        }

        val latitude = location.latitude
        val longitude = location.longitude

        pickupLatitude = latitude
        pickupLongitude = longitude

        message = "Finding your address..."

        // Run Geocoder away from the main UI thread
        Thread {

            try {

                val geocoder = Geocoder(
                    context,
                    Locale.getDefault()
                )

                val addresses = geocoder.getFromLocation(
                    latitude,
                    longitude,
                    1
                )

                val detectedAddress =
                    addresses?.firstOrNull()?.getAddressLine(0)

                Handler(Looper.getMainLooper()).post {

                    pickup = detectedAddress
                        ?: "Lat: $latitude, Lon: $longitude"

                    message = "Pickup location detected!"
                    isLoading = false
                }

            } catch (e: Exception) {

                Handler(Looper.getMainLooper()).post {

                    pickup = "Lat: $latitude, Lon: $longitude"

                    message = "GPS detected. Address unavailable."
                    isLoading = false
                }
            }

        }.start()
    }

    // Retrieve current GPS location
    fun getCurrentLocation() {

        isLoading = true
        message = "Detecting your location..."

        try {

            fusedLocationClient.getCurrentLocation(
                Priority.PRIORITY_HIGH_ACCURACY,
                CancellationTokenSource().token
            ).addOnSuccessListener { location ->

                if (location != null) {

                    processLocation(location)

                } else {

                    // Try the last known location as a fallback
                    fusedLocationClient.lastLocation
                        .addOnSuccessListener { lastLocation ->

                            processLocation(lastLocation)
                        }
                        .addOnFailureListener {

                            isLoading = false
                            message = "Location unavailable. Enter pickup manually."
                        }
                }

            }.addOnFailureListener {

                isLoading = false
                message = "Location failed. Enter pickup manually."
            }

        } catch (e: SecurityException) {

            isLoading = false
            message = "Please allow location permission."
        }
    }

    // Request location permissions
    val locationPermissionLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { permissions ->

            val granted =
                permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                        permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true

            if (granted) {
                getCurrentLocation()
            } else {
                message = "Location permission denied. Enter pickup manually."
            }
        }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {

        Text(
            text = "RideNow",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = "Where would you like to go?",
            style = MaterialTheme.typography.titleMedium
        )

        Button(
            onClick = {

                val fineGranted =
                    ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.ACCESS_FINE_LOCATION
                    ) == PackageManager.PERMISSION_GRANTED

                val coarseGranted =
                    ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    ) == PackageManager.PERMISSION_GRANTED

                if (fineGranted || coarseGranted) {

                    getCurrentLocation()

                } else {

                    locationPermissionLauncher.launch(
                        arrayOf(
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                        )
                    )
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !isLoading
        ) {

            Text(
                if (isLoading) "DETECTING LOCATION..."
                else "USE MY CURRENT LOCATION"
            )
        }

        // Pickup can now be entered manually
        OutlinedTextField(
            value = pickup,
            onValueChange = { pickup = it },
            label = { Text("Pickup location") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = false
        )

        OutlinedTextField(
            value = destination,
            onValueChange = { destination = it },
            label = { Text("Destination") },
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {

                if (
                    pickup.isNotBlank() &&
                    destination.isNotBlank()
                ) {

                    val intent = Intent(
                        context,
                        RideSelectionActivity::class.java
                    )

                    intent.putExtra("PICKUP_LOCATION", pickup)
                    intent.putExtra("DESTINATION", destination)

                    intent.putExtra(
                        "PICKUP_LATITUDE",
                        pickupLatitude
                    )

                    intent.putExtra(
                        "PICKUP_LONGITUDE",
                        pickupLongitude
                    )

                    context.startActivity(intent)

                } else {

                    message = "Please enter both locations."
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(55.dp),
            shape = RoundedCornerShape(12.dp)
        ) {

            Text("BOOK A TAXI")
        }

        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium
        )

        if (previousRide.isNotBlank()) {

            HorizontalDivider()

            Text(
                text = "Previous booking",
                style = MaterialTheme.typography.titleMedium
            )

            Text("Ride: $previousRide")
            Text("Fare: $previousFare")
            Text("Status: $previousStatus")
        }
    }
}
