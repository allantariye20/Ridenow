
package com.example.mobiledevelopmentapp

import android.content.Intent
import android.os.Bundle
import android.graphics.Color
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge

class RideSelectionActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContentView(R.layout.activity_ride_selelction)

        // Receive information from MainActivity
        val pickupLocation =
            intent.getStringExtra("PICKUP_LOCATION") ?: ""

        val destination =
            intent.getStringExtra("DESTINATION") ?: ""

        val pickupLatitude =
            intent.getDoubleExtra("PICKUP_LATITUDE", 0.0)

        val pickupLongitude =
            intent.getDoubleExtra("PICKUP_LONGITUDE", 0.0)

        // Find ride options
        val economy = findViewById<TextView>(R.id.textView2)
        val comfort = findViewById<TextView>(R.id.textView4)
        val premium = findViewById<TextView>(R.id.textView6)

        val continueButton =
            findViewById<Button>(R.id.continuebutton)

        var selectedRide = ""
        var selectedFare = ""

        // Economy
        economy.setOnClickListener {

            selectedRide = "Economy"
            selectedFare = "€15"

            economy.setTextColor(Color.BLUE)
            comfort.setTextColor(Color.BLACK)
            premium.setTextColor(Color.BLACK)
        }

        // Comfort
        comfort.setOnClickListener {

            selectedRide = "Comfort"
            selectedFare = "€20"

            comfort.setTextColor(Color.BLUE)
            economy.setTextColor(Color.BLACK)
            premium.setTextColor(Color.BLACK)
        }

        // Premium
        premium.setOnClickListener {

            selectedRide = "Premium"
            selectedFare = "€30"

            premium.setTextColor(Color.BLUE)
            economy.setTextColor(Color.BLACK)
            comfort.setTextColor(Color.BLACK)
        }

        // Continue
        continueButton.setOnClickListener {

            if (selectedRide.isEmpty()) {

                Toast.makeText(
                    this,
                    "Please select a ride.",
                    Toast.LENGTH_SHORT
                ).show()

                return@setOnClickListener
            }

            // Persistent local storage
            val preferences = getSharedPreferences(
                "RideNowPrefs",
                MODE_PRIVATE
            )

            preferences.edit()
                .putString("pickup", pickupLocation)
                .putString("destination", destination)
                .putString("ride", selectedRide)
                .putString("fare", selectedFare)
                .putString("status", "Driver assigned")
                .putString("latitude", pickupLatitude.toString())
                .putString("longitude", pickupLongitude.toString())
                .putLong("bookingTime", System.currentTimeMillis())
                .apply()

            // Navigate to DriverActivity
            val driverIntent = Intent(
                this,
                DriverActivity::class.java
            )

            driverIntent.putExtra("PICKUP_LOCATION", pickupLocation)
            driverIntent.putExtra("DESTINATION", destination)
            driverIntent.putExtra("PICKUP_LATITUDE", pickupLatitude)
            driverIntent.putExtra("PICKUP_LONGITUDE", pickupLongitude)
            driverIntent.putExtra("RIDE", selectedRide)
            driverIntent.putExtra("FARE", selectedFare)

            startActivity(driverIntent)
        }
    }
}
