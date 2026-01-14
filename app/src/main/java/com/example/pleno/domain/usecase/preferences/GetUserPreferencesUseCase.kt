package com.example.pleno.domain.usecase.preferences

import com.example.pleno.domain.model.UserPreferences
import com.example.pleno.domain.repository.UserPreferencesRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Use case para obtener las preferencias del usuario
 *
 * Retorna un Flow reactivo que se actualiza automáticamente
 * cuando las preferencias cambian
 */
class GetUserPreferencesUseCase @Inject constructor(
    private val userPreferencesRepository: UserPreferencesRepository
) {
    /**
     * Obtiene las preferencias del usuario como Flow
     * @return Flow<UserPreferences?> que emite cada vez que las preferencias cambian
     */
    operator fun invoke(): Flow<UserPreferences?> {
        return userPreferencesRepository.getUserPreferences()
    }

    /**
     * Obtiene las preferencias una sola vez (suspend)
     * Útil cuando no se necesita observar cambios
     */
    suspend fun getOnce(): UserPreferences? {
        return userPreferencesRepository.getUserPreferencesOnce()
    }
}
