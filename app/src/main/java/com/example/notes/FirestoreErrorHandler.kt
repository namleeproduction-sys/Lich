package com.example.notes

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import org.json.JSONArray
import org.json.JSONObject

enum class OperationType(val value: String) {
    CREATE("create"),
    UPDATE("update"),
    DELETE("delete"),
    LIST("list"),
    GET("get"),
    WRITE("write"),
}

fun handleFirestoreError(
    e: Exception,
    operationType: OperationType,
    path: String?,
): Exception {
    if (e is CancellationException) throw e

    val user = try {
        Firebase.auth.currentUser
    } catch (_: Exception) {
        null
    }

    val providersJson = JSONArray()
    user?.providerData?.forEach { info ->
        providersJson.put(
            JSONObject().apply {
                put("providerId", info.providerId)
                put("displayName", info.displayName ?: JSONObject.NULL)
                put("email", info.email ?: JSONObject.NULL)
                put("photoUrl", info.photoUrl?.toString() ?: JSONObject.NULL)
            }
        )
    }

    val authInfoJson = JSONObject().apply {
        put("userId", user?.uid ?: JSONObject.NULL)
        put("email", user?.email ?: JSONObject.NULL)
        put("emailVerified", user?.isEmailVerified ?: false)
        put("isAnonymous", user?.isAnonymous ?: false)
        put("providerInfo", providersJson)
    }

    val payloadJson = JSONObject().apply {
        put("error", e.message ?: e::class.java.simpleName)
        put("operationType", operationType.value)
        put("path", path ?: JSONObject.NULL)
        put("authInfo", authInfoJson)
    }

    Log.e("FirestoreError", payloadJson.toString(), e)
    return e
}
