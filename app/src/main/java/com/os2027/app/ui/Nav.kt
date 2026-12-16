package com.os2027.app.ui

enum class AppTab { Home, Tasks, Calendar, Insights, Profile }

enum class AppPage {
    Notes, Journal, Goals, Projects, Finance, Documents, Search, Backup, Settings,
    Module, Habits, Briefing, Review, Timeline
}

/** Résultat de la recherche globale. */
data class Hit(
    val kind: String,
    val title: String,
    val detail: String,
    val page: AppPage? = null,
    val tab: AppTab? = null,
    val module: String? = null
)

val WIDGETS = listOf(
    "overview" to "Chiffres du moment",
    "spending" to "Graphique des dépenses",
    "budget" to "Limite de dépenses mensuelle",
    "habits" to "Habitudes du jour",
    "events" to "Événements à venir",
    "goals" to "Objectifs en cours",
    "journal" to "Journal du jour",
    "shortcuts" to "Modules"
)
