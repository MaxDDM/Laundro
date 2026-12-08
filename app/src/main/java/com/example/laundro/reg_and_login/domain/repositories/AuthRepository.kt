package com.example.laundro.reg_and_login.domain.repositories

import com.google.firebase.auth.FirebaseUser

abstract class AuthRepository {
    abstract val currentUser: FirebaseUser?
    abstract suspend fun register(email: String, password: String): FirebaseUser
    abstract suspend fun login(email: String, password: String): FirebaseUser
    abstract suspend fun loginWithGoogle(googleIdToken: String): FirebaseUser
    abstract suspend fun sendVerificationEmail(): Void?
    abstract suspend fun isEmailVerified(): Boolean
    protected abstract suspend fun refreshCurrentUser(): FirebaseUser?
    abstract suspend fun isUserAuthorized(): Boolean
    abstract suspend fun resetPassword(): Void?
    abstract fun logout()

}