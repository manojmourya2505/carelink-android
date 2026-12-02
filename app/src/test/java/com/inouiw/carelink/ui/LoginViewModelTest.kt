package com.inouiw.carelink.ui

import com.inouiw.carelink.MainDispatcherRule
import com.inouiw.carelink.data.AuthDataSource
import com.inouiw.carelink.data.LoginResult
import com.inouiw.carelink.data.local.UserEntity
import com.inouiw.carelink.ui.viewmodel.LoginEvent
import com.inouiw.carelink.ui.viewmodel.LoginViewModel
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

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

class LoginViewModelTest {

    @get:Rule val mainRule = MainDispatcherRule()

    private fun LoginViewModel.enter(email: String, password: String) {
        onEmailChange(email)
        onPasswordChange(password)
    }

    @Test
    fun `correct password goes to biometric setup when biometric is off`() = runTest {
        val vm = LoginViewModel(FakeAuth(biometricEnabled = false))

        vm.enter("manojmourya@gmail.com", "test1234")
        vm.submit()

        assertEquals(LoginEvent.GoToBiometricSetup, vm.events.value)
        assertNull(vm.state.value.error)
        assertEquals("", vm.state.value.password) // password cleared from memory/UI
        assertFalse(vm.state.value.isLoading)
    }

    @Test
    fun `correct password goes straight home when biometric is already on`() = runTest {
        val vm = LoginViewModel(FakeAuth(biometricEnabled = true))

        vm.enter("manojmourya@gmail.com", "test1234")
        vm.submit()

        assertEquals(LoginEvent.GoToHome, vm.events.value)
    }

    @Test
    fun `wrong password shows an error and does not navigate`() = runTest {
        val vm = LoginViewModel(FakeAuth())

        vm.enter("manojmourya@gmail.com", "wrong-password")
        vm.submit()

        assertEquals("Email or password is not correct", vm.state.value.error)
        assertNull(vm.events.value)
        assertFalse(vm.state.value.isLoading)
    }

    @Test
    fun `empty email is rejected without calling login`() = runTest {
        val auth = FakeAuth()
        val vm = LoginViewModel(auth)

        vm.enter("", "test1234")
        vm.submit()

        assertEquals("Enter your email address", vm.state.value.error)
        assertEquals(0, auth.loginCalls)
    }

    @Test
    fun `badly formatted email is rejected without calling login`() = runTest {
        val auth = FakeAuth()
        val vm = LoginViewModel(auth)

        vm.enter("manojmourya", "test1234")
        vm.submit()

        assertEquals("Enter an email address in the correct format, like name@example.com", vm.state.value.error)
        assertEquals(0, auth.loginCalls)
    }

    @Test
    fun `typing clears the previous error`() = runTest {
        val vm = LoginViewModel(FakeAuth())
        vm.enter("manojmourya@gmail.com", "wrong")
        vm.submit()

        vm.onPasswordChange("test123")

        assertNull(vm.state.value.error)
    }

    @Test
    fun `biometric success starts a session for the saved user and goes home`() = runTest {
        val saved = UserEntity("manojmourya@gmail.com", 1, "hash", "salt", biometricEnabled = true)
        val auth = FakeAuth(savedBiometricUser = saved)
        val vm = LoginViewModel(auth)

        assertEquals("manojmourya@gmail.com", vm.state.value.biometricUserEmail)
        vm.onBiometricSuccess()

        assertEquals(saved, auth.startedSessionFor)
        assertEquals(LoginEvent.GoToHome, vm.events.value)
    }
}
