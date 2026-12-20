package kz.kbtu.tableview.data.repository

import android.util.Log
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.tasks.await
import kz.kbtu.tableview.domain.repository.AuthRepository
import kz.kbtu.tableview.domain.repository.FavouritesRepository

@OptIn(ExperimentalCoroutinesApi::class)
class FirestoreFavouritesRepositoryImpl(
    private val db: FirebaseFirestore,
    private val authRepository: AuthRepository,
) : FavouritesRepository {

    private val localFavs = MutableStateFlow<Set<Int>>(emptySet())

    override val favouriteIds: Flow<Set<Int>> = authRepository.authState.flatMapLatest { uid ->
        if (uid.isNullOrBlank()) {
            localFavs.asStateFlow()
        } else {
            db.collection("users")
                .document(uid)
                .collection("favourites")
                .snapshots()
                .map { snapshot ->
                    snapshot.documents.mapNotNull { doc ->
                        doc.getLong("venueId")?.toInt() ?: doc.id.toIntOrNull()
                    }.toSet()
                }
                .catch { e ->
                    Log.w(TAG, "Firestore favourites listen error: ${e.message}")
                    emit(localFavs.value)
                }
        }
    }

    override suspend fun toggleFavourite(venueId: Int) {
        val uid = authRepository.currentUserId
        if (uid.isNullOrBlank()) {
            localFavs.update { if (venueId in it) it - venueId else it + venueId }
            return
        }

        localFavs.update { if (venueId in it) it - venueId else it + venueId }

        val docRef = db.collection("users")
            .document(uid)
            .collection("favourites")
            .document(venueId.toString())

        try {
            val doc = docRef.get().await()
            if (doc.exists()) {
                docRef.delete().await()
                Log.d(TAG, "Removed venue $venueId from Firestore favourites for user $uid")
            } else {
                docRef.set(
                    mapOf(
                        "venueId" to venueId,
                        "createdAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
                Log.d(TAG, "Added venue $venueId to Firestore favourites for user $uid")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Firestore save favourite error (Check Firebase Rules): ${e.message}", e)
        }
    }

    private companion object {
        const val TAG = "FirestoreFavouritesRepo"
    }
}
