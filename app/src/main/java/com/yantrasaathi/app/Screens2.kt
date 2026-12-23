package com.yantrasaathi.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt

private val dayFmt = DateTimeFormatter.ofPattern("EEE\ndd MMM")

/* -------------------------------- Booking ---------------------------------- */

@Composable
fun BookingScreen(state: AppState, farmer: Farmer, machineId: String, onDone: () -> Unit, onBack: () -> Unit) {
    val machine = Catalog.machine(machineId)
    val centres = Catalog.centresIn(farmer.district).filter { machineId in it.machineIds }
    val dates = remember { (1..14).map { LocalDate.now().plusDays(it.toLong()) } }

    var centreId by remember { mutableStateOf(centres.firstOrNull()?.id) }
    var date by remember { mutableStateOf(dates.first()) }
    var acres by remember { mutableStateOf(2f) }
    var doorstep by remember { mutableStateOf(false) }
    var confirmed by remember { mutableStateOf<Booking?>(null) }

    val acresD = (acres * 2).roundToInt() / 2.0     // 0.5-acre steps
    val quote = SchemeRules.quote(machine, acresD, doorstep, farmer)

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(machine.emoji, fontSize = 36.sp)
            Spacer(Modifier.padding(6.dp))
            Text(L.machineName(machine), fontSize = 22.sp, fontWeight = FontWeight.Bold)
        }

        SectionTitle(L.t("centre"))
        if (centres.isEmpty()) Text("No centre in ${farmer.district} has this machine. Try another machine.")
        centres.forEach { c ->
            val free = c.unitsPerMachine - state.unitsBooked(machineId, c.id, date.toString())
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(selected = centreId == c.id, onClick = { centreId = c.id }, enabled = free > 0)
                Column {
                    Text(c.name)
                    Text(if (free > 0) "${L.t("available")}: $free" else L.t("full"),
                        color = if (free > 0) Green else Color.Red, style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        SectionTitle(L.t("date"))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(dates) { d ->
                FilterChip(selected = d == date, onClick = { date = d }, label = { Text(d.format(dayFmt)) })
            }
        }

        SectionTitle("${L.t("acres")}: $acresD")
        Slider(value = acres, onValueChange = { acres = it }, valueRange = 0.5f..10f, steps = 18)

        Row(verticalAlignment = Alignment.CenterVertically) {
            RadioButton(!doorstep, { doorstep = false }); Text(L.t("pickup"))
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            RadioButton(doorstep, { doorstep = true }); Text(L.t("doorstep"))
        }
        Text("👨‍🌾 " + L.t("operator"), style = MaterialTheme.typography.bodyMedium)

        QuoteCard(quote)
        Text(L.t("payAtChc"), style = MaterialTheme.typography.bodySmall)

        val selected = centres.firstOrNull { it.id == centreId }
        val canBook = selected != null &&
            selected.unitsPerMachine - state.unitsBooked(machineId, selected.id, date.toString()) > 0
        Button(enabled = canBook, modifier = Modifier.fillMaxWidth(), onClick = {
            val b = Booking(
                id = "YS" + (System.currentTimeMillis() % 100_000_000).toString().padStart(8, '0'),
                machineId = machineId, chcId = selected!!.id, date = date.toString(),
                acres = acresD, doorstep = doorstep, quote = quote, status = BookingStatus.BOOKED
            )
            state.addBooking(b)
            confirmed = b
        }) { Text(L.t("confirm")) }
        OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text(L.t("back")) }
    }

    confirmed?.let { b ->
        AlertDialog(
            onDismissRequest = { confirmed = null; onDone() },
            confirmButton = { TextButton(onClick = { confirmed = null; onDone() }) { Text("OK") } },
            title = { Text("✅ ${L.t("booked")}") },
            text = {
                Text("${L.t("ref")}: ${b.id}\n${L.machineName(machine)}\n${b.date} • ${b.acres} ${L.t("acres")}\n" +
                    "${L.t("total")}: ${rupees(b.quote.total)}\n\nPlease save the reference number.")
            }
        )
    }
}

