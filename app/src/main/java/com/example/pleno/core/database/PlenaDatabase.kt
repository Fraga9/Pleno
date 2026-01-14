package com.example.pleno.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.pleno.data.local.dao.DashboardDao
import com.example.pleno.data.local.dao.MealDao
import com.example.pleno.data.local.dao.MetricsDao
import com.example.pleno.data.local.dao.UserPreferencesDao
import com.example.pleno.data.local.dao.WorkoutDao
import com.example.pleno.data.local.entity.DailyCheckEntity
import com.example.pleno.data.local.entity.ExerciseEntity
import com.example.pleno.data.local.entity.ExerciseSetEntity
import com.example.pleno.data.local.entity.FrequentMealEntity
import com.example.pleno.data.local.entity.InBodyLogEntity
import com.example.pleno.data.local.entity.JournalEntryEntity
import com.example.pleno.data.local.entity.MealLogEntity
import com.example.pleno.data.local.entity.UserPreferencesEntity
import com.example.pleno.data.local.entity.WaterLogEntity
import com.example.pleno.data.local.entity.WeightLogEntity
import com.example.pleno.data.local.entity.WorkoutRoutineEntity

/**
 * Base de datos principal de Pleno
 *
 * Contiene 11 entidades para los 5 módulos + Preferencias:
 * - Dashboard: DailyCheckEntity, WaterLogEntity
 * - Nutrición: FrequentMealEntity, MealLogEntity
 * - Entrenamiento: WorkoutRoutineEntity, ExerciseEntity, ExerciseSetEntity
 * - Métricas: WeightLogEntity, JournalEntryEntity, InBodyLogEntity
 * - Preferencias: UserPreferencesEntity (Singleton - TDEE Adaptativo)
 *
 * Version 1: Base de datos inicial
 * Version 2: Soporte para porciones variables + AI calórico
 * Version 3: TDEE Adaptativo + Preferencias globales (Single Source of Truth)
 */
@Database(
    entities = [
        // Dashboard
        DailyCheckEntity::class,
        WaterLogEntity::class,

        // Nutrición
        FrequentMealEntity::class,
        MealLogEntity::class,

        // Entrenamiento
        WorkoutRoutineEntity::class,
        ExerciseEntity::class,
        ExerciseSetEntity::class,  // ⭐ Crítica para Ghost feature

        // Métricas
        WeightLogEntity::class,
        JournalEntryEntity::class,
        InBodyLogEntity::class,

        // Preferencias
        UserPreferencesEntity::class  // ⭐ Single Source of Truth para TDEE
    ],
    version = 3,  // Incrementado para TDEE Adaptativo
    exportSchema = true  // Exporta schema para versionado
)
abstract class PlenaDatabase : RoomDatabase() {

    // DAOs abstractos
    abstract fun dashboardDao(): DashboardDao
    abstract fun mealDao(): MealDao
    abstract fun workoutDao(): WorkoutDao
    abstract fun metricsDao(): MetricsDao
    abstract fun userPreferencesDao(): UserPreferencesDao

    companion object {
        const val DATABASE_NAME = "plena_database"

        /**
         * Migración 1 → 2: Soporte para porciones variables + AI calórico
         *
         * Cambios:
         * - FrequentMealEntity: + servingSize, + servingUnit
         * - MealLogEntity: + servingMultiplier, + servingSize, + servingUnit, + source, + aiConfidence
         */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                // FrequentMealEntity: agregar campos de porción
                database.execSQL("ALTER TABLE frequent_meals ADD COLUMN servingSize REAL NOT NULL DEFAULT 1.0")
                database.execSQL("ALTER TABLE frequent_meals ADD COLUMN servingUnit TEXT NOT NULL DEFAULT 'porción'")

                // MealLogEntity: agregar campos de porción y tracking de fuente (AI)
                database.execSQL("ALTER TABLE meal_logs ADD COLUMN servingMultiplier REAL NOT NULL DEFAULT 1.0")
                database.execSQL("ALTER TABLE meal_logs ADD COLUMN servingSize REAL")
                database.execSQL("ALTER TABLE meal_logs ADD COLUMN servingUnit TEXT")
                database.execSQL("ALTER TABLE meal_logs ADD COLUMN source TEXT NOT NULL DEFAULT 'manual'")
                database.execSQL("ALTER TABLE meal_logs ADD COLUMN aiConfidence REAL")
            }
        }

        /**
         * Migración 2 → 3: TDEE Adaptativo + Preferencias Globales
         *
         * Cambios:
         * - Nueva tabla: user_preferences (Singleton - Single Source of Truth)
         * - Valores iniciales INTELIGENTES:
         *   * Si existe InBody: Calcula desde BMR real del usuario
         *   * Si no existe InBody: Usa defaults optimizados para ectomorfo
         */
        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(database: SupportSQLiteDatabase) {
                val currentTimestamp = System.currentTimeMillis()

                // Crear tabla user_preferences
                database.execSQL("""
                    CREATE TABLE IF NOT EXISTS user_preferences (
                        id INTEGER PRIMARY KEY NOT NULL,
                        currentTdee INTEGER NOT NULL,
                        tdeeCalculatedAt INTEGER NOT NULL,
                        isAdaptiveTdee INTEGER NOT NULL,
                        tdeeErrorMargin INTEGER,
                        calorieGoal INTEGER NOT NULL,
                        proteinGoal INTEGER NOT NULL,
                        activityFactor REAL NOT NULL,
                        bulkingSurplus INTEGER NOT NULL,
                        tdeeWindowDays INTEGER NOT NULL,
                        proteinPerKg REAL NOT NULL,
                        updatedAt INTEGER NOT NULL
                    )
                """.trimIndent())

                // Intentar obtener el último InBody para calcular valores personalizados
                val cursor = database.query(
                    "SELECT basalMetabolicRate, weightKg FROM inbody_logs ORDER BY date DESC LIMIT 1"
                )

                val (tdee, calorieGoal, proteinGoal) = if (cursor.moveToFirst()) {
                    // Existe InBody - Calcular desde BMR real del usuario
                    val bmr = cursor.getInt(0)  // basalMetabolicRate
                    val weightKg = cursor.getDouble(1)  // weightKg

                    val calculatedTdee = (bmr * 1.55).toInt()  // TDEE = BMR × 1.55
                    val calculatedCalorieGoal = calculatedTdee + 500  // Meta = TDEE + 500
                    val calculatedProteinGoal = (weightKg * 2.5).toInt()  // Proteína = Peso × 2.5

                    Triple(calculatedTdee, calculatedCalorieGoal, calculatedProteinGoal)
                } else {
                    // No existe InBody - Usar defaults
                    Triple(2800, 3300, 140)
                }
                cursor.close()

                // Insertar valores iniciales (Singleton con id = 1)
                database.execSQL("""
                    INSERT INTO user_preferences (
                        id,
                        currentTdee,
                        tdeeCalculatedAt,
                        isAdaptiveTdee,
                        tdeeErrorMargin,
                        calorieGoal,
                        proteinGoal,
                        activityFactor,
                        bulkingSurplus,
                        tdeeWindowDays,
                        proteinPerKg,
                        updatedAt
                    ) VALUES (
                        1,
                        $tdee,
                        $currentTimestamp,
                        0,
                        NULL,
                        $calorieGoal,
                        $proteinGoal,
                        1.55,
                        500,
                        21,
                        2.5,
                        $currentTimestamp
                    )
                """.trimIndent())
            }
        }
    }
}
