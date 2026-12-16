package com.os2027.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

// Toutes les dates « jour » sont stockées en epochDay (nombre de jours depuis 1970-01-01).
// Une date nulle = date inconnue (ex. la rentrée à 42 avant d'être annoncée).

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val notes: String = "",
    val priority: Int = 1,
    val dueDay: Long? = null,
    val done: Boolean = false,
    val doneAt: Long? = null,
    val goalId: Long? = null,
    val projectId: Long? = null,
    val archived: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "events")
data class EventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val notes: String = "",
    val day: Long? = null,
    val planned: Boolean = false,
    val startMin: Int? = null,
    val location: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "goals")
data class GoalEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String = "",
    val horizon: Int = 0,
    val year: Int = 2027,
    val priority: Int = 1,
    val targetDay: Long? = null,
    val progress: Int = 0,
    val status: Int = 0,
    val indicator: String = "",
    val obstacles: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "journal")
data class JournalEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val day: Long,
    val mood: Int = 2,
    val content: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val body: String = "",
    val pinned: Boolean = false,
    val archived: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val description: String = "",
    val status: Int = 0,
    val techs: String = "",
    val repoUrl: String = "",
    val startDay: Long? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

/** type : 0 = dépense, 1 = revenu. Montant en centièmes de la devise (ex. 1500 MGA = 150000). */
@Entity(tableName = "transactions")
data class TxEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: Int = 0,
    val amountCents: Long = 0,
    val category: String = "",
    val description: String = "",
    val day: Long,
    val projectId: Long? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "documents")
data class DocEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val category: String = "Autres",
    val tags: String = "",
    val fileName: String = "",
    val originalName: String = "",
    val mime: String = "application/octet-stream",
    val sizeBytes: Long = 0,
    val expiryDay: Long? = null,
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

/**
 * Élément générique des modules (contacts, santé, biens, logement, vie numérique, loisirs, voyages,
 * shopping, carrière, développement, éducation, 42, habitudes, bilans). Le module décide des champs affichés.
 */
@Entity(tableName = "items")
data class ItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val module: String,
    val title: String,
    val subtitle: String = "",
    val category: String = "",
    val status: Int = 0,
    val day: Long? = null,
    val endDay: Long? = null,
    val amountCents: Long? = null,
    val link: String = "",
    val extra: String = "",
    val notes: String = "",
    val flag: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "habit_logs", primaryKeys = ["itemId", "day"])
data class HabitLogEntity(
    val itemId: Long,
    val day: Long
)
