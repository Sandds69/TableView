package kz.kbtu.tableview.data.analytics

import android.os.Bundle
import com.google.firebase.analytics.FirebaseAnalytics

class AnalyticsHelper(
    private val analytics: FirebaseAnalytics,
) {

    fun logScreenView(screenName: String) {
        val bundle = Bundle().apply {
            putString(FirebaseAnalytics.Param.SCREEN_NAME, screenName)
        }
        analytics.logEvent(FirebaseAnalytics.Event.SCREEN_VIEW, bundle)
    }

    fun logBookingCreated(venueName: String, guests: Int) {
        val bundle = Bundle().apply {
            putString("venue_name", venueName)
            putInt("guests", guests)
        }
        analytics.logEvent("booking_created", bundle)
    }

    fun logBookingCancelled(venueId: Int) {
        val bundle = Bundle().apply {
            putInt("venue_id", venueId)
        }
        analytics.logEvent("booking_cancelled", bundle)
    }

    fun logFavouriteToggled(venueId: Int, isFavourite: Boolean) {
        val bundle = Bundle().apply {
            putInt("venue_id", venueId)
            putBoolean("is_favourite", isFavourite)
        }
        analytics.logEvent("favourite_toggled", bundle)
    }
}
