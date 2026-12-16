package com.os2027.app.ui.screens

import android.content.Context
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Backspace
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import com.os2027.app.ui.AppViewModel
import com.os2027.app.ui.components.NLogo
import com.os2027.app.ui.theme.Os
import kotlinx.coroutines.delay

fun biometricAvailable(ctx: Context): Boolean =
    BiometricManager.from(ctx).canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_WEAK) ==
        BiometricManager.BIOMETRIC_SUCCESS

fun promptBiometric(activity: FragmentActivity, onSuccess: () -> Unit) {
    try {
        val executor = ContextCompat.getMainExecutor(activity)
        val prompt = BiometricPrompt(activity, executor, object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                onSuccess()
            }
        })
        val info = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Déverrouiller NahLife")
            .setNegativeButtonText("Utiliser le code")
            .setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_WEAK)
            .build()
        prompt.authenticate(info)
    } catch (e: Exception) {
        // L'utilisateur peut toujours saisir son code.
    }
}

@Composable
fun PinInput(value: String, onChange: (String) -> Unit, label: String, maxLen: Int) {
    OutlinedTextField(
        value = value,
        onValueChange = { v -> if (v.length <= maxLen && v.all { it.isDigit() }) onChange(v) },
        label = { Text(label) },
        singleLine = true,
        visualTransformation = PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Os.c.accent,
            unfocusedBorderColor = Os.c.outline,
            focusedLabelColor = Os.c.accent,
            cursorColor = Os.c.accent,
            focusedTextColor = Os.c.ink,
            unfocusedTextColor = Os.c.ink
        )
    )
}

@Composable
private fun KeyButton(label: String, onClick: () -> Unit) {
    Box(
        Modifier.size(74.dp).clip(CircleShape).background(Os.c.surface).clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(label, style = MaterialTheme.typography.headlineMedium, color = Os.c.ink)
    }
}

@Composable
fun LockScreen(vm: AppViewModel, activity: FragmentActivity) {
    val s by vm.settings.collectAsState()
    var entered by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }
    var failures by remember { mutableIntStateOf(0) }
    var blockedUntil by remember { mutableLongStateOf(0L) }
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    val blocked = now < blockedUntil
    val bioOk = s.biometric && biometricAvailable(activity)

    LaunchedEffect(Unit) {
        if (bioOk) promptBiometric(activity) { vm.unlock() }
    }
    LaunchedEffect(blockedUntil) {
        while (System.currentTimeMillis() < blockedUntil) {
            now = System.currentTimeMillis()
            delay(400)
        }
        now = System.currentTimeMillis()
    }

    fun press(d: String) {
        if (blocked || entered.length >= s.pinLength) return
        entered += d
        error = false
        if (entered.length == s.pinLength) {
            if (!vm.tryUnlock(entered)) {
                entered = ""
                error = true
                failures += 1
                if (failures >= 5) {
                    failures = 0
                    blockedUntil = System.currentTimeMillis() + 30_000L
                    now = System.currentTimeMillis()
                }
            }
        }
    }

    Box(
        Modifier
            .fillMaxSize()
            .clickable(indication = null, interactionSource = remember { MutableInteractionSource() }) {},
        contentAlignment = Alignment.Center
    ) {
        com.os2027.app.ui.components.GlassBackground(Modifier.fillMaxSize())
        Box(Modifier.fillMaxSize().systemBarsPadding(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(18.dp)) {
            NLogo(76.dp)
            Text("NahLife", style = MaterialTheme.typography.headlineMedium, color = Os.c.ink)
            val secondsLeft = ((blockedUntil - now) / 1000L).coerceAtLeast(0L)
            Text(
                when {
                    blocked -> "Trop d'essais. Réessayez dans $secondsLeft s."
                    error -> "Code incorrect."
                    else -> "Entrez votre code"
                },
                style = MaterialTheme.typography.bodyMedium,
                color = if (error || blocked) Os.c.bad else Os.c.inkSoft,
                textAlign = TextAlign.Center
            )
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp), modifier = Modifier.height(20.dp)) {
                repeat(s.pinLength) { i ->
                    Box(
                        Modifier
                            .size(14.dp)
                            .clip(CircleShape)
                            .background(if (i < entered.length) Os.c.accent else Os.c.outline)
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            listOf(listOf("1", "2", "3"), listOf("4", "5", "6"), listOf("7", "8", "9")).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(22.dp)) {
                    row.forEach { d -> KeyButton(d) { press(d) } }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(22.dp), verticalAlignment = Alignment.CenterVertically) {
                if (bioOk) {
                    Box(
                        Modifier.size(74.dp).clip(CircleShape).clickable { promptBiometric(activity) { vm.unlock() } },
                        contentAlignment = Alignment.Center
                    ) { Icon(Icons.Rounded.Fingerprint, "Empreinte", tint = Os.c.accent, modifier = Modifier.size(32.dp)) }
                } else {
                    Spacer(Modifier.size(74.dp))
                }
                KeyButton("0") { press("0") }
                Box(
                    Modifier.size(74.dp).clip(CircleShape).clickable { entered = entered.dropLast(1) },
                    contentAlignment = Alignment.Center
                ) { Icon(Icons.Rounded.Backspace, "Effacer", tint = Os.c.inkSoft) }
            }
        }
    }
    }
}
