package com.yantrasaathi.app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

val Green = Color(0xFF2E7D32)
val Amber = Color(0xFFF9A825)

private val AppColors = lightColorScheme(
    primary = Green,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFC8E6C9),
    onPrimaryContainer = Color(0xFF0B3D0E),
    secondary = Amber,
    onSecondary = Color.Black,
    secondaryContainer = Color(0xFFFFF3C4),
    background = Color(0xFFF7FAF5),
    surface = Color.White
)

/** App-wide state holder. */
class AppState(private val store: Store) {
    var farmer by mutableStateOf(store.loadFarmer())
        private set
    val bookings = mutableStateListOf<Booking>().apply { addAll(store.loadBookings()) }
    var lang by mutableStateOf(store.language)
        private set

    init { L.lang = lang }

    fun toggleLang() {
        lang = if (lang == "kn") "en" else "kn"
        L.lang = lang
        store.language = lang
    }

    fun saveFarmer(f: Farmer?) { farmer = f; store.saveFarmer(f) }

    fun addBooking(b: Booking) { bookings.add(0, b); store.saveBookings(bookings) }

    fun updateBooking(b: Booking) {
        val i = bookings.indexOfFirst { it.id == b.id }
        if (i >= 0) { bookings[i] = b; store.saveBookings(bookings) }
    }

    /** Units already taken for a machine at a centre on a date. */
    fun unitsBooked(machineId: String, chcId: String, date: String) =
        bookings.count {
            it.machineId == machineId && it.chcId == chcId && it.date == date &&
                it.status != BookingStatus.CANCELLED
        }
}

sealed class Screen {
    data object Home : Screen()
    data object Machines : Screen()
    data object Bookings : Screen()
    data object Profile : Screen()
    data object Scheme : Screen()
    data object Calculator : Screen()
    data class Book(val machineId: String) : Screen()
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val state = AppState(Store(applicationContext))
        setContent {
            MaterialTheme(colorScheme = AppColors) { App(state) }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun App(state: AppState) {
    // Reading state.lang makes the whole tree recompose when language changes.
    @Suppress("UNUSED_VARIABLE") val lang = state.lang
    val farmer = state.farmer

    if (farmer == null) {
        RegistrationScreen(state)
        return
    }

    var screen by remember { mutableStateOf<Screen>(Screen.Home) }
    val context = LocalContext.current

    BackHandler(enabled = screen != Screen.Home) {
        screen = when (screen) {
            is Screen.Book -> Screen.Machines
            else -> Screen.Home
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("YantraSaathi") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Green, titleContentColor = Color.White
                ),
                actions = {
                    TextButton(onClick = { state.toggleLang() }) {
                        Text(L.t("language"), color = Color.White)
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = screen == Screen.Home, onClick = { screen = Screen.Home },
                    icon = { Icon(Icons.Filled.Home, null) }, label = { Text(L.t("home")) })
                NavigationBarItem(
                    selected = screen == Screen.Machines || screen is Screen.Book,
                    onClick = { screen = Screen.Machines },
                    icon = { Icon(Icons.Filled.Search, null) }, label = { Text(L.t("machines")) })
                NavigationBarItem(
                    selected = screen == Screen.Bookings, onClick = { screen = Screen.Bookings },
                    icon = { Icon(Icons.Filled.DateRange, null) }, label = { Text(L.t("bookings")) })
                NavigationBarItem(
                    selected = screen == Screen.Profile, onClick = { screen = Screen.Profile },
                    icon = { Icon(Icons.Filled.Person, null) }, label = { Text(L.t("profile")) })
            }
        }
    ) { pad ->
        Box(Modifier.padding(pad)) {
            when (val s = screen) {
                Screen.Home -> HomeScreen(state, farmer, onNavigate = { screen = it },
                    onCallHelpline = {
                        context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:18001801551") /* Kisan Call Centre */))
                    })
                Screen.Machines -> MachinesScreen(farmer, onBook = { screen = Screen.Book(it) })
                is Screen.Book -> BookingScreen(state, farmer, s.machineId,
                    onDone = { screen = Screen.Bookings }, onBack = { screen = Screen.Machines })
                Screen.Bookings -> BookingsScreen(state)
                Screen.Profile -> ProfileScreen(state, farmer)
                Screen.Scheme -> SchemeScreen(farmer, onOpenPortal = {
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://yantradhare.karnataka.gov.in")))
                })
                Screen.Calculator -> CalculatorScreen(farmer)
            }
        }
    }
}
