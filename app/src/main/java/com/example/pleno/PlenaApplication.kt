package com.example.pleno

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Aplicación principal de Pleno
 *
 * @HiltAndroidApp genera el código necesario para Hilt Dependency Injection
 * Este es el punto de entrada de la app donde se inicializa Hilt
 */
@HiltAndroidApp
class PlenaApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // Inicialización global si es necesaria
    }
}
