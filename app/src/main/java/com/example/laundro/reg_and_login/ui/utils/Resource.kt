package com.example.laundro.reg_and_login.ui.utils

import com.google.firebase.auth.FirebaseUser

sealed class Resource<out T>(
    val data: T? = null,
    val message: String? = null
) {
    class Loading<T>(data: T? = null) : Resource<T>(data)
    class Success<T>(data: T) : Resource<T>(data)
    class Error<T>(message: String?) : Resource<T>(null, message)
}