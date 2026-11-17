package kz.kbtu.tableview.data.location

import android.content.Context
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout
import kz.kbtu.tableview.domain.model.AppException
import kz.kbtu.tableview.domain.model.LocationPermissionException
import kz.kbtu.tableview.domain.model.LocationUnavailableException
import kz.kbtu.tableview.domain.model.UserLocation
import kz.kbtu.tableview.domain.repository.LocationRepository

/** Asks Google's Fused Location client for one fresh, approximate position. */
class LocationRepositoryImpl(
    context: Context,
) : LocationRepository {

    private val client = LocationServices.getFusedLocationProviderClient(context.applicationContext)

    override suspend fun getCurrentLocation(): UserLocation {
        val cancelSource = CancellationTokenSource()
        return try {
            // Balanced power = "city block" accuracy, which is all ACCESS_COARSE_LOCATION gives anyway.
            val location = withTimeout(LOCATION_TIMEOUT_MS) {
                client.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, cancelSource.token).await()
            } ?: throw LocationUnavailableException() // null = location is switched off / no fix
            UserLocation(location.latitude, location.longitude)
        } catch (e: TimeoutCancellationException) {
            // Must be caught BEFORE CancellationException: a timeout is an error, not a real cancel.
            throw LocationUnavailableException(e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: AppException) {
            throw e
        } catch (e: SecurityException) {
            throw LocationPermissionException() // permission was revoked while the app was open
        } catch (e: Exception) {
            throw LocationUnavailableException(e)
        } finally {
            cancelSource.cancel() // stop the request if we are cancelled or finished early
        }
    }

    private companion object {
        const val LOCATION_TIMEOUT_MS = 10_000L
    }
}
