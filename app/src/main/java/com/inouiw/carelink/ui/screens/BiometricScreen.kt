package com.inouiw.carelink.ui.screens

// What it does: the 'Log in faster next time' screen.

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.inouiw.carelink.R
import com.inouiw.carelink.ui.biometric.BiometricAuth
import com.inouiw.carelink.ui.components.CareIcon
import com.inouiw.carelink.ui.components.PrimaryButton
import com.inouiw.carelink.ui.components.ScreenTitle
import com.inouiw.carelink.ui.components.SecondaryButton
import com.inouiw.carelink.ui.components.StatusBarIcons
import com.inouiw.carelink.ui.theme.Border
import com.inouiw.carelink.ui.theme.CareLinkTheme
import com.inouiw.carelink.ui.theme.Danger
import com.inouiw.carelink.ui.theme.Ground
import com.inouiw.carelink.ui.theme.Ink
import com.inouiw.carelink.ui.theme.Muted
import com.inouiw.carelink.ui.theme.Purple
import com.inouiw.carelink.ui.theme.PurpleTint
import com.inouiw.carelink.ui.theme.Success
import com.inouiw.carelink.ui.theme.SurfaceWhite
import com.inouiw.carelink.ui.viewmodel.AppViewModels
import com.inouiw.carelink.ui.viewmodel.BiometricSetupEffect
import com.inouiw.carelink.ui.viewmodel.BiometricSetupIntent
import com.inouiw.carelink.ui.viewmodel.BiometricSetupViewModel

// Connects the screen to its ViewModel and runs the fingerprint prompt.
@Composable
fun BiometricRoute(
    onDone: () -> Unit,
    viewModel: BiometricSetupViewModel = viewModel(factory = AppViewModels.Factory),
) {
    val context = LocalContext.current
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                BiometricSetupEffect.Done -> onDone()
            }
        }
    }

    BiometricScreen(
        error = state.error,
        onTurnOn = {
            // Confirm with a real prompt before saving the setting.
            BiometricAuth.prompt(
                context = context,
                title = "Turn on biometric login",
                subtitle = "Confirm it's you",
                onSuccess = { viewModel.onIntent(BiometricSetupIntent.TurnOn) },
                onError = { viewModel.onIntent(BiometricSetupIntent.PromptFailed(it)) }
            )
        },
        onNotNow = { viewModel.onIntent(BiometricSetupIntent.NotNow) }
    )
}

// Draws the screen with the Turn on and Not now buttons.
@Composable
fun BiometricScreen(error: String?, onTurnOn: () -> Unit, onNotNow: () -> Unit) {
    StatusBarIcons(lightIcons = false)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp),
        modifier = Modifier
            .fillMaxSize()
            .background(Ground)
            .systemBarsPadding()
            .padding(horizontal = 24.dp, vertical = 32.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(112.dp).background(PurpleTint, CircleShape)
        ) {
            CareIcon(R.drawable.ic_fingerprint, null, Purple, size = 56.dp)
        }
        ScreenTitle("Log in faster next time", modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
        Text(
            "Use your fingerprint, face or phone PIN to open CareLink instead of typing your password.",
            style = MaterialTheme.typography.bodyLarge,
            color = Muted,
            textAlign = TextAlign.Center
        )
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = SurfaceWhite,
            border = BorderStroke(1.dp, Border),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                BenefitRow("Your fingerprint never leaves this phone")
                BenefitRow("Android checks it in the phone's secure hardware")
                BenefitRow("You can turn this off any time in Profile")
            }
        }
        if (error != null) {
            Text(
                error,
                style = MaterialTheme.typography.bodyMedium,
                color = Danger,
                textAlign = TextAlign.Center,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
            )
        }
        Spacer(Modifier.weight(1f))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            SecondaryButton("Not now", onClick = onNotNow, modifier = Modifier.weight(1f))
            PrimaryButton("Turn on", onClick = onTurnOn, modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun BenefitRow(text: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        CareIcon(R.drawable.ic_check, null, Success, size = 22.dp)
        Text(text, style = MaterialTheme.typography.bodyMedium, color = Ink)
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun BiometricPreview() {
    CareLinkTheme { BiometricScreen(error = null, onTurnOn = {}, onNotNow = {}) }
}
