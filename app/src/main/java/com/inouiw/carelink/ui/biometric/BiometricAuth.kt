package com.inouiw.carelink.ui.biometric

// What it does: wraps Android's fingerprint and face prompt.
// If biometrics fail, the phone's PIN, pattern or password can be used instead.

import android.content.Context
import android.content.ContextWrapper
import android.os.Build
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_STRONG
import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_WEAK
import androidx.biometric.BiometricManager.Authenticators.DEVICE_CREDENTIAL
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity

// Shows the fingerprint prompt and tells us if it worked.
/**
 * Fingerprint / face, with the phone's PIN, pattern or password as a fallback.
 * On the emulator: set a screen lock PIN in Settings > Security, and optionally
 * add a fingerprint via Extended controls > Fingerprint.
 */
object BiometricAuth {

    private val authenticators: Int
        get() = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            BIOMETRIC_STRONG or DEVICE_CREDENTIAL
        } else {
            BIOMETRIC_WEAK or DEVICE_CREDENTIAL // API 26–29 can't combine STRONG with device credential
        }

    // Whether this phone can use biometric login right now, and if not, why.
    sealed interface Availability {
        data object Ready : Availability
        data class Unavailable(val reason: String) : Availability
    }

    // Checks whether a fingerprint or screen lock is set up, and gives a plain reason if not.
    fun availability(context: Context): Availability =
        when (BiometricManager.from(context).canAuthenticate(authenticators)) {
            BiometricManager.BIOMETRIC_SUCCESS -> Availability.Ready
            BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED ->
                Availability.Unavailable("Set up a screen lock (PIN, pattern or fingerprint) in your phone's settings first.")
            BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE,
            BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE ->
                Availability.Unavailable("This phone can't use biometric login right now.")
            else -> Availability.Unavailable("Biometric login isn't available on this phone.")
        }

    // Shows the prompt. Calls onSuccess if it works, or onError with a readable message.
    // Cancelling is not treated as an error.
    fun prompt(
        context: Context,
        title: String,
        subtitle: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit,
    ) {
        val activity = context.findFragmentActivity()
            ?: return onError("Biometric login needs a FragmentActivity.")

        when (val a = availability(activity)) {
            is Availability.Unavailable -> return onError(a.reason)
            Availability.Ready -> Unit
        }

        val prompt = BiometricPrompt(
            activity,
            ContextCompat.getMainExecutor(activity),
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) = onSuccess()

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    // User cancelling is not an error worth shouting about.
                    if (errorCode != BiometricPrompt.ERROR_USER_CANCELED &&
                        errorCode != BiometricPrompt.ERROR_NEGATIVE_BUTTON &&
                        errorCode != BiometricPrompt.ERROR_CANCELED
                    ) onError(errString.toString())
                }
                // onAuthenticationFailed = one bad finger; the system prompt lets them retry.
            }
        )

        val info = BiometricPrompt.PromptInfo.Builder()
            .setTitle(title)
            .setSubtitle(subtitle)
            .setAllowedAuthenticators(authenticators) // no negative button when DEVICE_CREDENTIAL is allowed
            .build()

        prompt.authenticate(info)
    }
}

// Finds the FragmentActivity the prompt needs.
private fun Context.findFragmentActivity(): FragmentActivity? {
    var ctx: Context? = this
    while (ctx is ContextWrapper) {
        if (ctx is FragmentActivity) return ctx
        ctx = ctx.baseContext
    }
    return null
}
