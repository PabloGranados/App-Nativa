package com.ipn.escom.gestorarchivos.utils

import android.content.Context
import android.content.SharedPreferences
import androidx.appcompat.app.AppCompatDelegate
import androidx.preference.PreferenceManager
import com.ipn.escom.gestorarchivos.R

/**
 * Utilidades para el manejo de temas de la aplicación
 */
object ThemeUtils {
    
    private const val THEME_KEY = "app_theme"
    private const val DEFAULT_THEME = "ipn"
    
    /**
     * Aplicar el tema guardado en las preferencias
     */
    fun applyTheme(context: Context) {
        val preferences = PreferenceManager.getDefaultSharedPreferences(context)
        val theme = preferences.getString(THEME_KEY, DEFAULT_THEME) ?: DEFAULT_THEME
        
        when (theme) {
            "ipn" -> {
                context.setTheme(R.style.Theme_GestorArchivos_IPN)
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
            }
            "escom" -> {
                context.setTheme(R.style.Theme_GestorArchivos_ESCOM)
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
            }
            "system" -> {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
            }
        }
    }
    
    /**
     * Obtener el tema actual
     */
    fun getCurrentTheme(context: Context): String {
        val preferences = PreferenceManager.getDefaultSharedPreferences(context)
        return preferences.getString(THEME_KEY, DEFAULT_THEME) ?: DEFAULT_THEME
    }
    
    /**
     * Guardar el tema seleccionado
     */
    fun saveTheme(context: Context, theme: String) {
        val preferences = PreferenceManager.getDefaultSharedPreferences(context)
        preferences.edit()
            .putString(THEME_KEY, theme)
            .apply()
    }
    
    /**
     * Verificar si se debe mostrar archivos ocultos
     */
    fun shouldShowHiddenFiles(context: Context): Boolean {
        val preferences = PreferenceManager.getDefaultSharedPreferences(context)
        return preferences.getBoolean("show_hidden_files", false)
    }
    
    /**
     * Verificar si se debe confirmar antes de eliminar
     */
    fun shouldConfirmDelete(context: Context): Boolean {
        val preferences = PreferenceManager.getDefaultSharedPreferences(context)
        return preferences.getBoolean("confirm_delete", true)
    }
    
    /**
     * Obtener el tipo de ordenamiento por defecto
     */
    fun getDefaultSortType(context: Context): String {
        val preferences = PreferenceManager.getDefaultSharedPreferences(context)
        return preferences.getString("default_sort", "name") ?: "name"
    }
    
    /**
     * Obtener el modo de vista por defecto
     */
    fun getDefaultViewMode(context: Context): String {
        val preferences = PreferenceManager.getDefaultSharedPreferences(context)
        return preferences.getString("view_mode", "list") ?: "list"
    }
}