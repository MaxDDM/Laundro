package com.example.laundro.reg_and_login.data.impl

import com.example.laundro.reg_and_login.domain.repositories.AccountRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.tasks.await
import com.example.laundro.reg_and_login.domain.repositories.AuthRepository
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AuthRepositoryImpl(private val auth: FirebaseAuth) : AuthRepository() {

    override val currentUser: FirebaseUser?
        get() = auth.currentUser

    override suspend fun register(email: String, password: String): FirebaseUser = withContext(Dispatchers.IO) {
        val result = auth.createUserWithEmailAndPassword(
            email.trim(),
            password
        ).await()

        return@withContext requireNotNull(result.user)
    }

    override suspend fun login(email: String, password: String): FirebaseUser = withContext(Dispatchers.IO) {
        val result = auth.signInWithEmailAndPassword(
            email.trim(),
            password
        ).await()

        return@withContext requireNotNull(result.user)
    }

    override suspend fun loginWithGoogle(googleIdToken: String): FirebaseUser = withContext(Dispatchers.IO) {
        val credential = GoogleAuthProvider.getCredential(
            googleIdToken,
            null
        )

        val result = auth.signInWithCredential(credential).await()

        return@withContext requireNotNull(result.user)
    }

    override suspend fun sendVerificationEmail(): Void? = withContext(Dispatchers.IO) {
        val user = requireNotNull(auth.currentUser)
        user.sendEmailVerification().await()
    }

    override suspend fun isEmailVerified(): Boolean = withContext(Dispatchers.IO) {
        val user = refreshCurrentUser() ?: return@withContext false

        if (!user.isEmailVerified) {
            return@withContext false
        }

        user.getIdToken(true).await()

        return@withContext true
    }

    override suspend fun refreshCurrentUser(): FirebaseUser? = withContext(Dispatchers.IO) {
        auth.currentUser?.reload()?.await()
        return@withContext auth.currentUser
    }

    override suspend fun isUserAuthorized(): Boolean = withContext(Dispatchers.IO) {
        if (auth.currentUser == null) return@withContext false

        return@withContext try {
            val refreshedUser = refreshCurrentUser()
            refreshedUser != null
        } catch (e: Exception) {
            auth.currentUser != null
        }
    }

    override suspend fun resetPassword(): Void? = withContext(Dispatchers.IO) {
        val email = auth.currentUser?.email
        auth.sendPasswordResetEmail(email?.trim() ?: "").await()
    }

    override fun logout() {
        auth.signOut()
    }
}