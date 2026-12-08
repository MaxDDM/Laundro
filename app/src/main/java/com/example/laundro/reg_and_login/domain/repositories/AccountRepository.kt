package com.example.laundro.reg_and_login.domain.repositories

import com.google.firebase.auth.FirebaseUser

interface AccountRepository {
    suspend fun ensureAccount(user: FirebaseUser, name: String)
}