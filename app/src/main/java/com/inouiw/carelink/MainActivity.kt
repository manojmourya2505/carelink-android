package com.inouiw.carelink

// What it does: the one Android screen. Compose draws the whole app inside it.
// It extends FragmentActivity because the fingerprint prompt needs one.

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.fragment.app.FragmentActivity
import com.inouiw.carelink.navigation.CareLinkApp
import com.inouiw.carelink.ui.theme.CareLinkTheme

// The app's only Activity. Everything you see is drawn inside it by Compose.
// FragmentActivity (still a ComponentActivity) because BiometricPrompt needs one.
class MainActivity : FragmentActivity() {
    // Runs when the app starts. Turns on edge-to-edge display and draws CareLinkApp in the app theme.
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CareLinkTheme {
                CareLinkApp()
            }
        }
    }
}
