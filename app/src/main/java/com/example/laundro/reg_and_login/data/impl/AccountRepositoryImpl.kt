package com.example.laundro.reg_and_login.data.impl

import com.example.laundro.reg_and_login.domain.repositories.AccountRepository
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.MutableData
import com.google.firebase.database.Transaction
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AccountRepositoryImpl : AccountRepository {
    private val databaseUrl = "https://laundro-8bbff-default-rtdb.europe-west1.firebasedatabase.app/"

    private val users = FirebaseDatabase
        .getInstance(databaseUrl)
        .getReference("users")

    override suspend fun ensureAccount(user: FirebaseUser, name: String) = withContext(Dispatchers.IO) {
        val completion = CompletableDeferred<Unit>()

        users.child(user.uid).runTransaction(
            object : Transaction.Handler {

                override fun doTransaction(
                    currentData: MutableData
                ): Transaction.Result {

                    if (currentData.value == null) {
                        currentData.value = mapOf(
                            "name" to
                                    (name ?: "").take(100)
                        )
                    }

                    return Transaction.success(currentData)
                }

                override fun onComplete(
                    error: DatabaseError?,
                    committed: Boolean,
                    currentData: DataSnapshot?
                ) {
                    when {
                        error != null -> {
                            completion.completeExceptionally(
                                error.toException()
                            )
                        }

                        !committed -> {
                            completion.completeExceptionally(
                                IllegalStateException(
                                    "Не удалось создать профиль"
                                )
                            )
                        }

                        else -> completion.complete(Unit)
                    }
                }
            },
            false
        )

        completion.await()
    }
}