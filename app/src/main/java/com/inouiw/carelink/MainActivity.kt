package com.inouiw.carelink

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.fragment.app.FragmentActivity
import com.inouiw.carelink.navigation.CareLinkApp
import com.inouiw.carelink.ui.theme.CareLinkTheme

// FragmentActivity (still a ComponentActivity) because BiometricPrompt needs one.
class MainActivity : FragmentActivity() {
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
