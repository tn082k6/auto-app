package de.autoapp.obd.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import de.autoapp.obd.data.CarProfile
import de.autoapp.obd.data.parseGermanNumber

/** Letzte Seite im Autobild: neues Auto anlegen. */
@Composable
fun AddCarPage(onAdd: () -> Unit) {
    val c = colors()
    Column(
        Modifier.fillMaxWidth().height(300.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
    ) {
        Box(Modifier.size(72.dp).glass(CircleShape, strong = true), contentAlignment = Alignment.Center) {
            Text("+", color = c.accent, fontSize = 36.sp, fontWeight = FontWeight.Bold)
        }
        Text("Weiteres Auto", color = c.text, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text("Jedes Auto hat eigenen Tank, Parkplatz, Fahrtenbuch, Service und Belege.",
            color = c.muted, fontSize = 13.sp, lineHeight = 18.sp)
        PillButton("Auto hinzufügen", onClick = onAdd)
    }
}

/** Name, Modell, Kraftstoff, Tank – dann ist das neue Auto gewählt. */
@Composable
fun AddCarDialog(onDismiss: () -> Unit, onAdd: (CarProfile) -> Unit) {
    val c = colors()
    var name by remember { mutableStateOf("") }
    var model by remember { mutableStateOf("") }
    var tank by remember { mutableStateOf("50") }
    val fuels = listOf("Diesel", "Super E5", "Super E10")
    var fuel by remember { mutableIntStateOf(0) }
    var err by remember { mutableStateOf<String?>(null) }
    FormDialog("Neues Auto", confirmText = "Hinzufügen", onDismiss = onDismiss, error = err, onConfirm = {
        val l = parseGermanNumber(tank)
        when {
            name.isBlank() -> { err = "Bitte einen Namen eingeben"; false }
            l == null || l < 20 || l > 200 -> { err = "Tankgröße bitte in Litern (20–200)"; false }
            else -> { onAdd(CarProfile(name = name.trim(), model = model.trim(), fuelType = fuels[fuel], tankCapacityL = l)); true }
        }
    }) {
        AppTextField(name, { name = it.take(30) }, "Name, z. B. Papas Passat")
        AppTextField(model, { model = it.take(40) }, "Modell (optional)")
        Text("Kraftstoff", color = c.muted, fontSize = 12.sp)
        SegmentedControl(fuels, fuel, { fuel = it })
        AppTextField(tank, { tank = it }, "Tankgröße in Litern", keyboardType = KeyboardType.Decimal)
    }
}
