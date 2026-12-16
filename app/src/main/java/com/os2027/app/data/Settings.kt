package com.os2027.app.data

import android.content.Context
import android.util.Base64
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

const val DEFAULT_WIDGET_ORDER = "overview,spending,budget,habits,events,goals,journal,shortcuts"

data class AppSettings(
    val onboarded: Boolean = false,
    val name: String = "",
    val birth: Long? = null,
    val phone: String = "",
    val email: String = "",
    val city: String = "",
    val languages: String = "",
    val interests: String = "",
    val skills: String = "",
    val bio: String = "",
    val themeMode: Int = 1,          // 0 système, 1 clair, 2 sombre
    val accent: Int = 0,
    val currency: String = "MGA",
    val dateFormat: String = "dd/MM/yyyy",
    val hideAmounts: Boolean = false,
    val secureWindow: Boolean = true,
    val pinHash: String = "",
    val pinSalt: String = "",
    val pinLength: Int = 4,
    val biometric: Boolean = false,
    val lockAfterSec: Int = 120,     // 0 immédiat, -1 jamais
    val widgetOrder: String = DEFAULT_WIDGET_ORDER,
    val widgetOff: String = "",
    val reminders: Boolean = false,
    val reminderHour: Int = 8,
    val autoBackupDays: Int = 0,     // 0 désactivé, 1 quotidien, 7 hebdomadaire
    val monthlyBudgetCents: Long = 0L
)

class SettingsStore(context: Context) {
    private val p = context.getSharedPreferences("os2027_settings", Context.MODE_PRIVATE)

    fun load(): AppSettings {
        val d = AppSettings()
        return AppSettings(
            onboarded = p.getBoolean("onboarded", d.onboarded),
            name = p.getString("name", d.name) ?: "",
            birth = if (p.contains("birth")) p.getLong("birth", 0L) else null,
            phone = p.getString("phone", "") ?: "",
            email = p.getString("email", "") ?: "",
            city = p.getString("city", "") ?: "",
            languages = p.getString("languages", "") ?: "",
            interests = p.getString("interests", "") ?: "",
            skills = p.getString("skills", "") ?: "",
            bio = p.getString("bio", "") ?: "",
            themeMode = p.getInt("themeMode", d.themeMode),
            accent = p.getInt("accent", d.accent),
            currency = p.getString("currency", d.currency) ?: d.currency,
            dateFormat = p.getString("dateFormat", d.dateFormat) ?: d.dateFormat,
            hideAmounts = p.getBoolean("hideAmounts", d.hideAmounts),
            secureWindow = p.getBoolean("secureWindow", d.secureWindow),
            pinHash = p.getString("pinHash", "") ?: "",
            pinSalt = p.getString("pinSalt", "") ?: "",
            pinLength = p.getInt("pinLength", d.pinLength),
            biometric = p.getBoolean("biometric", d.biometric),
            lockAfterSec = p.getInt("lockAfterSec", d.lockAfterSec),
            widgetOrder = p.getString("widgetOrder", d.widgetOrder) ?: d.widgetOrder,
            widgetOff = p.getString("widgetOff", "") ?: "",
            reminders = p.getBoolean("reminders", d.reminders),
            reminderHour = p.getInt("reminderHour", d.reminderHour),
            autoBackupDays = p.getInt("autoBackupDays", d.autoBackupDays),
            monthlyBudgetCents = p.getLong("monthlyBudgetCents", 0L)
        )
    }

    fun save(s: AppSettings) {
        val e = p.edit()
        e.putBoolean("onboarded", s.onboarded)
        e.putString("name", s.name)
        val b = s.birth
        if (b == null) e.remove("birth") else e.putLong("birth", b)
        e.putString("phone", s.phone)
        e.putString("email", s.email)
        e.putString("city", s.city)
        e.putString("languages", s.languages)
        e.putString("interests", s.interests)
        e.putString("skills", s.skills)
        e.putString("bio", s.bio)
        e.putInt("themeMode", s.themeMode)
        e.putInt("accent", s.accent)
        e.putString("currency", s.currency)
        e.putString("dateFormat", s.dateFormat)
        e.putBoolean("hideAmounts", s.hideAmounts)
        e.putBoolean("secureWindow", s.secureWindow)
        e.putString("pinHash", s.pinHash)
        e.putString("pinSalt", s.pinSalt)
        e.putInt("pinLength", s.pinLength)
        e.putBoolean("biometric", s.biometric)
        e.putInt("lockAfterSec", s.lockAfterSec)
        e.putString("widgetOrder", s.widgetOrder)
        e.putString("widgetOff", s.widgetOff)
        e.putBoolean("reminders", s.reminders)
        e.putInt("reminderHour", s.reminderHour)
        e.putInt("autoBackupDays", s.autoBackupDays)
        e.putLong("monthlyBudgetCents", s.monthlyBudgetCents)
        e.apply()
    }
}

/** Le code PIN n'est jamais stocké en clair : seul un hachage PBKDF2 salé est conservé. */
object Pin {
    fun newSalt(): String {
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        return Base64.encodeToString(bytes, Base64.NO_WRAP)
    }

    fun hash(pin: String, saltB64: String): String {
        val salt = Base64.decode(saltB64, Base64.NO_WRAP)
        val spec = PBEKeySpec(pin.toCharArray(), salt, 50_000, 256)
        val key = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
        return Base64.encodeToString(key, Base64.NO_WRAP)
    }

    fun verify(pin: String, saltB64: String, expected: String): Boolean {
        if (saltB64.isEmpty() || expected.isEmpty()) return false
        return MessageDigest.isEqual(hash(pin, saltB64).toByteArray(), expected.toByteArray())
    }
}
