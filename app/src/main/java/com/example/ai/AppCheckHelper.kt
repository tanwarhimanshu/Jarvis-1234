package com.example.ai

import android.content.Context
import android.content.Intent
import android.util.Log
import com.example.BuildConfig
import com.google.firebase.FirebaseApp
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import com.google.firebase.appcheck.playintegrity.PlayIntegrityAppCheckProviderFactory
import com.google.firebase.appcheck.recaptcha.RecaptchaAppCheckProviderFactory

private const val TAG = "AppCheckInit"

// App Check contract keys defined by Firebase SDK and runtime harness.
private const val DEBUG_TOKEN_EXTRA = "FIREBASE_APPCHECK_DEBUG_TOKEN"
private const val DEBUG_STORE_PREFIX = "com.google.firebase.appcheck.debug.store."
private const val DEBUG_SECRET_KEY = "com.google.firebase.appcheck.debug.DEBUG_SECRET"
private const val RECAPTCHA_SITE_KEY_RES = "recaptcha_site_key"

data class AppCheckDiagnostics(
    val initialized: Boolean = false,
    val mode: String = if (BuildConfig.DEBUG) "Debug / Play Integrity" else "reCAPTCHA Enterprise",
    val detail: String = "Pending initialization"
)

object AppCheckRuntimeState {
    @Volatile
    var diagnostics: AppCheckDiagnostics = AppCheckDiagnostics()
        internal set
}

fun configureAppCheck(context: Context, intent: Intent?) {
    try {
        // 1. Ensure FirebaseApp is initialized
        if (FirebaseApp.getApps(context).isEmpty()) {
            FirebaseApp.initializeApp(context)
        }

        if (BuildConfig.DEBUG) {
            val userProvidedDebugToken = "AQ.Ab8RN6Ldnl4OWZi6gk86yANCjjNgEhYjRmZHwlj0cO-CWKVf9A"
            val debugToken = intent?.getStringExtra(DEBUG_TOKEN_EXTRA)
            val persistenceKey = FirebaseApp.getInstance().persistenceKey
            val prefs = context.getSharedPreferences(
                "$DEBUG_STORE_PREFIX$persistenceKey",
                Context.MODE_PRIVATE
            )

            val tokenToUse = when {
                !debugToken.isNullOrEmpty() -> debugToken
                !prefs.getString(DEBUG_SECRET_KEY, null).isNullOrEmpty() -> prefs.getString(DEBUG_SECRET_KEY, null)!!
                else -> userProvidedDebugToken
            }

            prefs.edit()
                .putString(DEBUG_SECRET_KEY, tokenToUse)
                .commit()
            Log.d(TAG, "App Check debug secret configured successfully.")
            FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
                DebugAppCheckProviderFactory.getInstance()
            )
            AppCheckRuntimeState.diagnostics = AppCheckDiagnostics(
                initialized = true,
                mode = "Debug Provider",
                detail = "Debug attestation token active"
            )
        } else {
            // Release: Resolve recaptcha_site_key safely without throwing NotFoundException
            val resId = context.resources.getIdentifier(
                RECAPTCHA_SITE_KEY_RES,
                "string",
                context.packageName
            )
            if (resId != 0) {
                val siteKey = context.getString(resId)
                if (siteKey.isNotBlank()) {
                    FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
                        RecaptchaAppCheckProviderFactory.getInstance(siteKey)
                    )
                    Log.d(TAG, "RecaptchaAppCheckProviderFactory installed.")
                    AppCheckRuntimeState.diagnostics = AppCheckDiagnostics(
                        initialized = true,
                        mode = "reCAPTCHA Enterprise",
                        detail = "Release attestation active"
                    )
                } else {
                    Log.e(TAG, "recaptcha_site_key resource string is blank.")
                    AppCheckRuntimeState.diagnostics = AppCheckDiagnostics(
                        initialized = false,
                        mode = "reCAPTCHA Enterprise",
                        detail = "Missing reCAPTCHA site key"
                    )
                }
            } else {
                Log.e(TAG, "recaptcha_site_key string resource not found in package.")
                AppCheckRuntimeState.diagnostics = AppCheckDiagnostics(
                    initialized = false,
                    mode = "reCAPTCHA Enterprise",
                    detail = "recaptcha_site_key resource not found"
                )
            }
        }
    } catch (e: Exception) {
        Log.e(TAG, "Failed to initialize Firebase App Check", e)
        AppCheckRuntimeState.diagnostics = AppCheckDiagnostics(
            initialized = false,
            mode = if (BuildConfig.DEBUG) "Debug / Play Integrity" else "reCAPTCHA Enterprise",
            detail = e.localizedMessage ?: "App Check initialization error"
        )
    }
}
