package com.inouiw.carelink.ui.screens

// What it does: the login form and the fingerprint button.

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.inouiw.carelink.R
import com.inouiw.carelink.ui.biometric.BiometricAuth
import com.inouiw.carelink.ui.components.CareIcon
import com.inouiw.carelink.ui.components.PrimaryButton
import com.inouiw.carelink.ui.components.ScreenTitle
import com.inouiw.carelink.ui.components.SecondaryButton
import com.inouiw.carelink.ui.components.StatusBarIcons
import com.inouiw.carelink.ui.theme.CareLinkTheme
import com.inouiw.carelink.ui.theme.Danger
import com.inouiw.carelink.ui.theme.FieldBorder
import com.inouiw.carelink.ui.theme.Ground
import com.inouiw.carelink.ui.theme.Ink
import com.inouiw.carelink.ui.theme.Muted
import com.inouiw.carelink.ui.theme.Purple
import com.inouiw.carelink.ui.theme.PurpleTint
import com.inouiw.carelink.ui.viewmodel.AppViewModels
import com.inouiw.carelink.ui.viewmodel.LoginEffect
import com.inouiw.carelink.ui.viewmodel.LoginIntent
import com.inouiw.carelink.ui.viewmodel.LoginUiState
import com.inouiw.carelink.ui.viewmodel.LoginViewModel

// Connects the login screen to its ViewModel. Sends actions as intents and listens for effects.
@Composable
fun LoginRoute(
    onGoToBiometricSetup: () -> Unit,
    onGoToHome: () -> Unit,
    viewModel: LoginViewModel = viewModel(factory = AppViewModels.Factory),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                LoginEffect.GoToBiometricSetup -> onGoToBiometricSetup()
                LoginEffect.GoToHome -> onGoToHome()
            }
        }
    }

    LoginScreen(
        state = state,
        onEmailChange = { viewModel.onIntent(LoginIntent.EmailChanged(it)) },
        onPasswordChange = { viewModel.onIntent(LoginIntent.PasswordChanged(it)) },
        onSubmit = { viewModel.onIntent(LoginIntent.Submit) },
        onBiometric = {
            BiometricAuth.prompt(
                context = context,
                title = "Unlock CareLink",
                subtitle = "Use your fingerprint, face or phone PIN",
                onSuccess = { viewModel.onIntent(LoginIntent.BiometricSucceeded) },
                onError = { viewModel.onIntent(LoginIntent.BiometricFailed(it)) },
            )
        }
    )
}

// Draws the form. It does not know about the database; it only shows the state it is given.
@Composable
fun LoginScreen(
    state: LoginUiState,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onBiometric: () -> Unit,
) {
    StatusBarIcons(lightIcons = false)
    var showPassword by remember { mutableStateOf(false) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = Purple,
        unfocusedBorderColor = FieldBorder,
        focusedLabelColor = Purple,
        cursorColor = Purple,
        focusedContainerColor = Color.White,
        unfocusedContainerColor = Color.White,
        errorContainerColor = Color.White,
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Ground)
            .systemBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(Purple)
            ) {
                CareIcon(R.drawable.ic_heart, null, Color.White, size = 22.dp)
            }
            Text("CareLink", style = MaterialTheme.typography.titleLarge, color = Purple)
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            ScreenTitle("Log in")
            Text(
                "Use your health account to see appointments, prescriptions and your record.",
                style = MaterialTheme.typography.bodyLarge,
                color = Muted
            )
        }

        if (state.error != null) {
            Text(
                state.error,
                style = MaterialTheme.typography.titleSmall,
                color = Danger,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
            )
        }

        OutlinedTextField(
            value = state.email,
            onValueChange = onEmailChange,
            label = { Text("Email address") },
            singleLine = true,
            isError = state.error != null,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
            shape = RoundedCornerShape(10.dp),
            colors = fieldColors,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = state.password,
            onValueChange = onPasswordChange,
            label = { Text("Password") },
            singleLine = true,
            isError = state.error != null,
            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { onSubmit() }),
            trailingIcon = {
                IconButton(onClick = { showPassword = !showPassword }) {
                    CareIcon(R.drawable.ic_eye, if (showPassword) "Hide password" else "Show password", Muted)
                }
            },
            shape = RoundedCornerShape(10.dp),
            colors = fieldColors,
            modifier = Modifier.fillMaxWidth()
        )

        Text(
            "Demo account: manojmourya@gmail.com · test1234",
            style = MaterialTheme.typography.bodySmall,
            color = Muted,
            modifier = Modifier
                .fillMaxWidth()
                .background(PurpleTint, RoundedCornerShape(10.dp))
                .padding(horizontal = 12.dp, vertical = 10.dp)
        )

        Spacer(Modifier.size(4.dp))

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (state.isLoading) {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Purple, modifier = Modifier.size(40.dp))
                }
            } else {
                PrimaryButton("Continue", onClick = onSubmit)
            }
            if (state.biometricUserEmail != null) {
                SecondaryButton("Unlock with fingerprint or PIN", onClick = onBiometric, leadingIcon = R.drawable.ic_fingerprint)
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("New here?", style = MaterialTheme.typography.bodyMedium, color = Ink)
                TextButton(onClick = { }) {
                    Text("Create an account", color = Purple, style = MaterialTheme.typography.titleSmall)
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun LoginPreview() {
    CareLinkTheme {
        LoginScreen(LoginUiState(biometricUserEmail = "manojmourya@gmail.com"), {}, {}, {}, {})
    }
}
