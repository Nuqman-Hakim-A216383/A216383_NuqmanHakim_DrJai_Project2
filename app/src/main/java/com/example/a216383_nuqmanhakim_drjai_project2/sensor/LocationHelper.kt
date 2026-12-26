package com.example.a216383_nuqmanhakim_drjai_project2.sensor

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.coroutines.resume

// ================================================================
// PROJECT 2 - HARDWARE SENSOR: GPS
//
// Flow when the user taps "Guna lokasi semasa":
//   1. Check permission (ACCESS_FINE / COARSE_LOCATION)
//   2. If not granted -> ask the user (system dialog)
//   3. FusedLocationProviderClient reads the GPS -> latitude, longitude
//   4. Geocoder turns lat/lng into an address text
//   5. The address is put into the "Lokasi kejadian" field
// ================================================================
object LocationHelper {

    fun hasPermission(context: Context): Boolean {
        val fine = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        return fine || coarse
    }

    // Reads ONE location from the GPS. Returns null if it fails.
    @SuppressLint("MissingPermission") // we always call hasPermission() first
    suspend fun getCurrentLocation(context: Context): Location? {
        val client = LocationServices.getFusedLocationProviderClient(context)
        // Turn the callback (addOnSuccessListener) into a suspend function
        return suspendCancellableCoroutine { cont ->
            client.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
                .addOnSuccessListener { location -> cont.resume(location) }
                .addOnFailureListener { cont.resume(null) }
        }
    }

    // lat/lng -> "Jalan X, Bangi, Selangor (2.92918, 101.77654)". Falls back to coordinates.
    suspend fun toAddress(context: Context, location: Location): String =
        withContext(Dispatchers.IO) {   // Geocoder is slow, keep it off the main thread
            val coordinates = String.format(
                Locale.US, "%.5f, %.5f", location.latitude, location.longitude
            )
            try {
                @Suppress("DEPRECATION")
                val address = Geocoder(context, Locale.getDefault())
                    .getFromLocation(location.latitude, location.longitude, 1)
                    ?.firstOrNull()
                // Build the address from its parts instead of the full line,
                // so places with no street address don't show a Plus Code (e.g. EQ9C+2H)
                val parts = listOfNotNull(
                    address?.thoroughfare,                       // street, e.g. Jalan Reko
                    address?.subLocality ?: address?.locality,   // area, e.g. Kajang
                    address?.adminArea                           // state, e.g. Selangor
                ).distinct()
                // Area name for people + exact latitude/longitude from the GPS sensor
                if (parts.isNotEmpty()) "${parts.joinToString(", ")} ($coordinates)" else coordinates
            } catch (e: Exception) {
                coordinates
            }
        }
}

// Small holder the screen uses: "is it loading?" + "start it"
class GpsLocator(val isLocating: Boolean, val start: () -> Unit)

// Compose helper: handles the permission dialog and the GPS call
@Composable
fun rememberGpsLocator(
    onAddress: (String) -> Unit,
    onError: (String) -> Unit
): GpsLocator {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var locating by remember { mutableStateOf(false) }

    fun readGps() {
        locating = true
        scope.launch {
            val location = LocationHelper.getCurrentLocation(context)
            if (location == null) {
                onError("Lokasi tidak dapat dikesan. Hidupkan GPS dan cuba lagi.")
            } else {
                onAddress(LocationHelper.toAddress(context, location))
            }
            locating = false
        }
    }

    // Opens the system "Allow location?" dialog
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        if (result.values.any { it }) readGps()
        else onError("Kebenaran lokasi ditolak.")
    }

    return GpsLocator(isLocating = locating) {
        if (LocationHelper.hasPermission(context)) {
            readGps()
        } else {
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }
}
