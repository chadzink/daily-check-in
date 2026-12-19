package com.dailycheckin.android.data.remote

import com.google.android.gms.tasks.Tasks
import com.google.firebase.auth.FirebaseAuth
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Attaches the active Firebase user's ID token as an Authorization Bearer header.
 * Signs out stale sessions when token refresh fails due to an invalid/revoked token.
 */
@Singleton
class AuthInterceptor @Inject constructor(
    private val firebaseAuth: FirebaseAuth
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val currentUser = firebaseAuth.currentUser ?: return chain.proceed(original)

        val token = try {
            Tasks.await(currentUser.getIdToken(false)).token
        } catch (e: Exception) {
            val message = e.message.orEmpty()
            if (isInvalidTokenMessage(message)) {
                firebaseAuth.signOut()
            }
            null
        }

        val request = if (!token.isNullOrBlank()) {
            original.newBuilder()
                .header("Authorization", "Bearer $token")
                .build()
        } else {
            original
        }
        return chain.proceed(request)
    }

    private fun isInvalidTokenMessage(message: String): Boolean {
        return INVALID_TOKEN_MARKERS.any { message.contains(it, ignoreCase = true) }
    }

    companion object {
        private val INVALID_TOKEN_MARKERS = listOf(
            "INVALID_REFRESH_TOKEN",
            "TOKEN_EXPIRED",
            "USER_TOKEN_EXPIRED",
            "USER_NOT_FOUND",
            "INVALID_USER_TOKEN"
        )
    }
}
