package com.yantrasaathi.app

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/* ------------------------------ Shared widgets ------------------------------ */

@Composable
fun SectionTitle(text: String) =
    Text(text, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(vertical = 8.dp))

@Composable
fun <T> PickerField(label: String, value: String, options: List<T>, display: (T) -> String, onPick: (T) -> Unit) {
    var open by remember { mutableStateOf(false) }
    OutlinedButton(onClick = { open = true }, modifier = Modifier.fillMaxWidth()) {
        Text(if (value.isBlank()) label else "$label: $value", modifier = Modifier.fillMaxWidth())
    }
    if (open) {
        AlertDialog(
            onDismissRequest = { open = false },
            confirmButton = { TextButton(onClick = { open = false }) { Text(L.t("back")) } },
            title = { Text(label) },
            text = {
                LazyColumn(Modifier.heightIn(max = 420.dp)) {
                    items(options) { o ->
                        Text(display(o), modifier = Modifier.fillMaxWidth()
                            .clickable { onPick(o); open = false }.padding(12.dp))
                        HorizontalDivider()
                    }
                }
            }
        )
    }
}

fun rupees(v: Int) = "₹" + "%,d".format(v)

/* ------------------------------ Registration ------------------------------- */

@Composable
fun RegistrationScreen(state: AppState, existing: Farmer? = null, onSaved: () -> Unit = {}) {
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var mobile by remember { mutableStateOf(existing?.mobile ?: "") }
    var aadhaar by remember { mutableStateOf(existing?.aadhaarLast4 ?: "") }
    var fruits by remember { mutableStateOf(existing?.fruitsId ?: "") }
    var district by remember { mutableStateOf(existing?.district ?: "") }
    var taluk by remember { mutableStateOf(existing?.taluk ?: "") }
    var land by remember { mutableStateOf(existing?.landHectares?.toString() ?: "") }
    var income by remember { mutableStateOf(existing?.annualIncome?.toString() ?: "") }
    var social by remember { mutableStateOf(existing?.socialCategory ?: SocialCategory.GENERAL) }
    var gender by remember { mutableStateOf(existing?.gender ?: Gender.MALE) }
    var fpo by remember { mutableStateOf(existing?.fpoMember ?: false) }
    var consent by remember { mutableStateOf(existing != null) }
    var error by remember { mutableStateOf<String?>(null) }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (existing == null) {
            Spacer(Modifier.height(24.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("🚜", fontSize = 40.sp)
                Spacer(Modifier.width(10.dp))
                Column {
                    Text("YantraSaathi", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Green)
                    Text(L.t("tagline"))
                }
            }
            TextButton(onClick = { state.toggleLang() }) { Text(L.t("language")) }
            SectionTitle(L.t("register"))
        }
        OutlinedTextField(name, { name = it }, label = { Text(L.t("name")) }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(mobile, { if (it.length <= 10) mobile = it.filter(Char::isDigit) },
            label = { Text(L.t("mobile")) }, modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone))
        OutlinedTextField(aadhaar, { if (it.length <= 4) aadhaar = it.filter(Char::isDigit) },
            label = { Text(L.t("aadhaar4")) }, modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
        OutlinedTextField(fruits, { fruits = it.uppercase().take(20) }, label = { Text(L.t("fruits")) },
            modifier = Modifier.fillMaxWidth())
        PickerField(L.t("district"), district, Catalog.districts, { it }) { district = it }
        OutlinedTextField(taluk, { taluk = it }, label = { Text(L.t("taluk")) }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(land, { land = it.filter { c -> c.isDigit() || c == '.' } },
            label = { Text(L.t("land")) }, modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        OutlinedTextField(income, { income = it.filter(Char::isDigit).take(9) },
            label = { Text(L.t("income")) }, modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))

        Text(L.t("category"))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            SocialCategory.entries.forEach {
                FilterChip(selected = social == it, onClick = { social = it }, label = { Text(it.name) })
            }
        }
        Text(L.t("gender"))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Gender.entries.forEach {
                FilterChip(selected = gender == it, onClick = { gender = it },
                    label = { Text(it.name.lowercase().replaceFirstChar(Char::uppercase)) })
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(fpo, { fpo = it }); Text(L.t("fpo"))
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(consent, { consent = it })
            Text("I confirm the details are true. Data is stored only on this phone and documents are verified at the Custom Hiring Centre.",
                style = MaterialTheme.typography.bodySmall)
        }
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        Button(modifier = Modifier.fillMaxWidth(), onClick = {
            val landHa = land.toDoubleOrNull()
            error = when {
                name.isBlank() -> "Enter name"
                mobile.length != 10 || mobile.first() !in "6789" -> "Enter a valid 10-digit mobile number"
                aadhaar.length != 4 -> "Enter last 4 digits of Aadhaar"
                fruits.length < 5 -> "Enter a valid FRUITS ID"
                district.isBlank() -> "Select district"
                landHa == null || landHa <= 0 -> "Enter land holding"
                income.isBlank() -> "Enter annual income"
                !consent -> "Please accept the declaration"
                else -> null
            }
            if (error == null) {
                state.saveFarmer(Farmer(name.trim(), mobile, aadhaar, fruits.trim(), district, taluk.trim(),
                    landHa!!, social, gender, fpo, income.toInt()))
                onSaved()
            }
        }) { Text(if (existing == null) L.t("register") else L.t("save")) }
    }
}

/* ---------------------------------- Home ----------------------------------- */

@Composable
fun HomeScreen(state: AppState, farmer: Farmer, onNavigate: (Screen) -> Unit, onCallHelpline: () -> Unit) {
    val active = state.bookings.count { it.status == BookingStatus.BOOKED || it.status == BookingStatus.CONFIRMED }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Card(colors = CardDefaults.cardColors(containerColor = Green)) {
            Column(Modifier.padding(16.dp).fillMaxWidth()) {
                Text("🙏 ${farmer.name}", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text("${farmer.district} • ${"%.2f".format(farmer.landHectares)} ha", color = Color.White)
                Spacer(Modifier.height(6.dp))
                Text(L.t("tagline"), color = Color(0xFFFFF3C4))
                if (SchemeRules.subsidised(farmer) && SchemeRules.eligibleForRebate(farmer))
                    Text("✅ 50% SC/ST/Women rebate applies", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Tile("🚜", L.t("machines"), Modifier.weight(1f)) { onNavigate(Screen.Machines) }
            Tile("📅", "${L.t("bookings")} ($active)", Modifier.weight(1f)) { onNavigate(Screen.Bookings) }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Tile("🧮", L.t("calculator"), Modifier.weight(1f)) { onNavigate(Screen.Calculator) }
            Tile("📋", L.t("scheme"), Modifier.weight(1f)) { onNavigate(Screen.Scheme) }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Tile("☎️", L.t("help"), Modifier.weight(1f)) { onCallHelpline() }
            Tile("👤", L.t("profile"), Modifier.weight(1f)) { onNavigate(Screen.Profile) }
        }
        SectionTitle(L.t("centre"))
        Catalog.centresIn(farmer.district).forEach { c ->
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp)) {
                    Text(c.name, fontWeight = FontWeight.SemiBold)
                    Text("${c.taluk} • ${c.machineIds.size} machine types", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        Text("YantraSaathi is an independent booking helper and is not an official Government of Karnataka app.",
            style = MaterialTheme.typography.bodySmall, color = Color.Gray)
    }
}

@Composable
fun Tile(icon: String, label: String, modifier: Modifier, onClick: () -> Unit) {
    Card(modifier.height(96.dp).clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
        Column(Modifier.fillMaxSize().padding(10.dp), verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally) {
            Text(icon, fontSize = 28.sp)
            Text(label, fontWeight = FontWeight.SemiBold, maxLines = 2)
        }
    }
}

/* -------------------------------- Machines --------------------------------- */

@Composable
fun MachinesScreen(farmer: Farmer, onBook: (String) -> Unit) {
    var query by remember { mutableStateOf("") }
    val list = Catalog.machines.filter {
        query.isBlank() || it.nameEn.contains(query, true) || it.nameKn.contains(query)
    }
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        OutlinedTextField(query, { query = it }, label = { Text(L.t("search")) }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(list) { m ->
                val q = SchemeRules.quote(m, 1.0, false, farmer)
                Card(Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(m.emoji, fontSize = 34.sp)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(L.machineName(m), fontWeight = FontWeight.Bold)
                            Text("${rupees(q.total)}${L.t("perAcre")}", color = Green, fontWeight = FontWeight.SemiBold)
                            Text("${L.t("market")}: ${rupees(m.privateRatePerAcre)}${L.t("perAcre")}",
                                style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                        }
                        Button(onClick = { onBook(m.id) }) { Text(L.t("book")) }
                    }
                }
            }
        }
    }
}
