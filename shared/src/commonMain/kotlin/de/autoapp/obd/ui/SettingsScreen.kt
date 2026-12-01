package de.autoapp.obd.ui

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.ui.Alignment
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.draw.clip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import de.autoapp.obd.data.AppData
import de.autoapp.obd.data.AppStore
import de.autoapp.obd.data.de
import de.autoapp.obd.data.parseGermanNumber

@Composable
fun SettingsScreen(data: AppData, store: AppStore, onBack: () -> Unit, onOpenAdapter: () -> Unit) {
    val c = colors()
    var editOdo by remember { mutableStateOf(false) }
    var editFuel by remember { mutableStateOf(false) }
    var editCar by remember { mutableStateOf(false) }
    var addCar by remember { mutableStateOf(false) }
    var confirmRemoveCar by remember { mutableStateOf(false) }
    var confirmClear by remember { mutableStateOf(false) }
    val storageProblem by store.storageProblem.collectAsState()

    var section by remember { mutableStateOf(0) }
    ScreenColumn {
        ScreenHeader("Einstellungen", onBack = onBack)
        // Drei Bereiche: was zum gewählten Auto gehört, was für die ganze App gilt, und das Konto
        SegmentedControl(listOf("Auto", "App", "Konto"), section, { section = it })

        when (section) {
            0 -> {
                // Welches Auto wird bearbeitet? Direkt hier wechseln oder ein neues anlegen
                val cars = de.autoapp.obd.data.Garage.list(data)
                Row(
                    Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    cars.forEach { car ->
                        CarChip(car.name, car.active) { if (!car.active) store.switchCar(car.id) }
                    }
                    CarChip("+ Auto", false) { addCar = true }
                }
                Text("Alles hier gilt nur für „${data.profile.name}“.", color = c.muted, fontSize = 12.sp)

                AppCard(spacing = 6.dp) {
                    Label("Fahrzeug")
                    ListRow(
                        data.profile.name, data.profile.model.ifBlank { "Modell eintragen" },
                        trailingText = "ändern", onClick = { editCar = true },
                    )
                    CardDivider()
                    Text("Kraftstoff", color = c.muted, fontSize = 12.sp)
                    val fuels = listOf("Diesel", "Super E5", "Super E10")
                    SegmentedControl(
                        fuels, fuels.indexOfFirst { data.profile.fuelType.contains(it.removePrefix("Super "), true) }.coerceAtLeast(0),
                        { store.setProfile(data.profile.copy(fuelType = fuels[it])) },
                    )
                    CardDivider()
                    ListRow(
                        "Kilometerstand", "Nur nötig, wenn das Auto ihn nicht selbst meldet",
                        trailingText = data.odometerKm?.let { "${it.de()} km" } ?: "eintragen",
                        onClick = { editOdo = true },
                    )
                    CardDivider()
                    ListRow(
                        "Tankinhalt", "Wird mit Adapter automatisch gelesen",
                        trailingText = data.fuelLiters?.let { "${it.de(0)} von ${data.profile.tankCapacityL.de(0)} l" } ?: "eintragen",
                        onClick = { editFuel = true },
                    )
                }

                AppCard(spacing = 6.dp) {
                    Label("OBD2-Adapter")
                    ListRow("Adapter verbinden", "Bluetooth- oder WLAN-Adapter, Live-Werte, Fehlercodes", onClick = onOpenAdapter) {
                        androidx.compose.material3.Icon(AppIcons.ChevronRight, null, tint = c.muted)
                    }
                    CardDivider()
                    Text("Hersteller (für Zusatzwerte wie Tank in Litern)", color = c.muted, fontSize = 12.sp)
                    val profile = de.autoapp.obd.BrandProfile.of(data.profile.brand)
                    SegmentedControl(
                        de.autoapp.obd.BrandProfile.entries.map { it.label },
                        de.autoapp.obd.BrandProfile.entries.indexOf(profile),
                        { store.setBrand(de.autoapp.obd.BrandProfile.entries[it].key) },
                    )
                    Text(
                        de.autoapp.obd.VehicleProfiles.describe(profile, data.vehicle?.vin),
                        color = c.muted, fontSize = 12.sp, lineHeight = 17.sp,
                    )
                }

                HeroImageSettings(data, store)

                if (data.isSample) {
                    AppCard {
                        Label("Beispieldaten")
                        Text("Tankungen, Serviceheft, Erinnerungen und Parkplatz sind Beispielwerte.", color = c.muted, fontSize = 13.sp)
                        PillButton("Beispieldaten entfernen", onClick = { confirmClear = true }, primary = false)
                    }
                }

                if (cars.size > 1) {
                    PillButton("„${data.profile.name}“ löschen", onClick = { confirmRemoveCar = true }, primary = false,
                        modifier = Modifier.fillMaxWidth())
                }
            }

            1 -> {
                AppCard(spacing = 4.dp) {
                    Label("Darstellung")
                    SegmentedControl(listOf("Dunkel", "Hell"), if (data.darkMode) 0 else 1, { store.setDarkMode(it == 0) })
                }
                AppCard(spacing = 6.dp) {
                    Label("Mitteilungen")
                    SwitchRow(
                        "Mitteilungen aufs Handy",
                        "Selten: nach dem Abstellen (Ort, km, Tank), beim Tanken, bei knapper Reichweite",
                        data.notifyEnabled, { store.setNotifyEnabled(it) },
                    )
                }
                UpdateCard()
                storageProblem?.let { Text(it, color = c.bad, fontSize = 13.sp, lineHeight = 18.sp) }
                Text(
                    "Gilt für alle Autos. Die App liest nur – sie sendet keine Schreib-, Codier- oder Löschbefehle ans Auto. " +
                        "Deine Daten bleiben auf diesem Gerät – und mit Konto zusätzlich in deinem Konto.",
                    color = c.muted, fontSize = 12.sp, lineHeight = 17.sp,
                )
            }

            else -> {
                AccountCard(store.sync)
                Text("Mit Konto haben alle deine Geräte dieselben Autos und Daten.", color = c.muted, fontSize = 12.sp, lineHeight = 17.sp)
            }
        }
    }

    if (editOdo) {
        var text by remember { mutableStateOf(data.odometerKm?.toString() ?: "") }
        var err by remember { mutableStateOf<String?>(null) }
        FormDialog("Kilometerstand", onDismiss = { editOdo = false }, error = err, onConfirm = {
            val km = text.filter(Char::isDigit).toIntOrNull()
            if (km == null) { err = "Bitte eine Zahl eingeben"; false } else { store.setOdometer(km); true }
        }) {
            AppTextField(text, { text = it }, "Kilometer", keyboardType = KeyboardType.Number)
        }
    }
    if (editFuel) {
        var text by remember { mutableStateOf(data.fuelLiters?.de(0) ?: "") }
        var err by remember { mutableStateOf<String?>(null) }
        FormDialog("Tankinhalt", onDismiss = { editFuel = false }, error = err, onConfirm = {
            val l = parseGermanNumber(text)
            if (l == null || l < 0) { err = "Bitte Liter eingeben"; false } else { store.setFuelLiters(l); true }
        }) {
            AppTextField(text, { text = it }, "Liter (Tank ${data.profile.tankCapacityL.de(0)} l)", keyboardType = KeyboardType.Decimal)
        }
    }
    if (editCar) {
        var name by remember { mutableStateOf(data.profile.name) }
        var model by remember { mutableStateOf(data.profile.model) }
        var tank by remember { mutableStateOf(data.profile.tankCapacityL.de(0)) }
        var err by remember { mutableStateOf<String?>(null) }
        FormDialog("Mein Auto", onDismiss = { editCar = false }, error = err, onConfirm = {
            val l = parseGermanNumber(tank)
            when {
                name.isBlank() -> { err = "Bitte einen Namen eingeben"; false }
                l == null || l < 20 || l > 200 -> { err = "Tankgröße bitte in Litern (20–200)"; false }
                else -> { store.setProfile(data.profile.copy(name = name.trim(), model = model.trim(), tankCapacityL = l)); true }
            }
        }) {
            AppTextField(name, { name = it.take(30) }, "Name, z. B. Mein Golf")
            AppTextField(model, { model = it.take(40) }, "Modell, z. B. Golf 7 2.0 TDI")
            AppTextField(tank, { tank = it }, "Tankgröße in Litern", keyboardType = KeyboardType.Decimal)
        }
    }
    if (addCar) AddCarDialog(onDismiss = { addCar = false }) { store.addCar(it) }
    if (confirmRemoveCar) {
        FormDialog("„${data.profile.name}“ löschen?", confirmText = "Endgültig löschen", onDismiss = { confirmRemoveCar = false },
            onConfirm = { store.removeCar(data.carId); true }) {
            Text(
                "Tankbuch, Parkplatz, Fahrtenbuch, Service, Rechnungen und ABEs dieses Autos werden gelöscht – " +
                    "auch auf deinen anderen Geräten. Die anderen Autos bleiben.",
                color = c.muted, fontSize = 14.sp, lineHeight = 20.sp,
            )
        }
    }
    if (confirmClear) {
        FormDialog("Beispieldaten entfernen?", confirmText = "Entfernen", onDismiss = { confirmClear = false }, onConfirm = { store.clearSampleData(); true }) {
            Text("Alle Beispielwerte werden gelöscht. Danach trägst du eigene Werte ein.", color = c.muted, fontSize = 14.sp)
        }
    }
}


/** Auto-Auswahl als Glas-Pille. */
@Composable
private fun CarChip(text: String, on: Boolean, onClick: () -> Unit) {
    val c = colors()
    val shape = androidx.compose.foundation.shape.RoundedCornerShape(20.dp)
    Text(
        text, color = if (on) c.onAccent else c.text, fontSize = 14.sp,
        fontWeight = if (on) androidx.compose.ui.text.font.FontWeight.SemiBold else androidx.compose.ui.text.font.FontWeight.Medium,
        modifier = Modifier
            .then(if (on) Modifier.clip(shape).background(c.accent).gloss() else Modifier.glass(shape))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
    )
}
