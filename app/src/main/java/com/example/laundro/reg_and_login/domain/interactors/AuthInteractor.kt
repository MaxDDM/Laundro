package com.example.laundro.reg_and_login.domain.interactors

import com.google.firebase.auth.FirebaseUser

interface AuthInteractor {
    fun getCurrentUser(): FirebaseUser?
    suspend fun register(email: String, password: String): FirebaseUser
    suspend fun login(email: String, password: String): FirebaseUser
    suspend fun loginWithGoogle(googleIdToken: String): FirebaseUser
    suspend fun sendVerificationEmail()
    suspend fun isEmailVerified(): Boolean
    suspend fun isUserAuthorized(): Boolean
    suspend fun resetPassword()
    fun logout()
}