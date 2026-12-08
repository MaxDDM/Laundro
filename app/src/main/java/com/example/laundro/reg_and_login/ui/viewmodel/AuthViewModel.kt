package com.example.laundro.reg_and_login.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.liveData
import com.example.laundro.reg_and_login.domain.impl.AuthInteractorImpl
import com.example.laundro.reg_and_login.domain.interactors.AuthInteractor
import com.example.laundro.reg_and_login.ui.utils.Resource
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseUser

class AuthViewModel(private val interactor: AuthInteractor) : ViewModel() {
    fun getCurrentUser(): FirebaseUser? {
        return interactor.getCurrentUser()
    }
    fun register(email: String, password: String): LiveData<Resource<FirebaseUser>> = liveData {
        emit(Resource.Loading())

        try {
            val user = interactor.register(email, password)

            emit(Resource.Success(user))
        } catch (e: Exception) {
            when(e) {
                is FirebaseAuthUserCollisionException -> emit(Resource.Error("Пользователь с таким email уже существует"))
                else -> emit(Resource.Error(e.localizedMessage ?: "Unknown error"))
            }
        }
    }

    fun login(email: String, password: String): LiveData<Resource<FirebaseUser>> = liveData {
        emit(Resource.Loading())

        try {
            val user = interactor.login(email, password)

            emit(Resource.Success(user))
        } catch (e: Exception) {
            when(e) {
                is FirebaseAuthInvalidUserException -> emit(Resource.Error("Нет пользователя с таким email"))
                is FirebaseAuthInvalidCredentialsException -> emit(Resource.Error("Неверный пароль"))
                else -> emit(Resource.Error(e.localizedMessage ?: "Unknown error"))
            }
        }
    }

    fun loginWithGoogle(googleIdToken: String): LiveData<Resource<FirebaseUser>> = liveData {
        emit(Resource.Loading())

        try {
            val user = interactor.loginWithGoogle(googleIdToken)

            emit(Resource.Success(user))
        } catch (e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: "Unknown error"))
        }
    }

    fun sendVerificationEmail(): LiveData<Resource<Boolean>> = liveData {
        emit(Resource.Loading())

        try {
            interactor.sendVerificationEmail()

            emit(Resource.Success(true))

        } catch (e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: "Unknown error"))
        }
    }

    fun isEmailVerified(): LiveData<Resource<Boolean>> = liveData {
        emit(Resource.Loading())

        try {
            val flag = interactor.isEmailVerified()

            emit(Resource.Success(flag))
        } catch(e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: "Unknown error"))
        }
    }

    fun isUserAuthorized(): LiveData<Resource<Boolean>> = liveData {
        emit(Resource.Loading())

        try {
            val flag = interactor.isUserAuthorized()

            emit(Resource.Success(flag))
        } catch(e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: "Unknown error"))
        }
    }

    fun resetPassword(): LiveData<Resource<Boolean>> = liveData {
        emit(Resource.Loading())

        try {
            interactor.resetPassword()

            emit(Resource.Success(true))

        } catch (e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: "Unknown error"))
        }
    }
}