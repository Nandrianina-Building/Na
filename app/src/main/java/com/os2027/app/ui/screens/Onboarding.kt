package com.os2027.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.os2027.app.data.L
import com.os2027.app.ui.AppViewModel
import com.os2027.app.ui.components.AppButton
import com.os2027.app.ui.components.Chip
import com.os2027.app.ui.components.ChipRow
import com.os2027.app.ui.components.Field
import com.os2027.app.ui.components.GhostButton
import com.os2027.app.ui.components.NLogo
import com.os2027.app.ui.theme.Os

@Composable
fun OnboardingScreen(vm: AppViewModel) {
    var step by rememberSaveable { mutableStateOf(0) }
    var name by rememberSaveable { mutableStateOf("") }
    var currency by rememberSaveable { mutableStateOf("MGA") }
    var pinLen by rememberSaveable { mutableStateOf(4) }
    var pin by remember { mutableStateOf("") }
    var pin2 by remember { mutableStateOf("") }

    fun finish(withPin: Boolean) {
        if (withPin) vm.setPin(pin)
        vm.update { it.copy(onboarded = true, name = name.trim(), currency = currency.trim().uppercase().ifEmpty { "MGA" }) }
    }

    Column(
        Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 28.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        when (step) {
            0 -> {
                NLogo(88.dp)
                Spacer(Modifier.height(14.dp))
                Text("NahLife", style = MaterialTheme.typography.displayMedium, color = Os.c.ink)
                Spacer(Modifier.height(8.dp))
                Text("Votre année, au complet.", style = MaterialTheme.typography.headlineMedium, color = Os.c.ink)
                Spacer(Modifier.height(14.dp))
                Text(
                    "Tâches, agenda, objectifs, journal, argent, documents : tout est rangé au même endroit, " +
                        "enregistré sur ce téléphone, sans compte et sans connexion.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Os.c.inkSoft
                )
                Spacer(Modifier.height(32.dp))
                AppButton("Commencer", { step = 1 }, Modifier.fillMaxWidth())
            }
            1 -> {
                Text("Faisons connaissance", style = MaterialTheme.typography.headlineMedium, color = Os.c.ink)
                Spacer(Modifier.height(18.dp))
                Field(name, { name = it }, "Votre prénom")
                Spacer(Modifier.height(18.dp))
                Text("Devise principale", style = MaterialTheme.typography.titleSmall, color = Os.c.inkSoft)
                Spacer(Modifier.height(8.dp))
                ChipRow { L.CURRENCIES.forEach { c -> Chip(c, currency == c, { currency = c }) } }
                Spacer(Modifier.height(28.dp))
                AppButton("Continuer", { step = 2 }, Modifier.fillMaxWidth(), enabled = name.isNotBlank())
            }
            else -> {
                Text("Protéger l'application", style = MaterialTheme.typography.headlineMedium, color = Os.c.ink)
                Spacer(Modifier.height(10.dp))
                Text(
                    "Un code PIN verrouille l'accès à vos données. Il n'est jamais enregistré en clair. " +
                        "Vous pourrez l'ajouter ou le changer plus tard dans les réglages.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Os.c.inkSoft
                )
                Spacer(Modifier.height(18.dp))
                ChipRow {
                    Chip("4 chiffres", pinLen == 4, { pinLen = 4; pin = ""; pin2 = "" })
                    Chip("6 chiffres", pinLen == 6, { pinLen = 6; pin = ""; pin2 = "" })
                }
                Spacer(Modifier.height(14.dp))
                PinInput(pin, { pin = it }, "Code PIN", pinLen)
                Spacer(Modifier.height(10.dp))
                PinInput(pin2, { pin2 = it }, "Confirmer le code", pinLen)
                Spacer(Modifier.height(24.dp))
                AppButton(
                    "Créer le code et entrer",
                    { finish(true) },
                    Modifier.fillMaxWidth(),
                    enabled = pin.length == pinLen && pin == pin2
                )
                GhostButton("Passer pour l'instant", { finish(false) }, Modifier.align(Alignment.CenterHorizontally))
            }
        }
    }
}