@Composable
fun QuoteCard(q: Quote) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
        modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            QuoteLine("Base rent", q.base)
            if (q.tierAdjustment > 0) QuoteLine("Tier adjustment", q.tierAdjustment)
            if (q.rebate > 0) QuoteLine("SC/ST/Women rebate", -q.rebate)
            if (q.fpoDiscount > 0) QuoteLine("FPO discount", -q.fpoDiscount)
            if (q.deliveryCharge > 0) QuoteLine("Doorstep delivery", q.deliveryCharge)
            HorizontalDivider()
            Row { Text(L.t("total"), Modifier.weight(1f), fontWeight = FontWeight.Bold)
                Text(rupees(q.total), fontWeight = FontWeight.Bold, color = Green, fontSize = 18.sp) }
            q.notes.forEach { Text("• $it", style = MaterialTheme.typography.bodySmall) }
            Text("Indicative rates – final amount is confirmed by the Custom Hiring Centre.",
                style = MaterialTheme.typography.bodySmall, color = Color.Gray)
        }
    }
}

@Composable
private fun QuoteLine(label: String, v: Int) = Row {
    Text(label, Modifier.weight(1f))
    Text(if (v < 0) "− ${rupees(-v)}" else rupees(v))
}

/* ------------------------------ My bookings -------------------------------- */

@Composable
fun BookingsScreen(state: AppState) {
    if (state.bookings.isEmpty()) {
        Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally) {
            Text("📭", fontSize = 48.sp); Text(L.t("noBookings"))
        }
        return
    }
    LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items(state.bookings, key = { it.id }) { b ->
            val m = Catalog.machine(b.machineId)
            val c = Catalog.centre(b.chcId)
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row {
                        Text("${m.emoji} ${L.machineName(m)}", Modifier.weight(1f), fontWeight = FontWeight.Bold)
                        Text(L.status(b.status), color = when (b.status) {
                            BookingStatus.CANCELLED -> Color.Red
                            BookingStatus.COMPLETED -> Color.Gray
                            else -> Green
                        })
                    }
                    Text("${L.t("ref")}: ${b.id}", style = MaterialTheme.typography.bodySmall)
                    Text("${b.date} • ${b.acres} ${L.t("acres")} • ${if (b.doorstep) "Doorstep" else "Pickup"}")
                    Text(c.name, style = MaterialTheme.typography.bodySmall)
                    Text("${L.t("total")}: ${rupees(b.quote.total)}", fontWeight = FontWeight.SemiBold)
                    when (b.status) {
                        BookingStatus.BOOKED, BookingStatus.CONFIRMED -> Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = { state.updateBooking(b.copy(status = BookingStatus.CANCELLED)) }) {
                                Text(L.t("cancel"))
                            }
                            Button(onClick = { state.updateBooking(b.copy(status = BookingStatus.COMPLETED)) }) {
                                Text(L.t("complete"))
                            }
                        }
                        BookingStatus.COMPLETED -> {
                            Text(L.t("rate"), style = MaterialTheme.typography.bodySmall)
                            Row {
                                (1..5).forEach { star ->
                                    TextButton(onClick = { state.updateBooking(b.copy(rating = star)) }) {
                                        Text(if (star <= b.rating) "★" else "☆", fontSize = 24.sp, color = Amber)
                                    }
                                }
                            }
                        }
                        BookingStatus.CANCELLED -> {}
                    }
                }
            }
        }
    }
}

/* -------------------------------- Profile ---------------------------------- */

