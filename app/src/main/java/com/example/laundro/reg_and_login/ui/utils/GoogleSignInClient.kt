package com.example.laundro.reg_and_login.ui.utils

import android.app.Activity
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import com.example.laundro.R
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential

class GoogleSignInClient(private val credentialManager: CredentialManager,
                         private val credentialRequest: GetCredentialRequest) {

    suspend fun getIdToken(activity: Activity): String {
        val result = credentialManager.getCredential(
            context = activity,
            request = credentialRequest
        )

        val credential = result.credential

        if (credential !is CustomCredential ||
            credential.type != GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
        ) {
            error("Получен неподдерживаемый тип учётных данных")
        }

        return GoogleIdTokenCredential
            .createFrom(credential.data)
            .idToken
    }
}