package com.ipn.escom.gestorarchivos.ui.settings

import android.content.SharedPreferences
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.preference.PreferenceManager
import com.ipn.escom.gestorarchivos.R
import com.ipn.escom.gestorarchivos.databinding.ActivitySettingsBinding
import com.ipn.escom.gestorarchivos.utils.ThemeUtils

/**
 * Actividad de configuración para manejar preferencias de la aplicación
 */
class SettingsActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivitySettingsBinding
    private lateinit var sharedPreferences: SharedPreferences
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        sharedPreferences = PreferenceManager.getDefaultSharedPreferences(this)
        
        setupToolbar()
        setupThemeSelection()
        setupOtherPreferences()
    }
    
    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
            title = getString(R.string.settings_title)
        }
        
        binding.toolbar.setNavigationOnClickListener {
            finish()
        }
    }
    
    private fun setupThemeSelection() {
        val currentTheme = sharedPreferences.getString("app_theme", "ipn") ?: "ipn"
        
        // Establecer el tema actual seleccionado
        when (currentTheme) {
            "ipn" -> binding.radioIpn.isChecked = true
            "escom" -> binding.radioEscom.isChecked = true
            "system" -> binding.radioSystem.isChecked = true
        }
        
        // Configurar listeners para cambio de tema
        binding.radioGroupTheme.setOnCheckedChangeListener { _, checkedId ->
            val newTheme = when (checkedId) {
                R.id.radio_ipn -> "ipn"
                R.id.radio_escom -> "escom"
                R.id.radio_system -> "system"
                else -> "ipn"
            }
            
            if (newTheme != currentTheme) {
                saveThemePreference(newTheme)
                applyTheme(newTheme)
            }
        }
    }
    
    private fun setupOtherPreferences() {
        // Preferencia de mostrar archivos ocultos
        val showHiddenFiles = sharedPreferences.getBoolean("show_hidden_files", false)
        binding.switchHiddenFiles.isChecked = showHiddenFiles
        
        binding.switchHiddenFiles.setOnCheckedChangeListener { _, isChecked ->
            sharedPreferences.edit()
                .putBoolean("show_hidden_files", isChecked)
                .apply()
        }
        
        // Preferencia de confirmación antes de eliminar
        val confirmDelete = sharedPreferences.getBoolean("confirm_delete", true)
        binding.switchConfirmDelete.isChecked = confirmDelete
        
        binding.switchConfirmDelete.setOnCheckedChangeListener { _, isChecked ->
            sharedPreferences.edit()
                .putBoolean("confirm_delete", isChecked)
                .apply()
        }
        
        // Preferencia de ordenamiento por defecto
        val defaultSort = sharedPreferences.getString("default_sort", "name") ?: "name"
        when (defaultSort) {
            "name" -> binding.radioSortName.isChecked = true
            "date" -> binding.radioSortDate.isChecked = true
            "size" -> binding.radioSortSize.isChecked = true
            "type" -> binding.radioSortType.isChecked = true
        }
        
        binding.radioGroupSort.setOnCheckedChangeListener { _, checkedId ->
            val sortType = when (checkedId) {
                R.id.radio_sort_name -> "name"
                R.id.radio_sort_date -> "date"
                R.id.radio_sort_size -> "size"
                R.id.radio_sort_type -> "type"
                else -> "name"
            }
            
            sharedPreferences.edit()
                .putString("default_sort", sortType)
                .apply()
        }
        
        // Preferencia de tamaño de vista en lista
        val viewMode = sharedPreferences.getString("view_mode", "list") ?: "list"
        when (viewMode) {
            "list" -> binding.radioViewList.isChecked = true
            "grid" -> binding.radioViewGrid.isChecked = true
        }
        
        binding.radioGroupView.setOnCheckedChangeListener { _, checkedId ->
            val mode = when (checkedId) {
                R.id.radio_view_list -> "list"
                R.id.radio_view_grid -> "grid"
                else -> "list"
            }
            
            sharedPreferences.edit()
                .putString("view_mode", mode)
                .apply()
        }
    }
    
    private fun saveThemePreference(theme: String) {
        sharedPreferences.edit()
            .putString("app_theme", theme)
            .apply()
    }
    
    private fun applyTheme(theme: String) {
        when (theme) {
            "ipn" -> {
                setTheme(R.style.Theme_GestorArchivos_IPN)
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
            }
            "escom" -> {
                setTheme(R.style.Theme_GestorArchivos_ESCOM)
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
            }
            "system" -> {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
            }
        }
        
        // Reiniciar la actividad para aplicar el tema
        recreate()
    }
}