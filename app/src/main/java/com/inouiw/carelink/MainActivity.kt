package com.inouiw.carelink

// What it does: the one Android screen. Compose draws the whole app inside it.

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.fragment.app.FragmentActivity
import com.inouiw.carelink.navigation.CareLinkApp
import com.inouiw.carelink.ui.theme.CareLinkTheme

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
