package com.ipn.escom.gestorarchivos

import android.app.Application
import com.ipn.escom.gestorarchivos.data.FileManagerDatabase
import com.ipn.escom.gestorarchivos.data.repository.FileRepository

/**
 * Clase Application personalizada para el Gestor de Archivos
 * Maneja la inicialización de componentes globales y la base de datos
 */
class GestorArchivosApplication : Application() {
    
    // Instancia de la base de datos
    val database by lazy { FileManagerDatabase.getDatabase(this) }
    
    // Repositorio principal
    val repository by lazy { 
        FileRepository(
            favoriteFileDao = database.favoriteFileDao(),
            recentFileDao = database.recentFileDao()
        )
    }
    
    override fun onCreate() {
        super.onCreate()
        
        // Inicializar componentes globales si es necesario
        // Por ejemplo, configuraciones de logging, analytics, etc.
    }
    
    override fun onTerminate() {
        super.onTerminate()
        
        // Cerrar la base de datos al terminar la aplicación
        FileManagerDatabase.closeDatabase()
    }
}