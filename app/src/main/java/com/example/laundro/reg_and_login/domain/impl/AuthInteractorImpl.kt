package com.example.laundro.reg_and_login.domain.impl

import com.example.laundro.reg_and_login.data.impl.AuthRepositoryImpl
import com.example.laundro.reg_and_login.domain.interactors.AuthInteractor
import com.example.laundro.reg_and_login.domain.repositories.AuthRepository
import com.google.firebase.auth.FirebaseUser

class AuthInteractorImpl(private val repository: AuthRepository) : AuthInteractor {
    override fun getCurrentUser(): FirebaseUser? {
        return repository.currentUser
    }

    override suspend fun register(email: String, password: String): FirebaseUser {
        return repository.register(email, password)
    }

    override suspend fun login(email: String, password: String): FirebaseUser {
        return repository.login(email, password)
    }

    override suspend fun loginWithGoogle(googleIdToken: String): FirebaseUser {
        return repository.loginWithGoogle(googleIdToken)
    }

    override suspend fun sendVerificationEmail() {
        repository.sendVerificationEmail()
    }

    override suspend fun isEmailVerified(): Boolean {
        return repository.isEmailVerified()
    }

    override suspend fun isUserAuthorized(): Boolean {
        return repository.isUserAuthorized()
    }

    override suspend fun resetPassword() {
        repository.resetPassword()
    }

    override fun logout() {
        repository.logout()
    }
}