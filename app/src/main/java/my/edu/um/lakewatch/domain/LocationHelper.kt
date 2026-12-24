package my.edu.um.lakewatch.domain

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

/** GPS capture for observations (FR2.1) via FusedLocationProviderClient. */
object LocationHelper {
    fun hasPermission(context: Context): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED ||
        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED

    /** Returns the current location, or null if permission is missing / fix unavailable. */
    suspend fun currentLocation(context: Context): Location? {
        if (!hasPermission(context)) return null
        val client = LocationServices.getFusedLocationProviderClient(context)
        return suspendCancellableCoroutine { cont ->
            try {
                client.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, CancellationTokenSource().token)
                    .addOnSuccessListener { cont.resume(it) }
                    .addOnFailureListener { cont.resume(null) }
            } catch (e: SecurityException) {
                cont.resume(null)
            }
        }
    }

    /** Nearest monitoring point by straight-line distance, for auto-selection in the record flow. */
    fun <T> nearest(latitude: Double, longitude: Double, items: List<T>,
                    latOf: (T) -> Double, lngOf: (T) -> Double): T? {
        val here = Location("").apply { this.latitude = latitude; this.longitude = longitude }
        return items.minByOrNull { item ->
            here.distanceTo(Location("").apply { latitude = latOf(item); longitude = lngOf(item) })
        }
    }
}
