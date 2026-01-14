package com.example.pleno.core.di

import com.example.pleno.data.repository.AICalorieRepositoryImpl
import com.example.pleno.data.repository.DashboardRepositoryImpl
import com.example.pleno.data.repository.ExportRepositoryImpl
import com.example.pleno.data.repository.MealRepositoryImpl
import com.example.pleno.data.repository.MetricsRepositoryImpl
import com.example.pleno.data.repository.UserPreferencesRepositoryImpl
import com.example.pleno.data.repository.WorkoutRepositoryImpl
import com.example.pleno.domain.repository.AICalorieRepository
import com.example.pleno.domain.repository.DashboardRepository
import com.example.pleno.domain.repository.ExportRepository
import com.example.pleno.domain.repository.MealRepository
import com.example.pleno.domain.repository.MetricsRepository
import com.example.pleno.domain.repository.UserPreferencesRepository
import com.example.pleno.domain.repository.WorkoutRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Módulo Hilt para inyección de dependencias de repositorios
 *
 * Usa @Binds para vincular implementaciones concretas con interfaces
 * Todos los repositorios son Singleton para mantener consistencia de datos
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    /**
     * Proporciona la implementación de DashboardRepository
     */
    @Binds
    @Singleton
    abstract fun bindDashboardRepository(
        dashboardRepositoryImpl: DashboardRepositoryImpl
    ): DashboardRepository

    /**
     * Proporciona la implementación de MealRepository
     */
    @Binds
    @Singleton
    abstract fun bindMealRepository(
        mealRepositoryImpl: MealRepositoryImpl
    ): MealRepository

    /**
     * Proporciona la implementación de WorkoutRepository
     * ⭐ INCLUYE el Ghost feature
     */
    @Binds
    @Singleton
    abstract fun bindWorkoutRepository(
        workoutRepositoryImpl: WorkoutRepositoryImpl
    ): WorkoutRepository

    /**
     * Proporciona la implementación de MetricsRepository
     */
    @Binds
    @Singleton
    abstract fun bindMetricsRepository(
        metricsRepositoryImpl: MetricsRepositoryImpl
    ): MetricsRepository

    /**
     * Proporciona la implementación de ExportRepository
     */
    @Binds
    @Singleton
    abstract fun bindExportRepository(
        exportRepositoryImpl: ExportRepositoryImpl
    ): ExportRepository

    /**
     * Proporciona la implementación de AICalorieRepository
     * Integración con Gemini para análisis calórico con IA
     */
    @Binds
    @Singleton
    abstract fun bindAICalorieRepository(
        aiCalorieRepositoryImpl: AICalorieRepositoryImpl
    ): AICalorieRepository

    /**
     * Proporciona la implementación de UserPreferencesRepository
     * ⭐ Single Source of Truth para TDEE Adaptativo y metas nutricionales
     */
    @Binds
    @Singleton
    abstract fun bindUserPreferencesRepository(
        userPreferencesRepositoryImpl: UserPreferencesRepositoryImpl
    ): UserPreferencesRepository
}
