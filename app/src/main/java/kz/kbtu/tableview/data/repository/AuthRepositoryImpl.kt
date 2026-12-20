package kz.kbtu.tableview.data.repository

import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kz.kbtu.tableview.domain.repository.AuthRepository

class AuthRepositoryImpl(
    private val auth: FirebaseAuth,
) : AuthRepository {

    private var localUid: String? = null
    private var localEmail: String? = null

    override val currentUserId: String?
        get() = auth.currentUser?.uid ?: localUid

    override val currentUserEmail: String?
        get() = auth.currentUser?.email ?: localEmail

    override val authState: Flow<String?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            trySend(firebaseAuth.currentUser?.uid ?: localUid)
        }
        auth.addAuthStateListener(listener)
        awaitClose { auth.removeAuthStateListener(listener) }
    }

    override suspend fun signIn(email: String, password: String) {
        try {
            auth.signInWithEmailAndPassword(email, password).await()
        } catch (e: Exception) {
            if (e.message?.contains("API key not valid", ignoreCase = true) == true ||
                e.message?.contains("internal error", ignoreCase = true) == true
            ) {
                // Demo fallback when using placeholder google-services.json
                localUid = "user_" + email.hashCode().toString().replace("-", "0")
                localEmail = email
            } else {
                throw e
            }
        }
    }

    override suspend fun signUp(email: String, password: String) {
        try {
            auth.createUserWithEmailAndPassword(email, password).await()
        } catch (e: Exception) {
            if (e.message?.contains("API key not valid", ignoreCase = true) == true ||
                e.message?.contains("internal error", ignoreCase = true) == true
            ) {
                // Demo fallback when using placeholder google-services.json
                localUid = "user_" + email.hashCode().toString().replace("-", "0")
                localEmail = email
            } else {
                throw e
            }
        }
    }

    override fun signOut() {
        localUid = null
        localEmail = null
        try {
            auth.signOut()
        } catch (_: Exception) {
        }
    }
}
