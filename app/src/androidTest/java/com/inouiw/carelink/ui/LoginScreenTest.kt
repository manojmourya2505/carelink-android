package com.inouiw.carelink.ui

// What it does: UI tests for the login screen. Runs on an emulator.

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.inouiw.carelink.ui.screens.LoginScreen
import com.inouiw.carelink.ui.theme.CareLinkTheme
import com.inouiw.carelink.ui.viewmodel.LoginUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

// Checks the error message shows when it should, and the buttons work.
/** Compose UI tests for the stateless LoginScreen. */
@RunWith(AndroidJUnit4::class)
class LoginScreenTest {

    @get:Rule val compose = createComposeRule()

    @Test
    fun errorMessageIsShown() {
        compose.setContent {
            CareLinkTheme {
                LoginScreen(LoginUiState(error = "Email or password is not correct"), {}, {}, {}, {})
            }
        }

        compose.onNodeWithText("Email or password is not correct").assertIsDisplayed()
    }

    @Test
    fun noErrorIsShownByDefault() {
        compose.setContent {
            CareLinkTheme { LoginScreen(LoginUiState(), {}, {}, {}, {}) }
        }

        compose.onNodeWithText("Email or password is not correct").assertDoesNotExist()
    }

    @Test
    fun continueButtonSubmits() {
        var submitted = false
        compose.setContent {
            CareLinkTheme { LoginScreen(LoginUiState(), {}, {}, { submitted = true }, {}) }
        }

        compose.onNodeWithText("Continue").performScrollTo().performClick()

        assertTrue(submitted)
    }

    @Test
    fun typingInEmailFieldReportsTheText() {
        var typed = ""
        compose.setContent {
            CareLinkTheme { LoginScreen(LoginUiState(), { typed = it }, {}, {}, {}) }
        }

        compose.onNodeWithText("Email address").performTextInput("manojmourya@gmail.com")

        assertEquals("manojmourya@gmail.com", typed)
    }

    @Test
    fun biometricButtonOnlyShowsWhenTurnedOn() {
        compose.setContent {
            CareLinkTheme { LoginScreen(LoginUiState(biometricUserEmail = null), {}, {}, {}, {}) }
        }

        compose.onNodeWithText("Unlock with fingerprint or PIN").assertDoesNotExist()
    }

    @Test
    fun biometricButtonShowsForSavedUser() {
        compose.setContent {
            CareLinkTheme {
                LoginScreen(LoginUiState(biometricUserEmail = "manojmourya@gmail.com"), {}, {}, {}, {})
            }
        }

        compose.onNodeWithText("Unlock with fingerprint or PIN").performScrollTo().assertIsDisplayed()
    }
}
