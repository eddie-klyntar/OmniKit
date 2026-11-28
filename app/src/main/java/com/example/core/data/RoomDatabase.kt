package com.example.core.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "calc_history")
data class CalcHistoryEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val expression: String,
  val result: String,
  val timestampMs: Long = System.currentTimeMillis(),
)

@Entity(tableName = "saved_palettes")
data class SavedPaletteEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val name: String,
  val hexColorsCsv: String,
  val source: String,
  val timestampMs: Long = System.currentTimeMillis(),
)

@Entity(tableName = "timer_presets")
data class TimerPresetEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val kind: String, // "COUNTDOWN", "POMODORO", "HIIT"
  val name: String,
  val payloadJson: String,
)

@Entity(tableName = "generator_presets")
data class GeneratorPresetEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val kind: String, // "DICE", "COIN"
  val name: String,
  val payloadJson: String,
)

@Dao
interface CalcHistoryDao {
  @Query("SELECT * FROM calc_history ORDER BY timestampMs DESC LIMIT 50")
  fun getAll(): Flow<List<CalcHistoryEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(item: CalcHistoryEntity)

  @Query("DELETE FROM calc_history WHERE id = :id")
  suspend fun deleteById(id: Long)

  @Query("DELETE FROM calc_history")
  suspend fun clearAll()
}

@Dao
interface SavedPaletteDao {
  @Query("SELECT * FROM saved_palettes ORDER BY timestampMs DESC")
  fun getAll(): Flow<List<SavedPaletteEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(palette: SavedPaletteEntity)

  @Query("DELETE FROM saved_palettes WHERE id = :id")
  suspend fun deleteById(id: Long)
}

@Dao
interface TimerPresetDao {
  @Query("SELECT * FROM timer_presets WHERE kind = :kind ORDER BY id DESC")
  fun getByKind(kind: String): Flow<List<TimerPresetEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(preset: TimerPresetEntity)

  @Query("DELETE FROM timer_presets WHERE id = :id")
  suspend fun deleteById(id: Long)
}

@Dao
interface GeneratorPresetDao {
  @Query("SELECT * FROM generator_presets WHERE kind = :kind ORDER BY id DESC")
  fun getByKind(kind: String): Flow<List<GeneratorPresetEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(preset: GeneratorPresetEntity)

  @Query("DELETE FROM generator_presets WHERE id = :id")
  suspend fun deleteById(id: Long)
}

@Database(
  entities = [
    CalcHistoryEntity::class,
    SavedPaletteEntity::class,
    TimerPresetEntity::class,
    GeneratorPresetEntity::class,
  ],
  version = 1,
  exportSchema = false,
)
abstract class OmniDatabase : RoomDatabase() {
  abstract fun calcHistoryDao(): CalcHistoryDao
  abstract fun savedPaletteDao(): SavedPaletteDao
  abstract fun timerPresetDao(): TimerPresetDao
  abstract fun generatorPresetDao(): GeneratorPresetDao

  companion object {
    fun build(context: Context): OmniDatabase =
      Room.databaseBuilder(context.applicationContext, OmniDatabase::class.java, "omnikit.db")
        .fallbackToDestructiveMigration(true)
        .build()
  }
}

class LocalStoreRepository(private val db: OmniDatabase) {
  val calcHistory: Flow<List<CalcHistoryEntity>> = db.calcHistoryDao().getAll()
  val savedPalettes: Flow<List<SavedPaletteEntity>> = db.savedPaletteDao().getAll()

  fun timerPresets(kind: String): Flow<List<TimerPresetEntity>> = db.timerPresetDao().getByKind(kind)
  fun generatorPresets(kind: String): Flow<List<GeneratorPresetEntity>> = db.generatorPresetDao().getByKind(kind)

  suspend fun addCalcHistory(expr: String, result: String) {
    db.calcHistoryDao().insert(CalcHistoryEntity(expression = expr, result = result))
  }

  suspend fun deleteCalcHistoryById(id: Long) = db.calcHistoryDao().deleteById(id)

  suspend fun clearCalcHistory() = db.calcHistoryDao().clearAll()

  suspend fun savePalette(name: String, hexes: List<String>, source: String) {
    db.savedPaletteDao().insert(
      SavedPaletteEntity(name = name, hexColorsCsv = hexes.joinToString(","), source = source),
    )
  }

  suspend fun deletePalette(id: Long) = db.savedPaletteDao().deleteById(id)

  suspend fun saveTimerPreset(kind: String, name: String, payloadJson: String) {
    db.timerPresetDao().insert(TimerPresetEntity(kind = kind, name = name, payloadJson = payloadJson))
  }

  suspend fun deleteTimerPreset(id: Long) = db.timerPresetDao().deleteById(id)

  suspend fun saveGeneratorPreset(kind: String, name: String, payloadJson: String) {
    db.generatorPresetDao().insert(GeneratorPresetEntity(kind = kind, name = name, payloadJson = payloadJson))
  }

  suspend fun deleteGeneratorPreset(id: Long) = db.generatorPresetDao().deleteById(id)
}
