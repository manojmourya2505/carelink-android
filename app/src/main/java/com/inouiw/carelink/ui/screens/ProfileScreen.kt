package com.inouiw.carelink.ui.screens

// What it does: the profile page with the fingerprint switch and log out.

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.inouiw.carelink.ui.biometric.BiometricAuth
import com.inouiw.carelink.ui.viewmodel.AppViewModels
import com.inouiw.carelink.ui.viewmodel.ProfileEffect
import com.inouiw.carelink.ui.viewmodel.ProfileIntent
import com.inouiw.carelink.ui.viewmodel.ProfileUiState
import com.inouiw.carelink.ui.viewmodel.ProfileViewModel
import com.inouiw.carelink.ui.components.CareBottomBar
import com.inouiw.carelink.ui.components.MainTab
import com.inouiw.carelink.ui.components.ScreenTitle
import com.inouiw.carelink.ui.components.SecondaryButton
import com.inouiw.carelink.ui.components.SettingsRow
import com.inouiw.carelink.ui.components.StatusBarIcons
import com.inouiw.carelink.ui.theme.Border
import com.inouiw.carelink.ui.theme.CareLinkTheme
import com.inouiw.carelink.ui.theme.Danger
import com.inouiw.carelink.ui.theme.Ground
import com.inouiw.carelink.ui.theme.Ink
import com.inouiw.carelink.ui.theme.Muted
import com.inouiw.carelink.ui.theme.Purple
import com.inouiw.carelink.ui.theme.SurfaceWhite
import com.inouiw.carelink.ui.theme.SwitchOff

// Connects the profile to its ViewModel. Turning the switch on runs the fingerprint prompt first.
@Composable
fun ProfileRoute(
    onHome: () -> Unit,
    onLoggedOut: () -> Unit,
    viewModel: ProfileViewModel = viewModel(factory = AppViewModels.Factory),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                ProfileEffect.LoggedOut -> onLoggedOut()
            }
        }
    }

    ProfileScreen(
        state = state,
        onHome = onHome,
        onBiometricChange = { enable ->
            if (enable) {
                BiometricAuth.prompt(
                    context = context,
                    title = "Turn on biometric login",
                    subtitle = "Confirm it's you",
                    onSuccess = { viewModel.onIntent(ProfileIntent.SetBiometric(true)) },
                    onError = { Toast.makeText(context, it, Toast.LENGTH_LONG).show() }
                )
            } else {
                viewModel.onIntent(ProfileIntent.SetBiometric(false))
            }
        },
        onLogout = { viewModel.onIntent(ProfileIntent.Logout) }
    )
}

// Draws the profile details, settings rows and the log out button.
@Composable
fun ProfileScreen(
    state: ProfileUiState,
    onHome: () -> Unit,
    onBiometricChange: (Boolean) -> Unit,
    onLogout: () -> Unit,
) {
    StatusBarIcons(lightIcons = false)

    Scaffold(
        containerColor = Ground,
        bottomBar = { CareBottomBar(selected = MainTab.Profile, onHome = onHome, onMessages = {}, onProfile = {}) }
    ) { inner ->
        Column(
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = inner.calculateBottomPadding())
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            ScreenTitle("Profile")

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = SurfaceWhite,
                border = BorderStroke(1.dp, Border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.padding(16.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.size(56.dp).background(Purple, CircleShape)
                    ) {
                        Text(state.initials, style = MaterialTheme.typography.titleLarge, color = Color.White)
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(state.fullName, style = MaterialTheme.typography.titleMedium, color = Ink)
                        Text("NHS number ${state.nhsNumber}", style = MaterialTheme.typography.bodyMedium, color = Muted)
                        Text("Born ${state.dateOfBirth} · ${state.practice}", style = MaterialTheme.typography.bodySmall, color = Muted)
                    }
                }
            }

            SettingsSection("SECURITY") {
                // Whole row is the switch, so TalkBack reads "Fingerprint login, switch, on".
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 64.dp)
                        .toggleable(value = state.biometricEnabled, onValueChange = onBiometricChange, role = Role.Switch)
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("Fingerprint login", style = MaterialTheme.typography.titleSmall, color = Ink)
                        Text("Unlock with your fingerprint or face", style = MaterialTheme.typography.bodySmall, color = Muted)
                    }
                    Switch(
                        checked = state.biometricEnabled,
                        onCheckedChange = null,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = Purple,
                            uncheckedThumbColor = Color.White,
                            uncheckedTrackColor = SwitchOff,
                            uncheckedBorderColor = SwitchOff
                        )
                    )
                }
                HorizontalDivider(color = Border, modifier = Modifier.padding(start = 16.dp))
                SettingsRow("Email", value = state.email, onClick = { })
            }

            SettingsSection("APP SETTINGS") {
                SettingsRow("Text size", value = "Follows phone", onClick = { })
                HorizontalDivider(color = Border, modifier = Modifier.padding(start = 16.dp))
                SettingsRow("Notifications", value = "On", onClick = { })
                HorizontalDivider(color = Border, modifier = Modifier.padding(start = 16.dp))
                SettingsRow("Help and accessibility", onClick = { })
            }

            SecondaryButton("Log out", onClick = onLogout, color = Danger)

            Text(
                "CareLink demo v1.0 · not affiliated with the NHS",
                style = MaterialTheme.typography.bodySmall,
                color = Muted,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun SettingsSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            title,
            style = MaterialTheme.typography.labelMedium,
            color = Muted,
            modifier = Modifier.padding(horizontal = 4.dp).semantics { heading() }
        )
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = SurfaceWhite,
            border = BorderStroke(1.dp, Border),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(content = content)
        }
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun ProfilePreview() {
    CareLinkTheme { ProfileScreen(ProfileUiState("Manoj Mourya Neeli", "MN", "943 476 5919", "14 June 1995", "Riverside Medical Centre", "manojmourya@gmail.com", true), {}, {}, {}) }
}
