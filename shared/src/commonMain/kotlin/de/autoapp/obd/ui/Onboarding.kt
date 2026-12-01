package de.autoapp.obd.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import de.autoapp.obd.data.AppData
import de.autoapp.obd.data.AppStore
import de.autoapp.obd.data.parseGermanNumber

/** Einführung beim ersten Start: was die App kann, welches Auto, mit oder ohne Beispielwerte. */
@Composable
fun OnboardingScreen(data: AppData, store: AppStore) {
    val c = colors()
    var step by remember { mutableIntStateOf(0) }
    var name by remember { mutableStateOf("") }
    var model by remember { mutableStateOf("") }
    val fuels = listOf("Diesel", "Super E5", "Super E10")
    var fuel by remember { mutableIntStateOf(0) }
    var tank by remember { mutableStateOf("50") }
    val tankL = parseGermanNumber(tank)?.takeIf { it in 20.0..200.0 }

    fun profile() = data.profile.copy(
        name = name.trim().ifEmpty { "Mein Auto" }, model = model.trim(), fuelType = fuels[fuel],
        tankCapacityL = tankL ?: data.profile.tankCapacityL,
    )

    ScreenColumn {
        Spacer(Modifier.height(24.dp))
        Text("Schritt ${step + 1} von 3", color = c.accent, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        when (step) {
            0 -> {
                Text("Willkommen bei Auto App", color = c.text, fontSize = 32.sp, lineHeight = 38.sp, fontWeight = FontWeight.Bold)
                AppCard(spacing = 12.dp) {
                    listOf(
                        "⛽" to "Tank, Reichweite und Verbrauch – direkt aus dem Auto",
                        "📍" to "Wo das Auto steht – automatisch beim Abstellen",
                        "🔧" to "Fehlercodes in Klartext, Serviceheft, Erinnerungen",
                        "🧾" to "Rechnungen, ABEs, Fahrtenbuch und Kosten an einem Ort",
                    ).forEach { (icon, text) ->
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(icon, fontSize = 22.sp)
                            Text(text, color = c.text, fontSize = 15.sp, lineHeight = 21.sp)
                        }
                    }
                }
                Text(
                    "Für die Werte vom Auto brauchst du einen OBD2-Adapter (Bluetooth oder WLAN, ab ca. 15 €). " +
                        "Ohne Adapter funktionieren Tankbuch, Rechnungen und Parkplatz trotzdem.",
                    color = c.muted, fontSize = 13.sp, lineHeight = 19.sp,
                )
                PillButton("Los geht's", onClick = { step = 1 }, modifier = Modifier.fillMaxWidth())
            }
            1 -> {
                Text("Dein Auto", color = c.text, fontSize = 32.sp, lineHeight = 38.sp, fontWeight = FontWeight.Bold)
                AppCard(spacing = 10.dp) {
                    AppTextField(name, { name = it.take(30) }, "Name, z. B. Mein Golf")
                    AppTextField(model, { model = it.take(40) }, "Modell (optional), z. B. Golf 7 2.0 TDI")
                    Text("Kraftstoff", color = c.muted, fontSize = 12.sp)
                    SegmentedControl(fuels, fuel, { fuel = it })
                    AppTextField(tank, { tank = it }, "Tankgröße in Litern", keyboardType = KeyboardType.Decimal)
                    if (tank.isNotBlank() && tankL == null) Text("Bitte 20 bis 200 Liter", color = c.warn, fontSize = 12.sp)
                }
                Text("Alles lässt sich später in den Einstellungen ändern.", color = c.muted, fontSize = 13.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PillButton("Zurück", onClick = { step = 0 }, primary = false, modifier = Modifier.weight(1f))
                    PillButton("Weiter", onClick = { step = 2 }, enabled = tankL != null, modifier = Modifier.weight(1f))
                }
            }
            else -> {
                Text("Fast fertig", color = c.text, fontSize = 32.sp, lineHeight = 38.sp, fontWeight = FontWeight.Bold)
                AppCard(spacing = 10.dp) {
                    Text("Wie möchtest du starten?", color = c.text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                    Text(
                        "Mit Beispielwerten siehst du sofort, wie alles aussieht – entfernen kannst du sie jederzeit in den Einstellungen.",
                        color = c.muted, fontSize = 13.sp, lineHeight = 19.sp,
                    )
                    PillButton("Leer starten – mit meinen eigenen Daten", onClick = { store.finishOnboarding(profile(), keepSamples = false) },
                        modifier = Modifier.fillMaxWidth())
                    PillButton("Erst mit Beispielwerten umsehen", onClick = { store.finishOnboarding(profile(), keepSamples = true) },
                        primary = false, modifier = Modifier.fillMaxWidth())
                }
                Text(
                    "Tipp: Adapter einstecken, Zündung an, dann oben rechts ⚙ → „Adapter verbinden“.",
                    color = c.muted, fontSize = 13.sp, lineHeight = 19.sp,
                )
                PillButton("Zurück", onClick = { step = 1 }, primary = false)
            }
        }
    }
}
