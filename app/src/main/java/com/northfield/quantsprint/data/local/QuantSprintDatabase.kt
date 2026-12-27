package com.northfield.quantsprint.data.local

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import com.northfield.quantsprint.domain.engine.FermiNode
import com.northfield.quantsprint.domain.engine.FermiTemplateKind
import com.northfield.quantsprint.domain.engine.FermiTree
import com.northfield.quantsprint.domain.model.DifficultyTier
import com.northfield.quantsprint.domain.model.DrillMode
import com.northfield.quantsprint.domain.model.OperationBucket
import com.northfield.quantsprint.domain.model.QuestionAttempt
import com.northfield.quantsprint.domain.model.SprintSummary
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.json.Json

private val dbJson = Json {
    ignoreUnknownKeys = true
    encodeDefaults = true
}

@Entity(tableName = "sprint_sessions")
data class SprintSessionEntity(
    @PrimaryKey val sessionId: String,
    val timestampEpochMs: Long,
    val modeId: String,
    val durationSeconds: Int,
    val selectedTierLevel: Int,
    val score: Int,
    val totalAnswered: Int,
    val accuracyPct: Int,
    val meanLatencyMs: Long,
    val p95LatencyMs: Long,
    val weakestBucketId: String?,
    val attemptsJson: String,
    val syncedAtEpochMs: Long = 0L,
) {
    fun toDomain(): SprintSummary {
        val attempts = runCatching {
            dbJson.decodeFromString<List<QuestionAttempt>>(attemptsJson)
        }.getOrDefault(emptyList())
        return SprintSummary(
            sessionId = sessionId,
            timestampEpochMs = timestampEpochMs,
            mode = DrillMode.entries.firstOrNull { it.id == modeId } ?: DrillMode.ZETAMAC,
            durationSeconds = durationSeconds,
            selectedTier = DifficultyTier.fromLevel(selectedTierLevel),
            score = score,
            totalAnswered = totalAnswered,
            accuracyPct = accuracyPct,
            meanLatencyMs = meanLatencyMs,
            p95LatencyMs = p95LatencyMs,
            weakestBucket = OperationBucket.entries.firstOrNull { it.id == weakestBucketId },
            attempts = attempts,
        )
    }

    companion object {
        fun fromDomain(summary: SprintSummary, syncedAtEpochMs: Long = 0L): SprintSessionEntity =
            SprintSessionEntity(
                sessionId = summary.sessionId,
                timestampEpochMs = summary.timestampEpochMs,
                modeId = summary.mode.id,
                durationSeconds = summary.durationSeconds,
                selectedTierLevel = summary.selectedTier.level,
                score = summary.score,
                totalAnswered = summary.totalAnswered,
                accuracyPct = summary.accuracyPct,
                meanLatencyMs = summary.meanLatencyMs,
                p95LatencyMs = summary.p95LatencyMs,
                weakestBucketId = summary.weakestBucket?.id,
                attemptsJson = dbJson.encodeToString(summary.attempts),
                syncedAtEpochMs = syncedAtEpochMs,
            )
    }
}

@Entity(tableName = "fermi_trees")
data class FermiTreeEntity(
    @PrimaryKey val id: String,
    val title: String,
    val industry: String,
    val templateKind: String,
    val targetUnit: String,
    val nodesJson: String,
    val updatedAtEpochMs: Long,
    val syncedAtEpochMs: Long = 0L,
) {
    fun toDomain(): FermiTree {
        val nodes = runCatching {
            dbJson.decodeFromString<List<FermiNode>>(nodesJson)
        }.getOrDefault(emptyList())
        return FermiTree(
            id = id,
            title = title,
            industry = industry,
            templateKind = FermiTemplateKind.entries.firstOrNull { it.name == templateKind }
                ?: FermiTemplateKind.TOP_DOWN,
            targetUnit = targetUnit,
            nodes = nodes,
            updatedAtEpochMs = updatedAtEpochMs,
        )
    }

    companion object {
        fun fromDomain(tree: FermiTree, syncedAtEpochMs: Long = 0L): FermiTreeEntity =
            FermiTreeEntity(
                id = tree.id,
                title = tree.title,
                industry = tree.industry,
                templateKind = tree.templateKind.name,
                targetUnit = tree.targetUnit,
                nodesJson = dbJson.encodeToString(tree.nodes),
                updatedAtEpochMs = tree.updatedAtEpochMs,
                syncedAtEpochMs = syncedAtEpochMs,
            )
    }
}

@Entity(tableName = "custom_presets")
data class CustomPresetEntity(
    @PrimaryKey val id: String,
    val name: String,
    val industry: String,
    val modeId: String,
    val tierLevel: Int,
    val focusBucketId: String?,
    val promptScenario: String,
    val updatedAtEpochMs: Long,
)

@Dao
interface SprintSessionDao {
    @Query("SELECT * FROM sprint_sessions ORDER BY timestampEpochMs DESC")
    fun observeAll(): Flow<List<SprintSessionEntity>>

    @Query("SELECT * FROM sprint_sessions ORDER BY timestampEpochMs DESC")
    suspend fun getAll(): List<SprintSessionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: SprintSessionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(entities: List<SprintSessionEntity>)
}

@Dao
interface FermiTreeDao {
    @Query("SELECT * FROM fermi_trees ORDER BY updatedAtEpochMs DESC")
    fun observeAll(): Flow<List<FermiTreeEntity>>

    @Query("SELECT * FROM fermi_trees ORDER BY updatedAtEpochMs DESC")
    suspend fun getAll(): List<FermiTreeEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: FermiTreeEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(entities: List<FermiTreeEntity>)

    @Query("DELETE FROM fermi_trees WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface CustomPresetDao {
    @Query("SELECT * FROM custom_presets ORDER BY updatedAtEpochMs DESC")
    fun observeAll(): Flow<List<CustomPresetEntity>>

    @Query("SELECT * FROM custom_presets ORDER BY updatedAtEpochMs DESC")
    suspend fun getAll(): List<CustomPresetEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: CustomPresetEntity)
}

@Database(
    entities = [
        SprintSessionEntity::class,
        FermiTreeEntity::class,
        CustomPresetEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class QuantSprintDatabase : RoomDatabase() {
    abstract fun sprintSessionDao(): SprintSessionDao
    abstract fun fermiTreeDao(): FermiTreeDao
    abstract fun customPresetDao(): CustomPresetDao
}
