package com.example.laundro.reg_and_login.di

import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import com.example.laundro.reg_and_login.data.impl.AccountRepositoryImpl
import com.example.laundro.reg_and_login.data.impl.AuthRepositoryImpl
import com.example.laundro.reg_and_login.domain.impl.AuthInteractorImpl
import com.example.laundro.reg_and_login.domain.interactors.AuthInteractor
import com.example.laundro.reg_and_login.domain.repositories.AccountRepository
import com.example.laundro.reg_and_login.domain.repositories.AuthRepository
import com.example.laundro.reg_and_login.ui.utils.GoogleSignInClient
import com.example.laundro.reg_and_login.ui.viewmodel.AuthViewModel
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.firebase.auth.FirebaseAuth
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val regAndLoginModule = module {

    single {
        FirebaseAuth.getInstance()
    }

    single<AuthRepository> {
        AuthRepositoryImpl(get())
    }

    single<AccountRepository> {
        AccountRepositoryImpl()
    }

    single<AuthInteractor> {
        AuthInteractorImpl(get())
    }

    viewModel {
        AuthViewModel(get())
    }

    single { CredentialManager.create(androidContext()) }

    factory {
        GetSignInWithGoogleOption.Builder(
            serverClientId = androidContext().getString(com.example.laundro.R.string.default_web_client_id)
        ).build()
    }

    factory {
        GetCredentialRequest.Builder()
            .addCredentialOption(get<GetSignInWithGoogleOption>())
            .build()
    }

    single { GoogleSignInClient(get(), get()) }
}