@Composable
fun ProfileScreen(state: AppState, farmer: Farmer) {
    var editing by remember { mutableStateOf(false) }
    var confirmLogout by remember { mutableStateOf(false) }
    if (editing) {
        RegistrationScreen(state, existing = farmer, onSaved = { editing = false })
        return
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)) {
        SectionTitle(L.t("profile"))
        listOf(
            L.t("name") to farmer.name, L.t("mobile") to farmer.mobile,
            L.t("aadhaar4") to "XXXX-XXXX-${farmer.aadhaarLast4}", L.t("fruits") to farmer.fruitsId,
            L.t("district") to farmer.district, L.t("taluk") to farmer.taluk,
            L.t("land") to "%.2f".format(farmer.landHectares), L.t("income") to rupees(farmer.annualIncome),
            L.t("category") to farmer.socialCategory.name, L.t("gender") to farmer.gender.name,
            "FPO" to if (farmer.fpoMember) "Yes" else "No"
        ).forEach { (k, v) ->
            Row { Text(k, Modifier.weight(1f), color = Color.Gray); Text(v, fontWeight = FontWeight.SemiBold) }
            HorizontalDivider()
        }
        Spacer(Modifier.height(8.dp))
        EligibilityCard(farmer)
        Button(onClick = { editing = true }, modifier = Modifier.fillMaxWidth()) { Text("Edit") }
        OutlinedButton(onClick = { confirmLogout = true }, modifier = Modifier.fillMaxWidth()) { Text(L.t("logout")) }
    }
    if (confirmLogout) {
        AlertDialog(
            onDismissRequest = { confirmLogout = false },
            confirmButton = { TextButton(onClick = { confirmLogout = false; state.saveFarmer(null) }) { Text(L.t("logout")) } },
            dismissButton = { TextButton(onClick = { confirmLogout = false }) { Text(L.t("back")) } },
            text = { Text("Your profile will be removed from this phone. Bookings are kept.") }
        )
    }
}

@Composable
fun EligibilityCard(f: Farmer) {
    val items = listOf(
        "Karnataka farmer with FRUITS ID" to f.fruitsId.isNotBlank(),
        "Small/marginal farmer (< 5 ha) – priority" to (f.landHectares < SchemeRules.SMALL_FARMER_MAX_HA),
        "Land ≤ 10 ha for subsidised rate" to (f.landHectares <= SchemeRules.MEDIUM_FARMER_MAX_HA),
        "Family income below ₹8 lakh" to (f.annualIncome < SchemeRules.INCOME_LIMIT),
        "SC/ST/Women 50% rebate" to SchemeRules.eligibleForRebate(f),
        "FPO member discount" to f.fpoMember
    )
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp)) {
            Text(L.t("eligibility"), fontWeight = FontWeight.Bold)
            items.forEach { (k, ok) -> Text("${if (ok) "✅" else "➖"} $k") }
        }
    }
}

/* ------------------------------ Scheme info -------------------------------- */

@Composable
fun SchemeScreen(farmer: Farmer, onOpenPortal: () -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionTitle("Krishi Yantra Dhare – " + L.t("scheme"))
        Text("Karnataka's farm-mechanisation scheme gives small and marginal farmers access to tractors, " +
            "tillers, harvesters, transplanters, seed drills, sprayers and more through Custom Hiring Centres " +
            "at subsidised rental rates (about ₹200–₹2,000 per acre). SC/ST and women farmers get an extra 50% rebate.")
        EligibilityCard(farmer)
        SectionTitle(L.t("documents"))
        L.documents.forEach { Text("📄 $it") }
        SectionTitle("How it works")
        L.steps.forEachIndexed { i, s -> Text("${i + 1}. $s") }
        Spacer(Modifier.height(8.dp))
        Button(onClick = onOpenPortal, modifier = Modifier.fillMaxWidth()) { Text("Open official portal") }
        Text("You can also book at your nearest Raitha Samparka Kendra (RSK). There is no application fee – " +
            "never pay a middleman.", style = MaterialTheme.typography.bodySmall)
    }
}

/* ------------------------------- Calculator -------------------------------- */

@Composable
fun CalculatorScreen(farmer: Farmer) {
    var machine by remember { mutableStateOf(Catalog.machines.first()) }
    var acres by remember { mutableStateOf(2f) }
    val acresD = (acres * 2).roundToInt() / 2.0
    val q = SchemeRules.quote(machine, acresD, false, farmer)
    val privateCost = (machine.privateRatePerAcre * acresD).roundToInt()
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionTitle(L.t("calculator"))
        PickerField(L.t("machines"), L.machineName(machine), Catalog.machines, { "${it.emoji} ${L.machineName(it)}" }) {
            machine = it
        }
        Text("${L.t("acres")}: $acresD")
        Slider(value = acres, onValueChange = { acres = it }, valueRange = 0.5f..10f, steps = 18)
        QuoteCard(q)
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(12.dp)) {
                Text("${L.t("market")}: ${rupees(privateCost)}")
                Text("You save: ${rupees((privateCost - q.total).coerceAtLeast(0))}",
                    color = Green, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            }
        }
    }
}
