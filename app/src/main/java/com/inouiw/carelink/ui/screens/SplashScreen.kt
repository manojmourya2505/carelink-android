package com.inouiw.carelink.ui.screens

// What it does: the first screen. Shows the CareLink logo; tap to continue to Login.

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.inouiw.carelink.R
import com.inouiw.carelink.ui.components.CareIcon
import com.inouiw.carelink.ui.components.StatusBarIcons
import com.inouiw.carelink.ui.theme.CareLinkTheme
import com.inouiw.carelink.ui.theme.Magenta
import com.inouiw.carelink.ui.theme.OnPurpleMuted
import com.inouiw.carelink.ui.theme.OnPurpleSoft
import com.inouiw.carelink.ui.theme.Purple
import com.inouiw.carelink.ui.theme.PurpleTrack
import kotlinx.coroutines.delay

// The first screen. It has no data to load, so it has no ViewModel.
@Composable
fun SplashScreen(onContinue: () -> Unit) {
    StatusBarIcons(lightIcons = true)
    LaunchedEffect(Unit) {
        delay(1800)
        onContinue()
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Purple)
            .clickable(onClickLabel = "Open CareLink", onClick = onContinue)
            .systemBarsPadding()
            .padding(horizontal = 32.dp, vertical = 48.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp),
            modifier = Modifier.align(Alignment.Center)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(96.dp).clip(RoundedCornerShape(28.dp)).background(Color.White)
            ) {
                CareIcon(R.drawable.ic_logo, null, Purple, size = 52.dp)
            }
            Text("CareLink", style = MaterialTheme.typography.displaySmall, color = Color.White)
            Text(
                "Your health services,\nin one place",
                style = MaterialTheme.typography.bodyLarge,
                color = OnPurpleSoft,
                textAlign = TextAlign.Center
            )
        }
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            CircularProgressIndicator(
                color = Magenta,
                trackColor = PurpleTrack,
                strokeWidth = 3.dp,
                modifier = Modifier.size(36.dp)
            )
            Text("Demo app · not affiliated with the NHS", style = MaterialTheme.typography.bodySmall, color = OnPurpleMuted)
        }
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun SplashPreview() {
    CareLinkTheme { SplashScreen(onContinue = {}) }
}
