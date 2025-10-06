package com.ipn.escom.gestorarchivos.ui.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.ipn.escom.gestorarchivos.data.repository.FileRepository
import kotlinx.coroutines.launch

/**
 * ViewModel para la actividad principal
 * Maneja la lógica de negocio y la comunicación con el repositorio
 */
class MainViewModel(private val repository: FileRepository) : ViewModel() {
    
    /**
     * Enumeración para los temas disponibles
     */
    enum class Theme {
        IPN,    // Tema Guinda del IPN
        ESCOM   // Tema Azul de ESCOM
    }
    
    /**
     * Establecer el tema de la aplicación
     */
    fun setTheme(theme: Theme) {
        // Aquí se podría guardar la preferencia en SharedPreferences o DataStore
        // Por ahora solo aplicamos el cambio inmediatamente
    }
    
    /**
     * Refrescar los datos de la aplicación
     */
    fun refreshData() {
        viewModelScope.launch {
            // Aquí se pueden refrescar los datos necesarios
            // Por ejemplo, limpiar cachés obsoletos, verificar archivos eliminados, etc.
        }
    }
    
    /**
     * Obtener estadísticas básicas de la aplicación
     */
    fun getAppStats() = viewModelScope.launch {
        // Obtener estadísticas como número de favoritos, archivos recientes, etc.
    }
}

/**
 * Factory para crear instancias del MainViewModel
 */
class MainViewModelFactory(private val repository: FileRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MainViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}