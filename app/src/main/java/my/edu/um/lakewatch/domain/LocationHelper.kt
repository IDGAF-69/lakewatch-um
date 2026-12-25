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

    /**
     * Returns the current location, or null if permission is missing / fix
     * unavailable / no fix within [timeoutMs] (default 10 s, so the record
     * form never hangs waiting for GPS under tree cover).
     */
    suspend fun currentLocation(context: Context, timeoutMs: Long = 10_000): Location? {
        if (!hasPermission(context)) return null
        val client = LocationServices.getFusedLocationProviderClient(context)
        val tokenSource = CancellationTokenSource()
        return try {
            kotlinx.coroutines.withTimeoutOrNull(timeoutMs) {
                suspendCancellableCoroutine { cont ->
                    cont.invokeOnCancellation { tokenSource.cancel() }
                    try {
                        client.getCurrentLocation(
                            Priority.PRIORITY_HIGH_ACCURACY, tokenSource.token)
                            .addOnSuccessListener { if (cont.isActive) cont.resume(it) }
                            .addOnFailureListener { if (cont.isActive) cont.resume(null) }
                    } catch (e: SecurityException) {
                        if (cont.isActive) cont.resume(null)
                    }
                }
            }
        } catch (e: Exception) {
            null
        }
    }

    /** Nearest monitoring point by straight-line distance, for auto-selection in the record flow. */
    fun <T> nearest(lat: Double, lng: Double, items: List<T>,
                    latOf: (T) -> Double, lngOf: (T) -> Double): T? {
        val here = Location("").apply { latitude = lat; longitude = lng }
        return items.minByOrNull { item ->
            here.distanceTo(Location("").apply { latitude = latOf(item); longitude = lngOf(item) })
        }
    }
}
