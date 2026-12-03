package com.inouiw.carelink.navigation

// What it does: decides which screen is showing. Keeps a back stack (a list of screens),
// handles the Back button, and sends logged-out users back to Login.

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.inouiw.carelink.CareLinkApplication
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import com.inouiw.carelink.ui.screens.AppointmentDetailRoute
import com.inouiw.carelink.ui.screens.AppointmentsRoute
import com.inouiw.carelink.ui.screens.BiometricRoute
import com.inouiw.carelink.ui.screens.HealthRecordRoute
import com.inouiw.carelink.ui.screens.HomeRoute
import com.inouiw.carelink.ui.screens.LoginRoute
import com.inouiw.carelink.ui.screens.OrderPrescriptionRoute
import com.inouiw.carelink.ui.screens.ProfileRoute
import com.inouiw.carelink.ui.screens.SplashScreen
import com.inouiw.carelink.ui.screens.WebSection

/** App destinations. Encoded to strings so the back stack survives rotation and process death. */
sealed interface Route {
    // Each line is one screen the app can show. Splash is the first one.
    data object Splash : Route
    data object Login : Route
    data object BiometricSetup : Route
    data object Home : Route
    data object Appointments : Route
    data class AppointmentDetail(val id: Long) : Route
    data object OrderPrescription : Route
    data class Web(val section: WebSection) : Route
    data object Profile : Route

    // Turns a screen into text, so the back stack survives rotation.
    fun encode(): String = when (this) {
        is AppointmentDetail -> "AppointmentDetail:$id"
        is Web -> "Web:${section.name}"
        else -> this::class.simpleName.orEmpty()
    }

    companion object {
        // Turns saved text back into a screen.
        fun decode(value: String): Route {
            val name = value.substringBefore(':')
            val arg = value.substringAfter(':', "")
            return when (name) {
                "Login" -> Login
                "BiometricSetup" -> BiometricSetup
                "Home" -> Home
                "Appointments" -> Appointments
                "AppointmentDetail" -> AppointmentDetail(arg.toLong())
                "OrderPrescription" -> OrderPrescription
                "Web" -> Web(WebSection.valueOf(arg))
                "Profile" -> Profile
                else -> Splash
            }
        }
    }
}

// The main screen switcher. Keeps the back stack, handles Back, and checks the user is logged in.
/**
 * Small hand-rolled back stack (one Activity, Compose screens).
 */
@Composable
fun CareLinkApp() {
    val backStack = rememberSaveable(
        saver = listSaver<SnapshotStateList<Route>, String>(
            save = { stack -> stack.map { it.encode() } },
            restore = { saved -> mutableStateListOf<Route>().apply { addAll(saved.map(Route::decode)) } }
        )
    ) { mutableStateListOf<Route>(Route.Splash) }

    fun go(route: Route) { backStack.add(route) }
    fun back() { if (backStack.size > 1) backStack.removeAt(backStack.lastIndex) }
    fun startFresh(route: Route) { backStack.clear(); backStack.add(route) }

    BackHandler(enabled = backStack.size > 1) { back() }

    // Session lives only in memory: after process death (or logout) send the user back through login.
    val repository = (LocalContext.current.applicationContext as CareLinkApplication).container.repository
    // Watches the logged-in user. If there is no user, the app goes to Login.
    val session by repository.session.collectAsStateWithLifecycle()
    val current = backStack.last()
    val isPublic = current == Route.Splash || current == Route.Login
    LaunchedEffect(session, current) {
        if (session == null && !isPublic) startFresh(Route.Splash)
    }
    if (session == null && !isPublic) return

    when (val route = current) {
        Route.Splash -> SplashScreen(onContinue = { startFresh(Route.Login) })
        Route.Login -> LoginRoute(
            onGoToBiometricSetup = { startFresh(Route.BiometricSetup) },
            onGoToHome = { startFresh(Route.Home) }
        )
        Route.BiometricSetup -> BiometricRoute(onDone = { startFresh(Route.Home) })
        Route.Home -> HomeRoute(
            onAppointments = { go(Route.Appointments) },
            onOpenAppointment = { go(Route.AppointmentDetail(it)) },
            onPrescriptions = { go(Route.OrderPrescription) },
            onTestResults = { go(Route.Web(WebSection.Results)) },
            onHealthRecord = { go(Route.Web(WebSection.Record)) },
            onProfile = { go(Route.Profile) }
        )
        Route.Appointments -> AppointmentsRoute(
            onBack = ::back,
            onOpen = { go(Route.AppointmentDetail(it)) }
        )
        is Route.AppointmentDetail -> AppointmentDetailRoute(appointmentId = route.id, onBack = ::back)
        Route.OrderPrescription -> OrderPrescriptionRoute(onBack = ::back, onFinished = { startFresh(Route.Home) })
        is Route.Web -> HealthRecordRoute(
            section = route.section,
            onBack = ::back,
            onOpenAppointments = { back(); go(Route.Appointments) }
        )
        Route.Profile -> ProfileRoute(
            onHome = ::back,
            onLoggedOut = { startFresh(Route.Login) }
        )
    }
}
