package kz.kbtu.tableview.domain.model

/**
 * Errors the rest of the app understands. The data layer converts Retrofit/network
 * exceptions into these, so `domain` and `presentation` never import Retrofit.
 * The message is already written for the user and is shown on the Error screen.
 */
open class AppException(message: String, cause: Throwable? = null) : Exception(message, cause)

class NoInternetException(cause: Throwable? = null) :
    AppException("No internet connection. Check Wi-Fi or mobile data and press Retry.", cause)

class ServerException(val code: Int) :
    AppException("The server returned an error ($code). Please try again later.")

class UnknownDataException(cause: Throwable? = null) :
    AppException("Something went wrong while loading the data. Please try again.", cause)

// ---- "Near me" errors ------------------------------------------------------------------

class LocationPermissionException :
    AppException("Location permission is off, so we can't show places near you.")

class LocationUnavailableException(cause: Throwable? = null) :
    AppException("We couldn't find your location. Turn on location (GPS) and try again.", cause)
