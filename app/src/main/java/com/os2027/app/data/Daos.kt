package com.os2027.app.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {
    // ----- Tâches -----
    @Query("SELECT * FROM tasks WHERE archived = 0 ORDER BY done ASC, CASE WHEN dueDay IS NULL THEN 1 ELSE 0 END ASC, dueDay ASC, priority DESC, createdAt DESC")
    fun observeTasks(): Flow<List<TaskEntity>>

    @Upsert
    suspend fun upsertTask(t: TaskEntity): Long

    @Query("DELETE FROM tasks WHERE id = :id")
    suspend fun deleteTask(id: Long)

    @Query("UPDATE tasks SET goalId = NULL WHERE goalId = :goalId")
    suspend fun clearTaskGoal(goalId: Long)

    @Query("UPDATE tasks SET projectId = NULL WHERE projectId = :projectId")
    suspend fun clearTaskProject(projectId: Long)

    @Query("UPDATE transactions SET projectId = NULL WHERE projectId = :projectId")
    suspend fun clearTxProject(projectId: Long)

    // ----- Événements -----
    @Query("SELECT * FROM events ORDER BY CASE WHEN day IS NULL THEN 1 ELSE 0 END ASC, day ASC, startMin ASC")
    fun observeEvents(): Flow<List<EventEntity>>

    @Upsert
    suspend fun upsertEvent(e: EventEntity): Long

    @Query("DELETE FROM events WHERE id = :id")
    suspend fun deleteEvent(id: Long)

    // ----- Objectifs -----
    @Query("SELECT * FROM goals ORDER BY status ASC, priority DESC, CASE WHEN targetDay IS NULL THEN 1 ELSE 0 END ASC, targetDay ASC")
    fun observeGoals(): Flow<List<GoalEntity>>

    @Upsert
    suspend fun upsertGoal(g: GoalEntity): Long

    @Query("DELETE FROM goals WHERE id = :id")
    suspend fun deleteGoal(id: Long)

    // ----- Journal -----
    @Query("SELECT * FROM journal ORDER BY day DESC, createdAt DESC")
    fun observeJournal(): Flow<List<JournalEntity>>

    @Upsert
    suspend fun upsertJournal(j: JournalEntity): Long

    @Query("DELETE FROM journal WHERE id = :id")
    suspend fun deleteJournal(id: Long)

    // ----- Notes -----
    @Query("SELECT * FROM notes ORDER BY pinned DESC, updatedAt DESC")
    fun observeNotes(): Flow<List<NoteEntity>>

    @Upsert
    suspend fun upsertNote(n: NoteEntity): Long

    @Query("DELETE FROM notes WHERE id = :id")
    suspend fun deleteNote(id: Long)

    // ----- Projets -----
    @Query("SELECT * FROM projects ORDER BY status ASC, updatedAt DESC")
    fun observeProjects(): Flow<List<ProjectEntity>>

    @Upsert
    suspend fun upsertProject(p: ProjectEntity): Long

    @Query("DELETE FROM projects WHERE id = :id")
    suspend fun deleteProject(id: Long)

    // ----- Finances -----
    @Query("SELECT * FROM transactions ORDER BY day DESC, id DESC")
    fun observeTx(): Flow<List<TxEntity>>

    @Upsert
    suspend fun upsertTx(t: TxEntity): Long

    @Query("DELETE FROM transactions WHERE id = :id")
    suspend fun deleteTx(id: Long)

    // ----- Documents -----
    @Query("SELECT * FROM documents ORDER BY createdAt DESC")
    fun observeDocs(): Flow<List<DocEntity>>

    @Upsert
    suspend fun upsertDoc(d: DocEntity): Long

    @Query("DELETE FROM documents WHERE id = :id")
    suspend fun deleteDoc(id: Long)

    // ----- Éléments génériques -----
    @Query("SELECT * FROM items ORDER BY flag DESC, updatedAt DESC")
    fun observeItems(): Flow<List<ItemEntity>>

    @Upsert
    suspend fun upsertItem(i: ItemEntity): Long

    @Query("DELETE FROM items WHERE id = :id")
    suspend fun deleteItem(id: Long)

    @Query("SELECT * FROM habit_logs")
    fun observeHabitLogs(): Flow<List<HabitLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addHabitLog(l: HabitLogEntity)

    @Query("DELETE FROM habit_logs WHERE itemId = :itemId AND day = :day")
    suspend fun removeHabitLog(itemId: Long, day: Long)

    @Query("DELETE FROM habit_logs WHERE itemId = :itemId")
    suspend fun clearHabitLogs(itemId: Long)

    @Query("SELECT * FROM items WHERE module != 'habits' AND (title LIKE :q OR subtitle LIKE :q OR notes LIKE :q OR extra LIKE :q OR category LIKE :q) ORDER BY updatedAt DESC LIMIT 30")
    suspend fun searchItems(q: String): List<ItemEntity>

    // ----- Recherche globale -----
    @Query("SELECT * FROM tasks WHERE title LIKE :q OR notes LIKE :q ORDER BY updatedAt DESC LIMIT 25")
    suspend fun searchTasks(q: String): List<TaskEntity>

    @Query("SELECT * FROM events WHERE title LIKE :q OR notes LIKE :q OR location LIKE :q ORDER BY updatedAt DESC LIMIT 25")
    suspend fun searchEvents(q: String): List<EventEntity>

    @Query("SELECT * FROM goals WHERE title LIKE :q OR description LIKE :q OR indicator LIKE :q ORDER BY updatedAt DESC LIMIT 25")
    suspend fun searchGoals(q: String): List<GoalEntity>

    @Query("SELECT * FROM journal WHERE content LIKE :q ORDER BY day DESC LIMIT 25")
    suspend fun searchJournal(q: String): List<JournalEntity>

    @Query("SELECT * FROM notes WHERE title LIKE :q OR body LIKE :q ORDER BY updatedAt DESC LIMIT 25")
    suspend fun searchNotes(q: String): List<NoteEntity>

    @Query("SELECT * FROM projects WHERE name LIKE :q OR description LIKE :q OR techs LIKE :q ORDER BY updatedAt DESC LIMIT 25")
    suspend fun searchProjects(q: String): List<ProjectEntity>

    @Query("SELECT * FROM transactions WHERE description LIKE :q OR category LIKE :q ORDER BY day DESC LIMIT 25")
    suspend fun searchTx(q: String): List<TxEntity>

    @Query("SELECT * FROM documents WHERE title LIKE :q OR tags LIKE :q OR note LIKE :q OR originalName LIKE :q ORDER BY createdAt DESC LIMIT 25")
    suspend fun searchDocs(q: String): List<DocEntity>
}
