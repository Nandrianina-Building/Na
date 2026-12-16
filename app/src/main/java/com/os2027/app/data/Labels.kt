package com.os2027.app.data

object L {
    val PRIORITIES = listOf("Basse", "Normale", "Haute")
    val HORIZONS = listOf("Annuel", "Trimestriel", "Mensuel", "Hebdomadaire", "Long terme")
    val GOAL_STATUS = listOf("En cours", "Atteint", "Abandonné")
    val PROJECT_STATUS = listOf("À faire", "En cours", "Terminé", "Abandonné")
    val MOODS = listOf("😞", "😕", "😐", "🙂", "😄")
    val MOOD_NAMES = listOf("Difficile", "Bof", "Neutre", "Bien", "Excellent")
    val DOC_CATEGORIES = listOf(
        "Identité", "Éducation", "Travail", "Finances", "Santé",
        "Logement", "Contrats", "Administratif", "Certifications", "Autres"
    )
    val EXPENSE = listOf(
        "Alimentation", "Transport", "Logement", "Santé", "Études",
        "Loisirs", "Abonnements", "Shopping", "Autres"
    )
    val INCOME = listOf("Salaire", "Freelance", "Cadeau", "Remboursement", "Autres")
    val CURRENCIES = listOf("MGA", "EUR", "USD")
    val DATE_FORMATS = listOf("dd/MM/yyyy", "d MMM yyyy", "yyyy-MM-dd")
    val REMINDER_HOURS = listOf(7, 8, 9, 12, 18, 20)
    val BACKUP_OPTIONS = listOf("Désactivées" to 0, "Chaque jour" to 1, "Chaque semaine" to 7)
    val LOCK_OPTIONS = listOf("Immédiat" to 0, "30 s" to 30, "2 min" to 120, "5 min" to 300, "Jamais" to -1)
}
