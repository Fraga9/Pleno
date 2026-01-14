package com.example.pleno.core.di

import android.content.Context
import androidx.room.Room
import com.example.pleno.core.database.PlenaDatabase
import com.example.pleno.data.local.dao.DashboardDao
import com.example.pleno.data.local.dao.MealDao
import com.example.pleno.data.local.dao.MetricsDao
import com.example.pleno.data.local.dao.UserPreferencesDao
import com.example.pleno.data.local.dao.WorkoutDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Módulo de Hilt para la base de datos
 * Provee instancias singleton de PlenaDatabase y todos los DAOs
 */
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    /**
     * Provee la instancia singleton de PlenaDatabase
     */
    @Provides
    @Singleton
    fun providePlenaDatabase(
        @ApplicationContext context: Context
    ): PlenaDatabase {
        return Room.databaseBuilder(
            context,
            PlenaDatabase::class.java,
            PlenaDatabase.DATABASE_NAME
        )
            .addMigrations(
                PlenaDatabase.MIGRATION_1_2,  // Migración v1→v2: Porciones + AI
                PlenaDatabase.MIGRATION_2_3   // Migración v2→v3: TDEE Adaptativo
            )
            .build()
    }

    // ========== DAOs ==========

    @Provides
    @Singleton
    fun provideDashboardDao(database: PlenaDatabase): DashboardDao {
        return database.dashboardDao()
    }

    @Provides
    @Singleton
    fun provideMealDao(database: PlenaDatabase): MealDao {
        return database.mealDao()
    }

    @Provides
    @Singleton
    fun provideWorkoutDao(database: PlenaDatabase): WorkoutDao {
        return database.workoutDao()
    }

    @Provides
    @Singleton
    fun provideMetricsDao(database: PlenaDatabase): MetricsDao {
        return database.metricsDao()
    }

    @Provides
    @Singleton
    fun provideUserPreferencesDao(database: PlenaDatabase): UserPreferencesDao {
        return database.userPreferencesDao()
    }
}
