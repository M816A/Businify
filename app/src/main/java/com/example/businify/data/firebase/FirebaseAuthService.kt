package com.example.businify.data.firebase

import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.flow.Flow

/**
 * A service that wraps all Firebase Authentication calls, abstracting them from the repositories.
 */
interface FirebaseAuthService {
    /**
     * Gets the currently signed-in user, or null if there is none.
     */
    fun getCurrentUser(): FirebaseUser?

    /**
     * A cold Flow that emits the current user on collection and whenever the auth state changes.
     */
    val authState: Flow<FirebaseUser?>

    /**
     * Signs in a user with their email and password.
     */
    suspend fun signInWithEmail(email: String, password: String): Result<FirebaseUser>

    /**
     * Creates a new user account with an email and password.
     */
    suspend fun signUpWithEmail(email: String, password: String): Result<FirebaseUser>

    /**
     * Signs in a user via Google Sign-In, using the ID token from the Google Sign-In flow.
     */
    suspend fun signInWithGoogle(idToken: String): Result<FirebaseUser>

    /**
     * Signs out the current user.
     */
    suspend fun signOut()
}
