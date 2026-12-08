
package com.example.mobiledevelopmentapp

import android.os.Bundle
import android.content.Intent
import android.net.Uri
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity

class DriverActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_driver)

        // Retrieve saved booking
        val preferences = getSharedPreferences(
            "RideNowPrefs",
            MODE_PRIVATE
        )

        val pickup =
            preferences.getString("pickup", "") ?: ""

        val destination =
            preferences.getString("destination", "") ?: ""

        val selectedRide =
            preferences.getString("ride", "Economy") ?: "Economy"

        val selectedFare =
            preferences.getString("fare", "€15") ?: "€15"

        // Retrieve GPS coordinates
        val pickupLatitude =
            preferences.getString("latitude", null)
                ?.toDoubleOrNull()
                ?: intent.getDoubleExtra("PICKUP_LATITUDE", 0.0)

        val pickupLongitude =
            preferences.getString("longitude", null)
                ?.toDoubleOrNull()
                ?: intent.getDoubleExtra("PICKUP_LONGITUDE", 0.0)

        // Find status TextView
        val statusText = findViewById<TextView>(
            R.id.textView14
        )

        // Display booking information
        fun updateStatus() {

            val status = preferences.getString(
                "status",
                "Driver assigned"
            ) ?: "Driver assigned"

            statusText.text =
                "Status: $status\n" +
                        "Ride: $selectedRide ($selectedFare)\n" +
                        "Pickup: $pickup\n" +
                        "Destination: $destination"
        }

        updateStatus()

        // Cancel ride
        val cancelButton = findViewById<Button>(
            R.id.button2
        )

        cancelButton.setOnClickListener {

            preferences.edit()
                .putString("status", "Cancelled")
                .apply()

            updateStatus()

            cancelButton.isEnabled = false

            Toast.makeText(
                this,
                "Your ride has been cancelled.",
                Toast.LENGTH_SHORT
            ).show()
        }

        // Open pickup location in Google Maps
        val openMapButton = findViewById<Button>(
            R.id.openMapButton
        )

        openMapButton.setOnClickListener {

            if (
                pickupLatitude == 0.0 &&
                pickupLongitude == 0.0
            ) {

                Toast.makeText(
                    this,
                    "Pickup GPS coordinates unavailable. Please use a detected location.",
                    Toast.LENGTH_LONG
                ).show()

            } else {

                val mapUri = Uri.parse(
                    "https://www.google.com/maps/search/?api=1&query=$pickupLatitude%2C$pickupLongitude"
                )

                val mapIntent = Intent(
                    Intent.ACTION_VIEW,
                    mapUri
                )

                try {
                    startActivity(mapIntent)
                } catch (e: Exception) {
                    Toast.makeText(
                        this,
                        "Unable to open Google Maps.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }
}
