package kz.kbtu.tableview.data.repository

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kz.kbtu.tableview.domain.model.Booking
import kz.kbtu.tableview.domain.model.Venue
import kz.kbtu.tableview.domain.repository.AuthRepository
import kz.kbtu.tableview.domain.repository.BookingRepository
import kz.kbtu.tableview.presentation.util.dayOffsetToDateString

@OptIn(ExperimentalCoroutinesApi::class)
class FirestoreBookingRepositoryImpl(
    private val db: FirebaseFirestore,
    private val authRepository: AuthRepository,
) : BookingRepository {

    /**
     * My Bookings flow: strictly observes ONLY the currently authenticated user's `users/{uid}/bookings`.
     * Switches/clears automatically when account changes or user logs out.
     */
    override val bookings: Flow<List<Booking>> = authRepository.authState.flatMapLatest { uid ->
        if (uid.isNullOrBlank()) {
            flowOf(emptyList())
        } else {
            db.collection("users")
                .document(uid)
                .collection("bookings")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(Booking::class.java)
                }
        }
    }

    /**
     * Shared table availability flow across ALL users for a specific venue, date, and time.
     */
    override fun getBookedTables(venueId: Int, dayOffset: Int, time: String): Flow<Set<Int>> {
        val targetDate = dayOffsetToDateString(dayOffset)
        return db.collection("venueBookings")
            .whereEqualTo("venueId", venueId)
            .whereEqualTo("bookingDate", targetDate)
            .whereEqualTo("time", time)
            .snapshots()
            .map { snapshot ->
                snapshot.documents.mapNotNull { doc ->
                    doc.getLong("tableNumber")?.toInt()
                }.toSet()
            }
    }

    override suspend fun createBooking(
        venue: Venue,
        dayOffset: Int,
        time: String,
        guests: Int,
        tableNumber: Int?,
    ): Booking {
        val uid = authRepository.currentUserId
        if (uid.isNullOrBlank()) {
            throw IllegalStateException("User is not authenticated. Please sign in to book a table.")
        }

        val bookingDate = dayOffsetToDateString(dayOffset)
        val userBookingsCol = db.collection("users").document(uid).collection("bookings")
        val userDocRef = userBookingsCol.document()
        val bookingId = userDocRef.id

        val booking = Booking(
            id = bookingId,
            venueId = venue.id,
            venueName = venue.name,
            categoryName = venue.category.name,
            dayOffset = dayOffset,
            bookingDate = bookingDate,
            time = time,
            guests = guests,
            tableNumber = tableNumber,
        )

        try {
            if (tableNumber != null) {
                val sharedDocId = "${venue.id}_${bookingDate}_${time}_${tableNumber}"
                val sharedDocRef = db.collection("venueBookings").document(sharedDocId)

                // Atomic transaction to enforce double-booking prevention in Firestore
                db.runTransaction { transaction ->
                    val sharedSnap = transaction.get(sharedDocRef)
                    if (sharedSnap.exists()) {
                        throw IllegalStateException("Table #$tableNumber is already reserved for $bookingDate at $time.")
                    }

                    val sharedData = hashMapOf(
                        "venueId" to venue.id,
                        "dayOffset" to dayOffset,
                        "bookingDate" to bookingDate,
                        "time" to time,
                        "tableNumber" to tableNumber,
                        "userId" to uid,
                        "bookingId" to bookingId,
                    )

                    transaction.set(sharedDocRef, sharedData)
                    transaction.set(userDocRef, booking)
                }.await()
            } else {
                userDocRef.set(booking).await()
            }

            Log.d(TAG, "Booking successfully created in Firestore: $bookingId for user $uid")
            return booking
        } catch (e: Exception) {
            Log.e(TAG, "Firestore write error: ${e.message}", e)
            throw e // RETHROW error: No silent fallback to local storage
        }
    }

    override suspend fun cancel(bookingId: String) {
        val uid = authRepository.currentUserId
        if (uid.isNullOrBlank()) {
            throw IllegalStateException("User is not authenticated.")
        }

        val userDocRef = db.collection("users").document(uid).collection("bookings").document(bookingId)
        val userSnap = userDocRef.get().await()
        if (!userSnap.exists()) {
            Log.w(TAG, "Booking $bookingId not found in user's Firestore collection.")
            return
        }

        val booking = userSnap.toObject(Booking::class.java)

        try {
            db.runTransaction { transaction ->
                transaction.delete(userDocRef)
                if (booking != null && booking.tableNumber != null) {
                    val bookingDate = booking.bookingDate.ifBlank { dayOffsetToDateString(booking.dayOffset) }
                    val sharedDocId = "${booking.venueId}_${bookingDate}_${booking.time}_${booking.tableNumber}"
                    val sharedDocRef = db.collection("venueBookings").document(sharedDocId)
                    transaction.delete(sharedDocRef)
                }
            }.await()
            Log.d(TAG, "Booking $bookingId successfully cancelled in Firestore")
        } catch (e: Exception) {
            Log.e(TAG, "Firestore cancel error: ${e.message}", e)
            throw e
        }
    }

    private companion object {
        const val TAG = "FirestoreBookingRepo"
    }
}
