package kz.kbtu.tableview.domain.repository

import kz.kbtu.tableview.domain.model.UserLocation

interface LocationRepository {

    /**
     * The user's current approximate location.
     * The caller must already hold the location permission.
     *
     * Throws [kz.kbtu.tableview.domain.model.LocationPermissionException] when the permission is missing
     * and [kz.kbtu.tableview.domain.model.LocationUnavailableException] when no location could be found.
     */
    suspend fun getCurrentLocation(): UserLocation
}
