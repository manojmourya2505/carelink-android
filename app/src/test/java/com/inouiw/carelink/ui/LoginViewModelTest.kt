package com.inouiw.carelink.ui

// What it does: unit tests for the login logic. They run on the computer, without an emulator.

import com.inouiw.carelink.MainDispatcherRule
import com.inouiw.carelink.data.AuthDataSource
import com.inouiw.carelink.data.LoginResult
import com.inouiw.carelink.data.local.UserEntity
import com.inouiw.carelink.ui.viewmodel.LoginEffect
import com.inouiw.carelink.ui.viewmodel.LoginIntent
import com.inouiw.carelink.ui.viewmodel.LoginViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

// A fake login used by the tests. It accepts only the demo email and password.
private class FakeAuth(
    private val biometricEnabled: Boolean = false,
    private val savedBiometricUser: UserEntity? = null,
) : AuthDataSource {
    var loginCalls = 0
    var startedSessionFor: UserEntity? = null

    override suspend fun login(email: String, password: String): LoginResult {
        loginCalls++
        return if (email == "manojmourya@gmail.com" && password == "test1234") {
            LoginResult.Success(biometricEnabled)
        } else {
            LoginResult.InvalidCredentials
        }
    }

    override suspend fun biometricUser(): UserEntity? = savedBiometricUser
    override fun startBiometricSession(user: UserEntity) { startedSessionFor = user }
}

// Each test checks one rule: right password, wrong password, bad email, biometric.
class LoginViewModelTest {

    @get:Rule val mainRule = MainDispatcherRule()

    private fun LoginViewModel.enter(email: String, password: String) {
        onIntent(LoginIntent.EmailChanged(email))
        onIntent(LoginIntent.PasswordChanged(password))
    }

    @Test
    fun `correct password goes to biometric setup when biometric is off`() = runTest {
        val vm = LoginViewModel(FakeAuth(biometricEnabled = false))

        vm.enter("manojmourya@gmail.com", "test1234")
        vm.onIntent(LoginIntent.Submit)

        assertEquals(LoginEffect.GoToBiometricSetup, vm.effects.first())
        assertNull(vm.state.value.error)
        assertEquals("", vm.state.value.password) // password cleared from memory/UI
        assertFalse(vm.state.value.isLoading)
    }

    @Test
    fun `correct password goes straight home when biometric is already on`() = runTest {
        val vm = LoginViewModel(FakeAuth(biometricEnabled = true))

        vm.enter("manojmourya@gmail.com", "test1234")
        vm.onIntent(LoginIntent.Submit)

        assertEquals(LoginEffect.GoToHome, vm.effects.first())
    }

    @Test
    fun `wrong password shows an error and does not navigate`() = runTest {
        val vm = LoginViewModel(FakeAuth())

        vm.enter("manojmourya@gmail.com", "wrong-password")
        vm.onIntent(LoginIntent.Submit)

        assertEquals("Email or password is not correct", vm.state.value.error)
        assertFalse(vm.state.value.isLoading)
    }

    @Test
    fun `empty email is rejected without calling login`() = runTest {
        val auth = FakeAuth()
        val vm = LoginViewModel(auth)

        vm.enter("", "test1234")
        vm.onIntent(LoginIntent.Submit)

        assertEquals("Enter your email address", vm.state.value.error)
        assertEquals(0, auth.loginCalls)
    }

    @Test
    fun `badly formatted email is rejected without calling login`() = runTest {
        val auth = FakeAuth()
        val vm = LoginViewModel(auth)

        vm.enter("manojmourya", "test1234")
        vm.onIntent(LoginIntent.Submit)

        assertEquals("Enter an email address in the correct format, like name@example.com", vm.state.value.error)
        assertEquals(0, auth.loginCalls)
    }

    @Test
    fun `typing clears the previous error`() = runTest {
        val vm = LoginViewModel(FakeAuth())
        vm.enter("manojmourya@gmail.com", "wrong")
        vm.onIntent(LoginIntent.Submit)

        vm.onIntent(LoginIntent.PasswordChanged("test123"))

        assertNull(vm.state.value.error)
    }

    @Test
    fun `biometric success starts a session for the saved user and goes home`() = runTest {
        val saved = UserEntity("manojmourya@gmail.com", 1, "hash", "salt", biometricEnabled = true)
        val auth = FakeAuth(savedBiometricUser = saved)
        val vm = LoginViewModel(auth)

        assertEquals("manojmourya@gmail.com", vm.state.value.biometricUserEmail)
        vm.onIntent(LoginIntent.BiometricSucceeded)

        assertEquals(saved, auth.startedSessionFor)
        assertEquals(LoginEffect.GoToHome, vm.effects.first())
    }

    @Test
    fun `biometric failure shows the prompt's message`() = runTest {
        val vm = LoginViewModel(FakeAuth())

        vm.onIntent(LoginIntent.BiometricFailed("Too many attempts"))

        assertEquals("Too many attempts", vm.state.value.error)
    }
}
